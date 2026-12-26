# Networking

> What happens between the address bar and the database, the commands that find the fault, and what interviewers ask.

**Contents**

- [1. One request, step by step](#1-one-request-step-by-step)
- [2. The parts](#2-the-parts)
  - [2.1 Addresses and ports](#21-addresses-and-ports)
  - [2.2 DNS](#22-dns)
  - [2.3 TCP, UDP and QUIC](#23-tcp-udp-and-quic)
  - [2.4 TLS and certificates](#24-tls-and-certificates)
  - [2.5 HTTP](#25-http)
  - [2.6 What sits in between](#26-what-sits-in-between)
- [3. The commands](#3-the-commands)
  - [3.1 curl, the most useful one](#31-curl-the-most-useful-one)
  - [3.2 Where does the time go?](#32-where-does-the-time-go)
  - [3.3 When does the certificate expire?](#33-when-does-the-certificate-expire)
- [4. "What do you do when...?"](#4-what-do-you-do-when)
  - [4.1 "The website is down"](#41-the-website-is-down)
  - [4.2 Refused, timeout or reset?](#42-refused-timeout-or-reset)
  - [4.3 502, 503 or 504?](#43-502-503-or-504)
  - [4.4 It's only slow sometimes](#44-its-only-slow-sometimes)
  - [4.5 It works here, but not in the container](#45-it-works-here-but-not-in-the-container)
  - [4.6 The new DNS record doesn't show](#46-the-new-dns-record-doesnt-show)
  - [4.7 The browser shows a CORS error, but curl works](#47-the-browser-shows-a-cors-error-but-curl-works)
  - [4.8 The server runs out of ports or connections](#48-the-server-runs-out-of-ports-or-connections)
  - [4.9 Which time limits should I set?](#49-which-time-limits-should-i-set)
- [5. Questions they ask](#5-questions-they-ask)
- [6. Practise: 30 minutes](#6-practise-30-minutes)

## 1. One request, step by step

"What happens when you type an address and press Enter?" is the most common networking question of all. Answer it with this table, and stop where they want to know more.

![The browser first asks DNS for the address. Then it connects over TCP and TLS to a CDN or load balancer, which passes the request to one of the app servers. The app server asks the cache and the database.](images/networking-one-request-step-by-step.png)

*Every arrow can be slow or broken. That's why you check them one after the other.*

| Step | What happens | It breaks when | Check it with |
| --- | --- | --- | --- |
| DNS | The name becomes an address | The record is wrong, or an old one is remembered | `nslookup`, `dig` |
| TCP | Hello, hello back, fine (SYN, SYN-ACK, ACK): one round trip | A firewall is in the way, or nobody listens | `nc -vz`, `Test-NetConnection` |
| TLS | Agree on keys, check the certificate: one more round trip with TLS 1.3, two with 1.2 | It has expired, or a certificate in between is missing | `openssl s_client` |
| HTTP | Request and answer | 4xx: your request is wrong. 5xx: the server failed | `curl -v` |
| App | Cache, database, other services | A slow query, or a full pool | Logs and traces |

## 2. The parts

### 2.1 Addresses and ports

- **Private addresses** aren't reachable from the internet: `10.x.x.x`, `172.16.x.x` to `172.31.x.x` and `192.168.x.x`. A router or gateway translates them (**NAT**).
- `127.0.0.1` **is this machine.** Inside a container, it's the container and not your computer.
- **A server that listens on** `127.0.0.1` can only be reached from the same machine. `0.0.0.0` means "on all my addresses".
- `10.0.1.0/24` means that the first 24 bits are fixed. So 8 bits are free: 256 addresses. `/16` has 65,536 and `/28` has 16. In Azure and AWS, five of them are taken in every subnet.

| Port | For | Port | For | Port | For |
| --- | --- | --- | --- | --- | --- |
| 22 | SSH | 1433 | SQL Server | 6379 | Redis |
| 53 | DNS | 3306 | MySQL | 9092 | Kafka |
| 80, 443 | HTTP, HTTPS | 5432 | PostgreSQL | 27017 | MongoDB |

### 2.2 DNS

Your computer asks a **resolver**, and that one asks the servers in charge: first the root, then `.com`, then `example.com`. Everybody on the way remembers the answer for as long as its **TTL** says.

| Record | Points to | Record | Points to |
| --- | --- | --- | --- |
| A, AAAA | An address, IPv4 or IPv6 | TXT | Any text, often to prove who owns the name |
| CNAME | Another name | NS | The servers in charge of this name |
| MX | The mail server | CAA | Who may make certificates for it |

**Before you move a service:** lower the TTL to one minute a day earlier. Move. Leave the old server on until nobody comes any more.

### 2.3 TCP, UDP and QUIC

|   | TCP | UDP | QUIC (HTTP/3) |
| --- | --- | --- | --- |
| Delivery | Complete and in order | Not promised | Complete, and in order within each stream |
| Start | One round trip, then TLS | None | One round trip, with TLS inside |
| One lost packet | Everything behind it waits | Nobody waits | Only its own stream waits |
| Used for | Web, databases, SSH | DNS, calls, games | Web, above all on phones |

- **Two brakes in TCP.** *Flow control* protects the receiver: it says how much it can still take. *Congestion control* protects the network: the sender starts slowly, speeds up, and slows down after a loss.
- That's why a new connection is slow at first, and why you keep connections open and reuse them.
- `TIME_WAIT` is normal. The side that closed first waits for about a minute on Linux, so that late packets don't end up in a new connection.
- `CLOSE_WAIT` isn't normal if it piles up. The other side has closed, but your program never did. Look for a connection that isn't given back.

### 2.4 TLS and certificates

TLS gives you three things: nobody can read along, nobody can change anything, and you know who the server is.

**How it starts (TLS 1.3):** the browser sends its half of a key. The server answers with its own half, its certificate and a signature. Now both can work out the same key, and nobody who listens can. The halves are new each time, so even a certificate key that's stolen later can't open old recordings (**forward secrecy**). On the next visit, data may travel with the first message (**0-RTT**). But someone could send that again, so use it only for reading.

- **A chain of trust:** the server's certificate is signed by one in between, and that one by a root that your computer knows. The server must send the one in between too. If it doesn't, browsers often cope, but `curl` and Java fail.
- **mTLS:** the client shows a certificate as well. Good between your own services.
- **Lifetimes are getting shorter:** at most 200 days since March 2026, 100 days from March 2027 and 47 days from March 2029. So renewing has to happen by itself.

### 2.5 HTTP

| Method | For | Same effect if sent twice? | Changes data? |
| --- | --- | --- | --- |
| GET | Read | Yes | No |
| PUT | Replace, or create at a known address | Yes | Yes |
| DELETE | Remove | Yes | Yes |
| POST | Create, or start something | **No**, unless you add a key | Yes |
| PATCH | Change some fields | Not promised | Yes |

| Code | Meaning | Code | Meaning |
| --- | --- | --- | --- |
| 200, 201 | Fine. Created | 409 | Conflict, for example an old version |
| 202, 204 | Accepted, not done yet. Done, nothing to send | 412 | Your `If-Match` no longer fits |
| 301, 308 | Moved for good. 308 keeps the method | 429 | Too many requests. See `Retry-After` |
| 302, 307 | Moved for now. 307 keeps the method | 500 | The program failed |
| 304 | You already have the newest | 502 | The proxy got no usable answer |
| 400, 422 | Wrong format. Right format, wrong content | 503 | Overloaded, or nobody is available |
| 401, 403 | Not signed in. Not allowed | 504 | The proxy waited too long |

**Headers worth knowing:** `Cache-Control` (who may store it, and for how long), `ETag` with `If-None-Match` ("only send it if it has changed"), `Authorization`, `Retry-After`, `X-Forwarded-For` (the user's address. Anyone can write a false one, so trust only what your own proxy added) and `traceparent` (joins the logs of all services).

**Caching:** `max-age=60` is good for a minute. `no-cache` keeps a copy, but asks before each use. `no-store` never keeps one. With `private`, only the browser may keep it and not the CDN. If the answer depends on a header such as the language, name that header in `Vary`.

### 2.6 What sits in between

| Part | What it does |
| --- | --- |
| Firewall, security group | Lets traffic through by address and port |
| Load balancer, layer 4 | Sees connections only. Fast, and works for anything |
| Load balancer, layer 7 | Reads HTTP, so it can choose by path, try again and end TLS |
| Reverse proxy, API gateway | The door to your services: sign-in, limits, routing |
| CDN | Copies close to the users |
| Proxy, VPN | In front of the users, not of the servers |

## 3. The commands

| You want to know | Linux | Windows (PowerShell) |
| --- | --- | --- |
| Does the name work? | `dig +short example.com` | `Resolve-DnsName example.com` |
| Another DNS server? | `dig @8.8.8.8 example.com` | `nslookup example.com 8.8.8.8` |
| Is the port open? | `nc -vz example.com 443` | `Test-NetConnection example.com -Port 443` |
| Which way does it go? | `mtr example.com`, `traceroute` | `tracert example.com` |
| What does it answer? | `curl -v https://example.com` | `curl.exe -v https://example.com` |
| Who listens here? | `ss -ltnp` | `netstat -ano` |
| Who uses port 8080? | `lsof -i :8080` | `Get-NetTCPConnection -LocalPort 8080` |
| How many connections? | `ss -s` | `(Get-NetTCPConnection -State Established).Count` |
| My address and route? | `ip addr`, `ip route` | `ipconfig /all`, `route print` |
| Forget old DNS answers | `resolvectl flush-caches` | `ipconfig /flushdns` |
| Record the packets | `tcpdump -i any -nn port 443` | Wireshark |

**On a Mac,** `dig`, `nc`, `curl` and `lsof` work in the same way. There's no `ss` and no `ip`:

```bash
lsof -nP -iTCP -sTCP:LISTEN                                      # who listens?
ifconfig; netstat -rn                                            # address and route
sudo dscacheutil -flushcache; sudo killall -HUP mDNSResponder    # forget old DNS answers
```

### 3.1 curl, the most useful one

```bash
curl -i https://example.com/orders/7                       # the answer with its headers
curl -I https://example.com                                # headers only
curl --json '{"item": 7}' https://example.com/orders       # a POST with JSON
curl -H "Authorization: Bearer $TOKEN" https://example.com/me
curl -L --max-time 5 --retry 3 https://example.com         # follow, limit each try, try again
curl --resolve example.com:443:203.0.113.9 https://example.com    # test a new server first
```

`-k` switches off the check of the certificate. Use it to find a fault, and never in a program.

### 3.2 Where does the time go?

```bash
curl -s -o /dev/null https://example.com -w '
dns %{time_namelookup}  tcp %{time_connect}  tls %{time_appconnect}
first byte %{time_starttransfer}  all %{time_total}\n'
dns 0.042  tcp 0.049  tls 0.959
first byte 0.971  all 0.971
```

Each number counts from the start, so subtract the one before. Here DNS took 42 ms and the connection 7 ms. The first byte came 12 ms after TLS, and that's one trip there and back plus the server's work. **TLS took 910 ms:** that's where you look next. On Windows, write `curl.exe` and `-o NUL`.

### 3.3 When does the certificate expire?

```bash
openssl s_client -connect example.com:443 -servername example.com </dev/null 2>/dev/null \
  | openssl x509 -noout -subject -issuer -dates
```

## 4. "What do you do when...?"

### 4.1 "The website is down"

Go from the outside to the inside, and don't guess:

1. Only for me, or for everybody? Try another network.
2. Does the name give the right address?
3. Is the port open? Is the certificate valid?
4. Which status code comes back? A 5xx means that you've reached a server.
5. What has changed today: a release, a setting, a certificate, a DNS record?

### 4.2 Refused, timeout or reset?

| You see | It means | Usual cause |
| --- | --- | --- |
| Connection refused | The machine is there, but nobody listens on this port | The service isn't running, or it only listens on `127.0.0.1` |
| Timeout | No answer at all | A firewall, a wrong address, or the machine is off |
| Connection reset | It was open, and the other side cut it | The process crashed, or a load balancer closed a quiet connection |
| Name not found | DNS has no answer | A typo, a missing record, or the wrong DNS server |

### 4.3 502, 503 or 504?

| Code | What the proxy says | Look at |
| --- | --- | --- |
| 502 | "I got no usable answer" | Did the app crash? Right port? Does the app close quiet connections **before** the proxy does? Then make its limit longer |
| 503 | "Nobody is available" | Health checks, too much load, a release in progress |
| 504 | "I waited too long" | A slow query or another service. And do the time limits fit together? |

### 4.4 It's only slow sometimes

- Look at the slowest 1% (p99) and not at the average.
- Compare servers. One bad one among ten makes every tenth request slow.
- Is it the first request on a new connection? Then keep connections open.
- Does it come in waves? Garbage collection, a nightly job, a full pool.

### 4.5 It works here, but not in the container

`localhost` is the container itself. Use the name of the other service, such as `db:5432`. Then check whether the server in the container listens on `0.0.0.0`, and whether the port is published. More in the Docker guide.

### 4.6 The new DNS record doesn't show

Old answers live until their TTL is over: in the browser, the computer, the resolver, and inside your program. Java keeps them for 30 seconds by default. Ask the server in charge directly with `dig +trace`.

### 4.7 The browser shows a CORS error, but curl works

That's the clue: only browsers check this. A page from `a.com` may only read an answer from `b.com` if `b.com` allows it with `Access-Control-Allow-Origin`. For some requests the browser first asks with `OPTIONS`, and your server must answer that too. With cookies, you must name the exact address and send `Access-Control-Allow-Credentials: true`. Take the address from your own list. If you just send back whatever `Origin` says, every website can read your users' data.

### 4.8 The server runs out of ports or connections

A Linux machine has about 28,000 ports for outgoing connections to the same target. If each request opens a new one, they run out, because each used port waits for a minute. The cure is always the same: **a pool that keeps connections open.** Don't make a new HTTP client for each call.

### 4.9 Which time limits should I set?

- **Always set two:** a short one to connect (1 to 3 seconds), and one for the answer. No limit means that one slow service stops all your threads.
- **From the outside to the inside, limits get shorter.** If the user waits 10 seconds, the service behind gets 5, and its database 2.
- **Try again only if it's safe,** twice at most, with growing and random waits.
- Know your load balancer's limit for quiet connections. In AWS it's 60 seconds for an application load balancer, in Azure 4 minutes for the normal one.

## 5. Questions they ask

| They ask | Short answer |
| --- | --- |
| TCP or UDP? | Complete and in order, or fast without promises |
| Why does TCP need three steps to connect? | Both sides must know that the other can send and receive, and agree on where to start counting |
| HTTP/1.1, 2 or 3? | One request at a time on each connection. Many over one TCP connection. Many over QUIC, so a lost packet stops only one |
| What does TLS cost? | One round trip more, two before TLS 1.3, and little computing. Open connections save both |
| How does the browser trust a server? | The chain of signatures ends at a root it knows, the name fits, and the dates are right |
| Cookie or token? | The browser sends a cookie by itself, so protect against CSRF. You send a token yourself, so protect it from scripts |
| Polling, server-sent events, WebSocket? | Ask again and again. The server sends on one open answer. Both sides send at any time |
| REST or gRPC? | Readable and easy for everyone. Smaller, faster and typed, for calls between your own services |
| All gRPC calls go to one server. Why? | gRPC keeps one connection open, and a layer 4 balancer chooses only once for each connection. Balance the requests: with layer 7, or in the client |
| How does a user reach the nearest region? | DNS answers differently depending on where you are (GeoDNS). Or all places share one address, and the network takes the shortest way (*anycast*), as CDNs do |
| Forward or reverse proxy? | In front of the users. In front of the servers |
| Layer 4 or layer 7? | Balances connections, or reads each request |
| How do sticky sessions work, and why avoid them? | A cookie sends you to the same server. When it dies, your session is gone. Store sessions outside |
| What is a CDN good for besides speed? | It takes the load off your servers, and absorbs attacks |
| How does a health check go wrong? | It checks the database too. The database hiccups, and all servers are taken out at once |
| Public or private subnet? | Reachable from the internet or not. The load balancer belongs into the public one, in AWS also the NAT gateway. Everything else is private |
| How would you find a slow request between five services? | One trace id through all of them, then look at the longest bar |
| `301` or `302`? | For good, and browsers remember it. Or for now |

## 6. Practise: 30 minutes

1. Run the command from 3.2 against three websites. Where does each one lose its time?
2. Start `python -m http.server 8000`, and open it in the browser. Stop it, and look at "refused". Then try the address `10.255.255.1`, and look at "timeout".
3. Look up when the certificate of your favourite website expires.
4. Open the developer tools of your browser, tab *Network*. Find a `304`, a redirect, and the slowest request.
5. Explain aloud what happens when you open a page, first in one minute and then in five.
