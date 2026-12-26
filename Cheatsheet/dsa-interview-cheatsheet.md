# DSA interview cheat sheet

> Data structures and algorithms round. Timings assume 45 minutes. Code is C++17.

**Contents**

- [Run the round](#run-the-round)
- [Ask first](#ask-first)
- [What the input size tells you](#what-the-input-size-tells-you)
- [Stuck? Try these](#stuck-try-these)
- [Walking a tree](#walking-a-tree)
- [Spot the pattern](#spot-the-pattern)
- [Bit tricks](#bit-tricks)
- [Dynamic programming](#dynamic-programming)
- [Test these edge cases](#test-these-edge-cases)
- [Common mistakes](#common-mistakes)
- [Templates to know by heart](#templates-to-know-by-heart)
  - [Union-find (groups, Kruskal)](#union-find-groups-kruskal)
  - [Topological sort](#topological-sort)
  - [Tree recursion: height and diameter](#tree-recursion-height-and-diameter)
  - [Lowest common ancestor](#lowest-common-ancestor)
  - [Is it a valid search tree?](#is-it-a-valid-search-tree)
  - [Flood fill: call it on each '1' to count islands](#flood-fill-call-it-on-each-1-to-count-islands)
  - [Trie (search walks down the same way)](#trie-search-walks-down-the-same-way)
  - [Backtracking: combinations that sum to a target](#backtracking-combinations-that-sum-to-a-target)
  - [Edit distance (two strings)](#edit-distance-two-strings)
  - [Knapsack and fewest coins](#knapsack-and-fewest-coins)
  - [Reverse a linked list](#reverse-a-linked-list)
  - [Linked list: cycle and middle](#linked-list-cycle-and-middle)
  - [Merge overlapping intervals](#merge-overlapping-intervals)
  - [Search a rotated sorted array](#search-a-rotated-sorted-array)
- [Sorting](#sorting)

## Run the round

| Step | Min | What you do |
| --- | --- | --- |
| 1. Understand | 5 | Restate it, ask about limits, try an example |
| 2. Brute force | 3 | Say it and what it costs. Don't code it |
| 3. Plan | 7 | Find the pattern. Agree it before you code |
| 4. Code | 18 | Clear names, small functions, talk as you go |
| 5. Test | 7 | Trace an example, then the edge cases |
| 6. Wrap up | 5 | Time, space, and what you would improve |

Two questions in the round? Halve every step. With a hello and your questions, 45 minutes are about 35: the idea by 10, the code by 25.

## Ask first

- How big can the input get?
- Can values be negative, zero or repeated?
- Is it sorted? May I change it?
- Is there always an answer? Could there be several?
- What should empty input return?

## What the input size tells you

| n up to | Aim for | Typical tools |
| --- | --- | --- |
| 10 | O(n!) | Permutations |
| 20 | O(2^n) | Subsets, bitmask DP |
| 400 | O(n³) | Interval DP, all-pairs paths |
| 5,000 | O(n²) | Two-dimensional DP, every pair |
| 1 million | O(n log n) | Sorting, heap, binary search |
| 100 million | O(n) | Two pointers, counting |
| Far larger | O(log n) | Binary search, a formula |

In an interview the limits are left out on purpose. Ask for them, then find your row.

## Stuck? Try these

- Solve a tiny case by hand. What did you do?
- Would sorting help?
- What do you work out twice? Store it.
- Fix one part, such as the last item, then solve the rest.
- Turn "find the best" into "can I reach x?", then binary search x.
- Work backwards from the end.
- Could it be a graph? Say what a node is and what an edge is.

## Walking a tree

| Order | Visits | Use it for |
| --- | --- | --- |
| Preorder | Node, left, right | Copying or saving a tree |
| Inorder | Left, node, right | Sorted order in a search tree |
| Postorder | Left, right, node | Heights, sizes, deleting |
| Level order | Row by row (BFS) | Shortest depth, side views |

## Spot the pattern

| When you see | Try | Time |
| --- | --- | --- |
| A pair with a given sum | Hash map | O(n) |
| A pair in a sorted array | Two pointers | O(n) |
| Three numbers with a sum | Sort, then two pointers | O(n²) |
| Longest or shortest stretch | Sliding window | O(n) |
| Exactly k different values | At most k, minus at most k - 1 | O(n) |
| Subarray sums, with negatives | Prefix sums, hash map | O(n) |
| Many range updates, one read | Difference array | O(n) |
| Largest sum in one stretch | Kadane's algorithm | O(n) |
| A value in sorted data | Binary search | O(log n) |
| The smallest x that works | Binary search over x | O(n log x) |
| K largest, or K sorted lists | Heap | O(n log k) |
| Running median | Two heaps | O(log n) each |
| Next greater, histogram | Monotonic stack | O(n) |
| Maximum of every window | Monotonic deque | O(n) |
| Overlapping intervals | Merge: sort by start. Rooms: sweep. Keep as many as possible: sort by end | O(n log n) |
| Regions in a grid | DFS or BFS | O(cells) |
| Fewest steps | BFS | O(V + E) |
| Steps that cost 0 or 1 | BFS with a deque | O(V + E) |
| Cheapest path, weights >= 0 | Dijkstra | O(E log V) |
| The worst step as small as possible | Dijkstra with max. The first cell counts | O(E log V) |
| Negative weights, or K stops | Bellman-Ford | O(VE) |
| Prerequisites, build order | Topological sort | O(V + E) |
| Two groups, no link inside one | Two colours (bipartite) | O(V + E) |
| Groups that keep merging | Union-find | About O(1) |
| A link that nothing can replace | Bridges | O(V + E) |
| Connect everything cheaply | Kruskal (minimum tree) | O(E log E) |
| Every combination or order | Backtracking | Exponential |
| Count ways, or best total | Dynamic programming | States × choices |
| Words that share a prefix | Trie | O(length) |
| Range sums that change | Fenwick, segment tree | O(log n) |
| A word inside a long text | KMP, rolling hash | O(n + m) |
| Get, put and evict in O(1) | Hash map, linked list | O(1) |
| Cycle or middle of a list | Fast and slow pointers | O(n) |
| The one without a partner | XOR them all | O(n) |
| Local best leads to global best | Greedy. Prove it first | Often a sort |

## Bit tricks

| Code | What it does |
| --- | --- |
| `x & (x - 1)` | Clears the lowest 1. Power of two: `x > 0 && (x & (x - 1)) == 0` |
| `x & -x` | Keeps only the lowest 1 |
| `x ^ x` | Zero, so pairs cancel out |
| `mask >> i & 1` | Is bit i on? |
| `mask ^ (1 << i)` | Flips bit i |

## Dynamic programming

| Type | What to store | How to fill it |
| --- | --- | --- |
| Take or skip | Best using the first i items | The better of skipping i and taking i |
| Knapsack | Best for each capacity | Items used once: go down |
| Coins | Fewest, or number of ways, for each sum | Repeats: go up. Coins in the outer loop: combinations. Sums outside: orderings |
| Two strings | Answer for two prefixes | Match: diagonal. If not: best neighbour |
| Rising subsequence | Smallest end per length | `lower_bound`, then replace. Envelopes, equal width: tall ones first |
| Grid | Best way to reach a cell | From above and from the left |
| Intervals | Best for each stretch | Short ones first, try every split |
| Tree | Two answers per node | With the node, and without it |
| Small sets | Best for each bitmask | Add one item at a time |

Say these aloud: the state, the choices, the base case, and the order you fill it in.

## Test these edge cases

- Nothing, one item, two items.
- All equal, already sorted, reversed.
- Zero, negatives, and sums too big for an `int`.
- No answer, or several.
- Trees: no root, or one long chain.
- Graphs: separate parts, self-loops, cycles.

## Common mistakes

- Coding before you agree the approach.
- Going silent, or ignoring a hint.
- Mixing `[lo, hi)` and `[lo, hi]`. Pick one and keep to it.
- Marking nodes visited too late in a BFS.
- Deep recursion: a chain of 100,000 can crash.
- Saying "done" before you test.

## Templates to know by heart

Binary search, heaps, BFS, Dijkstra, sliding window, monotonic stack and LRU cache are on the C++ STL sheet.

### Union-find (groups, Kruskal)

```cpp
struct UnionFind {
    vector<int> parent, size;
    UnionFind(int n) : parent(n), size(n, 1) {
        iota(parent.begin(), parent.end(), 0);
    }
    int find(int x) {
        if (parent[x] != x) parent[x] = find(parent[x]);
        return parent[x];
    }
    bool unite(int a, int b) {  // false if already joined
        a = find(a), b = find(b);
        if (a == b) return false;
        if (size[a] < size[b]) swap(a, b);
        parent[b] = a;
        size[a] += size[b];
        return true;
    }
};
```

### Topological sort

```cpp
vector<int> topoSort(const vector<vector<int>>& adj) {
    int n = int(adj.size());
    vector<int> indegree(n), order;
    for (auto& edges : adj)
        for (int v : edges) ++indegree[v];
    for (int u = 0; u < n; ++u)
        if (indegree[u] == 0) order.push_back(u);
    for (int i = 0; i < int(order.size()); ++i)
        for (int v : adj[order[i]])
            if (--indegree[v] == 0) order.push_back(v);
    return order;                 // shorter than n: a cycle
}
```

### Tree recursion: height and diameter

```cpp
int height(Node* t, int& diameter) {
    if (!t) return 0;
    int l = height(t->left, diameter);
    int r = height(t->right, diameter);
    diameter = max(diameter, l + r);  // longest path via t
    return 1 + max(l, r);
}
```

### Lowest common ancestor

```cpp
Node* lca(Node* t, Node* a, Node* b) {
    // both nodes must be in the tree
    if (!t || t == a || t == b) return t;
    Node* l = lca(t->left, a, b);
    Node* r = lca(t->right, a, b);
    return l && r ? t : l ? l : r;
}
```

### Is it a valid search tree?

```cpp
bool isBst(Node* t, Node* lo = {}, Node* hi = {}) {
    if (!t) return true;
    if (lo && t->val <= lo->val) return false;
    if (hi && t->val >= hi->val) return false;
    return isBst(t->left, lo, t) && isBst(t->right, t, hi);
}
```

### Flood fill: call it on each '1' to count islands

```cpp
void sink(vector<string>& g, int r, int c) {
    // large grid: use a queue, or the stack overflows
    if (r < 0 || r >= int(g.size())) return;
    if (c < 0 || c >= int(g[r].size())) return;
    if (g[r][c] != '1') return;
    g[r][c] = '0';                // mark it as visited
    sink(g, r + 1, c); sink(g, r - 1, c);
    sink(g, r, c + 1); sink(g, r, c - 1);
}
```

### Trie (search walks down the same way)

```cpp
struct Trie {
    array<unique_ptr<Trie>, 26> next;
    bool isWord = false;
    void add(const string& word) {
        Trie* t = this;
        for (char c : word) {
            auto& child = t->next[c - 'a'];
            if (!child) child = make_unique<Trie>();
            t = child.get();
        }
        t->isWord = true;
    }
};
```

### Backtracking: combinations that sum to a target

```cpp
void search(const vector<int>& a, int from, int left,
            vector<int>& pick, vector<vector<int>>& out) {
    if (left == 0) { out.push_back(pick); return; }
    for (int i = from; i < int(a.size()); ++i) {
        if (a[i] > left) break;   // a is sorted, positive
        if (i > from && a[i] == a[i - 1]) continue;  // dup
        pick.push_back(a[i]);     // choose
        search(a, i + 1, left - a[i], pick, out);
        pick.pop_back();          // undo
    }
}
```

### Edit distance (two strings)

```cpp
int editDistance(const string& a, const string& b) {
    int n = int(a.size()), m = int(b.size());
    vector<vector<int>> dp(n + 1, vector<int>(m + 1));
    for (int i = 0; i <= n; ++i)
        for (int j = 0; j <= m; ++j)
            if (!i || !j) dp[i][j] = i + j;
            else if (a[i - 1] == b[j - 1])
                dp[i][j] = dp[i - 1][j - 1];
            else
                dp[i][j] = 1 + min({dp[i - 1][j - 1],
                    dp[i - 1][j], dp[i][j - 1]});
    return dp[n][m];
}
```

### Knapsack and fewest coins

```cpp
// Start: best is all 0; need[0] = 0, the rest total + 1.
for (int i = 0; i < n; ++i)       // each item once: go down
    for (int c = cap; c >= w[i]; --c)
        best[c] = max(best[c], best[c - w[i]] + v[i]);
for (int coin : coins)            // coins can repeat: go up
    for (int s = coin; s <= total; ++s)
        need[s] = min(need[s], need[s - coin] + 1);
```

### Reverse a linked list

```cpp
ListNode* reverse(ListNode* head) {
    ListNode* prev = nullptr;
    while (head) {
        ListNode* next = head->next;
        head->next = prev;
        prev = head;
        head = next;
    }
    return prev;
}
```

### Linked list: cycle and middle

```cpp
bool hasCycle(ListNode* head) {
    ListNode *slow = head, *fast = head;
    while (fast && fast->next) {
        slow = slow->next;
        fast = fast->next->next;
        if (slow == fast) return true;
    }
    return false;  // slow is at the middle (second if even)
}
```

### Merge overlapping intervals

```cpp
vector<pair<int, int>> mergeAll(vector<pair<int, int>> v) {
    sort(v.begin(), v.end());
    vector<pair<int, int>> out;
    for (auto [start, end] : v) {
        if (!out.empty() && start <= out.back().second)
            out.back().second = max(out.back().second, end);
        else out.push_back({start, end});
    }
    return out;
}
```

### Search a rotated sorted array

```cpp
int searchRotated(const vector<int>& a, int x) {
    // no repeated values
    int lo = 0, hi = int(a.size()) - 1;
    while (lo <= hi) {
        int mid = lo + (hi - lo) / 2;
        if (a[mid] == x) return mid;
        bool goLeft = a[lo] <= a[mid]  // left half sorted
            ? a[lo] <= x && x < a[mid]
            : !(a[mid] < x && x <= a[hi]);
        if (goLeft) hi = mid - 1;
        else lo = mid + 1;
    }
    return -1;
}
```

## Sorting

| Sort | Time | Remember |
| --- | --- | --- |
| Merge sort | O(n log n) | Stable. O(n) space |
| Quicksort | O(n log n), worst O(n²) | In place. Random pivot, and a group of its own for equal values |
| Heapsort | O(n log n) | In place, not stable |
| Counting sort | O(n + range) | Small whole numbers |
| Quickselect | O(n) on average | Only the k-th item |
