# Java Collections cheat sheet

> Java 17 unless marked. n = number of elements.

**Contents**

- [Complexity](#complexity)
- [Queue methods](#queue-methods)
- [Nearest key](#nearest-key)
- [Sort and search](#sort-and-search)
- [Which collection?](#which-collection)
- [From C++ to Java](#from-c-to-java)
- [Complexity to aim for (about one second)](#complexity-to-aim-for-about-one-second)
- [Traps](#traps)
- [Newer Java](#newer-java)
- [Thread-safe versions](#thread-safe-versions)
- [Code to know by heart](#code-to-know-by-heart)
  - [Heaps](#heaps)
  - [Sort](#sort)
  - [First index with a[i] >= x](#first-index-with-ai--x)
  - [Counting and grouping](#counting-and-grouping)
  - [TreeSet and TreeMap](#treeset-and-treemap)
  - [Multiset from a TreeMap](#multiset-from-a-treemap)
  - [Strings](#strings)
  - [Arrays and lists](#arrays-and-lists)
  - [A key with several parts](#a-key-with-several-parts)
  - [BFS, level by level](#bfs-level-by-level)
  - [Dijkstra](#dijkstra)
  - [Next greater element (monotonic stack)](#next-greater-element-monotonic-stack)
  - [Window maximum (monotonic deque)](#window-maximum-monotonic-deque)
  - [Longest valid window](#longest-valid-window)
  - [Count subarrays that sum to k](#count-subarrays-that-sum-to-k)
  - [Maximum overlap (sweep line)](#maximum-overlap-sweep-line)
  - [LRU cache](#lru-cache)
  - [Fast input](#fast-input)

## Complexity

| Class | Find | Add | Remove | Built on |
| --- | --- | --- | --- | --- |
| `ArrayList` | O(n) | O(1)\* at end, else O(n) | O(1) at end, else O(n) | Resizable array |
| `ArrayDeque` | Ends O(1) | O(1)\* at ends | O(1) at ends | Circular array |
| `LinkedList` | O(n) | O(1) at ends | O(1) at ends | Linked nodes |
| `PriorityQueue` | Top O(1) | O(log n) | Top O(log n), else O(n) | Binary heap |
| `HashMap`, `HashSet` | O(1) | O(1)\* | O(1) | Hash table |
| `LinkedHashMap` | O(1) | O(1)\* | O(1) | Hash table plus list |
| `TreeMap`, `TreeSet` | O(log n) | O(log n) | O(log n) | Red-black tree |

\* amortized. `ArrayList.get(i)` is O(1). If `HashMap` keys collide, it is still O(log n) when they are `Comparable`, because crowded buckets become trees.

## Queue methods

| Queue action | Throws on failure | Returns null or false |
| --- | --- | --- |
| Add | `add(x)` | `offer(x)` |
| Take | `remove()` | `poll()` |
| Look | `element()` | `peek()` |

For a stack, use `ArrayDeque` with `push`, `pop` and `peek`.

## Nearest key

| Find | In a `TreeSet` | In a `TreeMap` |
| --- | --- | --- |
| Last <= x | `floor(x)` | `floorKey(x)` |
| Last < x | `lower(x)` | `lowerKey(x)` |
| First >= x | `ceiling(x)` | `ceilingKey(x)` |
| First > x | `higher(x)` | `higherKey(x)` |

All of these return null when there is no such key.

## Sort and search

| Method | Time | Remember |
| --- | --- | --- |
| `Arrays.sort(int[])` | O(n log n) | Takes no comparator |
| `list.sort(cmp)` | O(n log n) | Stable, O(n) extra space |
| `Arrays.binarySearch` | O(log n) | Negative if missing |

## Which collection?

| When you see | Reach for |
| --- | --- |
| Letter counts | `int[26]` |
| Longest or shortest window | Two pointers plus counts |
| Window max or min | `ArrayDeque` of indices |
| Window median, or min and max | `TreeMap` of counts |
| Subarray sum equals k | `HashMap` of prefix sums |
| Next greater or smaller | `ArrayDeque` as a stack |
| K largest | `PriorityQueue` kept at size K |
| Merge K sorted lists | `PriorityQueue` of the K heads |
| Running median | Two `PriorityQueue`s |
| Shortest path, unweighted | `ArrayDeque` (BFS) |
| Shortest path, weights 0 or 1 | `ArrayDeque`, both ends |
| Shortest path, weights >= 0 | `PriorityQueue` (Dijkstra) |
| Tasks with dependencies | `ArrayDeque` plus in-degrees |
| Book intervals | `TreeMap` from start to end |
| Maximum overlap | `TreeMap` of +1 and -1 events |
| Nearest value, floor, ceiling | `TreeSet` or `TreeMap` |
| LRU cache | `LinkedHashMap`, access order |
| Smallest value that works | Binary search on the answer |

## From C++ to Java

| C++ | Java |
| --- | --- |
| `vector<int>` | `int[]` or `ArrayList<Integer>` |
| `stack`, `queue`, `deque` | `ArrayDeque` |
| `priority_queue`, max first | `PriorityQueue`, min first |
| `unordered_map`, `unordered_set` | `HashMap`, `HashSet` |
| `map`, `set` | `TreeMap`, `TreeSet` |
| `multiset` | `TreeMap` from value to count |
| `pair<int, int>` | `int[]` or a `record` |
| `s.lower_bound(x)` on a `set` | `s.ceiling(x)` |
| `string` you want to change | `StringBuilder` |
| `next_permutation`, `nth_element` | Nothing built in |

## Complexity to aim for (about one second)

| n up to | Aim for | Typical tools |
| --- | --- | --- |
| 20 | O(2^n) | Backtracking, bitmask DP |
| 400 | O(n³) | Interval DP, Floyd-Warshall |
| 5,000 | O(n²) | Two-dimensional DP |
| 1 million | O(n log n) | Sorting, heap, `TreeMap` |
| More | O(n) or O(log n) | Two pointers, counting, maths |

## Traps

- `==` on two `Integer`s compares objects. It only looks right from -128 to 127. Use `equals`.
- Compare strings with `equals` too, never `==`.
- `PriorityQueue` gives the smallest first, and looping over it isn't in sorted order.
- `(a, b) -> a - b` can overflow. Use `Integer.compare(a, b)`.
- `list.remove(3)` removes index 3. For the value, use `list.remove(Integer.valueOf(3))`.
- `int n = map.get(k)` throws if `k` is missing. Use `getOrDefault`.
- An `int[]` key never matches an equal array. Use a `record` or `List.of(r, c)`.
- Changing a key that is already in a `HashMap` loses the entry.
- A `TreeSet` comparator also decides equality, so ties are dropped. Add an id.
- Removing inside a for-each loop can throw. Use `removeIf`.
- `s += c` in a loop is O(n²). Use `StringBuilder`.
- `substring(i, j)` takes an end index, and copies.
- `split` takes a regex and drops empty parts at the end. Try `split("\\.")` and `split(",", -1)`. An empty text gives one empty word, not none.
- `List.of` and `toList()` can't be changed. `Arrays.asList` can't grow.
- `int` overflow is silent. Make sums and products `long`.
- `1 << 40` is 256, as shifts wrap at 32. Write `1L << 40`.
- `-7 % 3` is -1. Use `Math.floorMod` to get 2.
- `ArrayDeque` and `PriorityQueue` reject null.
- Avoid `Stack` and `LinkedList`. `ArrayDeque` is faster.

## Newer Java

| Newer Java | Since | Instead of |
| --- | --- | --- |
| `record P(int x, int y) {}` | 16 | `equals`, `hashCode` by hand |
| `stream.toList()` | 16 | `collect(...)` |
| `list.getLast()` | 21 | `list.get(list.size() - 1)` |
| `list.reversed()` | 21 | Copy, then reverse. It's a view: later changes show in it |
| `Math.clamp(x, lo, hi)` | 21 | `Math.min` and `Math.max` |

## Thread-safe versions

| Instead of | Use |
| --- | --- |
| `HashMap` | `ConcurrentHashMap` |
| `TreeMap` | `ConcurrentSkipListMap` |
| `ArrayList`, mostly read | `CopyOnWriteArrayList` |
| `ArrayDeque` | `LinkedBlockingDeque` |
| `PriorityQueue` | `PriorityBlockingQueue` |

## Code to know by heart

### Heaps

```java
Queue<Integer> minHeap = new PriorityQueue<>();
Queue<Integer> maxHeap =
    new PriorityQueue<>(Comparator.reverseOrder());
Queue<int[]> byCost = new PriorityQueue<>(
    (a, b) -> Integer.compare(a[1], b[1])); // least cost
Queue<Integer> built = new PriorityQueue<>(list); // O(n)
```

### Sort

```java
Arrays.sort(a);                       // int[], ascending
Arrays.sort(pairs, (x, y) -> Integer.compare(x[0], y[0]));
list.sort(Comparator.reverseOrder()); // descending
staff.sort(Comparator.comparingInt(Emp::level)
    .thenComparing(Emp::pay, Comparator.reverseOrder())
    .thenComparing(Emp::name));
```

### First index with a[i] >= x

```java
int lo = 0, hi = a.length;
while (lo < hi) {
    int mid = (lo + hi) >>> 1;        // safe from overflow
    if (a[mid] >= x) hi = mid;        // or: works(mid)
    else lo = mid + 1;
}                                     // a.length means none
```

### Counting and grouping

```java
counts.merge(x, 1, Integer::sum);     // add one
int seen = counts.getOrDefault(x, 0);
groups.computeIfAbsent(key, k -> new ArrayList<>()).add(x);
for (var e : counts.entrySet())
    total += (long) e.getKey() * e.getValue();
counts.entrySet().removeIf(e -> e.getValue() == 0);
```

### TreeSet and TreeMap

```java
Integer below = set.floor(x);         // last <= x, or null
Integer above = set.ceiling(x);       // first >= x, or null
var entry = map.floorEntry(x);        // null if none
var small = map.headMap(x);  // a view. size() is O(n)!
var large = map.tailMap(x);           // keys >= x
var least = map.pollFirstEntry();     // removes it
```

### Multiset from a TreeMap

```java
bag.merge(x, 1, Integer::sum);        // add one copy
bag.computeIfPresent(x,               // remove one copy
    (k, c) -> c == 1 ? null : c - 1);
int spread = bag.lastKey() - bag.firstKey();
```

### Strings

```java
StringBuilder sb = new StringBuilder();
sb.append(s.charAt(0)).append(42).reverse();
sb.setLength(sb.length() - 1);        // drop the last char
char[] cs = s.toCharArray();
Arrays.sort(cs);
String key = new String(cs);          // anagram key
String part = s.substring(i, j);      // [i, j), a copy
int digit = c - '0';
String[] words = line.trim().split("\\s+");
String joined = String.join(",", words);
```

### Arrays and lists

```java
Arrays.fill(dist, Integer.MAX_VALUE);
int[] part = Arrays.copyOfRange(a, i, j); // [i, j)
int max = Arrays.stream(a).max().getAsInt();
long sum = Arrays.stream(a).asLongStream().sum();
List<Integer> list = new ArrayList<>(List.of(3, 1, 2));
int[] back = list.stream().mapToInt(x -> x).toArray();
Collections.swap(list, 0, 2);
```

### A key with several parts

```java
record Cell(int row, int col) {}      // equals and hashCode
Set<Cell> visited = new HashSet<>();
visited.add(new Cell(0, 1));
```

### BFS, level by level

```java
Queue<Integer> q = new ArrayDeque<>();
q.add(src);
dist[src] = 0;                        // others are -1
for (int level = 1; !q.isEmpty(); level++) {
    for (int left = q.size(); left > 0; left--) {
        for (int v : adj.get(q.remove())) {
            if (dist[v] != -1) continue;
            dist[v] = level;          // mark on push
            q.add(v);
        }
    }
}
```

### Dijkstra

```java
Queue<long[]> pq = new PriorityQueue<>(
    (a, b) -> Long.compare(a[0], b[0]));
dist[src] = 0;            // long[], others Long.MAX_VALUE
pq.add(new long[]{0, src});           // {distance, node}
while (!pq.isEmpty()) {
    long[] top = pq.remove();
    int u = (int) top[1];
    if (top[0] > dist[u]) continue;   // stale entry
    for (int[] e : adj.get(u)) {      // {neighbour, weight}
        long d = top[0] + e[1];
        if (d >= dist[e[0]]) continue;
        dist[e[0]] = d;
        pq.add(new long[]{d, e[0]});
    }
}
```

### Next greater element (monotonic stack)

```java
Deque<Integer> st = new ArrayDeque<>();   // indices
for (int i = 0; i < n; i++) {
    while (!st.isEmpty() && a[st.peek()] < a[i])
        nextGreater[st.pop()] = i;
    st.push(i);
}
```

### Window maximum (monotonic deque)

```java
Deque<Integer> dq = new ArrayDeque<>();   // indices
for (int i = 0; i < n; i++) {
    while (!dq.isEmpty() && a[dq.peekLast()] <= a[i])
        dq.pollLast();
    dq.addLast(i);
    if (dq.peekFirst() == i - k) dq.pollFirst();
    if (i >= k - 1) out[i - k + 1] = a[dq.peekFirst()];
}
```

### Longest valid window

```java
// add, drop and valid depend on the problem.
for (int l = 0, r = 0; r < n; r++) {
    add(a[r]);
    while (!valid()) drop(a[l++]);
    best = Math.max(best, r - l + 1);
}
```

### Count subarrays that sum to k

```java
Map<Long, Integer> seen = new HashMap<>();
seen.put(0L, 1);                      // the empty prefix
long sum = 0;
for (int x : a) {
    sum += x;
    count += seen.getOrDefault(sum - k, 0);
    seen.merge(sum, 1, Integer::sum);
}
```

### Maximum overlap (sweep line)

```java
TreeMap<Integer, Integer> events = new TreeMap<>();
for (int[] iv : intervals) {          // [start, end)
    events.merge(iv[0], 1, Integer::sum);
    events.merge(iv[1], -1, Integer::sum);
}
for (int delta : events.values())
    peak = Math.max(peak, open += delta);
```

### LRU cache

```java
class Lru<K, V> extends LinkedHashMap<K, V> {
    final int capacity;
    Lru(int capacity) {
        super(16, 0.75f, true);       // true: access order
        this.capacity = capacity;
    }
    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> e) {
        return size() > capacity;
    }
}
// Not safe for threads. Even get changes the order.
```

### Fast input

```java
var in = new StreamTokenizer(new BufferedReader(
    new InputStreamReader(System.in)));
in.nextToken();
int n = (int) in.nval;                // exact up to 2^53
int[] a = new int[n];                 // n may be 0
for (int i = 0; i < n; i++) {
    in.nextToken();
    a[i] = (int) in.nval;
}
```
