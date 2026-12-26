# HLD interview cheat sheet

> High-level (system) design round. A round of 45 minutes leaves you about 35. Numbers are rough, for estimates only.

**Contents**

- [Run the round](#run-the-round)
- [Ask first](#ask-first)
- [Estimate quickly](#estimate-quickly)
- [Numbers to know](#numbers-to-know)
- [The design to start from](#the-design-to-start-from)
- [Building blocks](#building-blocks)
- [API checklist](#api-checklist)
- [Which database?](#which-database)
- [Trade-offs to say out loud](#trade-offs-to-say-out-loud)
- [What senior candidates do](#what-senior-candidates-do)
- [Scale the database](#scale-the-database)
- [Keep the data correct](#keep-the-data-correct)
- [Common mistakes](#common-mistakes)
- [Caching problems](#caching-problems)
- [What if it breaks?](#what-if-it-breaks)
- [Sentences that help](#sentences-that-help)
- [Keep it running](#keep-it-running)
- [Classic systems](#classic-systems)

## Run the round

| Step | Min | What you produce |
| --- | --- | --- |
| 1. Requirements | 4 | Three features, scale and speed targets |
| 2. Estimates | 3 | Requests per second and storage, no more |
| 3. API and data | 5 | Endpoints, tables and their keys |
| 4. High-level design | 8 | Boxes, then trace a write and a read |
| 5. Deep dive | 11 | The hardest one or two parts, in detail |
| 6. Wrap up | 4 | Failures, monitoring and next steps |

## Ask first

- Who uses it, and which three features matter most?
- How many daily users? Mostly reads or mostly writes?
- How fast must it feel? How much downtime is acceptable?
- Where can data be slightly old, and where never?
- One region or worldwide? How long is data kept?

## Estimate quickly

| To find | Work out |
| --- | --- |
| Requests per second | Requests per day ÷ 100,000 |
| Peak | 3 × the average |
| Storage per year | Writes per day × size × 365 × 3 copies |
| Cache size | 20% of the data read in a day |
| Servers | Peak ÷ requests one server can handle, plus enough to lose a zone |

Example: 100 million users each read 10 items a day. That is 1 billion reads, so about 10,000 a second and 30,000 at peak.

## Numbers to know

| What | Rough number |
| --- | --- |
| Text post, photo from a phone, minute of video | 1 KB, 2 MB, 20 to 50 MB |
| Read from memory | 100 ns |
| Random read from an SSD | 20 to 100 µs |
| Round trip inside a data centre | 0.5 ms |
| First byte from object storage | 100 to 200 ms |
| Europe to California, both ways | 150 ms |
| One app server | 1,000 to 10,000 requests/s |
| One PostgreSQL server, writes | 1,000 to 10,000 per second |
| The same server, simple reads | 10,000 to 50,000 per second |
| One Redis server | 100,000 operations/s |
| One Kafka broker | Hundreds of MB/s |
| 99.9% uptime | 43 minutes down a month |
| 99.99% uptime | 4 minutes down a month |

## The design to start from

![Starting architecture. Users get images and video from a CDN backed by object storage. Requests go through a load balancer and an API gateway to stateless services. Services use a Redis cache and a primary database that copies to read replicas. The database also holds an outbox: from there, events go to a queue and then to workers, which also update a search index. Metrics, logs and traces come from every box.](images/hld-the-design-to-start-from.png)

Read: cache first, then a replica. Write: the primary, with the event in the same transaction (outbox). From there, a relay sends it to the queue. Remove any box your numbers don't need.

## Building blocks

| When you need | Add | Watch for |
| --- | --- | --- |
| Traffic spread evenly | Load balancer | Servers must be stateless |
| Files close to users | CDN | Put a version in the URL |
| Fast repeated reads | Redis cache | Old data. A popular key expires and everyone reloads it (stampede) |
| Slow or bursty work | Message queue | Duplicates, dead letters |
| Many readers, replay | Kafka log | Ordered per partition only |
| Big uploads | Object storage | Signed URL, skip your servers |
| Text search | Elasticsearch | It lags the database a little |
| Live updates | WebSocket or SSE | Who is connected where |
| Things nearby | Geohash or H3 | Check neighbouring cells too |
| Unique ids | Snowflake, UUIDv7 | Clocks that jump back |
| Jobs at a set time | Scheduler plus queue | Jobs that run twice or never |
| Locks, leader election | etcd, ZooKeeper | Locks must expire |
| Many customers on one system | Customer id in every row, and the database adds the filter | One customer slows down the rest: limits for each |

## API checklist

- Nouns in paths: `POST /v1/orders`, `GET /v1/orders/{id}`.
- An idempotency key on every write that may be retried.
- Page with a cursor: `?cursor=abc&limit=20`.
- Return 202 for slow work, and 429 when over the limit.
- Take the user from the token, never from the body.

## Which database?

| You need | Choose | For example |
| --- | --- | --- |
| Transactions, joins, rules | Relational | PostgreSQL, MySQL |
| Huge writes, lookup by key | Key-value, wide-column | DynamoDB, Cassandra |
| Records that vary in shape | Document | MongoDB |
| Counters, sessions, rankings | In-memory | Redis |
| Metrics over time | Time series | Prometheus, InfluxDB |
| Reports over everything | Columnar | ClickHouse, BigQuery |
| Friends of friends | Graph | Neo4j |
| Photos, video, backups | Object storage | S3, Azure Blob |

Start with relational, and say what would make you leave it.

## Trade-offs to say out loud

| Choice | Pick the first for | Pick the second for |
| --- | --- | --- |
| Strong or eventual consistency | Money, stock, seats | Feeds, likes, view counts |
| Sync or async | An answer the user waits for | Slow work you can retry |
| Fan-out on write or on read | Most users | Celebrities |
| WebSocket or polling | Changes every second | Changes every few minutes |
| REST or gRPC | Public APIs | Calls between your services |
| One service or many | One team, early days | Parts that scale or ship alone |
| Normalise or copy data | Correct writes | Fast reads |
| Cache-aside or write-through | Slightly stale is fine | Reads must be fresh |

## What senior candidates do

- Lead the conversation, and check in after each step.
- Start simple. Add a box only when a number demands it.
- For each choice, say what you picked, why, and its cost.
- Go deep: keys, indexes, message format, failure cases.
- Cover running it: alerts, rollout, migration, cost.

## Scale the database

| Step, in order | What you gain | What it costs |
| --- | --- | --- |
| 1. Fix queries, add indexes | Often enough by itself | Slightly slower writes |
| 2. Cache hot reads | Far fewer database reads | Stale data |
| 3. Add read replicas | More reads | Replicas lag behind |
| 4. Split by feature | Each part grows alone | No joins across parts |
| 5. Shard by key | More writes and storage | Cross-shard queries, moving data |

A good shard key has many values, spreads load evenly and is in almost every query. Consistent hashing moves only a few keys when you add a server.

## Keep the data correct

| Problem | Fix |
| --- | --- |
| The same request arrives twice | Idempotency key, stored with the result |
| Save to the database and publish an event | Outbox: write both in one transaction, publish after |
| One action across several services | Saga: each step has an undo step |
| Two people edit the same row | Version column: retry if it changed |
| Users must see their own write | Read from the primary for a few seconds |
| A message is handled twice | Record its id and skip repeats |
| Copies disagree | Quorum: R + W > N, for example 2 + 2 > 3 |
| Only one worker may run | Lease with an expiry, plus a fencing token: a number that grows with each lease. Storage refuses older ones |

**Delivery:** at most once may lose, at least once may repeat. "Exactly once" is at least once, plus skipping repeats.

**CAP:** when the network splits, either refuse requests (consistent) or serve old data (available).

## Common mistakes

- Drawing boxes before agreeing the requirements.
- Long calculations that change nothing.
- Naming a product without saying why it fits.
- Sharding or microservices on day one.
- A cache with no plan for stale data.
- A queue with no plan for duplicates or failures.
- Missing the hot key, the celebrity or the flash sale.
- A single point of failure you never mention.
- Running out of time before the deep dive.

## Caching problems

| Problem | Fix |
| --- | --- |
| A hot key expires and everyone reloads it | One request refills it while the rest wait |
| Many keys expire together | Add a random extra to each expiry time |
| One key gets most of the traffic | Copy it to several keys, or cache in the app |
| Lookups for things that don't exist | Cache the "not found" briefly |
| Stale after a write | Delete the key after writing, and keep expiry short |

## What if it breaks?

| What breaks | What you do |
| --- | --- |
| The cache goes down | Limit the load on the database, and serve old copies |
| The main database dies | Promote a replica. If copying is async, the last writes may be lost |
| A service you call is slow | Timeout, then circuit breaker, then a fallback |
| The queue keeps growing | Add consumers (Kafka: at most one per partition in a group). Alert on the age of the oldest message |
| One message always fails | Retry a few times, then move it to a dead-letter queue |
| A whole region goes down | Switch regions. Agree how much data (RPO) and time (RTO) you can afford to lose |
| Traffic jumps tenfold | Rate limit, queue, and drop low-priority work first |
| A release is bad | Release to a few users first, and roll back in one click |

## Sentences that help

- "We need A, B and C, and we leave out D. Is that right?"
- "I start with one database, and split it when writes need it."
- "I pick X because of Y. What it costs us is Z."
- "The weak spot is here. If it fails, this happens."
- "Shall I go deeper here, or move on?"

## Keep it running

- Run at least two of everything, in separate zones.
- Set a timeout on every call. Retry only if repeating is safe, twice at most, in one place, with growing and random delays.
- Watch latency, traffic, errors and saturation.
- Back up the data, and practise restoring it.
- Encrypt data in transit and at rest. Keep personal data out of logs.

## Classic systems

| System | The core idea | The hard part |
| --- | --- | --- |
| URL shortener | Counter in base 62, one database, a cache | Codes nobody can guess. Redirect with 302, not 301, to count clicks |
| Rate limiter | Token bucket in Redis, updated by one script | Atomic updates. Allow or block if Redis is down? |
| News feed | Copy each post's id into followers' cached feeds | Celebrities: fetch their posts on read, then merge |
| Chat | WebSocket servers, messages stored by chat | Order within a chat, offline users, several devices |
| Notifications | A queue and workers for each channel | No repeats: key for event, user, channel, device |
| Video | Upload to object storage, transcode, serve by CDN | Several qualities in small segments. CDN cost |
| Ride hailing | Driver locations in memory, by geohash | Constant location writes. One driver, one rider |
| Ticket sales | Hold the seat with an expiry, then pay | The opening rush: put a waiting room in front |
| File sync | Split files into chunks, send only changes | Two devices edit the same file |
| Web crawler | Queue of URLs, page hashes to skip repeats | Limits per site. Endless links |
| Autocomplete | Top results stored for each prefix | Answer in 100 ms. Rebuild rankings offline |
| Payments | Idempotency key, double-entry ledger | Unknown after a timeout: ask, don't say "failed". Two refunds at once: lock the row |
| Online shop | Hold stock in one SQL update, then a saga: charge, confirm, send | One hot item: split its row. A job gives back old holds |
| Metrics | Agents, Kafka, time-series store | Too many label values. Downsample old data |
| Leaderboard | Redis sorted set | Ties. Shard, then merge the top scores |
| Shared editing | WebSocket plus a log of edits | Typing at once: a server adjusts the places (OT), or each letter has an id (CRDT) |
| Job scheduler | Jobs table by due time, workers take a lease | Run each job once, even if a worker dies |
| Ad click counter | Kafka, stream processing, totals per minute | Late and repeated clicks. One viral ad: split it by a hash of the impression id |
| Key-value store | Consistent hashing, three copies, quorum | Conflicting writes, servers joining and leaving |
