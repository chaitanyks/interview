-- A small shop to practise on. PostgreSQL:  psql -f shop.sql
DROP TABLE IF EXISTS order_items, orders, stock, jobs, products, customers, employees, logins, events, bookings;

CREATE TABLE customers (
    id      INTEGER PRIMARY KEY,
    name    TEXT NOT NULL,
    email   TEXT UNIQUE,
    city    TEXT,
    joined  DATE NOT NULL
);
CREATE TABLE products (
    id        INTEGER PRIMARY KEY,
    name      TEXT NOT NULL,
    category  TEXT NOT NULL,
    cents     INTEGER NOT NULL CHECK (cents >= 0)
);
CREATE TABLE orders (
    id           INTEGER PRIMARY KEY,
    customer_id  INTEGER NOT NULL REFERENCES customers (id),
    day          DATE NOT NULL,
    status       TEXT NOT NULL CHECK (status IN ('new', 'paid', 'sent', 'cancelled'))
);
CREATE TABLE order_items (
    order_id    INTEGER NOT NULL REFERENCES orders (id),
    product_id  INTEGER NOT NULL REFERENCES products (id),
    quantity    INTEGER NOT NULL CHECK (quantity > 0),
    cents       INTEGER NOT NULL,              -- the price on that day
    PRIMARY KEY (order_id, product_id)
);
CREATE TABLE stock (
    product_id  INTEGER PRIMARY KEY REFERENCES products (id),
    pieces      INTEGER NOT NULL CHECK (pieces >= 0),
    version     INTEGER NOT NULL DEFAULT 1
);
CREATE TABLE jobs (
    id       INTEGER PRIMARY KEY,
    payload  TEXT NOT NULL,
    status   TEXT NOT NULL DEFAULT 'new'
);
CREATE TABLE employees (
    id          INTEGER PRIMARY KEY,
    name        TEXT NOT NULL,
    dept        TEXT NOT NULL,
    salary      INTEGER NOT NULL,
    manager_id  INTEGER REFERENCES employees (id)
);
CREATE TABLE logins   (user_id INTEGER NOT NULL, day DATE NOT NULL);
CREATE TABLE events   (user_id INTEGER NOT NULL, at TIMESTAMP NOT NULL, name TEXT NOT NULL);
CREATE TABLE bookings (id INTEGER PRIMARY KEY, room TEXT NOT NULL, starts TIMESTAMP NOT NULL, ends TIMESTAMP NOT NULL);

INSERT INTO customers VALUES
    (1, 'Asha',  'asha@example.com',  'Pune',      '2026-01-05'),
    (2, 'Bilal', 'bilal@example.com', 'Hyderabad', '2026-01-09'),
    (3, 'Chen',  NULL,                'Hyderabad', '2026-02-02'),
    (4, 'Divya', 'divya@example.com', 'Delhi',     '2026-02-20'),
    (5, 'Emil',  NULL,                NULL,        '2026-03-01'),
    (6, 'Farah', 'farah@example.com', 'Pune',      '2026-03-15');
INSERT INTO products VALUES
    (1, 'Pen',      'Office', 200),
    (2, 'Notebook', 'Office', 1500),
    (3, 'Stapler',  'Office', 2500),
    (4, 'Lamp',     'Home',   9900),
    (5, 'Chair',    'Home',   45000),
    (6, 'Mug',      'Home',   1200);
INSERT INTO orders VALUES
    (101, 1, '2026-01-10', 'sent'),
    (102, 2, '2026-01-12', 'sent'),
    (103, 1, '2026-01-25', 'sent'),
    (104, 3, '2026-02-03', 'paid'),
    (105, 1, '2026-02-14', 'sent'),
    (106, 2, '2026-02-15', 'cancelled'),
    (107, 4, '2026-02-21', 'paid'),
    (108, 4, '2026-02-28', 'sent'),
    (109, 3, '2026-04-02', 'paid'),
    (110, 6, '2026-04-05', 'new'),
    (111, 1, '2026-04-05', 'paid'),
    (112, 6, '2026-04-09', 'paid');
INSERT INTO order_items VALUES
    (101, 1, 10, 200),  (101, 2, 2, 1500),
    (102, 4, 1, 9900),
    (103, 3, 1, 2400),  (103, 1, 5, 200),
    (104, 5, 1, 45000), (104, 6, 2, 1200),
    (105, 2, 1, 1500),
    (106, 5, 2, 45000),
    (107, 6, 4, 1200),  (107, 4, 1, 9500),
    (108, 1, 20, 180),  (108, 2, 5, 1400), (108, 3, 2, 2500),
    (109, 4, 2, 9900),
    (110, 6, 1, 1200),
    (111, 2, 3, 1500),  (111, 1, 3, 200),
    (112, 5, 1, 45000), (112, 6, 1, 1200);
INSERT INTO employees VALUES
    (1, 'Indira', 'Board', 900, NULL),
    (2, 'Jonas',  'Tech',  600, 1),
    (3, 'Kavya',  'Tech',  650, 2),
    (4, 'Liam',   'Tech',  400, 2),
    (5, 'Meera',  'Sales', 500, 1),
    (6, 'Noor',   'Sales', 300, 5),
    (7, 'Omar',   'Sales', 300, 5),
    (8, 'Priya',  'Tech',  400, 3);
INSERT INTO logins VALUES
    (1, '2026-03-30'), (1, '2026-03-31'), (1, '2026-04-01'), (1, '2026-04-01'), (1, '2026-04-03'),
    (2, '2026-04-01'), (2, '2026-04-02'),
    (3, '2026-04-05');
INSERT INTO events VALUES
    (1, '2026-04-01 09:00', 'view'), (1, '2026-04-01 09:05', 'cart'), (1, '2026-04-01 09:06', 'pay'),
    (1, '2026-04-01 12:00', 'view'),
    (2, '2026-04-01 10:00', 'view'), (2, '2026-04-01 10:29', 'view'), (2, '2026-04-01 10:58', 'cart'),
    (3, '2026-04-02 08:00', 'pay'),  (3, '2026-04-02 08:10', 'view'), (3, '2026-04-02 08:20', 'cart'),
    (4, '2026-04-02 23:50', 'view'), (4, '2026-04-03 00:10', 'view'), (4, '2026-04-03 00:40', 'view');
INSERT INTO bookings VALUES
    (1, 'A', '2026-04-01 09:00', '2026-04-01 10:00'),
    (2, 'A', '2026-04-01 10:00', '2026-04-01 11:00'),
    (3, 'A', '2026-04-01 10:30', '2026-04-01 12:00'),
    (4, 'B', '2026-04-01 09:30', '2026-04-01 10:45'),
    (5, 'C', '2026-04-01 10:40', '2026-04-01 11:30');
INSERT INTO stock (product_id, pieces, version) VALUES (1, 100, 1), (2, 40, 1), (3, 12, 1), (4, 8, 1), (5, 5, 7), (6, 25, 1);
INSERT INTO jobs (id, payload) VALUES (1, 'send invoice 101'), (2, 'send invoice 102'), (3, 'resize picture 7');

-- One million orders for part 4 of the guide, the same ones on every computer. This takes a few seconds
DROP TABLE IF EXISTS big;
SELECT setseed(0.25);
CREATE TABLE big AS
SELECT i AS id, 1 + (random() * 119999)::int AS customer_id, DATE '2024-01-01' + i / 1000 AS day,
       (random() * 90000)::int AS cents
FROM generate_series(1, 1000000) AS i;
ANALYZE big;
