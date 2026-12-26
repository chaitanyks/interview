# C++ STL cheat sheet

> C++17 unless marked. n = number of elements.

**Contents**

- [Complexity](#complexity)
- [What becomes invalid](#what-becomes-invalid)
- [Complexity to aim for (about one second)](#complexity-to-aim-for-about-one-second)
- [Which container?](#which-container)
- [Algorithms](#algorithms)
- [Traps](#traps)
- [C++20 shortcuts](#c20-shortcuts)
- [Code to know by heart](#code-to-know-by-heart)
  - [Heaps](#heaps)
  - [Sort and select](#sort-and-select)
  - [Search a sorted vector](#search-a-sorted-vector)
  - [Smallest value that works](#smallest-value-that-works)
  - [Remove elements](#remove-elements)
  - [Sets and maps](#sets-and-maps)
  - [Fast input](#fast-input)
  - [Hash a pair](#hash-a-pair)
  - [Strings](#strings)
  - [Handy one-liners](#handy-one-liners)
  - [BFS, level by level](#bfs-level-by-level)
  - [Dijkstra](#dijkstra)
  - [Next greater element (monotonic stack)](#next-greater-element-monotonic-stack)
  - [Window maximum (monotonic deque)](#window-maximum-monotonic-deque)
  - [Longest valid window](#longest-valid-window)
  - [Count subarrays that sum to k](#count-subarrays-that-sum-to-k)
  - [Maximum overlap (sweep line)](#maximum-overlap-sweep-line)
  - [LRU cache core](#lru-cache-core)

## Complexity

| Container | Find | Insert | Erase | Built on |
| --- | --- | --- | --- | --- |
| `vector`, `string` | O(n) | O(1)\* at back, else O(n) | O(1) at back, else O(n) | Dynamic array |
| `array` | O(n) | – | – | Fixed array |
| `deque` | O(n) | O(1)\* at ends, else O(n) | O(1) at ends, else O(n) | Fixed-size chunks |
| `list` | O(n) | O(1) at iterator | O(1) at iterator | Doubly linked list |
| `stack`, `queue` | – | O(1)\* | O(1) | `deque` |
| `priority_queue` | Top O(1) | O(log n) | Top O(log n) | Binary heap |
| `set`, `map` and multi versions | O(log n) | O(log n) | O(log n) | Red-black tree |
| `unordered_*` | O(1) | O(1)\* | O(1) | Hash table |

\* amortized. Unordered containers are O(n) in the worst case. Indexing is O(1) for `vector`, `string`, `array`, `deque` and `bitset`.

## What becomes invalid

| Container | After an insert | After an erase |
| --- | --- | --- |
| `vector`, `string` | All if it reallocates, else from the insertion point on | From the erased element on |
| `deque`, ends | All iterators; references stay valid | Only the erased element |
| `deque`, middle | Everything | Everything |
| `list`, `set`, `map` and multi versions | Nothing | Only the erased element |
| `unordered_*` | All iterators if it rehashes; references stay valid | Only the erased element |

## Complexity to aim for (about one second)

| n up to | Aim for | Typical tools |
| --- | --- | --- |
| 20 | O(2^n) | Backtracking, bitmask DP |
| 400 | O(n³) | Interval DP, Floyd-Warshall |
| 5,000 | O(n²) | Two-dimensional DP |
| 1 million | O(n log n) | `sort`, heap, `set`, binary search |
| More | O(n) or O(log n) | Two pointers, counting, maths |

## Which container?

| When you see | Reach for |
| --- | --- |
| Letter counts | `array<int, 26>` |
| Longest or shortest window | Two pointers plus counts |
| Window max or min | Monotonic `deque` of indices |
| Window median, or min and max | `multiset` |
| Subarray sum equals k | `unordered_map` of prefix sums |
| Next greater or smaller | Monotonic `stack` of indices |
| K largest | Min-heap of size K |
| Merge K sorted lists | Min-heap of the K heads |
| Running median | Max-heap plus min-heap |
| Shortest path, unweighted | `queue` (BFS) |
| Shortest path, weights 0 or 1 | `deque`: 0 to front, 1 to back |
| Shortest path, weights >= 0 | `priority_queue` (Dijkstra) |
| Tasks with dependencies | `queue` plus in-degrees |
| Book intervals | `map` from start to end |
| Maximum overlap | `map` of +1 and -1 events |
| Nearest value, floor, ceiling | `set` or `map` |
| LRU cache | `list` plus map of iterators |
| Subset sum | `bitset`: `b \|= b << x` |
| Smallest value that works | Binary search on the answer |

## Algorithms

| Algorithm | Time | Remember |
| --- | --- | --- |
| `sort` | O(n log n) | Not stable; random access only |
| `stable_sort` | O(n log n) | O(n) extra space |
| `partial_sort` | O(n log k) | First k, in order |
| `nth_element` | O(n) average | Puts the k-th in place |
| `lower_bound` | O(log n) | Range must be sorted |
| `make_heap` | O(n) | `push_heap`, `pop_heap`: O(log n) |
| `unique`, `remove` | O(n) | Call `erase` afterwards |
| `next_permutation` | O(n) | Start from sorted order |

## Traps

- `v.size() - 1` wraps to a huge number when `v` is empty.
- `reserve(n)` doesn't change the size. Use `resize(n)` before writing to `v[i]`.
- On a `vector`, `push_back` can leave references and iterators dangling.
- `m[key]` inserts a missing key. To test for it, use `find` or `count`.
- `ms.erase(x)` on a `multiset` removes every copy of `x`.
- `std::lower_bound` on a `set` or `map` is O(n). Use the member function.
- `top()`, `front()` and `pop()` on an empty container are undefined behaviour.
- `pop()` returns nothing. Copy `top()` first.
- Comparators use `<`, never `<=`.
- Heap comparators are reversed: `greater` gives a min-heap.
- A `set` comparator also decides equality, so ties are dropped. Add an id.
- `substr(pos, len)` takes a length, not an end index.
- Compare `s.find(t)` with `string::npos`. Index 0 converts to false.
- `s = s + c` copies the whole string. Use `s += c`.
- `to_string('7')` is `"55"`. Use `string(1, c)`.
- `pair`, `tuple`, `vector` and `array` have no `std::hash`.
- `accumulate(b, e, 0)` adds in `int`. Pass `0LL`.
- `1 << 40` overflows. Write `1LL << 40`.
- `unique` and `remove` don't shrink the container. Call `erase` too.
- `for (auto [k, v] : m)` copies every pair. Use `const auto&`.
- `vector<bool>` has no real references. Use `vector<char>`.
- `distance(s.begin(), it)` is O(n), so a set can't tell you a rank quickly.
- `g++ -D_GLIBCXX_DEBUG` stops at a wrong index and names it. Use it while you practise.
- In a plain BFS, mark nodes when you push them. With weights (0-1 BFS, Dijkstra), don't: compare distances.

## C++20 shortcuts

| C++20 | Instead of |
| --- | --- |
| `m.contains(k)` | `m.count(k)` |
| `erase_if(v, pred)` | Erase-remove |
| `ranges::sort(v, {}, &T::x)` | A comparator lambda |
| `ssize(v)` | `int(v.size())` |
| `s.starts_with(t)` | `s.compare(0, t.size(), t) == 0` |
| `popcount(x)`, unsigned only | `__builtin_popcount(x)`, or `__builtin_popcountll(x)` for a `long long` |
| `span<const int>` | Vector plus `lo` and `hi` |

## Code to know by heart

### Heaps

```cpp
priority_queue<int> maxHeap;
priority_queue<int, vector<int>, greater<int>> minHeap;
priority_queue<int> built(v.begin(), v.end());  // O(n)
auto cmp = [](const Task& a, const Task& b) {
    return a.cost > b.cost;           // cheapest on top
};
priority_queue<Task, vector<Task>, decltype(cmp)> pq(cmp);
```

### Sort and select

```cpp
sort(v.begin(), v.end(), greater<>());  // descending
sort(staff.begin(), staff.end(),
     [](const auto& a, const auto& b) {
         return tie(a.level, b.pay) < tie(b.level, a.pay);
     });                          // level up, pay down
// Puts the k-th smallest (counting from 0) at v[k].
nth_element(v.begin(), v.begin() + k, v.end());
// Puts the k smallest at the front, in order.
partial_sort(v.begin(), v.begin() + k, v.end());
```

### Search a sorted vector

```cpp
auto lo = lower_bound(v.begin(), v.end(), x);  // first >= x
auto hi = upper_bound(v.begin(), v.end(), x);  // first > x
bool found = lo != v.end() && *lo == x;
int index = int(lo - v.begin());
int copies = int(hi - lo);
```

### Smallest value that works

```cpp
// works(x) must be false up to some point, then true.
while (lo < hi) {           // the answer is in [lo, hi]
    long long mid = lo + (hi - lo) / 2;
    if (works(mid)) hi = mid;
    else lo = mid + 1;
}      // lo is the answer. If hi may fail, check it first
```

### Remove elements

```cpp
v.erase(remove(v.begin(), v.end(), x), v.end());  // all x
sort(v.begin(), v.end());               // sort, then dedupe
v.erase(unique(v.begin(), v.end()), v.end());
for (auto it = m.begin(); it != m.end();)  // map or set
    it = it->second == 0 ? m.erase(it) : next(it);
```

### Sets and maps

```cpp
auto above = s.lower_bound(x);    // first >= x, or end()
auto it = s.upper_bound(x);       // step back for last <= x
if (it != s.begin()) below = *prev(it);
// Remove one copy from a multiset, not all of them.
if (auto p = ms.find(x); p != ms.end()) ms.erase(p);
if (auto p = m.find(key); p != m.end()) use(p->second);
m.try_emplace(key, value);        // only if missing
m.insert_or_assign(key, value);   // insert or overwrite
```

### Fast input

```cpp
ios::sync_with_stdio(false);        // before any input
cin.tie(nullptr);
int n;
cin >> n;
vector<int> a(n);
for (int& x : a) cin >> x;
getline(cin >> ws, line);           // ws skips the newline
```

### Hash a pair

```cpp
struct PairHash {
    size_t operator()(const pair<int, int>& p) const {
        uint64_t hi = uint32_t(p.first);
        uint64_t lo = uint32_t(p.second);
        return hash<uint64_t>()(hi << 32 | lo);
    }
};
unordered_set<pair<int, int>, PairHash> seen;
```

### Strings

```cpp
string part = s.substr(i, j - i);       // [i, j)
bool has = s.find("lo") != string::npos;
int digit = c - '0';
string one(1, c), text = to_string(42);
stringstream in(line);      // an empty last part is lost
for (string word; getline(in, word, ',');)
    words.push_back(word);
```

### Handy one-liners

```cpp
long long total = accumulate(v.begin(), v.end(), 0LL);
int largest = *max_element(v.begin(), v.end());
iota(ids.begin(), ids.end(), 0);            // 0, 1, 2, ...
rotate(v.begin(), v.begin() + k, v.end());  // left by k
do { visit(v); }                            // sort first
while (next_permutation(v.begin(), v.end()));
```

### BFS, level by level

```cpp
queue<int> q;
q.push(src);
dist[src] = 0;                    // others are -1
for (int level = 1; !q.empty(); ++level) {
    for (int left = int(q.size()); left > 0; --left) {
        int u = q.front();
        q.pop();
        for (int v : adj[u]) {
            if (dist[v] != -1) continue;
            dist[v] = level;      // mark on push
            q.push(v);
        }
    }
}
```

### Dijkstra

```cpp
using State = pair<long long, int>;    // {distance, node}
priority_queue<State, vector<State>, greater<State>> pq;
dist[src] = 0;                         // others LLONG_MAX
pq.emplace(0, src);
while (!pq.empty()) {
    auto [d, u] = pq.top();
    pq.pop();
    if (d > dist[u]) continue;         // stale entry
    for (auto [v, w] : adj[u]) {
        if (d + w >= dist[v]) continue;
        dist[v] = d + w;
        pq.emplace(dist[v], v);
    }
}
```

### Next greater element (monotonic stack)

```cpp
for (int i = 0; i < n; ++i) {     // the stack holds indices
    while (!st.empty() && a[st.top()] < a[i]) {
        nextGreater[st.top()] = i;
        st.pop();
    }
    st.push(i);
}
```

### Window maximum (monotonic deque)

```cpp
for (int i = 0; i < n; ++i) {     // the deque holds indices
    while (!dq.empty() && a[dq.back()] <= a[i])
        dq.pop_back();
    dq.push_back(i);
    if (dq.front() == i - k) dq.pop_front();
    if (i >= k - 1) out.push_back(a[dq.front()]);
}
```

### Longest valid window

```cpp
// add, drop and valid depend on the problem.
for (int l = 0, r = 0; r < n; ++r) {
    add(a[r]);
    while (!valid()) drop(a[l++]);
    best = max(best, r - l + 1);
}
```

### Count subarrays that sum to k

```cpp
unordered_map<long long, int> seen{{0, 1}};  // empty prefix
long long sum = 0;
for (int x : a) {
    sum += x;
    auto it = seen.find(sum - k);
    if (it != seen.end()) count += it->second;
    ++seen[sum];
}
```

### Maximum overlap (sweep line)

```cpp
map<int, int> events;             // half-open [start, end)
for (auto [start, end] : intervals) {
    ++events[start];
    --events[end];
}
for (auto [time, delta] : events)
    peak = max(peak, open += delta);
```

### LRU cache core

```cpp
list<pair<int, int>> items;    // {key, value}, newest first
unordered_map<int, list<pair<int, int>>::iterator> where;
auto touch = [&](int key) {    // key must be in where
    items.splice(items.begin(), items, where[key]);
};
auto evict = [&] {
    where.erase(items.back().first);
    items.pop_back();
};
```
