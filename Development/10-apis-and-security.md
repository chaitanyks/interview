# APIs and security

> How to design an API that others like to use, who may do what, and the attacks that every senior engineer should be able to explain. The Java code was run.

**Contents**

- [1. Designing an API](#1-designing-an-api)
  - [1.1 The addresses](#11-the-addresses)
  - [1.2 A request and two answers](#12-a-request-and-two-answers)
  - [1.3 The key against doing things twice](#13-the-key-against-doing-things-twice)
  - [1.4 Changing an API that others use](#14-changing-an-api-that-others-use)
  - [1.5 Which style?](#15-which-style)
- [2. Who are you?](#2-who-are-you)
  - [2.1 Session or token](#21-session-or-token)
  - [2.2 Signing in through someone else (OAuth and OpenID Connect)](#22-signing-in-through-someone-else-oauth-and-openid-connect)
  - [2.3 Services among themselves](#23-services-among-themselves)
  - [2.4 Passwords](#24-passwords)
- [3. What may you do?](#3-what-may-you-do)
- [4. The ten risks (OWASP, 2025)](#4-the-ten-risks-owasp-2025)
- [5. Attacks, and the line that stops them](#5-attacks-and-the-line-that-stops-them)
  - [5.1 Is this webhook genuine?](#51-is-this-webhook-genuine)
- [6. Four words that people mix up](#6-four-words-that-people-mix-up)
- [7. Think like an attacker, in ten minutes](#7-think-like-an-attacker-in-ten-minutes)
- [8. "What do you do when...?"](#8-what-do-you-do-when)
- [9. Questions they ask](#9-questions-they-ask)
- [10. Practise: 45 minutes](#10-practise-45-minutes)

## 1. Designing an API

### 1.1 The addresses

| Request | Answer | Remember |
| --- | --- | --- |
| `GET /v1/orders?status=paid&after=ord_812` | 200 with a list | A cursor for the next page and not an offset |
| `POST /v1/orders` | 201 with `Location` | With a key, so that a repeat does nothing |
| `GET /v1/orders/ord_7` | 200 or 404 | With an `ETag` |
| `PATCH /v1/orders/ord_7` | 200, or 412 if it's outdated | With `If-Match`, so nobody overwrites others |
| `DELETE /v1/orders/ord_7` | 204 | Twice has the same effect as once |
| `POST /v1/orders/ord_7/cancel` | 200 or 409 | An action that's more than changing a field |
| `POST /v1/exports` | 202 with an address to ask | For everything that takes longer than a few seconds |

Names are things and not actions, always in the same form. Money is a whole number in the smallest unit, such as paise, plus the currency. Times are in UTC: `2026-12-25T10:40:07Z`. Ids are text, so that you can change how they look.

### 1.2 A request and two answers

```http
POST /v1/orders HTTP/1.1
Authorization: Bearer eyJhbGciOi...
Idempotency-Key: 6f1c2a70-2b1e-4d0c-9a53-7c2f0e8b41d6
Content-Type: application/json

{"items": [{"product": "prd_7", "quantity": 2}]}
HTTP/1.1 201 Created
Location: /v1/orders/ord_812
ETag: "1"

{"id": "ord_812", "status": "new", "total": {"amount": 300000, "currency": "INR"}}
HTTP/1.1 409 Conflict
Content-Type: application/problem+json

{"type": "https://example.com/problems/sold-out", "title": "Sold out", "status": 409,
 "detail": "Only 1 piece of prd_7 is left", "trace": "4bf92f35"}
```

The last form is a standard for errors (RFC 9457). It has a type that programs can read, and a sentence for people. `trace` is our own addition, to find the error in the logs. Never send a stack trace.

### 1.3 The key against doing things twice

A request is **idempotent** if sending it twice has the same effect as sending it once. For a `POST`, you need a key:

1. The client makes a random key and sends it with every try of the same order.
2. The server saves the customer, the key and the answer **in the same transaction** as the order. With the key alone, one customer could get another one's answer.
3. If the key comes again, it sends the saved answer, and does nothing else.
4. The same key with other content is a mistake: 422.
5. Keys can go after a day or so.

### 1.4 Changing an API that others use

Adding an optional field is safe. Everything else breaks someone: removing or renaming a field, a new required field, another meaning. For that you need a new version. The version usually stands in the address (`/v2/`), where everybody sees it. Run both, measure who still uses the old one, write to them, and set a date. The headers `Deprecation` and `Sunset` tell programs about it.

### 1.5 Which style?

| Style | Good for | Watch for |
| --- | --- | --- |
| REST | Public APIs. Everybody knows it, and it can be cached | Several calls for one screen |
| gRPC | Calls between your own services: fast, typed, streams | Browsers need a layer in between |
| GraphQL | Many screens that need different fields | Expensive queries, and hard to cache |
| Webhook | Telling your customers that something happened | Sign it, repeat it, and expect it twice |
| Events | Several services that react on their own | Nobody sees the whole path |

## 2. Who are you?

### 2.1 Session or token

|   | Session | Signed token (JWT) |
| --- | --- | --- |
| What the browser holds | A random number in a cookie | The data itself, with a signature |
| The server | Looks it up each time | Only checks the signature |
| Sign out at once | Easy: delete it | Hard: it's valid until it runs out |
| Good for | Websites | Many services, apps, other companies |

**A JWT isn't encrypted.** Anyone can read it, but nobody can change it. Check five things: the signature, and that the method is the one **you** expect. Who made it. That it's meant for you. That it hasn't run out. And that its key still counts. Let it live for 5 to 15 minutes, and renew it with a longer one that you can cancel (**refresh token**). Hand out a new one at each use. If an old one comes back, somebody has stolen it, so cancel them all.

### 2.2 Signing in through someone else (OAuth and OpenID Connect)

![The browser sends the user from your app to the sign-in service with a hashed secret. The user signs in and agrees. The browser comes back to your app with a code. Your app exchanges the code and the original secret for tokens, and calls the API with the access token.](images/apis-signing-in-through-someone-else-oauth-and-openid.png)

*The password never reaches your app.*

1. Your app makes a random secret, and sends the user to the sign-in service with a **hash** of it.
2. The user signs in there and agrees.
3. The browser comes back with a **code** that works once and for a minute or so.
4. Your app sends the code **and the original secret**. Only whoever started can finish. This is **PKCE**. An app with a server also proves who it is, with its own password or certificate.
5. It gets an access token for the API and, with OpenID Connect, an id token that says who the user is.

**OAuth** is about rights: "this app may read my calendar". **OpenID Connect** adds the identity: "this is Asha".

### 2.3 Services among themselves

No passwords in settings. In the cloud, each service has an **identity** and gets a short-lived token by itself (managed identity in Azure, roles in AWS). Inside a cluster, certificates on both sides (mTLS).

Sometimes service A calls service B **for a user**. Then A doesn't pass its own token on. It exchanges it for one that's meant for B (*on behalf of*). Without a user, a service signs in as itself (*client credentials*).

### 2.4 Passwords

Store a slow hash with its own salt: Argon2id, or bcrypt. A fast one such as SHA-256 is wrong, because an attacker can try billions a second. Limit the tries, offer a second factor, and better still **passkeys**: there's nothing to steal from your server, and a fake website gets nothing.

## 3. What may you do?

| Model | Rule | Example |
| --- | --- | --- |
| By role (RBAC) | People have roles, and roles have rights | "Support may read orders" |
| By facts (ABAC) | A rule over user, thing and moment | "Only own orders, only from inside the EU" |
| By relation (ReBAC) | A path from the person to the thing | "Everyone in the folder's team may read the document" |

**The most common hole on the web (IDOR):** the server checks that you're signed in, but not that the order is **yours**. Someone changes 7 to 8 in the address, and reads other people's data. So check each object, on every request, in one place:

```java
Order order = orders.find(id);
if (order == null || !order.customerId().equals(user.id()))
    throw new NotFound();                     // 404 and not 403, so nobody learns that it exists
```

## 4. The ten risks (OWASP, 2025)

| Risk | What happens | What helps |
| --- | --- | --- |
| 1 Broken access control | You see or do what you shouldn't | Check every object. Closed by default |
| 2 Wrong settings | An open bucket, a default password, a debug page | The same settings from code everywhere |
| 3 Software from others | A library or build tool has been changed | Fixed versions, scans, a list of what's inside |
| 4 Weak encryption | Data can be read on the way or on the disk | TLS everywhere, a key service, no own inventions |
| 5 Injection | Input is run as code | Parameters, escaping |
| 6 Insecure design | The idea itself has a hole | Think like an attacker before you build |
| 7 Weak sign-in | Guessed or stolen passwords | Second factor, passkeys, limits |
| 8 Changed code or data | An update or a message isn't genuine | Signatures |
| 9 Nobody notices | The attack runs for months | Log sign-ins and refusals, and raise an alarm |
| 10 Badly handled errors | After an error, the door is open | If in doubt, refuse |

## 5. Attacks, and the line that stops them

| Attack | Wrong | Right |
| --- | --- | --- |
| SQL injection | `"... WHERE name = '" + name + "'"` | `WHERE name = ?` with a parameter |
| Script in a page (XSS) | `div.innerHTML = comment` | `div.textContent = comment`. React does it by itself, except in `dangerouslySetInnerHTML`. Plus a content security policy |
| Request from another site (CSRF) | A cookie is enough to pay | `SameSite` cookies, and a token in the form |
| The server fetches an address (SSRF) | `fetch(userUrl)` | A list of allowed hosts. No internal addresses, also after a redirect |
| Path out of the folder | `new File(folder, name)` | Find the real path, links included, then check that it's still inside |
| Too many fields | Copy the whole JSON into the object | Name the fields that may be changed |
| Slow pattern | A nested one such as `(.*a){12}` on a long text from a user | Limit the length, or take RE2, which can't get stuck |

```java
static Path inside(Path folder, String name) throws IOException {
    Path root = folder.toRealPath();
    Path file = root.resolve(name).toRealPath();     // follows ".." and links. The file must exist
    if (!file.startsWith(root)) throw new IllegalArgumentException("outside the folder");
    return file;                                     // "../../etc/passwd" doesn't get through
}
```

For an upload, make up the name yourself, and keep the user's name only as text.

### 5.1 Is this webhook genuine?

Anyone can send a request to your address. So the sender signs it with a secret that only you two know:

```java
boolean genuine(byte[] body, String time, String signature) throws GeneralSecurityException {
    if (signature == null || time == null || !time.matches("\\d{1,12}")) return false;
    long age = Math.abs(clock.instant().getEpochSecond() - Long.parseLong(time));
    if (age > 300) return false;                 // someone recorded it and sends it again
    Mac mac = Mac.getInstance("HmacSHA256");
    mac.init(new SecretKeySpec(secret, "HmacSHA256"));
    mac.update((time + ".").getBytes(UTF_8));
    String expected = HexFormat.of().formatHex(mac.doFinal(body));  // the bytes just as they came
    return MessageDigest.isEqual(expected.getBytes(UTF_8), signature.getBytes(UTF_8));
}
```

`isEqual` takes the same time whether the first or the last letter is wrong. With `equals`, an attacker could measure how far he got. Take the body as bytes, before anything turns it into text or JSON. And remember its id, because it may come twice.

## 6. Four words that people mix up

| Word | What it does | Can you undo it? | Used for |
| --- | --- | --- | --- |
| Encode | Writes it in another alphabet (Base64) | Yes, everyone | Sending bytes as text. **No protection** |
| Hash | Makes a fingerprint | No | Passwords (a slow one), checking files |
| Encrypt | Hides it | Yes, with the key | Data on the way and on the disk |
| Sign | Proves who made it, and that it's unchanged. With a shared secret, it was one of the two | Not needed, it stays readable | Tokens, webhooks, updates |

**With large data,** you encrypt with a data key, and encrypt that key with a master key that never leaves the key service. To change the master key, you only encrypt the small keys again.

## 7. Think like an attacker, in ten minutes

Draw the boxes and arrows. At each arrow that crosses a border, ask six questions (**STRIDE**): can someone pretend to be another? Change the data? Deny it afterwards? Read it? Stop it from working? Get more rights? Then write down the three worst answers, and what you'll do about them.

## 8. "What do you do when...?"

| It happens | Do this |
| --- | --- |
| A key has leaked | Make a new one, switch over, cancel the old one. Then look at what it was used for. Only then clean up |
| A customer sees another one's data | Close that function **now**. Keep the logs. Bring in security and legal, because there are deadlines for telling people. Then repair, and look for the same mistake elsewhere |
| Thousands of sign-ins fail every minute | Someone tries stolen passwords. Limit by account and by address, and ask for a second factor. Where a password fitted, end the sessions and ask for a new one |
| A partner calls you 100 times too often | 429 with `Retry-After`, and a limit for each key. Then talk to them: maybe they need a webhook |
| Someone wants their data deleted | Know every copy: tables, search, caches, logs, backups, partners. Check who's asking first |
| Two customers change the same order | `ETag` and `If-Match`. The second one gets 412, reads again, and decides |
| You must send a file of 2 GB | A signed address, and the browser uploads straight to the storage |

## 9. Questions they ask

| They ask | Short answer |
| --- | --- |
| PUT or PATCH? | Replace the whole thing, or change some fields |
| 401 or 403? | I don't know who you are. Or I do, but you may not |
| How do you page through a list? | With a cursor. An offset gets slow and jumps when something is added |
| Where do you store a token in the browser? | In an `HttpOnly` cookie that scripts can't read. Then protect against CSRF |
| How do you cancel a JWT? | You can't really, so it's short-lived. Cancel the long one, or keep a small list of blocked ids |
| Hash or encrypt a password? | Hash, slowly and with a salt. Nobody ever needs it back |
| What is a salt for? | The same passwords get different hashes, so one table of ready-made hashes is useless |
| Symmetric or asymmetric? | One key for both sides, and fast. Or a public and a private one: slow, for signing and for agreeing on a key. TLS uses both |
| What does CORS protect? | Nothing by itself. The browser stops one site from reading another one's answers (*same-origin policy*), and CORS allows exceptions. The request may still arrive, so you need something else against CSRF |
| How do you limit requests? | A token bucket for each key, counted in Redis. Answer 429 |
| What if half of a batch fails? | All or nothing in one transaction. Or a result for each item, each with its own key, so that the client repeats only what failed |
| Large customers ask for SAML and SCIM. Why? | Their people sign in with the company's account (SAML or OpenID Connect). SCIM adds and removes these accounts by itself when someone comes or leaves |
| API gateway: what belongs into it? | Sign-in, limits, routing, logs. No business rules |
| REST: what does "stateless" mean? | Each request brings everything it needs, so any server can answer |
| How do you keep secrets out of the code? | A vault, identities, a scan before each commit, and keys that run out by themselves |
| What do you log about sign-ins? | Who, when, from where, and whether it worked. Never the password or the token |

## 10. Practise: 45 minutes

1. Design the API for a parking lot or a library: addresses, answers, errors, paging. Twenty minutes, aloud.
2. Write the check for the webhook from memory.
3. Draw the sign-in with OAuth, and say what an attacker could do with a stolen code.
4. Take your own project. Which two objects could a stranger ask for by changing the id?
