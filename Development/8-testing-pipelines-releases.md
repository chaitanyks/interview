# Testing, pipelines and releases

> How to write tests that you trust, a complete pipeline, and how to release without fear. The Java and Playwright tests were run, and the pipeline passed a checker.

**Contents**

- [1. Tests](#1-tests)
  - [1.1 Which test for what?](#11-which-test-for-what)
  - [1.2 A good unit test](#12-a-good-unit-test)
  - [1.3 A test through the browser](#13-a-test-through-the-browser)
  - [1.4 Real services in tests](#14-real-services-in-tests)
- [2. The pipeline](#2-the-pipeline)
  - [2.1 A complete example](#21-a-complete-example)
  - [2.2 Rules for a good pipeline](#22-rules-for-a-good-pipeline)
- [3. Releasing](#3-releasing)
  - [3.1 Changing the database without a break](#31-changing-the-database-without-a-break)
  - [3.2 Is it going well?](#32-is-it-going-well)
- [4. "What do you do when...?"](#4-what-do-you-do-when)
  - [4.1 A test fails once in twenty runs](#41-a-test-fails-once-in-twenty-runs)
  - [4.2 The pipeline takes 50 minutes](#42-the-pipeline-takes-50-minutes)
  - [4.3 It works on my computer, but not in the pipeline](#43-it-works-on-my-computer-but-not-in-the-pipeline)
  - [4.4 The release is bad](#44-the-release-is-bad)
  - [4.5 A library has a serious hole](#45-a-library-has-a-serious-hole)
  - [4.6 The main branch is red](#46-the-main-branch-is-red)
  - [4.7 A secret appears in the log of the pipeline](#47-a-secret-appears-in-the-log-of-the-pipeline)
- [5. Questions they ask](#5-questions-they-ask)
- [6. Practise: 45 minutes](#6-practise-45-minutes)

## 1. Tests

### 1.1 Which test for what?

| Kind | What it checks | Speed | How many |
| --- | --- | --- | --- |
| Unit | One rule or one class, without network or disk | Milliseconds | Most of them |
| Integration | Your code with a real database, queue or file | Seconds | Some for each part |
| Contract | Two services agree on requests and answers | Seconds | One set for each pair |
| End to end | A whole path through the real system | Minutes | A few that matter most |
| Load | Speed and errors under pressure | Hours | Before large changes |

The usual advice is a **pyramid**: many small tests below, few large ones on top. Large tests are slow, and when they fail, you don't know where to look. The mistake in most teams is the opposite, too many tests through the screen.

### 1.2 A good unit test

It has a name that states a rule, it prepares one situation, does one thing and checks the result:

```java
class CouponTest {
    final Clock noon = Clock.fixed(Instant.parse("2026-12-25T12:00:00Z"), ZoneOffset.UTC);

    @Test
    void anExpiredCouponChangesNothing() {
        var coupon = new Coupon(20, Instant.parse("2026-12-25T11:59:59Z"));
        assertEquals(10_000, coupon.apply(10_000, noon));
    }

    @ParameterizedTest
    @CsvSource({"10000, 8000", "99, 80", "0, 0"})
    void takesTwentyPercentOff(long before, long after) {
        var coupon = new Coupon(20, Instant.parse("2026-12-31T00:00:00Z"));
        assertEquals(after, coupon.apply(before, noon));
    }

    @Test
    void triesAgainWithTheSameKeyWhenTheAnswerIsLost() {
        var bank = mock(Bank.class);
        when(bank.charge("order-7", 500)).thenThrow(new BankTimeout()).thenReturn("paid");
        assertEquals("paid", new Checkout(bank).pay("order-7", 500));
        verify(bank, times(2)).charge("order-7", 500);      // the same key, so nobody pays twice
    }
}
```

- **Pass in the clock, the random numbers and the ids.** Then the test gives the same result every day.
- **Test behaviour and not code.** If you clean up the code and the tests fail, they tested the wrong thing.
- **Ask yourself: would this test fail if the code were wrong?** Break the code once, and look.

| Helper | What it is | Use it for |
| --- | --- | --- |
| Stub | Gives fixed answers | "The bank says yes" |
| Mock | Also remembers how it was called | "Was it called twice with the same key?" |
| Fake | A small version that really works | A repository in memory. Often the best choice |
| Spy | The real thing, with a listener | Rarely |

**What do I test?** Nothing, one, many. The border and one step beyond it. The same request twice. Two at the same time. No permission. The other service is slow, or down.

### 1.3 A test through the browser

```js
import { test, expect } from '@playwright/test';

test('a wrong password shows a message and keeps the e-mail', async ({ page }) => {
  await page.goto('/login');
  await page.getByLabel('E-mail').fill('asha@example.com');
  await page.getByLabel('Password').fill('wrong');
  await page.getByRole('button', { name: 'Sign in' }).click();
  await expect(page.getByRole('alert')).toHaveText('Wrong e-mail or password');
  await expect(page.getByLabel('E-mail')).toHaveValue('asha@example.com');
});
```

- Find things the way a person does: by label, role and text. Not by CSS classes that change next week.
- **Never wait for a fixed time.** `await expect(locator)` looks again and again for five seconds. `expect(await locator.textContent())` looks only once, and that's a common reason for tests that fail now and then.
- Each test makes its own data. Sign in once, and save the session for all tests.
- *Fixtures* prepare what a test needs, for example a signed-in page. A *page object* keeps everything about one page in one place.
- When a test fails in the pipeline, open the **trace**: it shows every step with a picture. Switch it on first, with `trace: 'retain-on-failure'` in the settings.
- Hundreds of tests? Share them out over several machines: `--shard=1/4`.

How do you test an error that's hard to produce? Answer the request yourself:

```js
await page.route('**/orders', route => route.fulfill({ status: 500 }));
```

### 1.4 Real services in tests

*Testcontainers* starts a real PostgreSQL or Kafka in Docker for your test and removes it afterwards. That beats a database in memory, which behaves differently in exactly the places that hurt.

## 2. The pipeline

![A push starts the build and the tests. Then the pipeline builds one image and puts it into the registry. The same image goes to the test environment, then to one percent of the users, and then to all of them. If something is wrong, it goes back to the version before.](images/testing-the-pipeline.png)

*Build once, and send exactly that image through every stage.*

### 2.1 A complete example

```yaml
name: shop
on:
  pull_request:
  push: {branches: [main]}
permissions: {contents: read}                # nothing else, unless a job asks for it
concurrency:                                 # a new push to a pull request stops the old run
  group: ${{ github.workflow }}-${{ github.head_ref || github.run_id }}
  cancel-in-progress: true
jobs:
  test:
    runs-on: ubuntu-24.04
    timeout-minutes: 15
    steps:
      - uses: actions/checkout@v7
      - uses: actions/setup-java@v6
        with: {distribution: microsoft, java-version: 21, cache: maven}
      - run: ./mvnw -B verify
      - uses: actions/upload-artifact@v7
        if: failure()
        with: {name: reports, path: target/surefire-reports}
  image:
    needs: test
    if: github.ref == 'refs/heads/main'
    runs-on: ubuntu-24.04
    permissions: {contents: read, packages: write}
    steps:
      - uses: actions/checkout@v7
      - uses: docker/login-action@v4
        with:
          registry: ghcr.io
          username: ${{ github.actor }}
          password: ${{ secrets.GITHUB_TOKEN }}
      - uses: docker/build-push-action@v7
        with: {push: true, tags: "ghcr.io/me/shop:${{ github.sha }}"}
  deploy:
    needs: image
    runs-on: ubuntu-24.04
    environment: production                  # waits for a person, if its settings name reviewers
    concurrency: production                  # one release after the other
    permissions: {contents: read, id-token: write}        # to sign in without a password
    steps:
      - uses: actions/checkout@v7
      - uses: azure/login@v3
        with:
          client-id: ${{ vars.AZURE_CLIENT_ID }}
          tenant-id: ${{ vars.AZURE_TENANT_ID }}
          subscription-id: ${{ vars.AZURE_SUBSCRIPTION_ID }}
      - run: ./deploy.sh "ghcr.io/me/shop:${{ github.sha }}"
```

| Idea | GitHub Actions | Azure DevOps |
| --- | --- | --- |
| File | `.github/workflows/shop.yml` | `azure-pipelines.yml` |
| Parts | Workflow, job, step | Pipeline, stage, job, step |
| Approval | Environment with reviewers | Environment with approvals |
| Reuse | Reusable workflow, own action | Template |
| Sign in to the cloud without a password | OpenID Connect | Workload identity federation |

### 2.2 Rules for a good pipeline

- **Under ten minutes** for a pull request. If it takes longer, people do something else and stop looking.
- **Order by speed:** format and types first, then unit tests, then the slow ones side by side.
- **No passwords that live long.** The pipeline proves who it is and gets a key for a few minutes.
- **Other people's actions:** lock them to exact commits, best with a lockfile (`gh actions-lock`, new in October 2026). A tag such as `v7` can be moved to other code, and that has been used in attacks.
- **Scripts from Windows** aren't allowed to run on Linux until you say `git update-index --chmod=+x deploy.sh`.
- **Same tools everywhere:** fixed versions, so it works in the pipeline as it does on your computer.
- **Scan** for secrets, for libraries with known holes, and for the image.

## 3. Releasing

**Deploying** puts the code on the servers. **Releasing** shows it to people. With a flag between the two, you can do the first at any time and the second when you're ready.

| Way | How | Good | Price |
| --- | --- | --- | --- |
| Rolling | A few servers at a time | Hardly any extra servers | Two versions run at once |
| Blue-green | A second full set, then switch | Back in seconds | Twice the servers for a while |
| Canary | 1%, 10%, 50%, all, and watch the numbers | Few people see a fault | Needs good numbers |
| Feature flag | The code is there, but off | Off in seconds, and per customer | Old flags must go |
| Shadow | Real requests also go to the new version, and nobody sees its answer | Tests under real load | Nothing may be written twice |

### 3.1 Changing the database without a break

Old and new code run side by side during every release. So a column can never simply be renamed. Example: `name` becomes `first_name` and `last_name`.

1. **Add** the two columns. The old code doesn't notice.
2. **Write both,** old and new. Read the old one.
3. **Fill** the old rows, 10,000 at a time.
4. **Read the new columns.** Still write both, so that you can go back.
5. **Stop writing** the old column. If it must not be empty, change that first. A few releases later, remove it.

Each step is a release of its own, and you can always go back by one. Only the removal is final.

### 3.2 Is it going well?

Decide before you start: which numbers, how long, and at which value you go back. Compare the new servers with the old ones **at the same time**, and not today with yesterday. Good ones are errors, p99, and one that the business cares about, such as paid orders. Tools such as *Argo Rollouts* compare them and go back by themselves. But wait for enough requests: with only a hundred, one error more or less means nothing.

**Five numbers for a team (DORA):** how often you deploy, how long a change takes to get there, how many deployments fail, how fast you recover, and how many are unplanned repairs.

## 4. "What do you do when...?"

### 4.1 A test fails once in twenty runs

1. Take it out of the required tests **the same day**, and write a ticket with a name on it. Otherwise everybody learns to press "run again".
2. Run it 200 times on your computer. Change the order, slow down the machine.
3. Usual causes: waiting for a time and not for a result, data shared between tests, the real clock, random order, something still running from the test before.
4. Repair it or delete it. A test nobody trusts is worse than none.

### 4.2 The pipeline takes 50 minutes

Measure each step first. Then: keep libraries in a cache, run tests in parallel, only build what has changed, and move the slowest tests to the night. Often one step takes half the time.

### 4.3 It works on my computer, but not in the pipeline

Different versions, a missing variable, another time zone or language, upper and lower case in file names on Linux, or a file you forgot to commit. Run the same container on your computer.

### 4.4 The release is bad

1. **Go back first,** look for the reason afterwards. Can you switch off a flag? That's the fastest way.
2. Tell the people who depend on it, with the time of the next message.
3. Did the release change the database? If you followed 3.1, the old code still works.
4. Going forward with a repair is only right when going back isn't possible, or when the repair is one line that you've tested.

### 4.5 A library has a serious hole

Do we use it, and the part with the hole? Is it reachable from outside? Then update, test, release. Tools such as Dependabot make the pull request. For the way there: a list of everything that's inside your image (**SBOM**) answers the first question in a minute.

### 4.6 The main branch is red

Nobody merges anything else. Whoever broke it reverts the change at once, and repairs it in peace on a branch. A **merge queue** prevents it: it tests each pull request together with those in front of it.

### 4.7 A secret appears in the log of the pipeline

Change it at once. The log has been copied to more places than you know. Then find out why it was printed, and hide it.

## 5. Questions they ask

| They ask | Short answer |
| --- | --- |
| How much coverage is enough? | It shows what's not tested. It doesn't prove that the rest is tested well. I look at the important rules first |
| Test first or test later? | First for rules and for bugs. When I'm still exploring, later, but in the same pull request |
| Mock or real? | Real where it's fast and safe. Mocks at the border to other teams' systems |
| What don't you automate? | What changes every week, what's tested once, and how something looks and feels |
| How do you test code with a clock? | I pass the clock in, and set it in the test |
| How do you test something asynchronous? | Wait for the result with a time limit, never for a fixed time |
| How do you know that your tests are good? | I break the code on purpose. Tools do the same for all lines (**mutation testing**) |
| Continuous integration, delivery, deployment? | Merge small changes every day. Always ready to release. Every green change goes live by itself |
| Blue-green or canary? | All at once with a fast way back. Or a few people first, if I have numbers to judge by |
| How do you go back if the database has changed? | Changes only add things. Removing comes some releases later |
| Who approves a release? | The pipeline, if it checks what a person would check. A person where the law asks for it |
| Where do secrets live? | In a vault. The pipeline gets a short-lived key, and nothing is stored in the repository |
| How do you test for load? | Real mix of requests, real amount of data. Normal, peak, far too much, and hours of normal |
| How do you release 20 services that need each other? | Each on its own and in any order, because every change fits the version before and after. Contract tests check that on both sides |
| How would someone attack your pipeline? | With a changed action or library. With a pull request from outside that runs with our secrets (`pull_request_target`). Or with a title that ends up in a script |
| What do you build in a huge repository? | Only what the change affects. Tools such as Nx or Bazel know what depends on what |
| How often should a team deploy? | Small and often. A change with 20 lines is easy to check, and easy to undo |

## 6. Practise: 45 minutes

1. Write the three tests from 1.2 from memory, then the code that makes them pass. Ours are in `Code\java\testing`. Run them there with `.\mvnw.cmd test`. You need Java, see `0-set-up`.
2. Take any pipeline you know. Draw its steps with their times. What would you change first?
3. Write down the five steps to split a column, and what happens if you go back after each one.
4. Explain aloud how you'd bring a risky change to 500,000 users.
