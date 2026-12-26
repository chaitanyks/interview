# SQL

> From joins to slow queries and locks: what you need at work, 18 practice questions with answers, and what interviewers ask. Every query was run on PostgreSQL 18.

**Contents**

- [1. The practice shop](#1-the-practice-shop)
- [2. How a query runs](#2-how-a-query-runs)
  - [2.1 Joins](#21-joins)
  - [2.2 Window functions](#22-window-functions)
- [3. Changing data safely](#3-changing-data-safely)
  - [3.1 The habit that saves you](#31-the-habit-that-saves-you)
  - [3.2 Insert, or update if it's there](#32-insert-or-update-if-its-there)
  - [3.3 Update from another table](#33-update-from-another-table)
  - [3.4 Change a huge table without stopping the shop](#34-change-a-huge-table-without-stopping-the-shop)
- [4. Indexes and plans](#4-indexes-and-plans)
  - [4.1 Which index?](#41-which-index)
  - [4.2 Reading a plan](#42-reading-a-plan)
- [5. Transactions and locks](#5-transactions-and-locks)
  - [5.1 What each level still allows](#51-what-each-level-still-allows)
  - [5.2 Two people buy the last one](#52-two-people-buy-the-last-one)
  - [5.3 A list of jobs for many workers](#53-a-list-of-jobs-for-many-workers)
  - [5.4 Deadlock](#54-deadlock)
- [6. "What do you do when...?"](#6-what-do-you-do-when)
  - [6.1 A query is slow](#61-a-query-is-slow)
  - [6.2 It was fast yesterday](#62-it-was-fast-yesterday)
  - [6.3 One page makes 500 queries](#63-one-page-makes-500-queries)
  - [6.4 Page 5,000 takes forever](#64-page-5000-takes-forever)
  - [6.5 There are no free connections](#65-there-are-no-free-connections)
  - [6.6 Someone ran DELETE without WHERE](#66-someone-ran-delete-without-where)
  - [6.7 Two hundred million old rows must go](#67-two-hundred-million-old-rows-must-go)
  - [6.8 The table grows, although rows go](#68-the-table-grows-although-rows-go)
  - [6.9 Everybody updates the same row](#69-everybody-updates-the-same-row)
- [7. Designing tables](#7-designing-tables)
- [8. Practice: 18 questions](#8-practice-18-questions)
- [9. The same thing in other databases](#9-the-same-thing-in-other-databases)
- [10. Questions they ask](#10-questions-they-ask)

## 1. The practice shop

All examples use the same small shop. The file `shop.sql` is in the folder `Code\sql`. With Docker, you have a database after a minute:

```bash
docker run --name shop -e POSTGRES_PASSWORD=practice -p 127.0.0.1:5432:5432 -d postgres:18
docker cp shop.sql shop:/shop.sql
docker exec shop psql -U postgres -f /shop.sql       # wait a few seconds for the start
docker exec -it shop psql -U postgres                # now type queries. \d lists the tables
```

| Table | Columns |
| --- | --- |
| customers | id, name, email, city, joined |
| products | id, name, category, cents |
| orders | id, customer_id, day, status (new, paid, sent or cancelled) |
| order_items | order_id, product_id, quantity, cents. This is the price on that day, because prices change later |
| employees | id, name, dept, salary, manager_id |
| stock, jobs | product_id, pieces, version. And id, payload, status |
| logins, events | user_id, day. And user_id, at, name (view, cart, pay) |
| bookings | id, room, starts, ends |
| big | id, customer_id, day, cents. One million orders, for part 4 |

## 2. How a query runs

You write `SELECT` first, but the database starts somewhere else:

**FROM and JOIN → WHERE → GROUP BY → HAVING → window functions → SELECT → DISTINCT → ORDER BY → LIMIT**

- `WHERE` runs before the groups exist, so it can't contain `SUM` or `COUNT`. Use `HAVING` for those.
- A name you give in `SELECT` doesn't exist yet in `WHERE`. In `ORDER BY` it does.
- You can't filter by a window function in the same query. Put it into an inner query first.
- Throw rows away early. A filter in `WHERE` is cheaper than the same one in `HAVING`.

### 2.1 Joins

| Join | What stays |
| --- | --- |
| `JOIN` | Only pairs that match |
| `LEFT JOIN` | Every row on the left. Where nothing matches, the right side is `NULL` |
| `FULL JOIN` | Every row of both sides |
| `CROSS JOIN` | Every row with every row |
| `EXISTS` | Rows on the left that have a match, and none of them twice |
| `NOT EXISTS` | Rows on the left without a match |

**Four traps:**

- **A filter in the wrong place.** A condition on the right table belongs in `ON`. In `WHERE`, it removes the customers without orders again:

```sql
SELECT c.name, COUNT(o.id) AS orders           -- COUNT(*) would say 1 for a customer without orders
FROM customers AS c
LEFT JOIN orders AS o ON o.customer_id = c.id AND o.status <> 'cancelled'
GROUP BY c.id, c.name
ORDER BY c.name;
```

- **Sums that are too high.** If you join a customer's orders and also their logins, every order appears once for each login. Add up each table on its own first, then join the results.
- `NOT IN` **with a** `NULL` in the list finds nothing at all. Use `NOT EXISTS`.
- `city <> 'Pune'` also leaves out customers without a city. Write `city IS DISTINCT FROM 'Pune'` if you want them.

### 2.2 Window functions

`GROUP BY` folds many rows into one. A window function keeps every row and adds a value from its neighbours.

```sql
SELECT name, dept, salary,
       RANK()       OVER w AS rank,
       DENSE_RANK() OVER w AS dense,
       ROW_NUMBER() OVER w AS number,
       salary - LAG(salary) OVER w AS gap
FROM employees
WINDOW w AS (PARTITION BY dept ORDER BY salary DESC, id);
```

With equal salaries and without the `id` in the order, `RANK` gives 1, 2, 3, 3, 5 and `DENSE_RANK` gives 1, 2, 3, 3, 4. `ROW_NUMBER` always counts on.

| You want | Write |
| --- | --- |
| The best row of each group | `ROW_NUMBER() OVER (PARTITION BY ... ORDER BY ...)`, then keep number 1 in an outer query |
| The row before or after | `LAG(x)`, `LEAD(x)` |
| A running total | `SUM(x) OVER (ORDER BY day ROWS UNBOUNDED PRECEDING)` |
| The share of everything | `100.0 * x / SUM(x) OVER ()`. Without the decimal point, whole numbers give 0 |
| Four groups of equal size | `NTILE(4) OVER (ORDER BY x)` |

> [!WARNING]
> With `ORDER BY`, a window normally ends at the current row. So `LAST_VALUE` returns the current row and not the last one. And rows with the same date are added all at once. So write the frame yourself: `ROWS UNBOUNDED PRECEDING` for a running total, and `ROWS BETWEEN UNBOUNDED PRECEDING AND UNBOUNDED FOLLOWING` for `LAST_VALUE`.

## 3. Changing data safely

### 3.1 The habit that saves you

```sql
BEGIN;
UPDATE orders SET status = 'cancelled' WHERE id = 110;
-- it answers "UPDATE 1". Is that the number you expected?
COMMIT;                                        -- or ROLLBACK, and nothing happened
```

### 3.2 Insert, or update if it's there

```sql
INSERT INTO products (id, name, category, cents)
VALUES (6, 'Mug', 'Home', 1300)
ON CONFLICT (id) DO UPDATE SET cents = EXCLUDED.cents
RETURNING id, cents;
```

### 3.3 Update from another table

```sql
UPDATE products AS p
SET cents = n.cents
FROM (VALUES (1, 250), (2, 1600)) AS n (id, cents)
WHERE p.id = n.id;
```

### 3.4 Change a huge table without stopping the shop

| Step | How | Why |
| --- | --- | --- |
| Before anything | `SET lock_timeout = '2s'` | A waiting `ALTER TABLE` makes everybody behind it wait too |
| New column | `ALTER TABLE orders ADD COLUMN note TEXT` | Takes no time, also with a fixed default |
| Fill it | 10,000 rows at a time, with short breaks | One huge update holds locks for long, and the copies fall behind |
| New index | `CREATE INDEX CONCURRENTLY` | Writing goes on. It can't run inside a transaction, and it waits for old ones, so set `lock_timeout = 0` first. If it fails, drop the broken index and start again |
| New rule | `ADD CONSTRAINT ... NOT VALID`, later `VALIDATE CONSTRAINT` | The first step is quick, and the second doesn't block writing |
| Rename or remove | New column, write both, copy, read the new one, drop the old one | During a release, the old program still runs next to the new one |

The last row is called **expand and contract**. Interviewers like it, because it shows that you've done it for real.

## 4. Indexes and plans

### 4.1 Which index?

An index is a sorted copy of a few columns that points to the rows. Reading gets faster, and every write gets a little slower.

**The order of the columns decides:** first those you compare with `=`, then the one you sort by or search a range in.

```sql
CREATE INDEX big_customer_day ON big (customer_id, day DESC);
```

| The query asks for | Does this index help? |
| --- | --- |
| `customer_id = 7` | Yes |
| `customer_id = 7 AND day > '2026-01-01'` | Yes, both parts |
| `customer_id = 7 ORDER BY day DESC LIMIT 5` | Yes, and nothing needs sorting |
| `day = '2026-01-01'` | Hardly, because `day` isn't the first column. PostgreSQL 18 can jump through the index, but only if the first column has few different values |
| `customer_id + 0 = 7` | No. It's sorted by the column and not by your calculation |

| Kind | Example | Good for |
| --- | --- | --- |
| B-tree | The normal one | `=`, `<`, `BETWEEN`, sorting. Also the beginning of a text (`LIKE 'ash%'`), in PostgreSQL usually only with `text_pattern_ops` |
| Covering | `(customer_id) INCLUDE (cents)` | The answer comes from the index alone, as soon as `VACUUM` has run |
| Partial | `(id) WHERE status = 'new'` | The few rows that you always ask for |
| On a calculation | `(lower(email))` | `WHERE lower(email) = 'asha@example.com'` |
| GIN | On JSON, lists, words | "Contains" |
| BRIN | On a huge log, sorted by time | A tiny index for a very large table |

**The database ignores your index when** the table is small, most rows match, the text starts with a wildcard (`LIKE '%pen'`), you calculate with the column, or its statistics are old.

### 4.2 Reading a plan

The table `big` has one million orders. The query wants the last five of one customer:

```sql
EXPLAIN (ANALYZE, BUFFERS)
SELECT id, day, cents FROM big WHERE customer_id = 4711 ORDER BY day DESC LIMIT 5;
```

`ANALYZE` **really runs the statement.** For an `UPDATE` or a `DELETE`, put `BEGIN` before it and `ROLLBACK` after it.

**Without an index.** Read a plan from the inside to the outside:

```text
Limit  (actual time=125.981..125.983 rows=5)
  ->  Sort  (actual time=125.979..125.980 rows=5)
        Sort Key: day DESC
        ->  Seq Scan on big  (actual time=13.692..125.935 rows=8)
              Filter: (customer_id = 4711)
              Rows Removed by Filter: 999992
              Buffers: shared hit=2868 read=2572
Execution Time: 126.009 ms
```

*Hit* came from the memory of the database, and *read* from outside. If you see `Gather` and `Parallel Seq Scan`, several processes share the work. `SET max_parallel_workers_per_gather = 0` shows you the simple plan.

**With the index from 4.1:**

```text
Limit  (actual time=0.011..0.016 rows=5)
  ->  Index Scan using big_customer_day on big  (actual time=0.010..0.014 rows=5)
        Index Cond: (customer_id = 4711)
        Buffers: shared hit=8
Execution Time: 0.027 ms
```

It read 5,440 pages to find 8 rows, and now it reads 8 pages. That's more than 4,000 times faster.

| You see | It means | Try |
| --- | --- | --- |
| `Seq Scan`, many rows removed | It reads everything for a few rows | An index |
| 10 rows expected, 100,000 came | The statistics are wrong, so the plan is too | `ANALYZE`, then look again |
| `Nested Loop` with many `loops` | The inner part runs once for each row | An index on the inner table |
| `external merge  Disk` | The sort didn't fit into memory | An index in that order, fewer columns, or more `work_mem` for this query |
| Fast plan, slow answer | Waiting for a lock, or sending too much | Section 5.4, or fewer rows |

**Three ways to join:** a *nested loop* is best for few rows with an index on the other side. A *hash join* is best for many rows. A *merge join* needs both sides sorted.

## 5. Transactions and locks

### 5.1 What each level still allows

| Level | Unsaved data | Another answer the second time | New rows appear | Write skew |
| --- | --- | --- | --- | --- |
| Read committed | No | Yes | Yes | Yes |
| Repeatable read | No | No | Not in PostgreSQL | Yes |
| Serialisable | No | No | No | No, but you must try again after an error |

At *repeatable read* and *serialisable*, the database may refuse a change with the error `40001`. Then start the whole transaction again.

**Write skew:** two doctors are on call. Each one checks "is somebody else there?", sees the other, and goes home. Now nobody is there. Only *serialisable* notices, or a lock on both rows.

### 5.2 Two people buy the last one

Both read "1 piece left", both write "0". One sale too many. Three good answers:

```sql
-- 1. One step. Best when it's possible. "UPDATE 0" means sold out
UPDATE stock SET pieces = pieces - 1 WHERE product_id = 5 AND pieces >= 1;

-- 2. Lock first, if you need to think in between. The others wait at FOR UPDATE
BEGIN;
SELECT pieces FROM stock WHERE product_id = 5 FOR UPDATE;
UPDATE stock SET pieces = pieces - 1 WHERE product_id = 5;
COMMIT;

-- 3. A version. Nobody waits, but "UPDATE 0" means someone was faster: read and try again
UPDATE stock SET pieces = 4, version = 8 WHERE product_id = 5 AND version = 7;
```

### 5.3 A list of jobs for many workers

```sql
UPDATE jobs SET status = 'running'
WHERE id = (SELECT id FROM jobs WHERE status = 'new'
            ORDER BY id LIMIT 1 FOR UPDATE SKIP LOCKED)
RETURNING id, payload;
```

Every worker gets another job, and nobody waits. If a worker can die, also store until when the job is his.

### 5.4 Deadlock

One transaction locks row 1 and wants row 2. Another one locks row 2 and wants row 1. The database stops one of them with an error.

- **Lock in the same order everywhere,** for example by id. Then the circle can't close.
- Keep transactions short, and never call another service inside one.
- Be ready to repeat the transaction that was stopped.

**Who is waiting for whom?**

```sql
SELECT pid, pg_blocking_pids(pid) AS waits_for, state, query
FROM pg_stat_activity
WHERE cardinality(pg_blocking_pids(pid)) > 0;
```

## 6. "What do you do when...?"

### 6.1 A query is slow

1. Take the real query with its real values, and see how often it runs. A query of 20 ms that runs a million times costs more than one of 10 seconds.
2. Run `EXPLAIN (ANALYZE, BUFFERS)`, and look for the first line that's much slower than the ones inside it.
3. Compare expected and real rows. Then use the table in 4.2.
4. Change one thing: an index, a filter, fewer columns. Measure again.
5. Check what the new index costs when you write.

### 6.2 It was fast yesterday

- The table grew, and the plan changed. Compare the plans.
- The statistics are old after a large import. Run `ANALYZE`.
- Something holds a lock, or a transaction has been open for hours.
- The same query is fast for most customers and slow for one with a million orders, but the database uses one plan for all of them (*parameter sniffing*). Ask for a new plan each time: `OPTION (RECOMPILE)` in SQL Server, `SET plan_cache_mode = force_custom_plan` in PostgreSQL.
- The cache is empty after a restart. It gets better by itself.

### 6.3 One page makes 500 queries

This is **N+1**: one query for the list, then one more for each row. Load the details for all rows together, with a join or with `WHERE order_id = ANY(...)`. Count the queries in a test, so it doesn't come back.

### 6.4 Page 5,000 takes forever

`OFFSET 100000` reads 100,000 rows and throws them away. Remember the last row you showed, and go on from there:

```sql
SELECT id, day, cents FROM big
WHERE (day, id) < (DATE '2025-06-01', 517042)  -- the last row of the page before
ORDER BY day DESC, id DESC
LIMIT 20;
```

It needs an index on `(day, id)`. The price: you can go to the next page, but you can't jump to page 317.

### 6.5 There are no free connections

Look for connections that are `idle in transaction`: the program forgot to finish. Then check the pool: 20 app servers with 50 connections each are 1,000, and that's too many for one database. Often 10 for each server are faster. A pooler such as PgBouncer sits in between.

### 6.6 Someone ran DELETE without WHERE

If the transaction is still open: `ROLLBACK`. If not: stop the program from writing, restore the backup to **another** server at the minute before, and copy the rows back. Afterwards: nobody changes data by hand without `BEGIN`, and people's accounts can only read.

### 6.7 Two hundred million old rows must go

Don't delete them in one step. Best is a table in **partitions**, one for each month: dropping a month takes no time, and a query with a date reads only the months it needs. The price: in PostgreSQL, each unique key must contain the date. Without partitions, delete 10,000 rows at a time.

### 6.8 The table grows, although rows go

PostgreSQL keeps old versions of a row until no open transaction can see them. Then `VACUUM` frees the room for new rows. One transaction that stays open for hours stops this for the whole database. Look for the oldest `xact_start` in `pg_stat_activity`, end that one, and set `idle_in_transaction_session_timeout`.

### 6.9 Everybody updates the same row

A counter of likes, for example. Each update waits for the one before. Split the counter into 20 rows, change one of them at random, and add them up when you read. Or count in Redis, and write the sum once a second.

## 7. Designing tables

| Topic | Rule |
| --- | --- |
| Money | Whole cents in an integer, or `NUMERIC`. Never `FLOAT` |
| Time | `TIMESTAMPTZ`. Store the moment, and change to the user's time zone when you show it |
| Ids | `BIGINT GENERATED ALWAYS AS IDENTITY`. Or UUIDv7 if several systems make ids: it's sorted by time, so the index stays fast |
| Rules | `NOT NULL`, `UNIQUE`, `CHECK` and foreign keys. The program forgets, and the database doesn't |
| Many to many | A table in between, such as `order_items` |
| Prices and addresses | Copy them into the order. The old invoice must not change |
| Deleted rows | If you only mark them, a `UNIQUE` index needs `WHERE deleted_at IS NULL` |

**Normal forms in one line each:** one value in each cell. Every column depends on the whole key. And on nothing but the key. You break this on purpose when a join is needed all the time, and then you must keep the copy right.

## 8. Practice: 18 questions

Write each one yourself first. Eight shorter ones are in the HLD guide, section 7.4. They're a good check a few weeks later. (There, `orders` has a column `cents`, so two of them don't run on this shop.) "Sold" means that the order isn't cancelled.

**1. How many customers have no order, one, two...?** Group twice:

```sql
SELECT orders, COUNT(*) AS customers
FROM (SELECT c.id, COUNT(o.id) AS orders
      FROM customers AS c LEFT JOIN orders AS o ON o.customer_id = c.id
      GROUP BY c.id) AS counted
GROUP BY orders
ORDER BY orders;
```

**2. Who earns more than the average of their department?**

```sql
SELECT name, dept, salary
FROM (SELECT *, AVG(salary) OVER (PARTITION BY dept) AS average FROM employees) AS e
WHERE salary > average;
```

**3. The two best products in each category,** by what they brought in:

```sql
SELECT category, name, revenue
FROM (SELECT p.category, p.name, SUM(i.quantity * i.cents) AS revenue,
             DENSE_RANK() OVER (PARTITION BY p.category
                                ORDER BY SUM(i.quantity * i.cents) DESC) AS place
      FROM order_items AS i
      JOIN products AS p ON p.id = i.product_id
      JOIN orders AS o ON o.id = i.order_id AND o.status <> 'cancelled'
      GROUP BY p.id, p.category, p.name) AS ranked
WHERE place <= 2
ORDER BY category, revenue DESC;
```

**4. Each category's share of everything sold.** A window function over a sum:

```sql
SELECT p.category,
       ROUND(100.0 * SUM(i.quantity * i.cents)
             / SUM(SUM(i.quantity * i.cents)) OVER (), 1) AS percent
FROM order_items AS i
JOIN products AS p ON p.id = i.product_id
JOIN orders AS o ON o.id = i.order_id AND o.status <> 'cancelled'
GROUP BY p.category;
```

**5. Sales by month, and the growth.** March has no sales but must appear, so start with a list of months:

```sql
WITH months AS (
    SELECT generate_series(DATE '2026-01-01', DATE '2026-04-01', INTERVAL '1 month')::date AS month
), sales AS (
    SELECT m.month, COALESCE(SUM(i.quantity * i.cents), 0) AS cents
    FROM months AS m
    LEFT JOIN orders AS o ON date_trunc('month', o.day) = m.month AND o.status <> 'cancelled'
    LEFT JOIN order_items AS i ON i.order_id = o.id
    GROUP BY m.month
)
SELECT month, cents,
       ROUND(100.0 * cents / NULLIF(LAG(cents) OVER (ORDER BY month), 0) - 100, 1) AS growth
FROM sales
ORDER BY month;
```

`NULLIF` turns a zero into `NULL`, so nothing is divided by zero.

**6. Sold in the last seven days, for each day with a sale:**

```sql
SELECT day, SUM(cents) OVER (ORDER BY day RANGE BETWEEN INTERVAL '6 days' PRECEDING
                                                    AND CURRENT ROW) AS seven_days
FROM (SELECT o.day, SUM(i.quantity * i.cents) AS cents
      FROM orders AS o JOIN order_items AS i ON i.order_id = o.id
      WHERE o.status <> 'cancelled'
      GROUP BY o.day) AS daily;
```

`RANGE` looks at the dates. `ROWS 6 PRECEDING` would count rows, and that's wrong when days are missing.

**7. Who has bought every office product?** Count what they bought, and compare with how many there are:

```sql
SELECT o.customer_id
FROM orders AS o
JOIN order_items AS i ON i.order_id = o.id
JOIN products AS p ON p.id = i.product_id AND p.category = 'Office'
WHERE o.status <> 'cancelled'
GROUP BY o.customer_id
HAVING COUNT(DISTINCT p.id) = (SELECT COUNT(*) FROM products WHERE category = 'Office');
```

**8. How many days until the second order?**

```sql
SELECT customer_id, next_day - day AS days
FROM (SELECT customer_id, day,
             LEAD(day)    OVER (PARTITION BY customer_id ORDER BY day, id) AS next_day,
             ROW_NUMBER() OVER (PARTITION BY customer_id ORDER BY day, id) AS number
      FROM orders
      WHERE status <> 'cancelled') AS steps
WHERE number = 1 AND next_day IS NOT NULL;
```

**9. Bought in January, but not in February:**

```sql
SELECT customer_id FROM orders
WHERE day >= '2026-01-01' AND day < '2026-02-01' AND status <> 'cancelled'
EXCEPT
SELECT customer_id FROM orders
WHERE day >= '2026-02-01' AND day < '2026-03-01' AND status <> 'cancelled';
```

**10. Which products are bought together most often?** `>` makes sure that each pair appears once:

```sql
SELECT a.product_id AS one, b.product_id AS other, COUNT(*) AS times
FROM order_items AS a
JOIN order_items AS b ON b.order_id = a.order_id AND b.product_id > a.product_id
JOIN orders AS o ON o.id = a.order_id AND o.status <> 'cancelled'
GROUP BY a.product_id, b.product_id
ORDER BY times DESC, one, other
LIMIT 3;
```

**11. The median salary in each department.** PostgreSQL has a function for it: `PERCENTILE_CONT(0.5) WITHIN GROUP (ORDER BY salary)`. Without it, take the one or two rows in the middle:

```sql
SELECT dept, AVG(salary) AS median
FROM (SELECT dept, salary,
             ROW_NUMBER() OVER (PARTITION BY dept ORDER BY salary) AS number,
             COUNT(*)     OVER (PARTITION BY dept) AS total
      FROM employees) AS sorted
WHERE number IN ((total + 1) / 2, (total + 2) / 2)
GROUP BY dept;
```

**12. Runs of days in a row.** The day minus its number stays the same within a run:

```sql
SELECT user_id, MIN(day) AS first_day, MAX(day) AS last_day, COUNT(*) AS days
FROM (SELECT user_id, day,
             day - ROW_NUMBER() OVER (PARTITION BY user_id ORDER BY day)::int AS run
      FROM (SELECT DISTINCT user_id, day FROM logins) AS d) AS marked
GROUP BY user_id, run
ORDER BY user_id, first_day;
```

**13. Visits.** A new visit starts after 30 quiet minutes. Mark each start with 1, then add up the marks:

```sql
SELECT user_id, visit, MIN(at) AS starts, COUNT(*) AS events
FROM (SELECT user_id, at, SUM(fresh) OVER (PARTITION BY user_id ORDER BY at) AS visit
      FROM (SELECT user_id, at,
                   CASE WHEN at - LAG(at) OVER (PARTITION BY user_id ORDER BY at)
                             <= INTERVAL '30 minutes' THEN 0 ELSE 1 END AS fresh
            FROM events) AS marked) AS numbered
GROUP BY user_id, visit
ORDER BY user_id, visit;
```

**14. How many people looked, then filled the cart, then paid?** In this order:

```sql
WITH looked AS (
    SELECT user_id, MIN(at) AS at FROM events WHERE name = 'view' GROUP BY user_id
), filled AS (
    SELECT e.user_id, MIN(e.at) AS at
    FROM events AS e JOIN looked AS l ON l.user_id = e.user_id AND e.at > l.at
    WHERE e.name = 'cart' GROUP BY e.user_id
), paid AS (
    SELECT DISTINCT e.user_id
    FROM events AS e JOIN filled AS f ON f.user_id = e.user_id AND e.at > f.at
    WHERE e.name = 'pay'
)
SELECT (SELECT COUNT(*) FROM looked) AS looked,
       (SELECT COUNT(*) FROM filled) AS filled,
       (SELECT COUNT(*) FROM paid) AS paid;
```

**15. Who came back?** For each month: how many customers bought for the first time, and how many of them bought again in the month after?

```sql
WITH firsts AS (
    SELECT customer_id, date_trunc('month', MIN(day)) AS month
    FROM orders WHERE status <> 'cancelled' GROUP BY customer_id
)
SELECT f.month::date AS month, COUNT(DISTINCT f.customer_id) AS customers,
       COUNT(DISTINCT o.customer_id) AS came_back
FROM firsts AS f
LEFT JOIN orders AS o ON o.customer_id = f.customer_id AND o.status <> 'cancelled'
                     AND date_trunc('month', o.day) = f.month + INTERVAL '1 month'
GROUP BY f.month
ORDER BY f.month;
```

**16. Bookings of the same room that overlap.** Two stretches overlap if each starts before the other ends:

```sql
SELECT a.id AS one, b.id AS other, a.room
FROM bookings AS a
JOIN bookings AS b ON b.room = a.room AND b.id > a.id
                  AND a.starts < b.ends AND b.starts < a.ends;
```

**17. The largest number of bookings at the same moment.** Add 1 at each start and take 1 away at each end:

```sql
SELECT MAX(busy) AS most
FROM (SELECT SUM(change) OVER (ORDER BY at, change ROWS UNBOUNDED PRECEDING) AS busy
      FROM (SELECT starts AS at, 1 AS change FROM bookings
            UNION ALL
            SELECT ends, -1 FROM bookings) AS changes) AS running;
```

Sorting by `change` as well lets a room become free before the next booking starts.

**18. Everyone below Jonas, with the way down to them:**

```sql
WITH RECURSIVE team AS (
    SELECT id, name AS path, 0 AS level FROM employees WHERE name = 'Jonas'
    UNION ALL
    SELECT e.id, t.path || ' > ' || e.name, t.level + 1
    FROM employees AS e JOIN team AS t ON e.manager_id = t.id
)
SELECT level, path FROM team WHERE level > 0 ORDER BY path;
```

## 9. The same thing in other databases

| Task | PostgreSQL | MySQL | SQL Server | Oracle |
| --- | --- | --- | --- | --- |
| First 10 rows | `LIMIT 10` | `LIMIT 10` | `TOP 10` | `FETCH FIRST 10 ROWS ONLY` |
| Join two texts | `a \|\| b` | `CONCAT(a, b)` | `a + b` | `a \|\| b` |
| A week ago | `CURRENT_DATE - 7` | `CURDATE() - INTERVAL 7 DAY` | `DATEADD(day, -7, GETDATE())` | `SYSDATE - 7` |
| Days between | `b - a` | `DATEDIFF(b, a)` | `DATEDIFF(day, a, b)` | `b - a` |
| Insert or update | `ON CONFLICT` | `ON DUPLICATE KEY UPDATE` | `MERGE` | `MERGE` |
| Take a free job | `SKIP LOCKED` | `SKIP LOCKED` | `READPAST, UPDLOCK` | `SKIP LOCKED` |
| Real plan | `EXPLAIN ANALYZE` | `EXPLAIN ANALYZE` | `SET STATISTICS XML ON` | `DBMS_XPLAN` |
| Normal isolation | Read committed | Repeatable read | Read committed | Read committed |

**Two surprises:** in Oracle, an empty text is the same as `NULL`. In SQL Server, readers wait for writers unless `READ_COMMITTED_SNAPSHOT` is on. In Azure SQL, it's on from the start.

## 10. Questions they ask

| They ask | Short answer |
| --- | --- |
| `WHERE` or `HAVING`? | Filters rows before grouping, or groups afterwards |
| `UNION` or `UNION ALL`? | The first removes repeats, which takes time. `ALL` if there can't be any |
| `DELETE`, `TRUNCATE`, `DROP`? | Some rows. All rows at once. The whole table |
| Primary key or unique key? | One for each table, and never `NULL`. As many as you like, and `NULL` is allowed |
| Clustered index? | The table itself in this order, so only one. In MySQL, the primary key |
| `EXISTS` or `IN`? | Usually the same plan. With `NOT`, only `NOT EXISTS` is safe with `NULL` |
| View or materialised view? | A saved query, or a saved result that you must refresh |
| Why not an index on every column? | Every write must update all of them, and they fill the memory |
| Why don't readers wait for writers? | Old versions of a row stay until nobody needs them (**MVCC**) |
| Why does MySQL lock more than my rows? | At its normal level, it also locks the gaps next to them (*gap locks*), so that no new row can appear. *Read committed* or a better index helps |
| What is a correlated subquery? | It uses a value from the outer row, so it may run once for each row |
| Partitions or shards? | One server with a table in pieces, or the pieces on several servers |
| Stored procedures? | Close to the data and fast. But hard to test, to version and to scale |
| How do you stop SQL injection? | Parameters. Never build a query by joining texts |
| SQL or NoSQL? | Transactions, joins, new questions. Or known queries on many servers |
| How do you test a migration? | On a copy with real size: how long, which locks, and how to go back |
