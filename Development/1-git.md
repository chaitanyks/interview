# Git

> The commands you use every day, the ones that save you when something goes wrong, and the questions interviewers ask. Every situation in part 4 was played through on a real repository.

**Contents**

- [1. How Git works](#1-how-git-works)
- [2. Commands for every day](#2-commands-for-every-day)
  - [2.1 Set up once](#21-set-up-once)
  - [2.2 The daily round](#22-the-daily-round)
  - [2.3 Looking around](#23-looking-around)
  - [2.4 Cleaning up](#24-cleaning-up)
- [3. Undo: the table to remember](#3-undo-the-table-to-remember)
- [4. "What do you do when...?"](#4-what-do-you-do-when)
  - [4.1 I committed to main by mistake](#41-i-committed-to-main-by-mistake)
  - [4.2 There's a conflict](#42-theres-a-conflict)
  - [4.3 My branch is behind main](#43-my-branch-is-behind-main)
  - [4.4 I want clean commits before the review](#44-i-want-clean-commits-before-the-review)
  - [4.5 I've lost my work](#45-ive-lost-my-work)
  - [4.6 A bad commit is on main](#46-a-bad-commit-is-on-main)
  - [4.7 Something broke, and nobody knows when](#47-something-broke-and-nobody-knows-when)
  - [4.8 The released version needs a fix today](#48-the-released-version-needs-a-fix-today)
  - [4.9 I pushed a password](#49-i-pushed-a-password)
  - [4.10 Something urgent comes up](#410-something-urgent-comes-up)
  - [4.11 .gitignore doesn't work](#411-gitignore-doesnt-work)
  - [4.12 The push is rejected](#412-the-push-is-rejected)
  - [4.13 One commit should be two](#413-one-commit-should-be-two)
  - [4.14 Every line shows as changed](#414-every-line-shows-as-changed)
  - [4.15 The repository is huge](#415-the-repository-is-huge)
  - [4.16 The branch below mine was squashed](#416-the-branch-below-mine-was-squashed)
- [5. Working in a team](#5-working-in-a-team)
- [6. Questions they ask](#6-questions-they-ask)
- [7. Practise: 30 minutes](#7-practise-30-minutes)

## 1. How Git works

Git stores **snapshots** and not changes. A commit holds the state of all files, the commit before it, the author and a message. A **branch** is only a name that points to one commit. That's why a new branch costs nothing.

![Files go from the working folder to the staging area with git add, from there to your repository with git commit, and to the remote with git push. git fetch brings news into your repository, and git switch or git restore bring files back into the working folder.](images/git-how-git-works.png)

*Most mistakes are easy to undo once you know in which of the four places the change is.*

| Word | What it is |
| --- | --- |
| Staging area (index) | What your next commit will contain |
| HEAD | Where you are now. Normally the name of a branch |
| Detached HEAD | You're on a commit and not on a branch. New commits get lost unless you give them a branch |
| `origin/main` | Your copy of the remote's `main`, from your last fetch. It can be old |
| Fast-forward | Nothing else happened, so the branch just moves ahead |
| Merge commit | A commit with two parents |
| Hash | The name of a commit, worked out from its content. Change anything, and it's a new commit with a new name |
| Reflog | Your computer's diary of where HEAD has been. It saves you after a mistake |

Inside, there are four kinds of objects: a **blob** (the content of a file), a **tree** (a folder), a **commit** and a **tag**.

## 2. Commands for every day

### 2.1 Set up once

```bash
git config --global pull.rebase true              # pull puts your commits on top
git config --global push.autoSetupRemote true     # the first push creates the branch there
git config --global fetch.prune true              # forget branches that are gone
git config --global merge.conflictStyle zdiff3    # a conflict also shows the old version
git config --global rerere.enabled true           # solve the same conflict only once
git config --global push.useForceIfIncludes true  # a forced push keeps commits you haven't seen
```

### 2.2 The daily round

| Command | What it does |
| --- | --- |
| `git status -sb` | Where am I, and what has changed? |
| `git switch -c fix/login` | Makes a new branch and goes there. `git switch -` goes back |
| `git add -p` | Choose what goes into the commit, piece by piece |
| `git commit -m "Fix login"` | Saves what is staged |
| `git commit --amend` | Changes the last commit. Only before you push |
| `git fetch` | Gets the news and changes none of your work |
| `git pull` | Fetches, then merges or rebases |
| `git push` | Sends your commits |
| `git push --force-with-lease` | Replaces your remote branch after a rebase, but only if it's still where your last fetch saw it |
| `git stash -u` and `git stash pop` | Puts unfinished work aside, with new files, and brings it back |
| `git restore app.py` | Throws away your changes to a file. **They're gone for good** |
| `git restore --staged app.py` | Takes it out of the next commit. The change stays |

### 2.3 Looking around

| Command | What it shows |
| --- | --- |
| `git log --oneline --graph --all` | The history as a drawing |
| `git log main..HEAD` | Commits on my branch that `main` doesn't have |
| `git log -p -- app.py` | Every change to one file |
| `git log -S "timeout = 30"` | Commits that added or removed this text |
| `git log -L :save:app.py` | The history of one function. For a method in a Python class, first put `*.py diff=python` into `.gitattributes` |
| `git diff` and `git diff --staged` | Changes not staged yet, and staged ones |
| `git diff main...HEAD` | What my branch changed since it left `main`. A pull request shows the same |
| `git show a1b2c3` | One commit |
| `git blame -w app.py` | Who changed each line last. `-w` ignores spaces |
| `git grep "TODO"` | Searches all files that Git knows |

### 2.4 Cleaning up

| Command | What it does |
| --- | --- |
| `git branch --merged main` | Lists branches whose work is in `main`, so you can delete them. It also lists `main` itself |
| `git branch -d fix/login` | Deletes a branch, but refuses if commits would be lost. It also refuses after a squash merge. `-D` doesn't ask |
| `git clean -nd`, then `git clean -fd` | First shows, then deletes files that Git doesn't know |
| `git tag -a v1.4.0 -m "April release"` | Names a release. Push it with `git push origin v1.4.0` |
| `git worktree add -b fix ../fix main` | A second folder for the same repository, with its own branch |

## 3. Undo: the table to remember

| What happened | Not pushed yet | Already pushed |
| --- | --- | --- |
| Wrong message, forgotten file | `git commit --amend` | Make a new commit |
| Last commit is wrong, keep the work | `git reset --soft HEAD~1` | `git revert HEAD` |
| Last commit is wrong, drop the work | `git reset --hard HEAD~1` | `git revert HEAD` |
| An older commit is wrong | `git rebase -i`, and drop it | `git revert a1b2c3` |
| A merge is wrong | `git reset --keep ORIG_HEAD`, right after the merge | `git revert -m 1 a1b2c3` |
| A commit has disappeared | `git reflog`, then give it a branch | The same |

`reset` **has three strengths:**

| Mode | The branch | Staging area | Your files |
| --- | --- | --- | --- |
| `--soft` | Moves | Stays | Stay |
| `--mixed`, the default | Moves | Is reset | Stay |
| `--hard` | Moves | Is reset | Are reset. Work that was never committed is gone |

> [!WARNING]
> `reset` changes history, so use it on your own branch only. `revert` adds a new commit that does the opposite, so it's safe on a branch that others use.

## 4. "What do you do when...?"

### 4.1 I committed to main by mistake

```bash
git branch feature/login           # this name keeps your commits
git reset --keep origin/main       # main goes back. Stops if it would lose open changes
git switch feature/login
```

### 4.2 There's a conflict

Two people changed the same lines, and Git asks you to decide:

```text
<<<<<<< HEAD
timeout = 60
||||||| 4f2a91c
timeout = 30
=======
timeout = config.timeout
>>>>>>> feature/config
```

1. `git status` lists the files. Between `|||||||` and `=======` you see the old version, so you know what each side wanted.
2. Write what the code should do now, and remove the marks. Often it's a bit of both.
3. Run the tests. Then `git add` the file, and `git merge --continue` or `git rebase --continue`.
4. Too much? `git merge --abort` or `git rebase --abort` takes you back to where you started.

> [!WARNING]
> In a merge, "ours" is your branch. In a rebase it's the other way round: "ours" is the branch you move onto, and "theirs" is your own commit.

### 4.3 My branch is behind main

```bash
git fetch
git rebase origin/main             # puts your commits on top of the newest main
git push --force-with-lease --force-if-includes    # needed if you had pushed the branch before
```

The lease alone isn't enough here: it compares with your last fetch, and you've just fetched. The second option makes Git refuse if your branch lacks a colleague's commit.

|   | Merge | Rebase | Squash and merge |
| --- | --- | --- | --- |
| Result | A merge commit joins both | A straight line | One commit for the whole pull request |
| Good | Nothing is rewritten | Easy to read and to search | `main` stays short and clean |
| Price | A tangled history | New hashes, so a forced push | The small steps are gone from `main` |

**The rule:** never rebase commits that other people build on.

### 4.4 I want clean commits before the review

```bash
git commit --fixup a1b2c3          # "this belongs to that commit"
git rebase -i --autosquash origin/main
```

In the list you can write `reword`, `squash`, `fixup`, `edit` or `drop` in front of each commit, or change the order.

### 4.5 I've lost my work

```bash
git reflog                         # where was HEAD before? Take the number from this list
git branch rescue "HEAD@{1}"       # give that commit a name again
```

This works after a `reset --hard` or a deleted branch. After a bad rebase, take `"feature/login@{1}"`, because the branch has a list of its own: one line for the whole rebase, while `HEAD` has one for each step. Git keeps lost commits for at least two weeks, and usually for 30 days. Files that you never staged or committed can't be saved this way.

### 4.6 A bad commit is on main

```bash
git revert a1b2c3                  # one commit
git revert -m 1 d4e5f6             # a merge: keep the side of its first parent
```

**The trap:** if you want that feature back later, revert the revert. Merging the old branch again brings nothing, because Git thinks those commits are already in.

### 4.7 Something broke, and nobody knows when

```bash
git bisect start HEAD v1.3.0       # bad now, good then
git bisect run ./test.sh           # exit code 0 is good, 1 is bad, 125 is "can't tell"
git bisect reset
```

Git tries the middle each time. A thousand commits need about ten tests.

### 4.8 The released version needs a fix today

```bash
git switch -c hotfix/1.4.1 v1.4.0  # start from what the customers have
git commit -am "Fix payment timeout"
git tag -a v1.4.1 -m "Payment timeout"
git push origin hotfix/1.4.1 v1.4.1
git switch main
git cherry-pick -x hotfix/1.4.1    # main needs the fix too, or it comes back
```

`cherry-pick` copies the change into a new commit. `-x` writes down where it came from.

### 4.9 I pushed a password

1. **Change the password first.** Someone may already have it. Deleting the commit doesn't help against that.
2. Look in the logs to see whether it was used.
3. Then clean the history, in a fresh clone, with the extra tool `git filter-repo --replace-text secrets.txt`. It removes `origin`, so add it again, and push with `--force --all` and `--force --tags`. Everybody has to clone again, so tell them first.
4. Stop it from happening again: secret scanning that blocks the push, and a vault for secrets.

### 4.10 Something urgent comes up

```bash
git worktree add --no-track -b hotfix/cache ../hotfix origin/main
# fix, commit and push in ../hotfix. Your own folder stays as it is
git worktree remove ../hotfix
```

For a five-minute job, `git stash push -u -m "half done"` and later `git stash pop` are enough.

### 4.11 .gitignore doesn't work

It only counts for files that Git doesn't know yet:

```bash
git rm --cached .env               # stays on your disk. The others lose theirs at the next pull
echo ".env" >> .gitignore
git check-ignore -v .env           # which rule matches?
```

### 4.12 The push is rejected

Someone pushed before you. Run `git pull --rebase`, test, and push again. **Never** answer this with `--force` on a shared branch, because it deletes their work.

### 4.13 One commit should be two

```bash
git reset HEAD~1                   # the commit is gone, the work is still there
git add -N .                       # so that new files show up in the next step too
git add -p                         # choose the first part
git commit -m "Move the parser into its own file"
git commit -am "Read dates with a time zone"
```

### 4.14 Every line shows as changed

Windows and Linux end lines differently. Put this into `.gitattributes`, then run `git add --renormalize .` once:

```ini
* text=auto
*.sh text eol=lf
```

### 4.15 The repository is huge

```bash
git clone --filter=blob:none --sparse https://example.com/big.git   # old contents come when needed
cd big
git sparse-checkout set services/billing                   # only this folder on your disk
git maintenance start                                      # tidies up in the background
```

`--depth 1` is fine for a build. For daily work it isn't, because `blame` and `bisect` need the history.

### 4.16 The branch below mine was squashed

Pull request B stood on A. A was squashed into `main`, and now B shows A's old commits. Move only yours:

```bash
git fetch
git rebase --onto origin/main feature/a feature/b     # the commits after feature/a go onto main
```

## 5. Working in a team

| Way of working | How | Good for |
| --- | --- | --- |
| Trunk-based | Small branches, merged within a day or two. Unfinished work hides behind a feature flag | Teams that release many times a day |
| GitHub flow | A branch and a pull request for each change. `main` can always be released | Most web services |
| Git flow | Branches for development, releases and hotfixes | Products with several versions at customers |

- **A good pull request** does one thing, is small enough to read in 20 minutes, and says why, how you tested it and how to undo it.
- **A good message** completes "This commit will...": *Fix double charge when the payment call times out*. The reason goes into the body.
- **Protect** `main`**:** no direct push, a green build, one or two reviews, and owners for sensitive folders (`CODEOWNERS`).
- **Hooks** run on your machine and can be skipped with `--no-verify`. So the same check must also run in the pipeline.
- **Version numbers** are major.minor.patch: something breaks, something new, only fixes.
- **One repository or many?** One makes changes across projects easy and needs good build tools. Many let teams work alone, but a shared change needs several pull requests.

## 6. Questions they ask

Cover the right side and answer aloud.

| They ask | Short answer |
| --- | --- |
| `fetch` or `pull`? | `fetch` only brings the news. `pull` also puts it into your branch |
| `merge` or `rebase`? | Merge keeps what really happened. Rebase makes a straight line with new commits. Rebase your own work, merge shared work |
| `reset` or `revert`? | Reset moves the branch back. Revert adds a commit that does the opposite |
| What happens at `git add`? | Git saves the content, and notes it in the staging area for the next commit |
| Why are commits so safe? | The name is a hash of the content and of the parent. Nobody can change an old commit without changing all names after it |
| Is SHA-1 still good enough? | Git refuses the known attacks. Git 3.0, expected in spring 2027, uses SHA-256 for new repositories |
| `--force` or `--force-with-lease`? | The second one checks that the remote is still where your last fetch saw it. After a fetch, add `--force-if-includes` |
| How does Git find a conflict? | It compares both sides with their last common commit. If only one side changed a line, Git takes it. If both did, you decide |
| `HEAD~2` or `HEAD^2`? | Two commits back. Or the second parent of a merge |
| How does Git see a rename? | It compares contents. If at least half is the same, it calls it a rename |
| What does `cherry-pick` cost? | The same change exists twice, which can cause conflicts later |
| Snapshots of everything: doesn't that get huge? | No. The same content is stored once, and `git gc` packs similar versions as differences (*pack files*). For large pictures and videos there's Git LFS, which keeps only a pointer in Git |
| Where is a stash stored? | As commits outside your branches. `git stash list` shows them |
| Submodule or package? | A submodule pins a repository to one commit. A package is usually easier |
| What does a signed commit prove? | That it came from the owner of the key. Name and e-mail alone can be faked |
| How do you find out why a line is there? | `git blame -w`, then the commit, then its pull request |
| Your team has conflicts every week. What do you change? | Smaller pull requests, merged sooner. Split files that everyone edits. Let a tool format the code |
| How do you review 2,000 lines? | I ask for smaller parts. If not possible: tests first, then commit by commit |

## 7. Practise: 30 minutes

Do this in an empty folder. Afterwards you'll never fear these again.

1. Make three commits. Throw the last one away with `reset --hard`, and bring it back with the reflog.
2. Change the same line on two branches, merge them, and solve the conflict. Then do it again with a rebase, and watch "ours" change sides.
3. Make four messy commits, and turn them into two with `rebase -i`.
4. Hide a bug in one of ten commits. Write a test script, and let `bisect` find it.
5. Merge a branch, revert the merge, and try to merge the branch again. Then revert the revert.
