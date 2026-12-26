# HLD interview preparation guide

> Everything for system design rounds: a six-week plan for full-time study, 19 building blocks, 18 worked designs with numbers and diagrams, and the networking, operating system, database and SQL basics.

**Contents**

- [1. How the round works](#1-how-the-round-works)
- [2. Your plan](#2-your-plan)
- [3. Building blocks in detail](#3-building-blocks-in-detail)
  - [3.1 Numbers that decide the design](#31-numbers-that-decide-the-design)
  - [3.2 APIs](#32-apis)
  - [3.3 Load balancing](#33-load-balancing)
  - [3.4 Caching](#34-caching)
  - [3.5 Databases](#35-databases)
  - [3.6 Copies of the data](#36-copies-of-the-data)
  - [3.7 Splitting data across servers](#37-splitting-data-across-servers)
  - [3.8 Correct across services](#38-correct-across-services)
  - [3.9 Queues and event logs](#39-queues-and-event-logs)
  - [3.10 Live updates](#310-live-updates)
  - [3.11 Search and places nearby](#311-search-and-places-nearby)
  - [3.12 Ids, clocks, locks and leaders](#312-ids-clocks-locks-and-leaders)
  - [3.13 Staying up](#313-staying-up)
  - [3.14 More than one region](#314-more-than-one-region)
  - [3.15 Counting at scale](#315-counting-at-scale)
  - [3.16 Running it](#316-running-it)
  - [3.17 Signing in, and keeping customers apart](#317-signing-in-and-keeping-customers-apart)
  - [3.18 Large files, and content close to the user](#318-large-files-and-content-close-to-the-user)
  - [3.19 Moving data: batches and streams](#319-moving-data-batches-and-streams)
- [4. The 45 minutes in detail](#4-the-45-minutes-in-detail)
- [5. Eighteen worked designs](#5-eighteen-worked-designs)
  - [5.1 News feed](#51-news-feed)
  - [5.2 Chat](#52-chat)
  - [5.3 Ticket sales with a rush](#53-ticket-sales-with-a-rush)
  - [5.4 Payments](#54-payments)
  - [5.5 Ride matching](#55-ride-matching)
  - [5.6 Notifications](#56-notifications)
  - [5.7 Counting ad clicks](#57-counting-ad-clicks)
  - [5.8 File storage and sync](#58-file-storage-and-sync)
  - [5.9 URL shortener](#59-url-shortener)
  - [5.10 Rate limiter for many servers](#510-rate-limiter-for-many-servers)
  - [5.11 Search suggestions](#511-search-suggestions)
  - [5.12 Video streaming](#512-video-streaming)
  - [5.13 Web crawler](#513-web-crawler)
  - [5.14 Key-value store](#514-key-value-store)
  - [5.15 Job scheduler for a whole company](#515-job-scheduler-for-a-whole-company)
  - [5.16 Monitoring and alerts](#516-monitoring-and-alerts)
  - [5.17 Shared documents](#517-shared-documents)
  - [5.18 Online shop: orders and stock](#518-online-shop-orders-and-stock)
- [6. Variations of the round](#6-variations-of-the-round)
- [7. Basics they may ask](#7-basics-they-may-ask)
  - [7.1 Networks](#71-networks)
  - [7.2 Operating systems](#72-operating-systems)
  - [7.3 Databases](#73-databases)
  - [7.4 SQL practice](#74-sql-practice)
- [8. Practise the rest](#8-practise-the-rest)
- [9. Before the interview](#9-before-the-interview)

## 1. How the round works

### What each company does

| Company | Format | What stands out |
| --- | --- | --- |
| Google | One round for senior level (L5), 45 minutes. Some coding rounds end with a small design question | Numbers. Let your estimates decide the design. Expect a very open question. In 2026, candidates report the rate limiter most clearly |
| Meta | One or two rounds, 45 minutes each | Two kinds. "System design" is about infrastructure. "Product architecture" is about APIs, data and the app. Ask which one you have, and see section 6. **New:** Meta says that you now draw in CoderPad, in Mermaid, a text format, with an AI assistant next to it. See below |
| Amazon | At least one question in a loop of five 55-minute interviews. Candidates in India often report two design rounds for SDE III | They list what they look for: practicality, accuracy, efficiency, reliability, optimisation and scalability. Every interview also has leadership questions |
| Uber | One round for 5a, two for 5b | The question is set in an Uber product: maps, matching, pricing. Or you add a service to a system that already runs |
| Atlassian | 60 minutes | They say there's no single right answer. The follow-ups get harder as you go. Use examples from your own work |
| Apple, LinkedIn | One round, two in some teams | Taken from their own products: photo sync, feeds, profile views, search as you type |
| Salesforce, ServiceNow | Expected from senior level | Many customers on one system: keep their data and load apart |
| Oracle, Walmart | One round, or part of another | Sometimes only 20 minutes. Practise a short version too |

The Amazon and Atlassian rows come from their own websites. The rest comes from 2026 guides and candidate reports. This round has a lot of influence on your level: a correct design with weak reasoning often gets an offer one level lower.

### What makes an answer senior

| Area | A mid-level answer | A senior answer |
| --- | --- | --- |
| Scope | Asks what to build | Proposes three features, says what's out, and gets agreement |
| Numbers | Works them out when asked | Works them out early and uses them: "60,000 reads a second, so I need a cache" |
| Components | Names the right boxes | Says why each box is there and how it fails |
| Trade-offs | Mentions other options | Says what each option costs, and what would change their mind |
| Failure | "Add a replica" | Follows one failure: what breaks, who notices, what the user sees |
| Time | Runs out in the middle | Leaves 10 minutes or more for the hardest part |

### Drawing with text (Mermaid)

At Meta you type your drawing. Practise ten of your designs this way in the free editor at [mermaid.live](https://mermaid.live). You need only five things:

```text
flowchart LR
  App -->|POST /posts| P[Post service]
  P --> DB[(Posts and outbox)]
  DB --> Q[[Queue]]
  Q --> W[Fan-out workers]
  W --> F[(Feed cache)]
```

`-->` is an arrow, and the words between the bars stand on it. `[ ]` is a box, `[( )]` a database and `[[ ]]` a queue. `LR` means from left to right. For other companies, ask which tool you'll draw in. Amazon, for example, names Livecode and Bluescape.

### Use names they know

Outside Microsoft, few people know Dataverse or Kusto. Say what the thing is first, then give a product:

| You may say | Say instead | AWS | Google Cloud | Open source |
| --- | --- | --- | --- | --- |
| Service Bus | Message queue | SQS | Pub/Sub | RabbitMQ |
| Event Hubs | Event log you can replay | Kinesis | Pub/Sub | Kafka |
| Cosmos DB | Key-value or document store | DynamoDB | Bigtable, Firestore | Cassandra |
| Azure SQL | Relational database | RDS, Aurora | Cloud SQL, Spanner | PostgreSQL |
| Dataverse | Relational store with tables you configure | - | - | - |
| Blob Storage | Object storage | S3 | Cloud Storage | Ceph, SeaweedFS |
| Azure Functions | Serverless functions | Lambda | Cloud Run functions | Knative |
| Kusto | Analytics database for logs | OpenSearch | BigQuery | ClickHouse |
| Key Vault | Store for keys and secrets | Secrets Manager, KMS | Secret Manager, Cloud KMS | OpenBao |

## 2. Your plan

Six weeks, eight and a half hours a week: 90 minutes each weekday, and one hour on Saturday for a design aloud. This is the HLD column of the full plan in `0-start-here`. On study days, read the topic and explain it aloud without notes. On design days, work for 35 minutes on your own before you read the answer. **Before your first design, on Thursday of week 1, read section 4.**

| Week | Monday | Tuesday | Wednesday | Thursday | Friday |
| --- | --- | --- | --- | --- | --- |
| 1 | 3.1 Numbers, 3.2 APIs | 3.3 Load balancing, 7.1 Networks | 3.4 Caching | 3.5 Databases | **5.9 URL shortener** |
| 2 | 3.6 Copies of data | 3.7 Splitting data | **5.2 Chat** | 3.8, 3.9 Queues | **5.10 Rate limiter** |
| 3 | 3.10 Live updates, 3.11 Search | **5.5 Ride matching** | 3.12 Ids, clocks, locks | **5.15 Job scheduler** | **5.11 Suggestions** |
| 4 | 3.13, 3.14 Staying up | **5.14 Key-value store** | 3.15 Counting, 3.16 Running it | **5.7 Ad clicks** | **5.16 Monitoring** |
| 5 | 3.17 to 3.19 | **5.18 Online shop** | **5.13 Web crawler** | **5.17 Shared documents** | 7.2 to 7.4 Basics, SQL |
| 6 | 6 Variations, **5.6 Notifications** | One from section 8, and a chat product (AI guide, 5.8) | Company set (section 9) | Two designs again, 20 minutes each | Rest |

| Saturday | Design it aloud, 35 minutes, then compare |
| --- | --- |
| Week 1 | 5.1 News feed. Record yourself |
| Week 2 | 5.4 Payments |
| Week 3 | 5.3 Ticket sales, with a person if you can |
| Week 4 | 5.12 Video streaming, with a person |
| Week 5 | 5.8 File sync, with a person |
| Week 6 | A question you've never seen, with a person |

**How to practise one design**

1. Set a timer for 35 minutes. That's what you get in a round of 45. Talk the whole time and record yourself.
2. Only then read the answer in section 5.
3. Write down three things you missed. Check them the next time you do any design.
4. Do it again about three days later, in 20 minutes.

**Only two weeks?** Study caching, splitting data, queues and staying up. Then do news feed, ticket sales, chat and the rate limiter. Between them they cover most of what comes up.

## 3. Building blocks in detail

### 3.1 Numbers that decide the design

A number is only useful if it changes something. After each one, say what you decided. Use 100,000 seconds in a day: the exact figure is 86,400, and nobody minds.

| Practise these | Working | So what? |
| --- | --- | --- |
| 50 million people each upload two photos of 2 MB a day | 100 million a day: 1,000 a second. 200 TB a day | Photos go straight to object storage, never through your servers |
| 200 million people each open a feed 10 times a day | 2 billion a day: 20,000 a second, 60,000 at peak | Feeds must be ready in advance, in memory |
| 500 million people each send 40 messages a day | 20 billion a day: 200,000 a second | Too many writes for one database. Split by chat |
| 100 million people are online at once, 50,000 to a server | 2,000 servers | You need a way to find who is on which server |
| 100 million new short links a month | 40 a second. 6 billion in five years: 3 TB at 500 bytes | One database and a cache. Don't split it on day one |
| 15 million calls a week | 25 a second | One database would do. Say what changes at 1,000 times that |

### 3.2 APIs

Write three or four endpoints before you draw boxes. They show that you understood the features.

- **REST** for public APIs, **gRPC** between your own services, **GraphQL** when many different screens need different data.
- **Page with a cursor.** The cursor is the last item seen, for example its time and id. With an offset of 100,000 the database reads 100,000 rows and throws them away, and new items push old ones onto the next page.
- **Make writes safe to repeat.** The client sends a unique key. The server saves the customer, the key and the result in the same transaction, and returns the same result the next time.
- **Slow work:** return 202 with a link to check the status.
- **Changes:** add new fields, and never change what an old one means. Old apps stay on phones for years.

### 3.3 Load balancing

| Choice | How it works | Use it when |
| --- | --- | --- |
| Layer 4 | Sees only connections | You need raw speed, or it isn't HTTP |
| Layer 7 | Sees paths and headers | You route by URL, or want to retry elsewhere |
| Round robin | Takes turns | Requests cost about the same |
| Least busy of two | Picks two at random and takes the less busy one | Requests vary a lot. Simple, and nearly as good as checking them all |

**Servers must be interchangeable.** Keep sessions in a shared store or in a signed token. Then you can add, remove or replace a server at any time.

> [!WARNING]
> - New servers take minutes to start. Keep spare capacity for sudden peaks.
> - A health check that also tests the database can take every server out at once when the database is slow.
> - When you remove a server, let it finish its open requests first.

### 3.4 Caching

A cache is the cheapest way to make reads fast, and the easiest way to show wrong data. For each cache, say what the key is, how long it lives and how it gets updated.

| Pattern | How it works | Good and bad |
| --- | --- | --- |
| Cache-aside | Look in the cache. If it's missing, read the database and fill it | Simple, and a cache failure is survivable. The first read is slow |
| Write-through | Write both every time | Reads are nearly always fresh. Two writers at once can leave the older value in the cache, so store a version. Writes are slower, and you store things nobody reads |
| Write-behind | Write to the cache, save later | Very fast writes. A crash loses data |
| Refresh ahead | Reload popular items before they expire | No slow reads. Wasted work if you guess wrong |

**Small gains in hit rate matter a lot.** Going from 95% to 99% sounds small. But misses fall from 5% to 1%, so the database gets five times less work.

**A race to know about.** Reader A misses and reads the old value. Writer B updates the database and deletes the key. Reader A then stores the old value, and it stays until it expires. Fix it with a short lifetime, or store a version and refuse older ones.

> **They may ask**
>
> - "What if the cache goes down?" Limit how many requests reach the database, and serve old or partial data. Know whether the database could survive at all.
> - "One key gets a million reads a second." Keep it in each server's own memory for a second or two.
> - "Where would you put it?" Work from the outside in: browser, CDN, server memory, Redis.

### 3.5 Databases

**Start from the questions, not the product.** List the three most common queries. Then choose the store and the key that answer them.

**Two ways to store data on disk:**

|   | B-tree | LSM tree |
| --- | --- | --- |
| Writes | Changes pages in place | Adds to the end, tidies up later |
| Good at | Reads, ranges, transactions | Very many writes |
| Cost | Random writes | Reads may check several files. Tidying up uses disk and CPU |
| Examples | PostgreSQL, MySQL | Cassandra, RocksDB, ScyllaDB |

**Indexes.** The order of columns matters: first the ones you match exactly, then the one you sort by.

```sql
CREATE TABLE messages (
    chat_id    BIGINT NOT NULL,
    seq        BIGINT NOT NULL,           -- 1, 2, 3 ... within each chat
    sender_id  BIGINT NOT NULL,
    client_id  UUID   NOT NULL,           -- made by the phone, so a repeat is easy to spot
    body       TEXT,
    PRIMARY KEY (chat_id, seq),           -- "the last 50 messages in this chat" is one short range
    UNIQUE (chat_id, client_id)           -- the same message can't be saved twice
);
```

Every index makes writes slower, so only add those your queries need. An index that contains every column the query wants saves a trip to the table.

> [!WARNING]
> - PostgreSQL uses a process for each connection. With hundreds of app servers you need a connection pool in front.
> - A join across two services means you split them in the wrong place, or need a copy of some data.
> - "NoSQL because it scales" isn't a reason. Say which query and which number a single relational database can't handle.

### 3.6 Copies of the data

| Setup | How it works | Watch for |
| --- | --- | --- |
| One leader | All writes go to one server and are copied to the others | Copies lag. The leader is the limit for writes |
| Several leaders | Each region takes writes | Two people change the same thing. You need a rule for conflicts |
| No leader | Write to several, read from several | R + W > N: each read meets a copy with the newest finished write. A write that failed halfway can still appear and vanish |

**Copying at once or later?** If the leader waits for a copy, you lose nothing when it dies, but each write is slower. If it doesn't wait, the last writes can be lost. For money, wait for at least one copy.

**What the user sees** matters more than the theory:

| Problem | Fix |
| --- | --- |
| I saved my profile and still see the old one | Read from the leader for a few seconds after your own write |
| I refresh and a comment disappears | Keep each user on the same copy |
| Two people edit the same document | A version number: the second one gets an error and tries again |
| Two doctors both go off duty, and nobody is left | Serialisable transactions, or lock the row you based the decision on |

**CAP in one sentence:** when the network splits, a system either refuses some requests or gives answers that may be old. The rest of the time the choice is between speed and freshness, and that's the one you make every day.

### 3.7 Splitting data across servers

Do this last. First fix queries, add a cache and add read copies. Each step is far cheaper than splitting.

**Choosing the key decides everything.** A good key has many values, spreads load evenly and is in almost every query.

| System | Split by | Because |
| --- | --- | --- |
| Chat | Chat id | You always read one chat at a time |
| Orders | Customer id | "My orders" stays on one server. Sellers need a second copy, split by seller |
| News feed posts | Author id | An author's latest posts are together |
| Tickets | Event id | All seats of an event can be in one transaction. A popular event is a hot spot, so control the rush in front |
| Clicks | Ad id, and for busy ads one of ten parts as well | One popular ad could be too much for one server |

![A ring with servers A, B and C at several points each. Each key belongs to the next server clockwise. Many points for each server spread the load, and adding or losing a server moves only small slices.](images/hld-splitting-data-across-servers.png)

*Consistent hashing moves few keys when servers come and go. With plain "hash modulo n", changing n moves almost all of them.*

**A simpler way that works well:** make 1,024 small parts from the start and place many on each server. To grow, move whole parts. Copy one, let it catch up, then switch over.

> **They may ask**
>
> - "One customer is 100 times bigger than the rest." Give them their own server, or split their data by a second key.
> - "Find a user by e-mail, but we split by user id." Keep a second table from e-mail to user id. Otherwise you have to ask every server.
> - "Can you avoid splitting?" Often, yes. A large modern database server holds several terabytes. Say when you'd need to change your mind.

### 3.8 Correct across services

**Save and tell others.** If you save an order and then send an event, a crash in between loses the event. Write both in one transaction, and let a separate process send it:

![The order service writes the order and an outbox row in one transaction. A relay reads the outbox, sends the event to the queue and marks it as sent.](images/hld-correct-across-services.png)

*The relay may send an event twice if it crashes before marking it. That's why everyone who receives it must ignore repeats.*

**Ignore repeats.** Save the message id in the same transaction as its effect. If the id is already there, do nothing.

**One action across several services.** Use a saga: each step has an opposite. If the payment fails, release the stock and cancel the order. One service leads the steps, so you can always see where an order is.

**You don't have to build that yourself.** Temporal, AWS Step Functions and Uber's Cadence run such flows for you. They save the result of each step. In Temporal and Cadence, your code runs again from the top after a crash and takes finished steps from the log. So it can't use the clock or random numbers directly. A step can still run twice, so each one must be safe to repeat.

**Why not a transaction across all of them?** Two-phase commit makes everyone hold their locks while they wait for the slowest. If the coordinator dies, they can be stuck.

### 3.9 Queues and event logs

|   | Queue (SQS, RabbitMQ) | Event log (Kafka) |
| --- | --- | --- |
| A message is | Removed once it's done | Kept for days. Each reader has its own position |
| Order | Usually not guaranteed | Guaranteed within one partition |
| Good for | Jobs for workers | Several teams reading the same events, or replaying them |
| Scale by | Adding workers | Adding partitions. In one group, each partition has one reader, unless you use share groups (ready since Kafka 4.2, in 2026) |

- **Choose the partition key by what must stay in order.** All events for one order: use the order id.
- **Most queues may deliver twice.** Plan for it, and use the fix in 3.8.
- **Watch the age of the oldest message.** Length alone tells you little.
- **A message that always fails** blocks everything behind it in a Kafka partition or a FIFO group. In a normal queue, it only comes back again and again. After a few tries, move it aside and alert someone.
- **When work arrives faster than you can do it,** a queue only delays the problem. Add workers, drop what can wait, or slow down the sender.

> **They may ask**
>
> - "How many partitions?" Peak load divided by what one reader can handle, then double it. Adding more later changes which key goes where.
> - "Do we need the queue at all?" If the user is waiting for the answer, probably not.

### 3.10 Live updates

| Method | How it works | Use it for |
| --- | --- | --- |
| Polling | Ask every few seconds | Updates every minute or so. Simple and robust |
| Server-sent events | One long response, server to client | Live scores, progress, text from an AI model |
| WebSocket | Both sides send at any time | Chat, games, shared editing |
| Push notification | Through Apple or Google | The app is closed |

**The hard part is finding people.** User B is connected to one of 2,000 servers. Keep a table from user to server, with entries that expire, or let each server listen on a channel for its own users.

**Never rely on delivery.** Give each message a number. When a phone reconnects it says "I have everything up to 1042", and gets the rest.

> [!WARNING]
> If one connection server dies, 50,000 phones reconnect at once. Make each phone wait a random time first, or they'll take down the next server too.

### 3.11 Search and places nearby

**Text search.** A search engine keeps, for each word, a list of the documents that contain it. Update it from a stream of changes, never in the same request as the save. It will be a second or two behind, and that's usually fine.

**Autocomplete.** Store the ten best results for each prefix, worked out in advance. The answer is then one lookup. Update the popular ones every few minutes. Don't search a trie while the user waits.

**Places nearby.** Divide the map into cells and store what's in each cell. To find the nearest, look in your own cell and the ones around it, then further out until you have enough.

| Method | How it works | Watch for |
| --- | --- | --- |
| Geohash | A string. A longer one is a smaller cell | Neighbours can have very different strings, so work them out |
| Quadtree | Splits busy areas into smaller squares | Rebuilding it as things move |
| H3 | Hexagons. At level 8 they are about 0.7 km² each | All neighbours are about the same distance away, which suits rides |

### 3.12 Ids, clocks, locks and leaders

| You need | Use |
| --- | --- |
| Ids that sort by time | Snowflake: 41 bits of time, 10 for the machine, 12 for a counter. That's 4,096 ids per millisecond for each machine. Or UUIDv7, which needs no machine number |
| Order within one chat or order | A counter for that chat. Not the clock: servers disagree by milliseconds |
| Only one worker at a time | A lease: a lock that expires. The worker renews it while it's alive |
| To survive a slow worker | A fencing token: a number that goes up with each lease. Storage refuses anything older |
| One leader | etcd or ZooKeeper. Three nodes survive one failure, five survive two |

**Why a lease isn't enough.** Worker A gets the lease and then freezes for a minute. The lease runs out, and B takes over. A wakes up and writes, still believing it's in charge. The fencing token lets storage reject that write.

### 3.13 Staying up

| Tool | How to use it well |
| --- | --- |
| Timeout | On every call. Slightly longer than the slowest normal answer, not 30 seconds |
| Retry | Only if repeating is safe. Wait longer each time, plus a random extra. Two retries at most |
| Circuit breaker | After many failures, stop calling for a while and use the fallback |
| Bulkhead | A separate pool for each dependency, so one slow service can't use up every thread |
| Load shedding | When you're full, refuse the least important work at once. A fast "no" is better than a slow timeout |
| Fallback | Old data, a default or a page with one part missing |

**Retries multiply.** Three tries at each of three layers means up to 27 calls for one click. Retry in one place only, and stop when more than about 10% of calls are retries.

**Slow answers add up.** If a page makes 100 calls and 1 in 100 is slow, 63% of pages are slow. So watch the slowest 1% and not the average, and make fewer calls.

**Availability multiplies too.** Two services in a row, each up 99.9% of the time, give 99.8%. Two independent copies that are each up 99% of the time give 99.99%, because both have to fail at once.

### 3.14 More than one region

|   | One active, one waiting | Both active |
| --- | --- | --- |
| Normal use | Everyone goes to one region | Each user goes to the nearest |
| When a region fails | Switch over in minutes. You may lose the last few seconds | The other takes over in seconds |
| Cost | The second region is mostly idle | Each region must be able to carry everything |
| Hard part | Practising the switch | Two regions change the same data |

**A good middle way:** each user has a home region for writes, and can read anywhere. That avoids most conflicts, and helps when the law says data must stay in one country.

Agree two numbers with the business: how much data you can lose (RPO) and how long you can be down (RTO). A round trip from Europe takes about 80 ms to the east coast of the US and 150 ms to California, so waiting for another continent on every write is slow.

### 3.15 Counting at scale

**The time it happened isn't the time it arrived.** A phone may send yesterday's clicks today. Count by the time in the event. Wait a little for late ones, for example two minutes, then publish. Correct the rest later.

- **Fixed windows** for "clicks per minute". **Sliding windows** for "the last 60 minutes".
- **Each event counted once:** save progress and results together, and write totals so that a repeat overwrites and doesn't add.
- **Keep the raw events.** When you find a bug, you can count again.

**Often a close answer is enough:**

| Question | Use | Cost |
| --- | --- | --- |
| How many different visitors? | HyperLogLog | At most 12 KB in Redis, with an error of about 0.8% |
| Which 100 items are most popular? | Count-min sketch and a heap | A few megabytes. It may count slightly too high |
| Have I seen this before? | Bloom filter | About 10 bits for each item at 1% false alarms. It never misses a real one |

### 3.16 Running it

Leave three minutes for this. Many candidates never mention it.

- **Goals:** "99.9% of requests succeed, and 95% take less than 300 ms." The 0.1% is your error budget. When it's used up, stop new features and fix reliability.
- **Alerts:** on what users feel, such as errors and slowness. Not on CPU.
- **Finding problems:** one id that follows a request through every service.
- **Releases:** 1% of users, then 10%, then everyone. Roll back by itself if errors go up.
- **Changing a table:** add the new column, write to both, copy the old data, read from the new one, then remove the old one. Every step but the last can be undone.
- **Security:** check permission on every request, give each service only what it needs, encrypt everything, and keep personal data out of logs.
- **Cost:** servers, storage and data leaving the cloud. Say which one dominates here.

### 3.17 Signing in, and keeping customers apart

| You need | Use |
| --- | --- |
| People sign in | A login service, or their company account through OpenID Connect. Store only a slow, salted hash of a password |
| An app acts for a user in another app | OAuth. The user agrees, and the app gets a token with limited rights |
| A fast check in every service | A signed token (JWT) that lives for about 15 minutes, and a longer one to renew it that you can cancel |
| Services trust each other | Each has its own identity and certificate. "It's inside our network" isn't enough |
| Who may do what | Checked by the service that owns the data, on every request |

A signed token can't be taken back before it ends. So keep it short, and check a list of cancelled tokens before anything risky.

**Many customers on one system.** Salesforce, ServiceNow and Atlassian always ask about this:

| Where the data lives | Good | Watch for |
| --- | --- | --- |
| Same tables, with a customer id in each row | Cheap, easy to grow | One forgotten filter shows someone else's data. Let the database add the filter itself (row-level security) |
| A database for each customer | Well separated, easy to restore one | Thousands of databases to upgrade |
| Own servers for the largest | Nobody slows them down | Cost |

Most start with the first and move their largest customers out. Limit each customer's calls, connections and background jobs, so that one can't slow down the rest.

### 3.18 Large files, and content close to the user

- **A CDN** keeps copies in hundreds of places. Use it for anything that many people read: pictures, video, scripts and public answers.
- **Put a version in the address,** for example a hash of the content. Then it can be cached forever, and a change is simply a new address. Deleting from every cache is easy to get wrong, and you can't reach the copies in people's browsers.
- **Uploads don't go through your servers.** Your service checks the user and returns a signed link. The app sends the file straight to object storage in parts, and repeats only the parts that failed.
- **Private files work the same way:** a signed link that runs out after a few minutes.
- **Three full copies or pieces?** Three copies cost three times the space. Six pieces plus three repair pieces cost only 1.5 times, and you can still lose any three. Reading is a bit slower.
- **Old files move by themselves** to cheaper storage after a set time.

### 3.19 Moving data: batches and streams

|   | Batch | Stream |
| --- | --- | --- |
| Runs | Every hour or every night | All the time |
| Use it for | Reports, bills, training, corrections | Alerts, live dashboards, fraud |
| Tools | Spark | Flink, Kafka Streams |
| Hard part | Results are late | Late events, and keeping its state after a crash |

**How a batch uses 1,000 machines.** Each one reads its own part of the input. Then the data is grouped by key, so everything for one key ends up on one machine. That step is called the shuffle. It's slow, because everything crosses the network. If one key is very common, one machine is still working when all the others are done, so split that key.

**Getting data out of a database:** read its change log (this is called CDC). Don't run heavy reports on the database that serves your users.

**Where it ends up:** object storage, in files that are stored column by column (Parquet). A query that needs 3 of 200 columns then reads only those three.

## 4. The 45 minutes in detail

**You don't get 45 minutes.** Hello at the start and your own questions at the end take about ten. So plan 35 minutes for the design. In a round of 60 minutes, as at Uber and Atlassian, you get about 50.

An example with the news feed. The full design is in section 5.1.

| Round of 45 | Round of 60 | Step | What you say |
| --- | --- | --- | --- |
| 0 to 4 | 0 to 5 | Requirements | "I'll cover posting, following and reading the feed. I'll leave out ads, search and comments. A new post can take a minute to appear, but opening the feed must feel instant. Does that match what you want?" |
| 4 to 7 | 5 to 9 | Numbers | "200 million people open it 10 times a day. That's 20,000 reads a second and 60,000 at peak. Posts are 100 times rarer. So I'll do the work when someone posts, and not when someone reads." |
| 7 to 12 | 9 to 15 | API and data | Two endpoints and three tables, with their keys |
| 12 to 20 | 15 to 27 | The main design | Draw it. Follow one post through, then one read |
| 20 to 31 | 27 to 45 | The hard part | "The interesting problem is people with 50 million followers. May I go into that?" |
| 31 to 35 | 45 to 50 | Wrap up | What breaks, what you'd watch, what you'd do next |

**When you don't know something,** say so and reason: "I haven't used Cassandra in production. From how it stores data, I'd expect fast writes and slower reads by anything but the key. Is that right?"

**When they interrupt,** go with them. Their question shows what they want to hear about.

> **Say this:** After each big choice: "I'm choosing X because of this number. It costs us Y. If Z changed, I'd choose the other one."

## 5. Eighteen worked designs

Each one gives you the agreement, the numbers, the data, a picture, two hard parts, and what happens when something fails. The first eight are the classics. Ten more follow. Candidates have reported the rate limiter at Google, and the job scheduler and the stock of a shop at Amazon.

### 5.1 News feed

**Agree:** post, follow and read a feed. 200 million people a day. A post may take up to a minute to appear. The feed opens in under 200 ms.

**Numbers:** 60,000 feed reads a second at peak. 20 million posts a day is 200 a second. With 200 followers each, that's 40,000 feed entries a second. Storing 500 entries for each of 200 million people, each with a post id and its author, takes about 1.6 TB at 16 bytes each. A Redis sorted set needs about 100 bytes for each entry, so plan 10 TB. And each page shows 20 posts, which is 1.2 million post reads a second. So keep recent posts in a cache too.

**API and data**

| Endpoint or table | Details |
| --- | --- |
| `POST /v1/posts` | Text and media links. Photos go straight to object storage |
| `GET /v1/feed?cursor=...` | 20 posts and the next cursor |
| posts | post_id, author_id, text, created_at. Split by author, sorted by time |
| follows | Stored twice: by follower, and by the person followed |
| feed (cache) | user_id, then a sorted list of post ids. Keep the author with each one, because it tells you which server has the post |

![Writing: the app calls the post service, which saves the post and an outbox row. From there it goes on a queue. Fan-out workers look up followers and add the post id to each feed cache, skipping celebrities. Reading: the feed service takes ids from the feed cache and the posts from the post cache, merges, ranks and returns a page.](images/hld-news-feed.png)

*Writing is slow and happens in the background. Reading is fast.*

**Hard part 1: celebrities.** Copying a post to 100 million feeds at 100,000 a second takes 17 minutes.

| Approach | Good | Bad |
| --- | --- | --- |
| Copy to every follower | Reads are one lookup | Celebrities, and wasted work for people who never log in |
| Collect when reading | Nothing to copy | Every read asks hundreds of authors |
| Both | Fast reads, limited writes | Two code paths to look after |

Take the third. Copy posts from ordinary people. For anyone with more than about 100,000 followers, fetch their latest posts when the feed is read, and merge. Also skip people who haven't logged in for 30 days, and build their feed when they come back.

**Hard part 2: ranking and paging.** Take 500 candidates, score them, and keep that order in a short-lived list so page two matches page one. Check for deleted posts and blocked people at this point, because the cache may be out of date.

**When things fail:** fill the queue from an outbox, as in 3.8. Otherwise a crash right after saving means that nobody ever sees the post. If a feed cache is lost, build the feed again from the posts table. If the queue falls behind, posts appear late, so alert on the age of the oldest one. Adding the same id twice does no harm.

> **They may ask**
>
> - "A user unfollows someone." Filter when reading. Don't rewrite the feed.
> - "New posts should appear within a second." Tell open apps through a connection that something is new, and let them fetch it.
> - "Why not sort by time only?" You could. Say what ranking adds and what it costs.

### 5.2 Chat

**Agree:** one-to-one and groups of up to 500. Several devices each. Messages are never lost and appear in the same order for everyone. History is kept.

**Numbers:** 500 million people × 40 messages = 20 billion a day, so 200,000 a second and 600,000 at peak. At 1 KB each that's 20 TB a day. With 100 million people online, you need about 2,000 connection servers.

**API and data:** the phone sends `{chat_id, client_id, text}` over a WebSocket. The server answers with the message's number. `GET /v1/chats/{id}/messages?after=1042` fills any gap. The messages table is the one in section 3.5, split by chat.

![Phone A sends through its connection server to the chat service. The chat service numbers the message, saves it, looks up which server holds each receiver, and delivers through that server to phone B. If a phone is offline, it uses the push service.](images/hld-chat.png)

*Save first, then deliver. A lost delivery is then only a delay.*

**Hard part 1: order and repeats.** Don't sort by time, because clocks differ. Each chat has its own counter: 1, 2, 3. It's in the chat's own row, and one transaction raises it and saves the message. If two servers try the same number, the key (chat_id, seq) refuses the second. If the phone sends again after a timeout, `client_id` shows that it's a repeat.

**Hard part 2: several devices, some offline.** The numbers are for each chat, and a phone may be in 300 chats. So keep a second table, split by user: user_id, chat_id, the last number, and the last number read. A device that connects gets this list and fetches only the chats that have moved on. The same list fills the app's first screen, and "read" is one number for each person in each chat.

**When things fail:** if a connection server dies, its phones reconnect to others after a random delay. If the lookup table is out of date, the delivery fails. So each phone also checks its list of chats when the app opens, and every few minutes. Once a minute would be 1.7 million requests a second, eight times more than the messages.

> **They may ask**
>
> - "A group with 100,000 members." Don't push to everyone. Send a short "something is new" to people who have it open, and let them fetch.
> - "Show who is online." Each phone sends a signal every 30 seconds. Only tell people who have that chat open.
> - "End-to-end encryption." The server stores text it can't read, so search has to happen on the phone.

### 5.3 Ticket sales with a rush

**Agree:** 50,000 seats, and a million people when sales open. Never sell a seat twice. Hold seats for five minutes. Be fair.

**Numbers:** a million people in the first minute is about 17,000 arrivals a second. But there are only 50,000 seats. At two each, that's 25,000 orders. If 5,000 people shop at a time and take five minutes, everything is sold in about 25 minutes. So the real task is to let people in slowly.

**API and data:** `POST /v1/events/{id}/queue` returns a place in line. `POST /v1/events/{id}/holds` takes seat ids. `POST /v1/orders` pays, with a unique key. The seats table has the key (event_id, seat_id), so an event is on one server.

![A million people load the page from a CDN and enter a waiting room, which keeps places in line and lets people in slowly. The booking service holds seats in the database, charges through a payment provider and confirms. An outbox sends tickets by e-mail.](images/hld-ticket-sales-with-a-rush.png)

*The waiting room protects everything behind it.*

**Hard part 1: never sell twice.** Let the database decide, in one step:

```sql
UPDATE seats
SET hold_id = :booking, hold_until = now() + interval '5 minutes'
WHERE event_id = :event AND seat_id IN (:a, :b)
  AND status = 'free'
  AND (hold_until IS NULL OR hold_until < now() OR hold_id = :booking);   -- a repeat may ask again
-- changed 2 rows: you have both seats. Fewer: roll back and show the map again.
```

A hold that has run out is free again without any clean-up job. The seat map on the page can be a few seconds old, because this step is what counts.

**Before you charge, make the hold longer,** or it ends while the customer pays:

```sql
UPDATE seats SET hold_until = now() + interval '10 minutes'
WHERE event_id = :event AND hold_id = :booking AND status = 'free' AND hold_until >= now();
-- fewer rows than seats: don't charge
```

After the payment, set `status = 'sold'` with the same `hold_id` in `WHERE`. If fewer rows change than you have seats, refund.

**Hard part 2: the waiting room.** Everyone who arrives before opening gets a random place, so speed doesn't decide. After that, first come, first served. Give each person a signed pass, and let in as many as are leaving. Limit seats and tries for each account to slow down bots. The page asks every ten seconds who may go in. With a million people, that's 100,000 requests a second. But the answer is the same for all, so the CDN gives it.

**When things fail:** if a payment times out, make the hold longer again and ask the provider. Only then sell the seats or let the hold end. Use a database copy that's always up to date, because losing sold seats is the worst outcome here.

> **They may ask**
>
> - "Two people try overlapping seats at the same moment." They could block each other, so always lock seats in the same order: `SELECT ... ORDER BY seat_id FOR UPDATE` first.
> - "Standing tickets, no seat numbers." It's now a counter. Split it into ten smaller ones if it gets too busy.

### 5.4 Payments

**Agree:** take card payments through an outside provider. Never charge twice, never lose a payment. A million payments a day, so 10 a second and perhaps 100 at peak. Being correct matters far more than speed.

**API and data**

| Endpoint or table | Details |
| --- | --- |
| `POST /v1/payments` | Needs an `Idempotency-Key` header |
| payments | id, shop_id, idempotency_key (unique for each shop), amount in cents, currency, status |
| ledger | Two lines for each movement: one account down, another up. Lines are only added, never changed |
| outbox | Events for orders and receipts |

**Status:** created, sent, then succeeded, failed or **unknown**. Unknown is the one people forget.

![The shop sends a payment with a key. The payment service saves it, then calls the provider with its own payment id as the key. The provider's result goes to a result handler that skips repeats and updates the database. The database feeds a queue for orders and receipts. A nightly check compares the provider's file with the ledger.](images/hld-payments.png)

*Save before you call the provider, so that a crash never loses track of a payment.*

**Hard part 1: charge exactly once.** There are three places where a repeat can happen, and each needs its own key:

1. The shop calls you twice. The pair (shop_id, idempotency_key) is unique, so the second call returns the first result. If the first one is still running, answer 409. The same key with another amount is a mistake: 422.
2. You call the provider twice. Use **your own payment id** as the key and never the shop's, because two shops may both send "order-17". The provider ignores the repeat, but not forever: Stripe keeps keys for at least 24 hours. After that, ask before you send again.
3. The provider tells you twice. Save the id of each result and skip ones you've seen.

If the provider doesn't answer, the money may have moved. Set the status to unknown, then ask them about that payment. Never tell the customer it failed until you know.

**Hard part 2: prove it's right.** In the ledger, every movement has two lines that add up to zero. A mistake shows up at once. Each night, compare your ledger with the provider's file and send differences to a person.

**When things fail:** a small job looks for payments that have been "sent" or "unknown" for more than a minute, and asks the provider about each one.

> **They may ask**
>
> - "Refund part of a payment." A refund is a new movement with its own key. Lock the payment's row first (`SELECT ... FOR UPDATE`), then check that all refunds together are no more than the payment. Without the lock, two refunds at the same moment both pass the check.
> - "Add a second provider for backup." Only switch if you're sure that the first never took the payment.
> - "Store card numbers?" No. The provider gives you a token, and you keep that.

### 5.5 Ride matching

**Agree:** a rider asks for a car, and a nearby driver gets the offer. Follow the trip live. Leave out pricing and payment.

**Numbers:** a million drivers online who send their place every 4 seconds: 250,000 updates a second. 10 million rides a day is only about 100 a second. So the hard load is locations, not rides.

**API and data:** drivers keep an open connection for locations and offers. `POST /v1/rides` asks for a car. Locations live in memory by map cell and expire after 15 seconds. Trips and driver status live in a relational database.

![Driver apps send their location every four seconds to a location service, which updates an in-memory index by map cell. A rider's request goes through the ride service to matching. Matching asks who is near, gets travel times, reserves a driver in the database and sends the offer.](images/hld-ride-matching.png)

*Losing the location index is harmless. It fills up again in four seconds.*

**Hard part 1: who is near?** Use map cells, as in 3.11. Look in the rider's cell, then in a ring around it, until you have about 20 drivers. Then sort by travel time and not by distance, because a river may be in the way. Split the index by region, for example Delhi together with Gurugram and Noida. Near a border, ask both sides.

**Hard part 2: one driver, one offer.** Two riders may want the same driver. Change the status in one step, and only if the driver is still free:

```sql
UPDATE drivers SET status = 'offered', ride_id = :ride, offer_until = now() + interval '15 seconds'
WHERE driver_id = :driver
  AND (status = 'free' OR (status = 'offered' AND offer_until < now()));
-- changed 1 row: send the offer. 0 rows: try the next driver.
```

**A better match:** collect requests in an area for two seconds, then choose the best pairs together. The nearest driver for me may be the only one for you.

**When things fail:** if a driver loses signal, their place expires and they get no offers. If matching dies halfway, the offer runs out and the ride goes back in line.

> **They may ask**
>
> - "New Year's Eve." Raise the price where demand is higher than supply, by cell. Tell people the wait honestly.
> - "How do you know the arrival time?" Roads as a graph, with speeds learned from recent trips.
> - "A driver accepts at the last second." The database decides: accept only if the offer is still theirs and hasn't run out. In the same transaction, take the ride only if it's still waiting: `UPDATE rides SET driver_id = :driver, status = 'accepted' WHERE ride_id = :ride AND status = 'waiting'`. 0 rows: another driver has it, so roll back.

### 5.6 Notifications

**Agree:** push, e-mail and SMS for every team in the company. Respect preferences and quiet hours. A login code must arrive within 10 seconds, even during a campaign.

**Numbers:** 500 million a day is 5,000 a second. A campaign to 50 million people in an hour adds 14,000 a second.

**API and data:** `POST /v1/notifications` with an event id, the users, a template and a priority. It returns 202. Tables: preferences, devices, templates and deliveries, with a unique key on (event_id, user_id, channel, device). Without the device, a second phone would look like a repeat.

![Any team calls the API, which puts the event on an urgent, normal or bulk queue. A planner checks preferences and repeats, then passes work to senders for push, e-mail and SMS.](images/hld-notifications.png)

*Separate queues, each with its own workers up to the provider, mean that a campaign can't delay a login code.*

**Hard part 1: don't send twice.** Add the delivery row before you send. If it's already there and marked as sent, stop. But if you crash between sending and saving "sent", you can't know what happened. Choose: for a login code, send again. For marketing, don't.

**Hard part 2: priorities and limits.** Providers limit how fast you can send, so give each one a token bucket. Urgent work takes tokens first. When the urgent queue grows, bulk stops.

**When things fail:** retry with growing delays, then move the message aside. If a provider is down, use a second one for urgent messages. Remove device tokens that the provider says no longer exist.

> **They may ask**
>
> - "People complain about too many." Limit how many each person gets in a day, and group similar ones: "Ann and 5 others".
> - "Send at 9 in the morning, local time." Put each user in a queue for their time zone.
> - "Did it work?" Track sent, delivered, opened and unsubscribed. The last one is the warning sign.

### 5.7 Counting ad clicks

**Agree:** clicks for each ad, for each minute. Dashboards within a minute or two. Bills must be exact.

**Numbers:** 10 billion clicks a day is 100,000 a second and 300,000 at peak. At 500 bytes each that's 5 TB a day.

**API and data:** `GET /click?impression=...` logs the click and redirects. If the log can't be reached, it redirects anyway and sends the click later. `GET /v1/ads/{id}/clicks?from=...&to=...` reads totals. The totals table has the key (ad_id, minute). After a week, turn minutes into hours to save space.

![The browser calls the click service, which logs the click and redirects. The event log feeds a stream job that writes totals for each minute for dashboards. The log is also copied to object storage, where a nightly job recounts everything for billing.](images/hld-counting-ad-clicks.png)

*Two paths: a fast one that's nearly right, and a slow one that's exact.*

**Hard part 1: late and repeated clicks.** Each ad shown has its own signed id, so a second click with the same id is a repeat. Remember ids for ten minutes. Count by the time of the click. Show a first total after ten seconds, and correct it after two minutes, when the late clicks are in. The nightly recount catches the rest.

**Hard part 2: one ad goes viral.** All its clicks go to one partition. Split busy ads into ten parts, and choose the part by a hash of the impression id. Then a repeated click always lands in the same part, where it's noticed. With a random number it wouldn't. Count each part, then add up the ten results.

**When things fail:** the stream job saves its place in the log together with its counts. After a crash it goes back and counts again. Totals are written as "this minute = 1,204" and not as "add 1", so repeats do no harm.

> **They may ask**
>
> - "Why not only the nightly count?" Advertisers want to stop a bad campaign today.
> - "Robots click too." Mark clicks that come too fast or from known bad addresses. Keep them, but don't bill them.
> - "The top 100 ads in the last hour." Each partition keeps its own top list. Merge them every minute. Busy ads are split over ten keys, so add those up first.

### 5.8 File storage and sync

**Agree:** upload, download and keep several devices the same. Files up to 10 GB. Work offline. Never lose an edit.

**Numbers:** 100 million people with 10 GB each is 1,000 PB. 100 million file changes a day is 1,000 a second. So storage is huge, and the number of requests is small.

**API and data:** `POST /v1/files/{id}/versions` with a list of chunk hashes returns which chunks are missing, with upload links. After the upload, the app sends the same list again. Now nothing is missing, and the version is saved. `GET /v1/changes?after=...` lists what's new. Tables: files, versions (an ordered list of chunk hashes), chunks and a numbered change log for each user.

![The laptop splits a file in chunks and sends their hashes to the sync service. It uploads only new chunks, straight to object storage. The sync service saves the version, the change log records it, and a notifier tells the phone, which fetches what it needs.](images/hld-file-storage-and-sync.png)

*File contents never pass through your servers.*

**Hard part 1: send only what changed.** Split files into chunks of about 4 MB and name each chunk by its hash. If the server already has that hash, skip it. One problem: add a byte at the start, and every fixed chunk after it changes. So cut where the content itself has a certain pattern. Then only the chunk around the edit changes.

**Hard part 2: two devices edit the same file.** Each save says which version it was based on. If that isn't the latest, keep both and call one "conflicted copy". Never merge or drop anything silently.

**When things fail:** uploads continue at the last chunk that finished. A new version only appears once every chunk is there, so nobody sees half a file.

> **They may ask**
>
> - "Can two customers share the same chunk?" It saves space, but it can reveal that someone else has that file. Share only within one account.
> - "Someone deletes a file." Mark it, keep it for 30 days, then remove chunks that nothing uses any more.
> - "A shared folder with 1,000 people." Give the folder its own change log, and let each device follow it.

### 5.9 URL shortener

**Agree:** make a short link, open it, count the clicks. Links live for five years. Opening one must be fast and almost never fail.

**Numbers:** 100 million new links a month is 40 a second. With 100 opens for each one, that's 4,000 a second and about 12,000 at peak. In five years you have 6 billion links, or 3 TB at 500 bytes each. Seven letters and digits give 62⁷ = 3.5 trillion codes, which is plenty.

**API and data:** `POST /v1/links` returns the code. `GET /{code}` answers 302 with the long address. One table: code (the key), address, owner, created, expires.

![Opening: the browser calls the redirect service, which looks in the cache and, if the link is missing, in the links table. It also sends the click to a queue that is counted later. Creating: the browser calls the create service, which takes a range of numbers, makes a code and saves the link.](images/hld-url-shortener.png)

*Reading is 100 times more common than writing, so the two are separate.*

**Hard part 1: making the codes.**

| Way | Good | Bad |
| --- | --- | --- |
| Seven random characters | Nobody can guess them | Needs a check. When 6 billion are used, about 1 in 600 is taken already |
| A counter, written in base 62 | Never repeats | Anyone can walk through all links: 1, 2, 3 |
| A hash of the address | The same address gives the same code | Two customers would share one link and its numbers |

Take the counter. Each server fetches a million numbers at a time, so there's no call for each link. Then mix the digits with a fixed secret step, so that neighbours don't look alike.

**Hard part 2: one link gets most of the traffic.** Keep the busiest links in each server's own memory for a few seconds. And choose the answer code with care. With 301, browsers remember the target and never ask you again. That's cheap, but you can't count clicks or change the link. So use 302.

**When things fail:** if the cache is down, the database and its copies can answer 12,000 simple reads a second. If the number service is down, each server still has numbers for hours.

> **They may ask**
>
> - "People use it for scams." Check the address against lists of known bad sites when it's made, and again later, because pages change. Show a warning page.
> - "I want my own word as the code." The key of the table makes sure that only one person gets it.
> - "How many clicks per country?" Put clicks in an event log and count them as in 5.7.

### 5.10 Rate limiter for many servers

**Agree:** limits for each customer, by plan. Refuse extra calls. It may add at most 5 ms. Letting a few calls too many through is fine.

**Numbers:** 100,000 calls a second at peak over 20 gateways. 10 million customers at 100 bytes each is only 1 GB. One in-memory server handles roughly 100,000 simple steps a second, so split the counters over four.

**Data:** for each customer and rule, two numbers: how many tokens are left, and when you last looked. They disappear by themselves when nobody calls.

![The client calls one of 20 gateways. The gateway takes one token from the counters, which are split by client. If there is a token, the call goes to your services. If not, the client gets 429. The rules come from a table and are copied into every gateway.](images/hld-rate-limiter-for-many-servers.png)

*The calls are checked before they cost you anything.*

**Hard part 1: two gateways at the same moment.** If each one reads "1 left" and then writes "0 left", two calls get through. So read and change in one step, with a small script that runs inside the store. Use the store's clock, because the clocks of the gateways differ.

**Hard part 2: the store is slow or gone.** Wait at most a few milliseconds, then decide. For a normal API, let the call through and fall back to a rough limit in each gateway. For password attempts, refuse. Say this choice aloud, because it's what they're waiting for.

**Fewer round trips:** a gateway can take 10 tokens at once and hand them out itself. It's faster and a little less exact.

> **They may ask**
>
> - "Which method?" Token bucket: it allows short bursts and needs two numbers. The LLD guide has the code and compares four methods.
> - "What does the client see?" Status 429, with `Retry-After` and how many calls are left.
> - "One client sends 100,000 calls a second." All of them would hit one counter server. So when the store says no, the gateway remembers that until the next token is due, and refuses without asking.
> - "Limit by IP address?" A whole office may share one. Use the account when people are signed in.
> - "Two regions." Give each region its own share, and adjust the shares every few seconds.

### 5.11 Search suggestions

**Agree:** ten suggestions while you type, within 100 ms. They come from what many people search for. A new topic should appear within minutes.

**Numbers:** 100 million people with 10 searches a day is a billion searches. With about 5 look-ups each, that's 50,000 a second, and 150,000 at peak. 100 million prefixes with ten suggestions of 30 bytes is 30 GB, so it fits in memory.

**API and data:** `GET /v1/suggest?q=pho&lang=en`. The data is one table from prefix to its ten best texts, worked out in advance.

![Answering: the search box waits 100 milliseconds, then asks the CDN, then the suggest service, which does one look-up in the prefix table. Preparing: searches go to an event log, are counted over the last seven days and cleaned, and every few minutes a new table is built and swapped in.](images/hld-search-suggestions.png)

*All the hard work happens before anyone types.*

**Hard part 1: fast enough to feel instant.** Wait until the user stops typing for 100 ms, and forget answers that arrive too late. There are few short prefixes, so all prefixes of up to three letters fit in the CDN. The server does one look-up and never searches a tree while the user waits.

**Hard part 2: new topics appear, but the list doesn't change all the time.** Count the searches of the last seven days, and let older days count less. Next to that, keep a small second table for the last hour. Merge the two when you answer. That's how a news story appears within minutes.

**When things fail:** search must work without suggestions, so give up after 50 ms and show nothing. A new table only goes live after some checks. Keep the old one, so you can switch back at once.

> **They may ask**
>
> - "Personal suggestions." Keep the last 100 searches on the device and put matches on top.
> - "Spelling mistakes." Store common wrong spellings as extra prefixes that lead to the right text.
> - "Something offensive shows up." A block list, checked when you build the table and again when you answer, so that you can remove a text within a minute. For that, the CDN may keep an answer for 30 seconds at most.
> - "Someone tries to push a phrase." Count each person once a day for each phrase.

### 5.12 Video streaming

**Agree:** upload a video, watch it on any device, start within two seconds. A billion views a day. We leave out comments and recommendations.

**Numbers:** a view of five minutes at 3 Mbit/s is about 110 MB. A billion of them is 110 PB a day, or 10 Tbit/s on average. A few dozen strong servers could send that. But from one place it would be slow for most people, and expensive. **So the CDN isn't an extra here. It is the system.** A million uploads a day at 300 MB each add 300 TB a day.

**API and data:** `POST /v1/videos` returns links for uploading the parts. `GET /v1/videos/{id}` returns the details and the address of the playlist. Tables: videos (owner, title, status, length) and versions (video, size, playlist).

![Uploading: the file goes in parts to object storage. A queue gets one job for each piece, and encoders turn the pieces into sizes from 240p to 4K. The pieces go to object storage and the status is saved. Watching: the viewer plays from a CDN, which fetches missing pieces from storage.](images/hld-video-streaming.png)

*Uploading may take minutes. Watching must start at once.*

**Hard part 1: one upload, many sizes.** Cut the video into pieces of a few seconds. Each piece in each size is its own job, so 100 machines can work on one video. If a job fails, you repeat one piece and not two hours. Show the video as soon as the small sizes are ready.

**Hard part 2: no stops while watching.** The player fetches one piece at a time, measures how long it took, and picks the size of the next piece. So a train through a tunnel gives you a worse picture and not a frozen one. This is what HLS and DASH do.

**Save money on what nobody watches.** Most views go to a small share of the videos. Send those to the CDN in advance. For the rest, keep a few sizes and make the others when someone asks.

**When things fail:** an upload goes on from the last complete part. If an encoder dies, its job goes back to the queue. If the CDN has trouble, the player tries a second one.

> **They may ask**
>
> - "Live video." The same pieces, made while you film. Shorter pieces mean less delay, but more requests.
> - "How do you count views?" Like ad clicks, in 5.7. Count a view after 30 seconds, for example.
> - "Stolen videos." Compare a fingerprint of picture and sound with known ones before you publish.

### 5.13 Web crawler

**Agree:** a billion pages a month for a search engine, text only. Be polite to every site. Come back to pages that change.

**Numbers:** a billion a month is 400 a second, or perhaps 1,000 at peak. A page takes about a second and nearly all of that is waiting, so 1,000 are open at once. A few machines can do that. At 100 KB each, that's 100 TB a month before you compress it. Ten billion known addresses in a Bloom filter need about 12 GB.

**Data:** addresses (site, last visit, next visit, how often it changes) and the page text in object storage.

![Pages to visit wait in one queue for each site. Fetchers check the site's rules, load the page and pass it to a parser. New text goes to object storage. Each link is checked against what was seen before, and only new addresses go back into the queue.](images/hld-web-crawler.png)

*Every page brings new links. Most of the work is deciding which ones not to visit.*

**Hard part 1: be polite.** Give each site its own queue, and each queue to one fetcher only. Wait between two requests, longer if the site answers slowly. Read `robots.txt` and keep it for a day. So a small site never sees more than one of your machines.

**Hard part 2: don't run in circles.**

- Write addresses in one form: small letters for the host, no tracking codes, parameters in order.
- Ask the Bloom filter before you add an address. It never forgets one, but now and then it wrongly skips a new page. That's fine here.
- Some sites have endless pages, such as a calendar. Limit the depth and the number of pages for each site.
- The same text under two addresses: compare a hash of the text.

**When things fail:** the queues are on disk, so nothing is lost. When a fetcher dies, its sites move to another one.

> **They may ask**
>
> - "When do you come back?" If the page changed, come back in half the time. If not, wait twice as long.
> - "Pages that need JavaScript." Run a real browser, but only for sites that need it. It costs many times more.
> - "Which pages first?" Those that many others link to, and those that change often.

### 5.14 Key-value store

**Agree:** get and put by key, values up to 10 KB. It must accept writes even when servers fail. A read may be slightly old. 100 TB of data.

**Numbers:** three copies make 300 TB. With 4 TB on each server that's 75 servers. A million requests a second is about 13,000 for each server, before you count the copies.

**API:** `get(key)` returns the value and its version. `put(key, value, version)` says which version it replaces.

![The client can ask any server. That server finds the three owners of the key and writes to all of them. Two answers are enough. Inside a server, a write first goes to a log on disk, then to memory, sorted by key, and when memory is full it is written to a file that never changes.](images/hld-key-value-store.png)

*Left: which servers. Right: what happens inside one.*

**Hard part 1: how many must answer?** The ring from 3.7 gives each key three owners. Write to all three and wait for two. Read from two. Because 2 + 2 is more than 3, every read meets at least one server with the newest value. For faster but older answers, wait for only one. If two of the three owners are down, you have to choose. Refuse the write, or let a neighbour keep it and accept older reads until it's handed over.

**Hard part 2: a server comes back after an hour.**

- While it was away, a neighbour kept its writes and now hands them over.
- When a read gets two different answers, send the newer one to the server that's behind.
- For everything else, servers compare hashes of whole ranges, and only look closer where they differ.

**Two people write the same key at once.** "The last one wins" is simple and loses one of them. For a shopping cart, keep both versions and let the app join them.

**When things fail:** every second, each server tells a few others who it can still reach. So the news spreads quickly and there's no central list that can fail.

> **They may ask**
>
> - "Why is writing so fast?" It only adds to the end of a log. Files are tidied up later, in the background.
> - "How do reads stay fast?" Each file has a Bloom filter, so you skip files that can't contain the key.
> - "Delete a key." Write a mark that says "deleted". Otherwise a server that was away brings the old value back.
> - "Change two keys together." Not in this design. If you need it often, choose a relational database.

### 5.15 Job scheduler for a whole company

**Agree:** run something once at a given time, or again and again. 10 million jobs. A start may be a few seconds late but never lost. Failed jobs are tried again.

**Numbers:** if each job runs once a day, that's 100 starts a second. But people choose midnight and the full hour. If one job in ten is set for midnight, that's a million at once. At 10,000 a second, the last one is 100 seconds late. So agree what's allowed at midnight.

**API and data:** `POST /v1/jobs` with a schedule and what to call. Two tables:

| Table | Details |
| --- | --- |
| jobs | id, part (0 to 255), next_run, schedule, owner. Index on (part, next_run) |
| runs | Key (job_id, planned_at), then status, try, lease_until. One row for each planned start |

![Teams create jobs through an API. Schedulers each own some of the 256 parts of the jobs table. They look for jobs that are due, set their next run and put a run id on a queue. Workers take it, renew a lease while they work, save the result of each try, and tell the owner after the last failed try.](images/hld-job-scheduler-for-a-whole-company.png)

*Finding due jobs and running them are two separate steps.*

**Hard part 1: find each job once, and quickly.** Every scheduler holds a lease on some parts. Each second it takes what's due:

```sql
SELECT id, next_run FROM jobs
WHERE part = :part AND next_run <= now()
ORDER BY next_run LIMIT 500
FOR UPDATE SKIP LOCKED;                    -- another scheduler skips the rows I hold
```

In the same transaction it adds the rows in `runs`, sets `next_run` to the next time, and writes to the outbox. Even if two schedulers work on the same part for a moment, the key (job_id, planned_at) lets only one of them create the run.

**Hard part 2: the worker dies in the middle.** It renews its lease every 10 seconds. If the lease runs out, someone else starts the job again. So a job can run twice, and you can't fully prevent that. Give each job its run id, so that it can see "I've done this one".

**The rush at midnight.** Let people say "any time between 0:00 and 0:15". Add workers before the full hour and not after it.

**When things fail:** when a scheduler dies, others take its parts after about 10 seconds. Runs are late, not lost. After a long outage, ask each owner in advance: run everything you missed, only the last one, or nothing?

> **They may ask**
>
> - "Job C needs A and B first." Keep one row for each job that C waits for, and tick it. When all are ticked, C is due. A simple count is wrong here, because a job may run twice and count down twice.
> - "One team adds a million jobs." A limit and a queue for each team, taken in turns.
> - "Every day at 2:30, when the clocks change." Some days have no 2:30, and some have two. Store the time zone and let a library work out the next run.

### 5.16 Monitoring and alerts

**Agree:** 100,000 servers send 100 values each, every 10 seconds. Dashboards, and an alert within a minute. Keep the data for a year.

**Numbers:** that's a million values a second from 10 million series. At 16 bytes each it would be 1.4 TB a day. Neighbours in time are nearly the same, so they shrink to about 2 bytes: 170 GB a day.

**Data:** a series is a name with labels, such as `requests{service="cart", status="500"}`. Behind it is a list of times and values.

![Agents on 100,000 servers send values to collectors, through an event log, to a store that keeps the last two hours in memory. Older data goes to object storage in blocks. Dashboards ask a query service, which reads both. Alert rules ask the same query service every 30 seconds.](images/hld-monitoring-and-alerts.png)

*Alerts and dashboards use the same query, so they never disagree.*

**Hard part 1: too many series.** Every new combination of labels is a new series. If someone adds the user id as a label, 100 million users make 100 million series, and the memory is full. Set a limit for each team and refuse the rest, with a clear message. Details about single users belong in logs.

**Hard part 2: a year of data that still loads fast.** Keep every value for two weeks, one per minute for three months, and one per hour for the rest. For each step, store the sum, count, smallest and largest. **Never average percentiles.** The slowest 1% over 50 servers isn't the average of 50 results. Store how many calls fell into each range of times. Those counts you can add up.

**When things fail:** monitoring must not depend on what it watches, so run it apart from everything else. And if no data comes in, that's an alert too.

> **They may ask**
>
> - "Should servers send, or should you fetch?" Fetching tells you at once who's gone. Sending is easier for short jobs and through firewalls. Choose one and say why.
> - "Too many alerts at night." Alert on what users feel. Call someone at once when much is broken, and after five minutes for smaller things. Put everything with the same cause in one message.
> - "What if the alert server dies?" Run two that check the same rules, and remove repeats before you send.
> - "Who watches the monitoring?" It sends a signal to a service outside every minute. If that stops, the service calls someone.

### 5.17 Shared documents

**Agree:** several people type in the same document. Everyone sees changes in about 200 ms. No text is ever lost, even after ten minutes without a network. At most 100 people type in one document.

**Numbers:** a million people typing at once, with one small message a second each, is a million messages a second. But each document is tiny. So split by document, and one document never needs more than one server.

**API and data:** one open connection for each document. The app sends `{document, based_on: 41, change}`. Tables: changes with the key (document, number), and a full copy now and then.

![Ann and Bob both send changes that are based on version 41 to the one server that owns the document. It puts them in order, saves them as 42 and 43 in a change log, and sends them back. Every 1,000 changes a full copy is saved.](images/hld-shared-documents.png)

*One server for each document decides the order. That makes everything else simple.*

**Hard part 1: two people type at the same moment.** The text is "cat". Ann adds "big " at place 0, and Bob adds "s" at place 3. Both started from version 41. The server takes Ann's first. Now Bob's place 3 is wrong, because the text is four letters longer. So the server moves his change to place 7, and the result is "big cats" for everyone.

| Method | How it works | Choose it when |
| --- | --- | --- |
| Adjust the places (OT) | One server orders the changes and moves later ones | You have a server anyway, and people are mostly online |
| Fixed ids (CRDT) | Every letter has its own id, so changes fit in any order | Long times offline, or no central server. It needs more memory |

**Hard part 2: the server of a document dies.** The change log is the truth. Another server takes over the document, loads the last full copy and plays the later changes. Every app sends again what wasn't confirmed. Each change has an id, so nothing is applied twice.

> **They may ask**
>
> - "A thousand people only watch." They get the changes through a separate channel, a moment later. The editing server never sees them.
> - "Show everyone's cursor." Send it a few times a second and never save it.
> - "Undo." It takes back my last change and not Bob's, so it's a new change that also has to be adjusted.

### 5.18 Online shop: orders and stock

**Agree:** order, hold the stock, pay, send. Never sell something we don't have. Ten warehouses, customers in several regions. The number on the page may be a little old.

**Numbers:** 10 million orders a day is 100 a second. On a sale day it can be 5,000. Pages are seen 500 million times a day: 5,000 a second and 100,000 at peak, nearly all from the cache.

**API and data:** `POST /v1/orders` with a unique key. Tables: stock with the key (item, warehouse) and two numbers, on_hand and held. Holds with a time when they run out. Orders with a status.

![The customer browses a cached stock number that may be old. To buy, the order service leads the steps: hold the stock in the stock table, charge through the payment provider, then send a paid event through the outbox to the warehouse, which packs and sends.](images/hld-online-shop-orders-and-stock.png)

*The order service saves which step is done.*

**Hard part 1: never sell too much.** Check and change in one step:

```sql
UPDATE stock SET held = held + :n
WHERE item_id = :item AND warehouse_id = :warehouse
  AND on_hand - held >= :n;
-- changed 1 row: it's yours for 10 minutes. 0 rows: try the next warehouse.
```

On a sale day everyone wants the same item, so they all wait for the same row. Split its stock over ten rows, start with a random one, and try the others when it's empty.

**Hard part 2: many steps, and any of them can fail.** Hold, charge, confirm, send. The order service leads, and each step has an opposite: release, refund. If the payment doesn't answer, treat it as unknown, as in 5.4. When the payment is confirmed, one transaction deletes the hold and takes its number off both `on_hand` and `held`. For holds that nobody confirms, a small job looks for those that have run out. **It skips orders whose payment is running or unknown, and asks the provider first.** Otherwise you'd sell the same piece twice. In one transaction it deletes the hold and takes its number off `held`, so the stock is free again.

**Several regions.** Each warehouse belongs to one region, and only that region changes its stock. The others have a copy for their pages. So two regions can never sell the same item twice.

**When things fail:** a small job compares orders, holds and payments every few minutes, and finishes or undoes whatever got stuck.

> **They may ask**
>
> - "The items are in two warehouses." Choose the fewest parcels first, then the nearest warehouse. Make that rule easy to replace.
> - "The customer cancels." The same steps backwards, as long as the parcel hasn't left.
> - "A million people want 1,000 phones." Put the waiting room from 5.3 in front.

## 6. Variations of the round

### Product architecture (Meta)

You design a feature from the app's point of view, for example live comments or a photo post. Servers and scaling get less time. Use a round of 45 minutes like this, with your ten minutes for hello and questions already taken off:

| Minute | Step | What to cover |
| --- | --- | --- |
| 0 to 5 | Who and what | Two or three user stories. What must feel instant? What if there's no network? |
| 5 to 13 | API | Every call with its fields, paging and errors. How does the app learn that something is new? |
| 13 to 19 | Data | Tables and keys, and what the app keeps on the phone |
| 19 to 30 | The hard part | For live comments: 100,000 people on one video. Send small groups of comments every second, and show each person only some of them |
| 30 to 35 | Change it | Old versions of the app stay on phones. How do you add a field? How do you switch a feature off? |

### Change a system that already runs

Uber candidates have reported this: "Add a pricing service to our order system." Don't redesign everything.

1. Ask how it works today, and what must not break.
2. Put the new part next to the old one, and send it copies of real calls. Compare the answers.
3. Move 1% of users, then more. Keep a switch to go back.
4. Move the data step by step: write to both, copy the old data, read from the new place, remove the old one.
5. Say how you'd notice a problem, and how long going back would take.

### Only 20 minutes

Some rounds leave you 20 minutes at the end. Agree two features (2 minutes), give one number that matters (2), draw the simple design (6), go into one hard part (7) and say what breaks (3). Don't start with the login.

### A design from your own work

They may say: "Draw something you built." Show what the load was, what you chose and what you gave up. Then say what would break at 100 times the load, because that's the next question.

## 7. Basics they may ask

D. E. Shaw, ServiceNow, Goldman Sachs and Apple ask these directly. Others use them as follow-ups. Cover the right side and answer aloud.

### 7.1 Networks

**What happens when you open a page?** This is the most common question of all:

1. **DNS** turns the name into an address. Browser, computer and provider all remember it for a while.
2. **TCP** connects: one round trip.
3. **TLS** agrees on keys and checks the certificate: one more round trip with TLS 1.3.
4. The request goes to a load balancer, a server, and perhaps a cache and a database.
5. The browser reads the page and fetches scripts and pictures, mostly from a CDN.

From India to a server in the US, one round trip can take 200 ms or more. So steps 2 and 3 alone cost nearly half a second. That's why the connection should end close to the user.

| They ask | Short answer |
| --- | --- |
| TCP or UDP? | TCP delivers everything in order, and waits for lost pieces. UDP just sends. Use it for calls, games and DNS |
| HTTP/1.1, 2 or 3? | 1.1 sends one request at a time on each connection. 2 sends many at once, but one lost packet stops them all. 3 runs on UDP and stops only the one it belongs to |
| What is a TLS certificate for? | It proves who the server is. Then both sides agree on a key that nobody else can see |
| Why keep connections open? | A new one costs two round trips. Pools reuse them |
| What if DNS changes? | Old addresses stay in caches until their time is up. Lower that time before you move |
| What limits a server with many connections? | Often open connections and files, not CPU. 50,000 open connections on one machine is normal |

**Times worth knowing:** memory 100 ns, a read from an SSD 0.1 ms, a round trip inside a data centre 0.5 ms, California to Europe and back 150 ms.

### 7.2 Operating systems

| They ask | Short answer |
| --- | --- |
| Process or thread? | A process has its own memory. Threads share the memory of their process, so they're cheaper and need locks |
| What is a context switch? | The CPU saves one thread and loads another. It costs a few microseconds, and the caches are cold afterwards |
| Blocking or non-blocking? | A blocked thread waits for each answer. With non-blocking calls, one thread asks "who is ready?" and serves thousands (`epoll` on Linux) |
| Virtual memory? | Each process sees its own addresses, and the system maps them to real pages. If a page is on disk, reading it is far slower |
| What happens on a write to a file? | It lands in memory first. After `fsync` it's really on disk. Databases call it before they say "saved" |
| Mutex or semaphore? | A mutex lets one in, and the owner opens it again. A semaphore lets in up to n, and anyone can add places |
| Load is high but the CPU is idle | Threads wait for the disk or a network drive. Waiting for another server doesn't count as load on Linux |
| Where do you look first? | `top` for CPU and memory, `iostat` for disks, `ss` for connections, `lsof` for open files |

### 7.3 Databases

| They ask | Short answer |
| --- | --- |
| What is ACID? | All or nothing, rules always hold, transactions don't disturb each other, and saved means saved |
| How does an index work? | A tree with sorted keys. It finds one row among a billion in about four steps |
| When isn't an index used? | You filter on a function of the column, the text starts with a wildcard, or most rows match anyway |
| An index on (a, b): which queries use it? | Those with a, or with a and b. Not b alone, unless a has only a few values: PostgreSQL 18 and MySQL 8 can then skip through the index |
| How do readers and writers not block each other? | The database keeps old versions of rows (MVCC). Readers see the state from when they started |
| Optimistic or pessimistic lock? | Optimistic: check a version when you save. Best when conflicts are rare. Pessimistic: lock the row first |
| Why is this query slow? | Read its plan with `EXPLAIN`. Look for a full scan, a wrong guess about the number of rows, or a sort on disk |
| How does a crash not lose data? | Changes go to a log first. After a crash, the log is played again |
| When do you not normalise? | When reads need the same join all the time. Then you store a copy, and must keep it right |

**Isolation levels.** Know what each one still lets through:

| Level | Default in | What can still go wrong |
| --- | --- | --- |
| Read committed | PostgreSQL, Oracle, SQL Server | Read the same row twice, and get two answers |
| Repeatable read | MySQL (InnoDB) | Two people read "1 left", and both write "0". MySQL doesn't notice. PostgreSQL stops the second one at this level. And in both: two transactions each read, and each change something the other relied on |
| Serialisable | Spanner, CockroachDB | Nothing, but some transactions fail and must be tried again |

### 7.4 SQL practice

Expect one or two of these in a screen or a data round. Write each one yourself first. All of them were run on test data.

**1. The second highest salary in each department.** `DENSE_RANK` gives equal salaries the same place:

```sql
SELECT dept, name, salary
FROM (SELECT dept, name, salary,
             DENSE_RANK() OVER (PARTITION BY dept ORDER BY salary DESC) AS place
      FROM employees) AS ranked
WHERE place = 2;
```

**2. Customers who never ordered.** Avoid `NOT IN` here: if the list contains one `NULL`, it returns nothing at all.

```sql
SELECT c.name
FROM customers AS c
WHERE NOT EXISTS (SELECT 1 FROM orders AS o WHERE o.customer_id = c.id);
```

**3. The latest order of each customer,** with all its columns:

```sql
SELECT id, customer_id, day, cents
FROM (SELECT o.*, ROW_NUMBER() OVER (PARTITION BY customer_id ORDER BY day DESC, id DESC) AS place
      FROM orders AS o) AS newest
WHERE place = 1;
```

**4. People who earn more than their manager.** Join the table with itself:

```sql
SELECT e.name
FROM employees AS e
JOIN employees AS m ON m.id = e.manager_id
WHERE e.salary > m.salary;
```

**5. A running total for each customer:**

```sql
SELECT customer_id, day, cents,
       SUM(cents) OVER (PARTITION BY customer_id ORDER BY day, id
                        ROWS UNBOUNDED PRECEDING) AS so_far
FROM orders;
```

**6. Users who signed in on three days in a row.** Compare each day with the one two rows before:

```sql
SELECT DISTINCT user_id
FROM (SELECT user_id, day,
             LAG(day, 2) OVER (PARTITION BY user_id ORDER BY day) AS two_before
      FROM (SELECT DISTINCT user_id, day FROM logins) AS days) AS seen
WHERE day - two_before = 2;
```

In MySQL, write `DATEDIFF(day, two_before) = 2`. A plain minus gives wrong numbers there at the end of a month.

**7. Keep the first row of each e-mail address and delete the rest.** Leave rows without an address alone, because they aren't copies of each other. The extra layer inside is for MySQL, which won't delete from a table that it's reading:

```sql
DELETE FROM customers
WHERE email IS NOT NULL
  AND id NOT IN (SELECT id FROM (SELECT MIN(id) AS id
                                 FROM customers GROUP BY email) AS keep);
```

**8. One row for each customer, with a column for each status:**

```sql
SELECT customer_id,
       SUM(CASE WHEN status = 'paid' THEN 1 ELSE 0 END) AS paid,
       SUM(CASE WHEN status = 'refunded' THEN 1 ELSE 0 END) AS refunded
FROM orders
GROUP BY customer_id;
```

> [!WARNING]
> - `WHERE` works on rows, `HAVING` on groups.
> - `COUNT(*)` counts rows. `COUNT(email)` leaves out those without one.
> - Anything compared with `NULL` is neither true nor false. Use `IS NULL`.
> - A filter on the right table in `WHERE` turns a `LEFT JOIN` into a normal join. Put it in `ON`.

## 8. Practise the rest

Your HLD sheet has 19 classic systems with the core idea and the hard part. Cover those two columns, say them aloud, then check. Go further with these. Cover the last column, and answer aloud:

| System | Core idea | The question that shows your level | A good answer |
| --- | --- | --- | --- |
| Leaderboard | A sorted set in memory | A hundred million players. What is my exact place? | 100 million entries are about 10 GB, so one sorted set can hold them. `ZREVRANK` finds the place in about 27 steps. Too many writes: split by ranges of points, and add the sizes of the ranges above |
| Hotel booking | One row for each room type and night | How do you make sure all three nights are free? | One `UPDATE` for all three nights, with `booked < total`. Three rows: done. Fewer: roll back |
| Photo sharing | Files in object storage, feed as in 5.1 | One photo, five sizes: when do you make them? | The usual sizes right after the upload, rare ones on the first request |
| People nearby | Map cells, as in 3.11 | How do you hide exactly where someone is? | Round the place to about 1 km before you store it, and round the distance too. A new random error each time doesn't help, because it averages out |
| Live comments | One channel for each video | 100,000 people watch. Who gets which comment? | One subscription for each connection server. Send a small sample every second, plus your own comments |
| Comments as on Reddit | A tree, stored with the path of each comment | A post with 50,000 comments? | Load the best 200, and the rest when someone asks |
| Online code judge | A queue and closed boxes that run the code | Someone sends a program that never ends, or attacks you | A small virtual machine without a network, with limits for time, memory and output. Throw it away afterwards |
| Price alerts | Alerts sorted by price for each share | The price moves 100 times a second. Which alerts did it hit? | A move from 100 to 103 takes only that range of the sorted alerts |
| Price tracker | Fetch popular items more often | How much do you store? | Save only changes |
| Auction | `UPDATE ... WHERE :bid > highest` | A rush in the last second? | One queue for each item, so the bids come one after the other |
| Dating app | Swipes, stored by pair | Both swipe at the same moment? | One key for the pair, the smaller id first. The second write sees the first |
| Distributed cache | Keys split over many servers | How many servers, and one gets too hot? | 10 TB at 64 GB each is 160 servers, so memory decides and not the load. The client knows the slots. If a server dies, its copy takes over, and only one request reloads each key. For a hot key: a copy in each app server for a second |
| Calendar | An event is a rule with a time zone, plus exceptions | "This and all following"? When are ten people free? | End the old rule and start a new one. For free times, merge everyone's busy times |
| A/B tests | `hash(experiment + user)` chooses the version | Can you trust the result? | Log who really saw it. If the groups don't have the planned size, something is broken, and the result is worth nothing |
| Ad serving | Find ads that fit, then rank them | Which one wins, within 100 ms? | The chance of a click times the price. Each server gets a share of each budget for the next minute, so nobody asks a central place |
| Object storage | Details in a database, content in large files | A disk fails every hour. How do you repair? | Six pieces plus three for repair. 1,000 machines at 100 MB/s rebuild a disk of 20 TB in about 20 minutes, because each one has a small part |
| Log search | An index for each day, old days moved away | One team writes ten times more than all the others | A daily limit for each team. Above it, keep all errors and a sample |
| Heat map of drivers | Count for each map cell | 500,000 locations a second, and the map must look calm | Count for each cell every 10 seconds, average the last minutes, send only changes |
| Most common errors in 24 hours | Counts per minute | An error that starts now must show up within a minute | 1,440 counts for each error. Add the new minute, take the oldest away. List new errors separately |
| Voting | One vote for each person, then counts | How do you prove that the result is right? | Who voted and what they voted are stored apart. Everyone can find their receipt in a public list |
| Temporary e-mail | Addresses that end after an hour | Spammers send you a million messages | Limit each sending server, and refuse unknown addresses before you take the text |
| A model service, a chat product, a platform for agents | See the AI guide, 5.8 to 5.10 | Reported at Google, Meta, Amazon and Salesforce in 2026 | Work through them there. With your background, expect one of them |

## 9. Before the interview

### Aim at each company

| Company | Practise these | And remember |
| --- | --- | --- |
| Google | 5.10, 5.11, 5.12, 5.16, 5.17 | Do the numbers without being asked. Practise open questions such as "design a system to detect plagiarism" |
| Meta | 5.1, 5.2, 5.6, live comments, 5.11 | For product architecture, spend more time on the API, the data and what the app stores |
| Amazon | 5.18, 5.15, 5.10, 5.7, 5.3 | Add how you'd run it: alerts, rollback, cost. Have a leadership story ready for each interview |
| Uber | 5.5, heat map, 5.1, 5.6, price alerts | Think in cities and map cells. What happens when one region is down? |
| Atlassian | 5.17, 5.6, permissions (3.17) | Comments, notifications and import jobs for many companies on one system |
| Apple | 5.8, object storage, 5.10, 5.7 | Ask what the team builds, and prepare that |
| LinkedIn | 5.1, 5.11, 5.2, common errors | Feeds, connections, who saw your profile |
| Databricks, Rubrik | 5.15, 5.14, 5.16, 3.19 | Go deep: what happens on one machine, and when it dies |
| Salesforce, ServiceNow | 3.17, 5.15, 5.6 | One noisy customer must not slow down the rest |
| Oracle, Walmart, Goldman Sachs | 5.18, 5.6, 5.9, 5.4 | A 20-minute version, and tables with keys |

These follow what candidates described in public in 2025 and 2026. They're practice, not a prediction.

### You're ready when

- You reach a complete simple design in 20 minutes, every time.
- Every box on your drawing has a reason and a number.
- You can go ten minutes deep on caching, splitting data and queues without notes.
- You mention failure, monitoring and rollout before they ask.
- You've done at least three mock interviews with someone who asks hard questions.

### Good resources

- *Designing Data-Intensive Applications*, second edition (March 2026), by Martin Kleppmann and Chris Riccomini. If you read one book, read this one. Start with the chapters on copies, splitting data and transactions.
- *System Design Interview*, volumes 1 and 2, by Alex Xu: many worked examples.
- [Google's SRE books](https://sre.google/books/), free online: goals, alerts and overload.
- [Amazon Builders' Library](https://aws.amazon.com/builders-library/): short, practical articles on timeouts, retries and caching.
