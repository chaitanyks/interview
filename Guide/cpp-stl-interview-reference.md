# C++ STL Reference for Coding Interviews

Everything here assumes C++17. C++20 features are labelled where they come up, and [section 9](#9-c17-and-c20-features-worth-using) collects the ones worth using.

The code assumes these two lines, which are normal on interview platforms but not in production:

```cpp
#include <bits/stdc++.h>  // needs GCC's library; otherwise include the specific headers
using namespace std;
```

**Reading the tables**

- *n* is the number of elements, and *k* is the number a call matches, inserts or removes. For strings, *m* is the length of the other string.
- "O(1) amortized" means an occasional call is expensive, but *n* calls together cost O(n).
- "Extra space" is what one call needs on top of the container. The container's own storage is described under "Built on".
- Library-specific numbers are for 64-bit libstdc++ (GCC), libc++ (Clang) and MSVC.
- UB means undefined behaviour: the program may crash, return garbage or appear to work.

## Contents

1. [At a glance](#1-at-a-glance)
2. [Invalidation at a glance](#2-invalidation-at-a-glance)
3. [Sequence containers](#3-sequence-containers): [vector](#vector), [string](#string-and-string_view), [array](#array), [deque](#deque), [list](#list), [forward_list](#forward_list)
4. [Container adaptors](#4-container-adaptors): [stack](#stack), [queue](#queue), [priority_queue](#priority_queue)
5. [Ordered containers](#5-ordered-containers): [set](#set), [multiset](#multiset), [map](#map), [multimap](#multimap)
6. [Unordered containers](#6-unordered-containers): [unordered_set](#unordered_set), [unordered_map](#unordered_map), [unordered_multiset and unordered_multimap](#unordered_multiset-and-unordered_multimap)
7. [Bitset and span](#7-bitset-and-span): [bitset](#bitset), [span](#span-c20)
8. [Algorithms](#8-algorithms)
9. [C++17 and C++20 features worth using](#9-c17-and-c20-features-worth-using)
10. [Which container for which problem](#10-which-container-for-which-problem)
11. [What a senior candidate should add](#11-what-a-senior-candidate-should-add)
12. [When the STL is not enough](#12-when-the-stl-is-not-enough)

## 1. At a glance

| Container | Built on | Access | Search | Insert | Erase | Choose it when |
|---|---|---|---|---|---|---|
| `vector` | Dynamic array | O(1) | O(n), or O(log n) if sorted | O(1) at the back, else O(n) | O(1) at the back, else O(n) | You have no reason to pick something else |
| `string` | Dynamic char array | O(1) | O(n·m) for a substring | O(1) at the back, else O(n) | O(1) at the back, else O(n) | The data is text |
| `array` | Fixed array | O(1) | O(n) | – | – | The size is known at compile time |
| `deque` | Fixed-size chunks | O(1) | O(n) | O(1) at both ends, else O(n) | O(1) at both ends, else O(n) | You push and pop at both ends |
| `list` | Doubly linked list | O(n) | O(n) | O(1) at an iterator | O(1) at an iterator | You remove from the middle using saved iterators |
| `forward_list` | Singly linked list | O(n) | O(n) | O(1) after an iterator | O(1) after an iterator | Almost never |
| `stack` | Adaptor over `deque` | Top only | – | O(1) | O(1) | Last in, first out |
| `queue` | Adaptor over `deque` | Front and back only | – | O(1) | O(1) | First in, first out |
| `priority_queue` | Binary heap in a `vector` | Top only | – | O(log n) | O(log n), top only | You repeatedly need the max or min |
| `set`, `multiset` | Red-black tree | Min and max in O(1) | O(log n) | O(log n) | O(log n) | You need sorted order or the nearest value |
| `map`, `multimap` | Red-black tree | Min and max in O(1) | O(log n) | O(log n) | O(log n) | You need sorted keys with values attached |
| `unordered_set`, `unordered_map` | Hash table with chaining | – | O(1) average, O(n) worst | O(1) average, O(n) worst | O(1) average, O(n) worst | You only need lookup by key |
| `bitset` | Fixed array of words | O(1) | O(N/64) | – | – | You have many flags, or a subset-sum DP |

Insertions at the back of a `vector` or `string`, and at either end of a `deque`, are O(1) amortized.

## 2. Invalidation at a glance

| Container | After an insert | After an erase |
|---|---|---|
| `vector`, `string` | Everything if it reallocates; otherwise everything from the insertion point on | Everything from the erased element on |
| `deque`, at either end | All iterators, but references and pointers stay valid | Only the erased element (plus `end()` at the back) |
| `deque`, in the middle | Everything | Everything |
| `list`, `forward_list`, `set`, `map` and the multi versions | Nothing | Only the erased element |
| `unordered_set`, `unordered_map` and the multi versions | All iterators if it rehashes, but references and pointers stay valid | Only the erased element |
| `stack`, `queue` (over `deque`) | Nothing: there are no iterators, and references stay valid | Only the popped element |
| `priority_queue` | Any reference from `top()` | Any reference from `top()` |

Two rules cover most of this table. Node-based containers never move their elements, so a reference survives everything except erasing that element. And `deque` and the unordered containers are the two cases where references outlive iterators.

## 3. Sequence containers

### `vector`

**Built on:** one contiguous heap block that grows geometrically when full (2× in libstdc++ and libc++, 1.5× in MSVC). The object itself holds three pointers: start, end of the elements and end of the capacity. Storage is O(n). While a vector grows, its capacity is at most about twice the size. It never shrinks by itself: after `pop_back()` or `clear()` the memory stays, until you call `shrink_to_fit()`.

| Operation | Average | Worst case | Extra space |
|---|---|---|---|
| `v[i]`, `at`, `front`, `back` | O(1) | O(1) | O(1) |
| `push_back`, `emplace_back` | O(1) amortized | O(n) when it reallocates | O(n) when it reallocates |
| `pop_back` | O(1) | O(1) | O(1) |
| `insert` in the middle | O(n) | O(n) | O(n) when it reallocates |
| `erase` in the middle | O(n) | O(n) | O(1) |
| `resize`, `reserve` | O(n) | O(n) | O(n) when it reallocates |
| `find` (unsorted) | O(n) | O(n) | O(1) |
| `lower_bound` (sorted) | O(log n) | O(log n) | O(1) |
| `sort` | O(n log n) | O(n log n) | O(log n) |
| `swap`, move | O(1) | O(1) | O(1) |

**Invalidation**

- Any reallocation invalidates every iterator, pointer and reference. `push_back`, `insert`, `resize`, `reserve` and `shrink_to_fit` can all cause one.
- Without a reallocation, `insert` invalidates everything from the insertion point on, and `push_back` invalidates only `end()`.
- `erase` invalidates everything from the erased element on. `pop_back` invalidates only the last element and `end()`.
- `clear` and assignment invalidate everything. After a `swap` or move, iterators other than `end()` stay valid but refer to elements now held by the other vector.

**Interview uses:** the default choice. It suits two pointers, sliding windows, prefix sums, DP tables, binary search, adjacency lists (`vector<vector<int>>`), union-find parents, and a stack you also need to scan.

**Common mistakes**

- `v.size() - 1` on an empty vector wraps around to a huge number, because `size()` is unsigned. Write `i + 1 < v.size()`, or convert the size to `int` first.
- `reserve(n)` changes the capacity, not the size. Writing to `v[i]` after it is UB; use `resize(n)` or `vector<int> v(n)`.
- `int& x = v[0]; v.push_back(1);` can leave `x` dangling. Keep an index instead.
- Calling `erase` inside a loop is O(n²) and tends to skip elements. Use `v.erase(remove_if(v.begin(), v.end(), pred), v.end())`, or `erase_if(v, pred)` in C++20.
- `vector<int> v(5, 0)` is five zeros. `vector<int> v{5, 0}` is the two values 5 and 0.
- `v.insert(v.end(), v.begin(), v.end())` is UB, because the source range can't come from `v` itself. Copy the vector first.
- Passing a vector by value into a recursive function costs O(n) per call. Pass `const vector<int>&`.
- `vector<bool>` packs its values into bits, and `v[i]` returns a proxy object, so `bool& b = v[i]` doesn't compile. Use `vector<char>` if you need references.

**Snippet:** merge overlapping intervals.

```cpp
vector<vector<int>> mergeIntervals(vector<vector<int>> intervals) {
    sort(intervals.begin(), intervals.end());
    vector<vector<int>> merged;
    for (auto& cur : intervals) {
        if (merged.empty() || merged.back()[1] < cur[0]) {
            merged.push_back(std::move(cur));
        } else {
            merged.back()[1] = max(merged.back()[1], cur[1]);
        }
    }
    return merged;
}
```

### `string` and `string_view`

**Built on:** a contiguous, null-terminated character buffer that grows like `vector`. Short strings (up to 15 characters in libstdc++ and MSVC, 22 in libc++) are stored inside the object with no heap allocation, which is called the small string optimisation (SSO). `string_view` is just a pointer and a length, and owns nothing.

| Operation | Average | Worst case | Extra space |
|---|---|---|---|
| `s[i]`, `front`, `back`, `size` | O(1) | O(1) | O(1) |
| `push_back`, `s += c` | O(1) amortized | O(n) when it reallocates | O(n) when it reallocates |
| `s += t` | O(m) amortized | O(n + m) | O(n + m) when it reallocates |
| `s + t` | O(n + m) | O(n + m) | O(n + m) |
| `s.substr(pos, len)` | O(len) | O(len) | O(len) |
| `string_view::substr` | O(1) | O(1) | O(1) |
| `s.find(t)` | About O(n) in practice | O(n·m) | O(1) |
| `==`, `<` | O(min(n, m)) | O(min(n, m)) | O(1) |
| `insert`, `erase` in the middle | O(n) | O(n) | O(n) when it reallocates |
| Hashing, for an unordered container | O(n) | O(n) | O(1) |

**Invalidation:** assume that any call that can modify the string invalidates everything. Element access and `begin`/`end` are exempt. Because of SSO there is one difference from `vector`: moving or swapping a short string also invalidates pointers and views into it. A `string_view` into an element of a `vector<string>` can therefore dangle when the vector grows.

**Interview uses:** sliding windows over characters, palindromes, anagram keys, parsing and tokenising, tries and rolling hashes. Use `string_view` for parameters and for substrings you only read.

**Common mistakes**

- `substr(i, j)` takes a start and a *length*. For the range [i, j), write `substr(i, j - i)`.
- `substr(pos)` throws if `pos` is larger than the size. If they're equal, you get an empty string.
- `s = s + c` in a loop copies the string every time, which makes the loop O(n²). `s += c` is O(1) amortized.
- `if (s.find(t))` is wrong both ways: a match at index 0 is false, and "not found" is true. Compare with `string::npos`.
- `to_string('7')` is `"55"`, the character code. Use `string(1, c)` for a one-character string and `c - '0'` for a digit's value.
- `"a" + 'b'` is pointer arithmetic, not concatenation. One side has to be a `string`.
- `isalpha(c)` and `tolower(c)` are UB for negative `char` values. Cast to `unsigned char` first.
- `string_view sv = s + t;` dangles immediately, because the temporary is destroyed. A view also isn't null-terminated, so don't pass `sv.data()` to a C function.
- `stoi` throws on overflow and on non-numeric input. Problems like String to Integer (atoi) want clamping, so parse by hand.

**Snippet:** length of the longest substring without repeated characters.

```cpp
int longestUnique(string_view s) {
    array<int, 256> lastSeen;
    lastSeen.fill(-1);
    int best = 0;
    for (int l = 0, r = 0; r < int(s.size()); ++r) {
        auto c = static_cast<unsigned char>(s[r]);  // char may be negative
        l = max(l, lastSeen[c] + 1);
        lastSeen[c] = r;
        best = max(best, r - l + 1);
    }
    return best;
}
```

### `array`

**Built on:** a plain C array wrapped in a struct. The size is part of the type and fixed at compile time, and there is no heap allocation. Storage is exactly N elements.

| Operation | Average | Worst case | Extra space |
|---|---|---|---|
| `a[i]`, `at`, `front`, `back` | O(1) | O(1) | O(1) |
| `fill` | O(N) | O(N) | O(1) |
| `swap` | O(N) | O(N) | O(1) |
| `==`, `<` | O(N) | O(N) | O(1) |
| `sort` | O(N log N) | O(N log N) | O(log N) |

**Invalidation:** never, while the array itself is alive. `swap` exchanges the values one by one, so existing iterators still point into the same array but now see the other array's values.

**Interview uses:** letter counts (`array<int, 26>`), direction tables, and small fixed DP states. Arrays compare lexicographically, so they work directly as `map` keys and as `priority_queue` entries such as `array<int, 3>`.

**Common mistakes**

- A local `array<int, 26> cnt;` holds garbage. Write `array<int, 26> cnt{};` to get zeros.
- The size must be a compile-time constant, so `array<int, n>` with a runtime `n` doesn't compile.
- There is no `std::hash` for `array`, so it can't be an `unordered_map` key without a custom hash.
- Large local arrays overflow the stack, which is typically 1 MB on Windows and 8 MB on Linux. Use a `vector` for anything big.

**Snippet:** group anagrams, using letter counts as the key.

```cpp
vector<vector<string>> groupAnagrams(const vector<string>& words) {
    map<array<int, 26>, vector<string>> groups;
    for (const auto& word : words) {
        array<int, 26> cnt{};
        for (char c : word) ++cnt[c - 'a'];
        groups[cnt].push_back(word);
    }
    vector<vector<string>> result;
    for (auto& [key, group] : groups) result.push_back(std::move(group));
    return result;
}
```

### `deque`

**Built on:** an array of pointers (the "map") to fixed-size chunks, so indexing takes two lookups. Chunks are 512 bytes in libstdc++, 4096 in libc++ and only 16 in MSVC. Storage is O(n) plus one pointer per chunk.

| Operation | Average | Worst case | Extra space |
|---|---|---|---|
| `d[i]`, `front`, `back` | O(1) | O(1) | O(1) |
| `push_front`, `push_back` | O(1) amortized | O(n / chunk size) pointer copies when the map grows | O(1) amortized |
| `pop_front`, `pop_back` | O(1) | O(1) | O(1) |
| `insert`, `erase` in the middle | O(n) | O(n) | O(1) |
| `find` | O(n) | O(n) | O(1) |

Pushing at either end never moves existing elements. The standard counts only element operations, so it calls these pushes plain O(1).

**Invalidation**

- Pushing at either end invalidates all iterators, but references and pointers to elements stay valid. This is a popular trick question.
- Popping at either end invalidates only the removed element, plus `end()` for `pop_back`.
- Inserting or erasing in the middle invalidates everything.

**Interview uses:** monotonic queues (sliding window maximum), 0-1 BFS, and any window that grows and shrinks at both ends.

**Common mistakes**

- Elements are not contiguous. There is no `data()`, and `&d[0] + i` is UB beyond the first chunk.
- There is no `reserve` or `capacity`.
- In a monotonic queue, store indices rather than values. You need the index to know when the front has left the window.
- In 0-1 BFS, push to the front for weight 0 and to the back for weight 1. Compare distances instead of marking nodes visited when you push them.
- In libstdc++ even an empty deque allocates a 512-byte chunk, so a `vector<deque<int>>` with many rows wastes memory.

**Snippet:** maximum of every window of size k, in O(n) total.

```cpp
vector<int> slidingWindowMax(const vector<int>& nums, int k) {  // k >= 1
    deque<int> candidates;  // indices, with decreasing values
    vector<int> result;
    for (int i = 0; i < int(nums.size()); ++i) {
        while (!candidates.empty() && nums[candidates.back()] <= nums[i]) {
            candidates.pop_back();  // can never be the maximum again
        }
        candidates.push_back(i);
        if (candidates.front() == i - k) candidates.pop_front();  // left the window
        if (i >= k - 1) result.push_back(nums[candidates.front()]);
    }
    return result;
}
```

### `list`

**Built on:** a doubly linked list with one heap node per element. Storage is O(n), but a `list<int>` node takes 24 bytes to hold 4 bytes of data.

| Operation | Average | Worst case | Extra space |
|---|---|---|---|
| `push_front`, `push_back`, `pop_front`, `pop_back` | O(1) | O(1) | O(1) |
| `insert`, `erase` at an iterator | O(1) | O(1) | O(1) |
| `splice` of one element or a whole list | O(1) | O(1) | O(1) |
| `splice` of k elements from another list | O(k) | O(k) | O(1) |
| `size` | O(1) | O(1) | O(1) |
| `find`, or reaching the i-th element | O(n) | O(n) | O(1) |
| `l.sort()` | O(n log n) | O(n log n) | O(log n) |
| `reverse`, `remove`, `unique` | O(n) | O(n) | O(1) |

**Invalidation:** inserting never invalidates anything, and erasing invalidates only the erased element. After a `splice`, iterators stay valid and belong to the destination list.

**Interview uses:** caches that need O(1) reordering or removal, combined with a hash map of iterators: LRU Cache, LFU Cache, All O\`one Data Structure.

**Common mistakes**

- `sort(l.begin(), l.end())` doesn't compile, because `std::sort` needs random access. Use `l.sort()`, which is also stable.
- `it + 2` doesn't compile either. `next(it, 2)` works, but it walks the list.
- "Linked-list insertion is O(1)" only holds once you have the iterator. Finding the position is O(n).
- In an LRU cache, store the key in the list node as well. Otherwise you can't remove the evicted entry from the map.
- Handle a capacity of 0, or the first `put` tries to evict from an empty list.

**Snippet:** LRU cache with O(1) `get` and `put`.

```cpp
class LRUCache {
    using Entry = pair<int, int>;  // {key, value}
    size_t capacity_;
    list<Entry> entries_;  // most recently used first
    unordered_map<int, list<Entry>::iterator> index_;

public:
    explicit LRUCache(int capacity) : capacity_(capacity) {}

    int get(int key) {
        auto it = index_.find(key);
        if (it == index_.end()) return -1;
        entries_.splice(entries_.begin(), entries_, it->second);  // iterator stays valid
        return it->second->second;
    }

    void put(int key, int value) {
        if (capacity_ == 0) return;
        if (auto it = index_.find(key); it != index_.end()) {
            it->second->second = value;
            entries_.splice(entries_.begin(), entries_, it->second);
            return;
        }
        if (entries_.size() == capacity_) {
            index_.erase(entries_.back().first);
            entries_.pop_back();
        }
        entries_.emplace_front(key, value);
        index_[key] = entries_.begin();
    }
};
```

### `forward_list`

**Built on:** a singly linked list with one heap node per element. A `forward_list<int>` node takes 16 bytes, one pointer less than `list`.

| Operation | Average | Worst case | Extra space |
|---|---|---|---|
| `push_front`, `pop_front`, `front` | O(1) | O(1) | O(1) |
| `insert_after`, `erase_after` | O(1) | O(1) | O(1) |
| `find` | O(n) | O(n) | O(1) |
| `sort` | O(n log n) | O(n log n) | O(log n) |
| `reverse`, `remove`, `unique` | O(n) | O(n) | O(1) |

**Invalidation:** inserting never invalidates anything, and erasing invalidates only the erased element.

**Interview uses:** rare. Linked-list questions normally give you a raw `ListNode*`. Knowing this container still helps, because `before_begin()` is the same idea as the dummy head node you use in those questions.

**Common mistakes**

- `erase_after(it)` removes the element *after* `it`, so you have to keep track of the previous position.
- `before_begin()` is only a position for inserting or erasing at the head. Dereferencing it is UB.
- There is no `size()`, `back()` or `push_back()`. `distance(l.begin(), l.end())` gives the size in O(n).

**Snippet:** remove elements while walking the list, keeping a previous iterator.

```cpp
void removeNegatives(forward_list<int>& nums) {  // same effect as nums.remove_if(...)
    auto prev = nums.before_begin();
    for (auto cur = nums.begin(); cur != nums.end();) {
        if (*cur < 0) {
            cur = nums.erase_after(prev);  // returns the element after the erased one
        } else {
            prev = cur++;
        }
    }
}
```

## 4. Container adaptors

Adaptors are thin wrappers that restrict another container. None of them has iterators, `clear()` or search.

### `stack`

**Built on:** `deque` by default. `vector` and `list` also work, as in `stack<int, vector<int>>`. Storage is O(n).

| Operation | Average | Worst case | Extra space |
|---|---|---|---|
| `push`, `emplace` | O(1) amortized | O(n) moves over a `vector`; no moves over a `deque` | O(1) amortized |
| `pop` | O(1) | O(1) | O(1) |
| `top`, `size`, `empty` | O(1) | O(1) | O(1) |

**Invalidation:** a reference from `top()` survives later pushes with the default `deque`, but not with a `vector` that reallocates. It always dies when that element is popped.

**Interview uses:** bracket matching, monotonic stacks (next greater element, histogram, trapped water), expression evaluation, iterative DFS and undo.

**Common mistakes**

- `top()` and `pop()` on an empty stack are UB, not exceptions. Check `empty()` first.
- `pop()` returns nothing. Copy `top()` first, then pop. With `auto& x = st.top(); st.pop();`, `x` dangles.
- In bracket matching, the stack must also be empty at the end. `"(("` is the usual failing test.
- In a monotonic stack, decide up front whether equal elements get popped (`>=` or `>`), and deal with whatever is left at the end, for example with a sentinel.

**Snippet:** largest rectangle in a histogram.

```cpp
int largestRectangle(vector<int> heights) {
    heights.push_back(0);  // sentinel: forces every bar to be popped
    stack<int> open;       // indices of bars, heights increasing
    int best = 0;
    for (int i = 0; i < int(heights.size()); ++i) {
        while (!open.empty() && heights[open.top()] >= heights[i]) {
            int height = heights[open.top()];
            open.pop();
            int left = open.empty() ? -1 : open.top();  // nearest shorter bar on the left
            best = max(best, height * (i - left - 1));
        }
        open.push(i);
    }
    return best;
}
```

### `queue`

**Built on:** `deque` by default. `list` also works, but `vector` doesn't, because it has no `pop_front`. Storage is O(n).

| Operation | Average | Worst case | Extra space |
|---|---|---|---|
| `push`, `emplace` | O(1) amortized | O(n / chunk size) pointer copies; elements never move | O(1) amortized |
| `pop` | O(1) | O(1) | O(1) |
| `front`, `back`, `size`, `empty` | O(1) | O(1) | O(1) |

**Invalidation:** references from `front()` and `back()` survive later pushes, and die when that element is popped.

**Interview uses:** BFS and shortest paths in unweighted graphs, level-order traversal, multi-source BFS (Rotting Oranges), topological sort with in-degrees, and hit counters over a time window.

**Common mistakes**

- In BFS, mark a node visited when you *push* it. Marking it when you pop lets the same node enter the queue many times.
- To process one level at a time, read `q.size()` once before the inner loop. It changes as you push children.
- `front()` and `pop()` on an empty queue are UB.
- To empty a queue, assign a new one: `q = queue<int>();`.
- Using `v.erase(v.begin())` on a vector as a queue costs O(n) per pop.

**Snippet:** fewest steps between two cells of a grid, where `#` is a wall.

```cpp
int shortestPath(const vector<string>& grid, pair<int, int> start, pair<int, int> goal) {
    const int rows = int(grid.size()), cols = int(grid[0].size());
    vector<vector<int>> dist(rows, vector<int>(cols, -1));  // -1 means not visited
    queue<pair<int, int>> q;
    dist[start.first][start.second] = 0;
    q.push(start);
    while (!q.empty()) {
        auto [r, c] = q.front();  // a copy, so it survives the pop
        q.pop();
        if (pair(r, c) == goal) return dist[r][c];
        for (auto [dr, dc] : {pair(1, 0), pair(-1, 0), pair(0, 1), pair(0, -1)}) {
            int nr = r + dr, nc = c + dc;
            if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) continue;
            if (grid[nr][nc] == '#' || dist[nr][nc] != -1) continue;
            dist[nr][nc] = dist[r][c] + 1;  // mark on push, not on pop
            q.emplace(nr, nc);
        }
    }
    return -1;
}
```

### `priority_queue`

**Built on:** a binary heap stored in a `vector`, with the *largest* element on top by default. Storage is O(n).

| Operation | Average | Worst case | Extra space |
|---|---|---|---|
| `push`, `emplace` | O(log n) | O(log n), plus O(n) moves if the vector reallocates | O(1) amortized |
| `pop` | O(log n) | O(log n) | O(1) |
| `top`, `size`, `empty` | O(1) | O(1) | O(1) |
| Build from a range | O(n) | O(n) | O(n) |
| Find, erase or re-prioritise any other element | Not supported | Not supported | – |

**Invalidation:** treat a reference from `top()` as dead after any `push` or `pop`.

**Interview uses:** top K, merging K sorted lists, Dijkstra and Prim, running median (two heaps), scheduling and meeting rooms.

**Common mistakes**

- The comparator works the opposite way round from `sort`: `cmp(a, b)` returning true means `a` comes out *after* `b`. That's why `greater<int>` gives a min-heap.
- A min-heap needs all three template arguments: `priority_queue<int, vector<int>, greater<int>>`.
- For the K largest elements, keep a *min*-heap and pop when it grows past K. That is O(n log K) instead of O(n log n).
- There is no decrease-key. In Dijkstra, push a new entry and skip stale ones when they come out.
- With a lambda comparator in C++17, you also have to pass the lambda to the constructor: `priority_queue<T, vector<T>, decltype(cmp)> pq(cmp);`. C++20 lets you drop the argument if the lambda captures nothing.
- `priority_queue<int> pq(v.begin(), v.end())` is O(n). Pushing the elements one at a time is O(n log n) in the worst case.

**Snippet:** Dijkstra with lazy deletion.

```cpp
// graph[u] holds {neighbour, weight} pairs; weights must be non-negative.
vector<long long> dijkstra(const vector<vector<pair<int, int>>>& graph, int source) {
    using State = pair<long long, int>;  // {distance, node}, so the heap orders by distance
    vector<long long> dist(graph.size(), LLONG_MAX);
    priority_queue<State, vector<State>, greater<State>> pq;
    dist[source] = 0;
    pq.emplace(0, source);
    while (!pq.empty()) {
        auto [d, u] = pq.top();
        pq.pop();
        if (d > dist[u]) continue;  // stale entry: a shorter path was already found
        for (auto [v, w] : graph[u]) {
            if (d + w < dist[v]) {
                dist[v] = d + w;
                pq.emplace(dist[v], v);
            }
        }
    }
    return dist;
}
```

## 5. Ordered containers

### `set`

**Built on:** a red-black tree in all three major libraries, although the standard only requires the complexity. Each element is a heap node with three pointers and a colour, so a `set<int>` node takes 32 to 40 bytes. Storage is O(n).

| Operation | Average | Worst case | Extra space |
|---|---|---|---|
| `insert`, `emplace` | O(log n) | O(log n) | O(1) |
| `find`, `count`, `contains` (C++20) | O(log n) | O(log n) | O(1) |
| `lower_bound`, `upper_bound` | O(log n) | O(log n) | O(1) |
| `erase(key)` | O(log n) | O(log n) | O(1) |
| `erase(it)` | O(1) amortized | O(log n) | O(1) |
| `*begin()`, `*rbegin()` (min, max) | O(1) | O(1), but O(log n) for `*rbegin()` in libc++ | O(1) |
| `++it`, `--it` | O(1) amortized | O(log n) | O(1) |
| Build from a range | O(n log n), or O(n) if sorted | O(n log n) | O(n) |

**Invalidation:** inserting never invalidates anything, and erasing invalidates only the erased element. You can safely store `set` iterators in other containers.

**Interview uses:** sorted order while elements come and go. That covers floor and ceiling queries, windows ordered by value, sweep-line active sets, and Dijkstra with a real decrease-key (erase, then re-insert).

**Common mistakes**

- `std::lower_bound(s.begin(), s.end(), x)` is O(n) on a `set`, because it has to walk the iterators. Use the member function, `s.lower_bound(x)`.
- Dereferencing `end()` or decrementing `begin()` is UB. Check before you do either.
- The comparator also defines equality. If it compares only scores, a second element with the same score is silently dropped, so add a tie-breaker such as an id.
- A comparator written with `<=` is UB. It has to return false for equal elements.
- Elements are const. To change one, erase and re-insert it, or use `extract` (C++17).
- `distance(s.begin(), it)` is O(n), so a `set` can't give you a rank or the k-th element quickly. See [section 12](#12-when-the-stl-is-not-enough).

**Snippet:** the floor idiom, and a window ordered by value.

```cpp
// Greatest element <= x, if there is one.
optional<int> floorOf(const set<int>& s, int x) {
    auto it = s.upper_bound(x);
    if (it == s.begin()) return nullopt;
    return *prev(it);
}

// Is there a pair i != j with |i - j| <= k and |nums[i] - nums[j]| <= t?
bool hasNearbyAlmostDuplicate(const vector<int>& nums, int k, int t) {
    set<long long> window;  // the last k values
    for (int i = 0; i < int(nums.size()); ++i) {
        long long x = nums[i];
        auto it = window.lower_bound(x - t);  // smallest value >= x - t
        if (it != window.end() && *it <= x + t) return true;
        window.insert(x);
        if (i >= k) window.erase(nums[i - k]);
    }
    return false;
}
```

### `multiset`

**Built on:** the same red-black tree as `set`, but equal keys are allowed and stay in insertion order. Storage is O(n), with one node per copy.

| Operation | Average | Worst case | Extra space |
|---|---|---|---|
| `insert`, `emplace` | O(log n) | O(log n) | O(1) |
| `find`, `lower_bound`, `upper_bound` | O(log n) | O(log n) | O(1) |
| `count(x)` with k matches | O(log n + k) | O(log n + k) | O(1) |
| `erase(x)`, which removes all k copies | O(log n + k) | O(log n + k) | O(1) |
| `erase(it)`, which removes one | O(1) amortized | O(log n) | O(1) |
| `*begin()`, `*rbegin()` (min, max) | O(1) | O(1), but O(log n) for `*rbegin()` in libc++ | O(1) |

**Invalidation:** inserting never invalidates anything, and erasing invalidates only the erased elements.

**Interview uses:** a heap that also supports deletion. It gives you the min and max of a sliding window together, the window median, active heights in The Skyline Problem, and best-fit allocation (`lower_bound`, then erase).

**Common mistakes**

- `ms.erase(x)` removes *every* copy of `x`. To remove one, write `ms.erase(ms.find(x))`, and make sure `find` didn't return `end()`.
- `count(x)` is linear in the number of copies. With many duplicates, `map<int, int>` from value to count is faster and smaller.
- `find(x)` may return any of the equal elements. Use `lower_bound(x)` for the first.

**Snippet:** longest subarray whose max and min differ by at most `limit`.

```cpp
int longestSteady(const vector<int>& nums, int limit) {  // limit >= 0
    multiset<int> window;
    int best = 0;
    for (int l = 0, r = 0; r < int(nums.size()); ++r) {
        window.insert(nums[r]);
        while (*window.rbegin() - *window.begin() > limit) {
            window.erase(window.find(nums[l++]));  // one copy, not all of them
        }
        best = max(best, r - l + 1);
    }
    return best;
}
```

### `map`

**Built on:** the same red-black tree as `set`. Each node holds a `pair<const Key, Value>`, ordered by key. Storage is O(n).

| Operation | Average | Worst case | Extra space |
|---|---|---|---|
| `m[key]`, which inserts a default value if missing | O(log n) | O(log n) | O(1) |
| `at(key)`, which throws if missing | O(log n) | O(log n) | O(1) |
| `find`, `count`, `contains` (C++20) | O(log n) | O(log n) | O(1) |
| `insert`, `emplace`, `try_emplace`, `insert_or_assign` | O(log n) | O(log n) | O(1) |
| `emplace_hint` with a correct hint | O(1) amortized | O(log n) | O(1) |
| `lower_bound`, `upper_bound` | O(log n) | O(log n) | O(1) |
| `erase(key)` | O(log n) | O(log n) | O(1) |
| `erase(it)` | O(1) amortized | O(log n) | O(1) |
| Visit everything in key order | O(n) | O(n) | O(1) |

**Invalidation:** inserting never invalidates anything, and erasing invalidates only the erased element.

**Interview uses:** interval booking, sweep lines (`map<int, int>` of +1 and -1 events), time-based key-value stores, frequency counts that must come out sorted, and floor or ceiling lookups that carry a value.

**Common mistakes**

- `if (m[key])` inserts the key when it's missing. Use `find`, `count` or `contains`.
- `m[key]` doesn't compile on a `const map`, and it needs a default-constructible value type. Use `find` or `at`.
- `insert` and `emplace` do nothing if the key already exists. Use `m[key] = value` or `insert_or_assign` to overwrite.
- `for (auto [k, v] : m)` copies every pair. Write `const auto& [k, v]`.
- `for (const pair<string, int>& p : m)` also copies, because the real element type is `pair<const string, int>`.
- `m.erase(it); ++it;` uses a dead iterator. Write `it = m.erase(it)`.

**Snippet:** book non-overlapping intervals.

```cpp
class Calendar {
    map<int, int> bookings_;  // start -> end, covering [start, end)

public:
    bool book(int start, int end) {
        auto after = bookings_.lower_bound(start);  // first booking at or after start
        if (after != bookings_.end() && after->first < end) return false;
        if (after != bookings_.begin() && prev(after)->second > start) return false;
        bookings_.emplace_hint(after, start, end);  // we already know the position
        return true;
    }
};
```

### `multimap`

**Built on:** the same red-black tree as `map`, but keys may repeat. Entries with the same key stay in insertion order. Storage is O(n).

| Operation | Average | Worst case | Extra space |
|---|---|---|---|
| `insert`, `emplace` | O(log n) | O(log n) | O(1) |
| `find`, `lower_bound`, `upper_bound`, `equal_range` | O(log n) | O(log n) | O(1) |
| `count(key)` with k matches | O(log n + k) | O(log n + k) | O(1) |
| `erase(key)`, which removes all k matches | O(log n + k) | O(log n + k) | O(1) |
| `erase(it)`, which removes one | O(1) amortized | O(log n) | O(1) |

**Invalidation:** inserting never invalidates anything, and erasing invalidates only the erased elements.

**Interview uses:** event queues where several events share a timestamp, and rankings from score to player. For plain grouping, `map<Key, vector<Value>>` is usually clearer.

**Common mistakes**

- There is no `operator[]` or `at`. Walk the matches with `equal_range`.
- `erase(key)` removes every entry with that key. To remove one, find its iterator first.
- Values under one key are in insertion order, not sorted. Use `set<pair<Key, Value>>` if you need both sorted.

**Snippet:** an event queue that runs events in time order, first come first served within a timestamp.

```cpp
class EventQueue {
    multimap<int, string> events_;  // time -> job

public:
    void schedule(int time, string job) { events_.emplace(time, std::move(job)); }

    bool cancel(int time, const string& job) {
        auto [first, last] = events_.equal_range(time);
        auto it = find_if(first, last, [&](const auto& e) { return e.second == job; });
        if (it == last) return false;
        events_.erase(it);  // only this entry
        return true;
    }

    vector<string> runUntil(int now) {
        auto last = events_.upper_bound(now);
        vector<string> done;
        for (auto it = events_.begin(); it != last; ++it) done.push_back(it->second);
        events_.erase(events_.begin(), last);
        return done;
    }
};
```

## 6. Unordered containers

### `unordered_set`

**Built on:** a hash table with separate chaining: an array of buckets that point into linked nodes. When the number of elements exceeds `max_load_factor()` (1.0 by default) times the bucket count, the table grows and rehashes. Storage is O(n + buckets), and an `unordered_set<int>` node takes 16 to 24 bytes.

| Operation | Average | Worst case | Extra space |
|---|---|---|---|
| `insert`, `emplace` | O(1) amortized | O(n) | O(n) when it rehashes |
| `find`, `count`, `contains` (C++20) | O(1) | O(n) | O(1) |
| `erase(key)`, `erase(it)` | O(1) | O(n) | O(1) |
| `reserve`, `rehash` | O(n) | O(n²) | O(n) |
| Build from a range | O(n) | O(n²) | O(n) |
| Visit everything | O(n) | O(n) | O(1) |

The worst case happens when many keys land in one bucket. Remember the cost of hashing too: with string keys of length L, each insert, lookup or erase by key takes at least O(L).

**Invalidation:** an insert that causes a rehash invalidates all iterators, but references and pointers to elements always stay valid. Erasing invalidates only the erased element.

**Interview uses:** membership tests, removing duplicates, visited states in BFS and DFS, cycle detection (Happy Number), and dictionary lookups (Word Break).

**Common mistakes**

- There is no `std::hash` for `pair`, `tuple`, `vector` or `array`. Write a hash functor, or pack the key into an integer such as `r * cols + c`.
- Lookup is O(1) *on average*. If the interviewer asks for a guarantee, say that the worst case is O(n).
- Iteration order is unspecified and can change after a rehash. Don't rely on it.
- There is no `lower_bound`. If you need order, use `set`.
- Inserting while you iterate can rehash and invalidate your iterator. Erasing with `it = s.erase(it)` is safe.

**Snippet:** longest run of consecutive values, in O(n) on average.

```cpp
int longestConsecutive(const vector<int>& nums) {
    unordered_set<int> values(nums.begin(), nums.end());
    int best = 0;
    for (int x : values) {
        if (values.count(x - 1)) continue;  // only count from the start of a run
        int length = 1;
        while (values.count(x + length)) ++length;
        best = max(best, length);
    }
    return best;
}
```

### `unordered_map`

**Built on:** the same hash table as `unordered_set`. Each node holds a `pair<const Key, Value>`. Storage is O(n + buckets).

| Operation | Average | Worst case | Extra space |
|---|---|---|---|
| `m[key]`, which inserts a default value if missing | O(1) amortized | O(n) | O(n) when it rehashes |
| `insert`, `emplace`, `try_emplace`, `insert_or_assign` | O(1) amortized | O(n) | O(n) when it rehashes |
| `find`, `count`, `at`, `contains` (C++20) | O(1) | O(n) | O(1) |
| `erase(key)`, `erase(it)` | O(1) | O(n) | O(1) |
| `reserve`, `rehash` | O(n) | O(n²) | O(n) |
| Visit everything | O(n) | O(n) | O(1) |

**Invalidation:** an insert that causes a rehash invalidates all iterators, but references and pointers to elements always stay valid. So `int& count = m[key];` is safe to keep across later inserts, unlike a reference into a `vector`. Erasing invalidates only the erased element.

**Interview uses:** Two Sum, frequency counts, prefix sums with a lookup, memoisation, graphs with arbitrary node ids, and copying graphs (old node to new node).

**Common mistakes**

- `if (m[key])` inserts the key when it's missing, and that insert can rehash. Use `find` or `count`.
- When counting prefix sums, start with `{0, 1}` for the empty prefix, and look up before you insert the current sum.
- `ids[x] = ids.size()` gives the first key id 0 since C++17, but the order was unspecified before that. It also overwrites the id of a repeated key. `ids.try_emplace(x, ids.size())` avoids both problems.
- For small dense keys, such as letters or nodes numbered 0 to n-1, an `array` or `vector` is simpler and faster.
- If you know how many keys are coming, call `reserve(n)` first to avoid repeated rehashing.

**Snippet:** count subarrays that sum to k, and a hash for `pair` keys.

```cpp
int subarraySum(const vector<int>& nums, int k) {
    unordered_map<long long, int> seen{{0, 1}};  // prefix sum -> how many times so far
    long long sum = 0;
    int count = 0;
    for (int x : nums) {
        sum += x;
        if (auto it = seen.find(sum - k); it != seen.end()) count += it->second;
        ++seen[sum];
    }
    return count;
}

// Packs both ints into 64 bits, then mixes them (the splitmix64 finaliser).
// Usage: unordered_set<pair<int, int>, PairHash> visited;
struct PairHash {
    size_t operator()(const pair<int, int>& p) const noexcept {
        uint64_t x = (uint64_t(uint32_t(p.first)) << 32) | uint32_t(p.second);
        x += 0x9e3779b97f4a7c15ULL;
        x = (x ^ (x >> 30)) * 0xbf58476d1ce4e5b9ULL;
        x = (x ^ (x >> 27)) * 0x94d049bb133111ebULL;
        return size_t(x ^ (x >> 31));
    }
};
```

### `unordered_multiset` and `unordered_multimap`

**Built on:** the same hash table, with repeated keys allowed. Equal keys sit next to each other when you iterate. Storage is O(n + buckets).

| Operation | Average | Worst case | Extra space |
|---|---|---|---|
| `insert`, `emplace` | O(1) amortized | O(n) | O(n) when it rehashes |
| `find` | O(1) | O(n) | O(1) |
| `count`, `equal_range`, `erase(key)` with k matches | O(k) | O(n) | O(1) |
| `erase(it)`, which removes one | O(1) | O(n) | O(1) |
| `==`, which ignores order | O(n) | O(n²) | O(1) |

**Invalidation:** the same as `unordered_map`. A rehash invalidates all iterators but no references, and erasing invalidates only the erased elements.

**Interview uses:** rare. They suit hash joins and comparing two collections while ignoring order. `unordered_map<Key, int>` for counts or `unordered_map<Key, vector<Value>>` for groups is usually clearer.

**Common mistakes**

- `erase(key)` removes every match. Pass an iterator to remove one.
- `unordered_multimap` has no `operator[]` or `at`. Use `equal_range`.
- The order of values under one key is unspecified, unlike `multimap`.

**Snippet:** join two lists on a shared id.

```cpp
vector<pair<string, string>> joinById(const vector<pair<int, string>>& names,
                                      const vector<pair<int, string>>& cities) {
    unordered_multimap<int, string> nameById(names.begin(), names.end());
    vector<pair<string, string>> joined;
    for (const auto& [id, city] : cities) {
        auto [first, last] = nameById.equal_range(id);
        for (auto it = first; it != last; ++it) joined.emplace_back(it->second, city);
    }
    return joined;
}
```

## 7. Bitset and span

Neither of these is a container in the strict sense, but both come up in interviews.

### `bitset`

**Built on:** a fixed array of machine words. The number of bits, N, is a compile-time constant, and storage is N/8 bytes.

| Operation | Average | Worst case | Extra space |
|---|---|---|---|
| `b[i]`, `test`, `set(i)`, `reset(i)`, `flip(i)` | O(1) | O(1) | O(1) |
| Bitwise AND, OR, XOR, NOT and shifts | O(N/64) | O(N/64) | N bits for the result |
| `count`, `any`, `all`, `none` | O(N/64) | O(N/64) | O(1) |
| `to_string` | O(N) | O(N) | O(N) |

**Invalidation:** there are no iterators. `b[i]` on a non-const bitset returns a proxy that is valid as long as the bitset is.

**Interview uses:** subset-sum DP 64 states at a time, reachability between all pairs of nodes, sieves, and tracking used columns and diagonals in N-Queens.

**Common mistakes**

- The size can't come from the input. Use the largest value the problem allows.
- Bit 0 is the least significant bit, so `bitset<8>(1).to_string()` is `"00000001"`, the reverse of index order.
- When you build masks by hand, `1 << 40` overflows `int`. Write `1LL << 40`.
- `test(i)` and `set(i)` throw on a bad index, but `b[i]` is UB.
- A very large local bitset can overflow the stack. Make it `static`.

**Snippet:** can the numbers be split into two groups with equal sums?

```cpp
bool canPartition(const vector<int>& nums) {
    constexpr int kMaxSum = 200 * 100;  // problem limits: 200 numbers, each at most 100
    int total = accumulate(nums.begin(), nums.end(), 0);
    if (total % 2 != 0) return false;
    bitset<kMaxSum / 2 + 1> reachable;  // bit s is set if some subset sums to s
    reachable[0] = 1;
    for (int x : nums) reachable |= reachable << x;
    return reachable[total / 2];
}
```

### `span` (C++20)

**Built on:** a pointer and a length over contiguous memory that something else owns, such as a `vector`, `array` or C array. It uses O(1) storage.

| Operation | Average | Worst case | Extra space |
|---|---|---|---|
| `s[i]`, `front`, `back`, `size` | O(1) | O(1) | O(1) |
| `first(k)`, `last(k)`, `subspan(i, k)` | O(1) | O(1) | O(1) |
| Copy | O(1) | O(1) | O(1) |

**Invalidation:** a span dangles whenever the memory under it moves or is freed, for example after a `push_back` that reallocates the vector.

**Interview uses:** passing subarrays to recursive functions without copying them or juggling indices, as in divide and conquer and building trees from arrays. In C++17, pass the vector by reference with `lo` and `hi` indices. For text, `string_view` does the same job.

**Common mistakes**

- To accept a `const vector<int>&`, the parameter has to be `span<const int>`, not `span<int>`.
- A `span<const int>` made from a temporary vector dangles as soon as the statement ends.
- Spans have no `==`. Use `ranges::equal`.

**Snippet:** build a balanced search tree from a sorted array.

```cpp
// C++20
struct TreeNode {
    int val;
    TreeNode* left = nullptr;
    TreeNode* right = nullptr;
};

TreeNode* sortedToBST(span<const int> nums) {
    if (nums.empty()) return nullptr;
    size_t mid = nums.size() / 2;
    return new TreeNode{nums[mid], sortedToBST(nums.first(mid)),
                        sortedToBST(nums.subspan(mid + 1))};
}
```

## 8. Algorithms

| Algorithm | Time | Extra space | Use it for |
|---|---|---|---|
| `sort` | O(n log n), worst case too | O(log n) | General sorting. Not stable |
| `stable_sort` | O(n log n), or O(n log² n) if memory is short | O(n) | Keeping the input order of equal elements |
| `partial_sort` | O(n log k) | O(1) | The k smallest elements, in order |
| `nth_element` | O(n) on average; the standard sets no worst case | O(1) | The k-th smallest, or the k smallest in any order |
| `lower_bound`, `upper_bound` | O(log n) | O(1) | First element >= x, first element > x |
| `equal_range` | O(log n) | O(1) | Both at once; their distance is the number of copies |
| `partition_point` | O(log n) | O(1) | First element where a predicate turns false |
| `unique` | O(n) | O(1) | Removing *adjacent* duplicates, so sort first |
| `remove_if`, `partition` | O(n) | O(1) | Filtering in place |
| `reverse`, `rotate` | O(n) | O(1) | Rotating arrays, reversing words |
| `next_permutation` | O(n) per call, O(1) amortized over all of them | O(1) | Listing permutations, starting from sorted order |
| `accumulate`, `partial_sum` | O(n) | O(1) | Totals and prefix sums |
| `iota` | O(n) | O(1) | Filling an index array, then sorting it by another key |
| `min_element`, `max_element` | O(n) | O(1) | Returns an iterator, so dereference it |
| `make_heap`, `push_heap`, `pop_heap` | O(n), O(log n), O(log n) | O(1) | A heap whose elements you also need to read |

`sort`, `nth_element` and the heap functions need random-access iterators, so they work on `vector`, `string`, `array` and `deque` only.

**Common mistakes**

- A comparator must be strict: return `a < b`, never `a <= b`. With `<=`, `sort` is UB and can crash when there are many equal elements.
- `return a - b;` is a habit from C and Java. In C++ any non-zero result means true, so it breaks the sort.
- `accumulate(v.begin(), v.end(), 0)` adds in `int` and can overflow. Pass `0LL`.
- `remove_if` and `unique` don't shrink the container. They return the new end, and you still have to call `erase`.
- `binary_search` only returns a bool. Use `lower_bound` when you need the position.
- Binary searching a range that is sorted in descending order needs the same comparator you sorted with, such as `greater<>()`.
- `max(v.size(), 0)` doesn't compile because the types differ. Write `max(int(v.size()), 0)`.

**Snippet:** selection, sorting by several fields, coordinate compression, and binary search on the answer.

```cpp
int kthLargest(vector<int> nums, int k) {
    nth_element(nums.begin(), nums.begin() + (k - 1), nums.end(), greater<>());
    return nums[k - 1];
}

struct Employee {
    string name;
    int level;
    int salary;
};

// Level ascending, then salary descending, then name ascending.
// Swapping a and b inside tie() reverses the order of that field.
void rankEmployees(vector<Employee>& staff) {
    sort(staff.begin(), staff.end(), [](const Employee& a, const Employee& b) {
        return tie(a.level, b.salary, a.name) < tie(b.level, a.salary, b.name);
    });
}

// Replaces each value with its rank among the distinct values.
vector<int> compress(vector<int> nums) {
    vector<int> sorted = nums;
    sort(sorted.begin(), sorted.end());
    sorted.erase(unique(sorted.begin(), sorted.end()), sorted.end());
    for (int& x : nums) {
        x = int(lower_bound(sorted.begin(), sorted.end(), x) - sorted.begin());
    }
    return nums;
}

// Smallest x in [lo, hi) for which ok(x) is true, or hi if there is none.
// ok must be false up to some point and true from then on.
template <class Pred>
long long firstTrue(long long lo, long long hi, Pred ok) {
    while (lo < hi) {
        long long mid = lo + (hi - lo) / 2;
        if (ok(mid)) hi = mid;
        else lo = mid + 1;
    }
    return lo;
}
```

## 9. C++17 and C++20 features worth using

Ask which standard and compiler the platform uses before you rely on C++20.

| Feature | Since | Replaces |
|---|---|---|
| `for (const auto& [key, value] : m)` | C++17 | `it->first` and `it->second` |
| `if (auto it = m.find(k); it != m.end())` | C++17 | A separate declaration before the `if` |
| `m.try_emplace(k, args...)` | C++17 | `find` followed by `insert` |
| `m.insert_or_assign(k, v)` | C++17 | `m[k] = v` for types without a default constructor |
| `m.extract(it)` | C++17 | Erase and re-insert, when only the key changes |
| `optional<T>` | C++17 | Magic return values such as -1 |
| `gcd`, `lcm`, `clamp` | C++17 | Hand-written helpers |
| `m.contains(k)` | C++20 | `m.count(k)` or `m.find(k) != m.end()` |
| `erase(v, x)`, `erase_if(c, pred)` | C++20 | The erase-remove idiom; `erase_if` also works on maps and sets |
| `ranges::sort(v, {}, &T::field)` | C++20 | `sort` with a comparator lambda |
| `ssize(v)` | C++20 | `int(v.size())` |
| `s.starts_with(t)`, `s.ends_with(t)` | C++20 | `s.compare(0, t.size(), t) == 0` |
| `popcount`, `countr_zero`, `bit_width`, `has_single_bit` | C++20 | `__builtin_popcount` and similar. They only accept unsigned types |
| `auto operator<=>(const T&) const = default;` | C++20 | Hand-written comparison operators |
| `midpoint(a, b)` | C++20 | `a + (b - a) / 2` |

C++23 adds `flat_map` and `flat_set`, which offer the `map` and `set` interface on top of sorted `vector`s. They are a good answer to "how would you make this more cache-friendly?", but check compiler support before using them.

```cpp
// C++20
struct Person {
    string name;
    int age;
};

vector<string> adultsByAge(vector<Person> people) {
    erase_if(people, [](const Person& p) { return p.age < 18; });
    ranges::sort(people, {}, &Person::age);  // sort by a field, no comparator needed
    vector<string> names;
    for (auto& p : people) names.push_back(std::move(p.name));
    return names;
}

bool isPowerOfTwo(int x) { return x > 0 && has_single_bit(unsigned(x)); }
```

## 10. Which container for which problem

| Pattern | Reach for | Example problem |
|---|---|---|
| Two pointers, sliding window | `vector` or `string`, with `array` counts | Minimum Window Substring |
| Window maximum or minimum | Monotonic `deque` | Sliding Window Maximum |
| Window median, or min and max together | `multiset` | Sliding Window Median |
| Subarray sums, including negative numbers | `unordered_map` of prefix sums | Subarray Sum Equals K |
| Next greater or smaller element | Monotonic `stack` | Daily Temperatures |
| Top K, or merging K sorted inputs | `priority_queue` | Merge k Sorted Lists |
| k-th element, once | `nth_element` | Kth Largest Element in an Array |
| Running median | Two `priority_queue`s | Find Median from Data Stream |
| Shortest path, unweighted | `queue` | Word Ladder |
| Shortest path, weights 0 and 1 | `deque` | Minimum Cost to Make at Least One Valid Path in a Grid |
| Shortest path, non-negative weights | `priority_queue` | Network Delay Time |
| Ordering with dependencies | `queue` plus in-degree `vector` | Course Schedule II |
| Interval booking | `map` from start to end | My Calendar I |
| Maximum overlap | `map` of +1 and -1 events, or a min-heap of end times | Meeting Rooms II |
| Nearest value, floor or ceiling | `set` or `map` | Contains Duplicate III |
| Evict the least recently used | `list` plus `unordered_map` | LRU Cache |
| Subset sum | `bitset` | Partition Equal Subset Sum |
| Minimise or maximise an answer | Binary search with a predicate | Koko Eating Bananas |

## 11. What a senior candidate should add

Knowing the complexities is the baseline. At senior level, be ready to discuss the trade-offs behind them.

- **Memory layout.** `vector` is contiguous and cache-friendly. `list`, `set` and `unordered_map` allocate a node per element and follow pointers. If you have to search for the position first, inserting into a `vector` often beats a `list`, even though it shifts elements.
- **Worst-case guarantees.** Hash containers are only O(1) on average. With untrusted keys, an attacker can force collisions and make every operation O(n), so mention `map` or a randomly seeded hash.
- **Reference stability.** If another structure holds pointers to your elements, a growing `vector` breaks them. Store indices, or use a node-based container.
- **Exception safety.** When a `vector` reallocates, it moves elements only if their move constructor is `noexcept`. Otherwise it copies them, as long as they can be copied. Mark move operations `noexcept`.
- **Thread safety.** Concurrent reads are safe, and so are writes to different elements, except in `vector<bool>`. Anything that adds or removes elements needs synchronisation with all other access. That includes `m[key]` on a map, because it may insert.
- **`emplace_back` and `push_back`.** They cost the same when you already have the object. `emplace_back` only saves work when it builds the element from constructor arguments.
- **Lookups without temporary strings.** `map<string, int, less<>>` lets `find` take a `string_view` or a literal without building a `string`. C++20 extends this to unordered containers if you supply a transparent hash and `equal_to<>`.

## 12. When the STL is not enough

**Rank and k-th element.** `set` can't do either in O(log n). GCC's extension library has an order-statistics tree that can. It isn't standard C++, and it isn't available with libc++ or MSVC.

```cpp
#include <ext/pb_ds/assoc_container.hpp>
#include <ext/pb_ds/tree_policy.hpp>

template <class T>
using OrderedSet = __gnu_pbds::tree<T, __gnu_pbds::null_type, less<T>,
                                    __gnu_pbds::rb_tree_tag,
                                    __gnu_pbds::tree_order_statistics_node_update>;

// OrderedSet<int> s;             repeats are dropped
// OrderedSet<pair<int, int>> t;  keeps them: store {value, index}
// s.order_of_key(x)    number of elements strictly less than x, O(log n)
// *s.find_by_order(i)  i-th smallest element, counting from 0, O(log n)
```

**Not in the library at all.** Union-find, tries, Fenwick trees and segment trees have no STL version, so practise writing them from memory.
