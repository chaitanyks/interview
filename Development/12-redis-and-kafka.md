# Redis and Kafka

> The two tools behind most system designs: commands, settings, patterns, and what goes wrong in real life. The Redis commands were run on a compatible server, and the Kafka commands and code on a real Kafka 4.4.

**Contents**

- [1. Redis](#1-redis)
  - [1.1 What it is](#11-what-it-is)
  - [1.2 Data types and commands](#12-data-types-and-commands)
  - [1.3 Patterns](#13-patterns)
  - [1.4 When memory is full, and after a crash](#14-when-memory-is-full-and-after-a-crash)
  - [1.5 "What do you do when...?"](#15-what-do-you-do-when)
- [2. Kafka](#2-kafka)
  - [2.1 What it is](#21-what-it-is)
  - [2.2 The commands](#22-the-commands)
  - [2.3 The settings that matter](#23-the-settings-that-matter)
  - [2.4 A reader that loses nothing](#24-a-reader-that-loses-nothing)
  - [2.5 "What do you do when...?"](#25-what-do-you-do-when)
  - [2.6 How many partitions?](#26-how-many-partitions)
  - [2.7 Kafka or a queue?](#27-kafka-or-a-queue)
- [3. Questions they ask](#3-questions-they-ask)
- [4. Practise: 60 minutes](#4-practise-60-minutes)

## 1. Redis

### 1.1 What it is

Redis keeps data in memory and answers in well under a millisecond. One thread runs all commands, one after the other. So each command is **atomic**, and one slow command stops everybody. *Valkey* is a free copy of Redis 7.2 that Amazon and Google support, with the same basic commands.

```bash
docker run -d --name redis -p 127.0.0.1:6379:6379 redis:8     # reachable from this computer only
docker exec -it redis redis-cli
```

### 1.2 Data types and commands

| Type | Commands | Good for |
| --- | --- | --- |
| Text | `SET user:7 "Asha" EX 3600`, `GET user:7`, `INCR hits` | Cache, counters, sessions |
| Hash | `HSET cart:7 pen 2 mug 1`, `HGETALL cart:7`, `HINCRBY cart:7 pen 1` | An object with fields |
| List | `LPUSH jobs a`, `BRPOP jobs 5` | A simple queue |
| Set | `SADD online 7 9`, `SISMEMBER online 7`, `SCARD online` | "Is it in there?" |
| Sorted set | `ZADD board 300 asha`, `ZINCRBY board 50 asha`, `ZREVRANGE board 0 9 WITHSCORES` | Leaderboard, queue by time |
| Stream | `XADD orders * id 7`, `XREADGROUP`, `XACK` | A queue that remembers who has done what |
| HyperLogLog | `PFADD today 7 9 7`, `PFCOUNT today` | "About how many different visitors?" In 12 KB |
| Geo | `GEOADD drivers 78.47 17.38 d1`, `GEOSEARCH` | "Who's within 5 km?" |

| Command | What it does |
| --- | --- |
| `EXPIRE key 60`, `TTL key` | Sets how long it lives, and shows what's left |
| `SCAN 0 MATCH user:* COUNT 100` | Walks through the keys in small steps. **Never** `KEYS *`, because it stops everybody |
| `redis-cli --bigkeys`, `--hotkeys` | Finds very large keys, and very busy ones. The second one needs the setting `allkeys-lfu` |
| `SLOWLOG GET 10` | The last ten commands that took longer than the limit |
| `INFO memory`, `INFO stats` | Memory in use. Hits and misses |

### 1.3 Patterns

**A lock,** so that only one worker does the job. `NX` means "only if it isn't there", and `PX` lets it end by itself if the worker dies:

```text
SET lock:invoice-7 my-random-id NX PX 30000
```

Only the owner may open it again. Looking and deleting must be one step, so it's a small script:

```text
if redis.call('GET', KEYS[1]) == ARGV[1] then return redis.call('DEL', KEYS[1]) end
return 0
```

If your work takes longer than 30 seconds, someone else gets the lock while you still believe that you have it. So a lock in Redis saves double work, but it doesn't protect money. For that, use the database, or a number that grows with each lock (**fencing token**) and that the storage checks.

**A limit of 100 requests a minute** for each user. `KEYS[1]` is something like `limit:7:10:41`:

```text
local n = redis.call('INCR', KEYS[1])
if n == 1 then redis.call('EXPIRE', KEYS[1], 60) end
return n
```

More than 100? Answer 429. At the change of the minute, someone can send up to 200 in a short time. A token bucket is smoother: see the LLD guide, 5.2.

**A cache in front of the database (cache-aside):**

1. Look into the cache. There? Done.
2. Not there? Read the database, and save the value with a time to live.
3. When the data changes, change the database first and then **delete** the key. Don't write the new value into it: two writers could end up in the wrong order.
4. Add a random part to the time to live, so that a thousand keys don't end in the same second.

### 1.4 When memory is full, and after a crash

- With a limit set, Redis refuses writes by default. For a cache, choose `allkeys-lru`: the longest unused key goes.
- **Snapshots** (RDB) lose the last minutes. The **log** (AOF) loses about one second. Many use both.
- Copies are a little behind. If the main server dies, the last writes can be lost.
- In a **cluster**, the keys are spread over 16,384 slots. One command can only use keys from the same slot. With `{7}:cart` and `{7}:orders`, only the part in brackets counts, so they stay together.

### 1.5 "What do you do when...?"

| It happens | Do this |
| --- | --- |
| A popular key runs out, and 10,000 requests hit the database | Let only one load it, and the others wait or get the old value. Renew popular keys before they end |
| One key gets half of all requests | Keep a copy in the memory of each app server for a second or two. Or store it under several names |
| The user still sees the old value | Was the key deleted after the change? Are there other caches: the app, the CDN, the browser? |
| Someone asks for ids that don't exist | Each request goes to the database. Save "not there" for a minute, or keep a Bloom filter of all ids |
| Redis is down | Short time limit, then go to the database, but with a limit. Otherwise it falls over next |
| Redis is slow | `SLOWLOG`. Usually `KEYS`, a huge list or hash, or a long script |
| Memory grows and grows | Keys without a time to live. Set one for every key |
| Many small commands one after the other | Send them together (**pipeline**). One round trip and not a hundred |

## 2. Kafka

### 2.1 What it is

Kafka is a log. Producers add messages at the end, and they stay there for days, whether someone reads them or not. Each group of readers remembers how far it has got.

![Producers write to a topic with three partitions. The same key always goes to the same partition. The billing group has three readers, one for each partition. The search group has one reader for all three. The groups don't influence each other.](images/redis-what-it-is.png)

*Order only holds within one partition.*

| Word | What it is |
| --- | --- |
| Topic | A named log, such as `orders` |
| Partition | A part of the topic. The key decides which one, so everything about one order stays in order |
| Offset | The number of a message in its partition |
| Consumer group | Readers who share the work. Each partition goes to one of them |
| Replica, leader | Copies on other servers. One of them, the leader, takes the writes |
| In-sync | The copies that keep up. Normally, only they may become the leader |

Since version 4, Kafka looks after itself and no longer needs ZooKeeper.

### 2.2 The commands

```bash
docker run -d --name kafka -p 127.0.0.1:9092:9092 apache/kafka:4.4.0
docker exec -it kafka bash          # then: export PATH=$PATH:/opt/kafka/bin
kafka-topics.sh --bootstrap-server localhost:9092 --create --topic orders --partitions 6
kafka-topics.sh --bootstrap-server localhost:9092 --describe --topic orders

kafka-console-producer.sh --bootstrap-server localhost:9092 --topic orders \
  --reader-property parse.key=true --reader-property key.separator=:
kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic orders --from-beginning

# How far behind is each reader? The column LAG says it
kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group billing

# Read everything again since yesterday. The group must be stopped. Without +05:30, it's UTC
kafka-consumer-groups.sh --bootstrap-server localhost:9092 --group billing --topic orders \
  --reset-offsets --to-datetime 2026-12-24T00:00:00.000+05:30 --execute
```

### 2.3 The settings that matter

| Setting | What it does | Remember |
| --- | --- | --- |
| `acks=all` | A write counts when all copies that keep up have it | The default. With `1`, you can lose the newest messages |
| `min.insync.replicas=2` | At least two must have it | With three copies, one server may die. The default is 1, and then you can still lose data |
| `enable.idempotence=true` | A repeated send doesn't write twice | The default |
| `linger.ms`, `batch.size` | Wait a moment and send more together | Much faster, a little later |
| `enable.auto.commit=false` | You say when a message is done | Otherwise it may be marked before it's done |
| `max.poll.interval.ms` | How long the work may take, normally 5 minutes | Longer, and the group thinks that you're dead |
| `auto.offset.reset` | Where a group starts that is new, or whose place has been deleted | `earliest` for all, `latest` for new ones only |
| `retention.ms` | How long messages stay | 7 days if you don't change it |
| `cleanup.policy=compact` | Keeps at least the newest message of each key | For "the current state of each customer" |

### 2.4 A reader that loses nothing

First do the work, then say that it's done. If it crashes in between, the message comes again. So the work must be safe to repeat:

```java
try (var consumer = new KafkaConsumer<String, String>(settings)) {  // enable.auto.commit=false
    consumer.subscribe(List.of("orders"));
    while (running) {
        for (var message : consumer.poll(Duration.ofMillis(500))) {
            if (done.add(idOf(message))) handle(message.value());   // a repeat does nothing
        }
        consumer.commitSync();                                      // after the work, never before
    }
}
```

In real life, `done` is a table, and the id is saved **in the same transaction** as the result.

| Promise | How | What can happen |
| --- | --- | --- |
| At most once | Commit first, then work | A message is lost |
| At least once | Work first, then commit | A message comes twice. The normal choice |
| Exactly once | At least once, and repeats do nothing | Inside Kafka, transactions do it for you, if the readers set `isolation.level=read_committed` |

### 2.5 "What do you do when...?"

| It happens | Do this |
| --- | --- |
| The lag grows | One partition, or all? All: more readers, up to the number of partitions, or faster work, such as writing in batches. One: a busy key, or a message that always fails |
| One message always fails | Try a few times, then put it into another topic with the reason (**dead-letter**), go on, and raise an alarm |
| A message was handled twice | That's normal. Make the work safe to repeat |
| Messages come in the wrong order | Use the same key for what belongs together. And don't retry one message while the next one goes on |
| The group keeps sharing out its partitions again | The work takes too long between two polls. Fetch fewer messages, or raise the limit |
| Each release makes the whole group pause | Give each reader a fixed name (`group.instance.id`). If it's back within the time limit, nothing moves |
| You need more partitions | Possible, but then keys move to other partitions, and the order breaks at that moment. So start with enough |
| One customer sends half of all messages | Add a second part to the key, if order isn't needed for the whole customer |
| A message is 20 MB | Store it in object storage, and send the address |
| Someone wants to change a field | Only add optional ones. A **schema registry** refuses changes that break old readers |

### 2.6 How many partitions?

As many as you need readers at the peak, and then double it. An example: 30,000 messages a second, and one reader handles 2,000. That's 15 readers, so take 30 partitions.

### 2.7 Kafka or a queue?

|   | Kafka | RabbitMQ, SQS, Service Bus |
| --- | --- | --- |
| After reading | The message stays | It's gone |
| Several teams read the same | Yes, each at its own speed | Each needs its own queue |
| Read again | Yes | No |
| Order | Within a partition | RabbitMQ with one reader. SQS with FIFO queues, Service Bus with sessions |
| Send it later | Not built in | SQS up to 15 minutes, Service Bus at any time |
| Important ones first | Not built in | RabbitMQ has priorities |
| Good for | Events, many readers, large amounts | Jobs that someone does once |

## 3. Questions they ask

| They ask | Short answer |
| --- | --- |
| Why is Redis fast with one thread? | Everything is in memory, the commands are short, and nobody waits for a lock |
| Redis or Memcached? | Redis has data types, copies and storage on disk. Memcached is a simple cache with many threads |
| Pub/sub or streams? | Who isn't listening misses the message. A stream keeps it until it's confirmed |
| Can Redis be the main database? | Only if you can live with losing the last second, and it all fits into memory |
| Delete the key or update it? | Delete it. The next reader loads the right value. In rare cases, a slow reader puts the old one back, so always set a time to live |
| What happens when the main Redis server dies? | Sentinel or the cluster puts a copy in its place within seconds. The last writes may be missing, and a lock can be one of them. *Redlock* asks five servers, but it still trusts their clocks. So money needs a fencing token |
| How do you count different visitors? | HyperLogLog: 12 KB, and about 0.8% wrong |
| Why is Kafka fast? | It only adds at the end, sends in batches, lets the system cache the files, and passes them on without copying |
| How does Kafka keep order? | Within a partition. The same key goes to the same partition |
| Can two readers of a group share a partition? | Not in a normal group. **Share groups**, ready since 4.2, allow it, but then there's no order |
| What happens when a server dies? | A copy that was up to date becomes the leader. With `acks=all` and two in-sync copies, nothing is lost. If no such copy is left, Kafka waits. You may let an old copy lead, but then messages are lost (*unclean leader election*) |
| What is a rebalance? | A reader comes or goes, and the partitions are shared out again. With `group.protocol=consumer`, ready since version 4, only those move that have to |
| Exactly once, really? | From Kafka to Kafka with transactions. To the outside: at least once, plus a check for repeats |
| How do you save to the database and send an event? | Both in one transaction with an **outbox** table. A second program reads the table and sends |
| When not Kafka? | A few hundred jobs a minute. A queue, or a table with `SKIP LOCKED`, is less work |

## 4. Practise: 60 minutes

1. Start Redis. Build a leaderboard with ten players, find the top three, and the place of one player.
2. Write the lock with its script from memory. Then say aloud when it isn't enough.
3. Start Kafka, make a topic with three partitions, and send messages with keys. Which key goes where?
4. Start two readers in the same group, then a third one in another group. Stop one, and see what happens.
5. Reset the group to the beginning, and read everything again.
