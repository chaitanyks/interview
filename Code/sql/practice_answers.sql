-- The 18 practice questions of the SQL guide. Load shop.sql first. Try each one yourself before you look.

-- 1. How many customers have no order, one, two...? Group twice:
SELECT orders, COUNT(*) AS customers
FROM (SELECT c.id, COUNT(o.id) AS orders
      FROM customers AS c LEFT JOIN orders AS o ON o.customer_id = c.id
      GROUP BY c.id) AS counted
GROUP BY orders
ORDER BY orders;

-- 2. Who earns more than the average of their department?
SELECT name, dept, salary
FROM (SELECT *, AVG(salary) OVER (PARTITION BY dept) AS average FROM employees) AS e
WHERE salary > average;

-- 3. The two best products in each category, by what they brought in:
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

-- 4. Each category's share of everything sold. A window function over a sum:
SELECT p.category,
       ROUND(100.0 * SUM(i.quantity * i.cents)
             / SUM(SUM(i.quantity * i.cents)) OVER (), 1) AS percent
FROM order_items AS i
JOIN products AS p ON p.id = i.product_id
JOIN orders AS o ON o.id = i.order_id AND o.status <> 'cancelled'
GROUP BY p.category;

-- 5. Sales by month, and the growth. March has no sales but must appear, so start with a list of months:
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

-- 6. Sold in the last seven days, for each day with a sale:
SELECT day, SUM(cents) OVER (ORDER BY day RANGE BETWEEN INTERVAL '6 days' PRECEDING
                                                    AND CURRENT ROW) AS seven_days
FROM (SELECT o.day, SUM(i.quantity * i.cents) AS cents
      FROM orders AS o JOIN order_items AS i ON i.order_id = o.id
      WHERE o.status <> 'cancelled'
      GROUP BY o.day) AS daily;

-- 7. Who has bought every office product? Count what they bought, and compare with how many there are:
SELECT o.customer_id
FROM orders AS o
JOIN order_items AS i ON i.order_id = o.id
JOIN products AS p ON p.id = i.product_id AND p.category = 'Office'
WHERE o.status <> 'cancelled'
GROUP BY o.customer_id
HAVING COUNT(DISTINCT p.id) = (SELECT COUNT(*) FROM products WHERE category = 'Office');

-- 8. How many days until the second order?
SELECT customer_id, next_day - day AS days
FROM (SELECT customer_id, day,
             LEAD(day)    OVER (PARTITION BY customer_id ORDER BY day, id) AS next_day,
             ROW_NUMBER() OVER (PARTITION BY customer_id ORDER BY day, id) AS number
      FROM orders
      WHERE status <> 'cancelled') AS steps
WHERE number = 1 AND next_day IS NOT NULL;

-- 9. Bought in January, but not in February:
SELECT customer_id FROM orders
WHERE day >= '2026-01-01' AND day < '2026-02-01' AND status <> 'cancelled'
EXCEPT
SELECT customer_id FROM orders
WHERE day >= '2026-02-01' AND day < '2026-03-01' AND status <> 'cancelled';

-- 10. Which products are bought together most often? > makes sure that each pair appears once:
SELECT a.product_id AS one, b.product_id AS other, COUNT(*) AS times
FROM order_items AS a
JOIN order_items AS b ON b.order_id = a.order_id AND b.product_id > a.product_id
JOIN orders AS o ON o.id = a.order_id AND o.status <> 'cancelled'
GROUP BY a.product_id, b.product_id
ORDER BY times DESC, one, other
LIMIT 3;

-- 11. The median salary in each department. PostgreSQL has a function for it: PERCENTILE_CONT(0.5) WITHIN GROUP (ORDER BY salary). Without it, take the one or two rows in the middle:
SELECT dept, AVG(salary) AS median
FROM (SELECT dept, salary,
             ROW_NUMBER() OVER (PARTITION BY dept ORDER BY salary) AS number,
             COUNT(*)     OVER (PARTITION BY dept) AS total
      FROM employees) AS sorted
WHERE number IN ((total + 1) / 2, (total + 2) / 2)
GROUP BY dept;

-- 12. Runs of days in a row. The day minus its number stays the same within a run:
SELECT user_id, MIN(day) AS first_day, MAX(day) AS last_day, COUNT(*) AS days
FROM (SELECT user_id, day,
             day - ROW_NUMBER() OVER (PARTITION BY user_id ORDER BY day)::int AS run
      FROM (SELECT DISTINCT user_id, day FROM logins) AS d) AS marked
GROUP BY user_id, run
ORDER BY user_id, first_day;

-- 13. Visits. A new visit starts after 30 quiet minutes. Mark each start with 1, then add up the marks:
SELECT user_id, visit, MIN(at) AS starts, COUNT(*) AS events
FROM (SELECT user_id, at, SUM(fresh) OVER (PARTITION BY user_id ORDER BY at) AS visit
      FROM (SELECT user_id, at,
                   CASE WHEN at - LAG(at) OVER (PARTITION BY user_id ORDER BY at)
                             <= INTERVAL '30 minutes' THEN 0 ELSE 1 END AS fresh
            FROM events) AS marked) AS numbered
GROUP BY user_id, visit
ORDER BY user_id, visit;

-- 14. How many people looked, then filled the cart, then paid? In this order:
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

-- 15. Who came back? For each month: how many customers bought for the first time, and how many of them bought again in the month after?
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

-- 16. Bookings of the same room that overlap. Two stretches overlap if each starts before the other ends:
SELECT a.id AS one, b.id AS other, a.room
FROM bookings AS a
JOIN bookings AS b ON b.room = a.room AND b.id > a.id
                  AND a.starts < b.ends AND b.starts < a.ends;

-- 17. The largest number of bookings at the same moment. Add 1 at each start and take 1 away at each end:
SELECT MAX(busy) AS most
FROM (SELECT SUM(change) OVER (ORDER BY at, change ROWS UNBOUNDED PRECEDING) AS busy
      FROM (SELECT starts AS at, 1 AS change FROM bookings
            UNION ALL
            SELECT ends, -1 FROM bookings) AS changes) AS running;

-- 18. Everyone below Jonas, with the way down to them:
WITH RECURSIVE team AS (
    SELECT id, name AS path, 0 AS level FROM employees WHERE name = 'Jonas'
    UNION ALL
    SELECT e.id, t.path || ' > ' || e.name, t.level + 1
    FROM employees AS e JOIN team AS t ON e.manager_id = t.id
)
SELECT level, path FROM team WHERE level > 0 ORDER BY path;
