// Core templates for the revision document. Everything between [name] markers is printed.
#pragma once
#include "revision_new.h"
struct Node { int val; Node *left = nullptr, *right = nullptr; explicit Node(int v) : val(v) {} };
struct ListNode { int val; ListNode* next = nullptr; explicit ListNode(int v) : val(v) {} };

// works(x) is false up to some point, then true.
template <class Check>
long long firstTrue(long long lo, long long hi,
                    Check works) {
    while (lo < hi) {             // the answer is in [lo, hi]
        long long mid = lo + (hi - lo) / 2;
        if (works(mid)) hi = mid;
        else lo = mid + 1;
    }
    return lo;
}

int longestWithoutRepeat(const string& s) {
    vector<int> count(128);                   // plain ASCII only
    int best = 0;
    for (int l = 0, r = 0; r < int(s.size()); ++r) {
        ++count[s[r]];
        while (count[s[r]] > 1) --count[s[l++]];  // shrink
        best = max(best, r - l + 1);
    }
    return best;                  // shortest: record in the while
}

int stretchesWithSum(const vector<int>& a, int k) {
    unordered_map<long long, int> seen{{0, 1}};
    long long sum = 0;
    int count = 0;
    for (int x : a) {
        sum += x;
        auto it = seen.find(sum - k);
        if (it != seen.end()) count += it->second;
        ++seen[sum];
    }
    return count;
}

vector<int> nextGreater(const vector<int>& a) {
    vector<int> next(a.size(), -1);
    vector<int> open;             // positions, still waiting
    for (int i = 0; i < int(a.size()); ++i) {
        while (!open.empty() && a[open.back()] < a[i]) {
            next[open.back()] = i;
            open.pop_back();
        }
        open.push_back(i);
    }
    return next;
}

vector<int> windowMax(const vector<int>& a, int k) {
    deque<int> best;              // positions, values going down
    vector<int> out;
    for (int i = 0; i < int(a.size()); ++i) {
        while (!best.empty() && a[best.back()] <= a[i])
            best.pop_back();
        best.push_back(i);
        if (best.front() == i - k) best.pop_front();
        if (i >= k - 1) out.push_back(a[best.front()]);
    }
    return out;
}

vector<int> steps(const vector<vector<int>>& adj,
                  int from) {
    vector<int> dist(adj.size(), -1);
    queue<int> q;
    q.push(from);                 // many sources: push them all
    dist[from] = 0;
    while (!q.empty()) {
        int u = q.front();
        q.pop();
        for (int v : adj[u]) {
            if (dist[v] != -1) continue;
            dist[v] = dist[u] + 1;            // mark when you push
            q.push(v);
        }
    }
    return dist;
}

vector<int> topoSort(const vector<vector<int>>& adj) {
    vector<int> waiting(adj.size()), order;
    for (auto& out : adj) for (int v : out) ++waiting[v];
    for (int u = 0; u < int(adj.size()); ++u)
        if (waiting[u] == 0) order.push_back(u);
    for (size_t i = 0; i < order.size(); ++i)
        for (int v : adj[order[i]])
            if (--waiting[v] == 0) order.push_back(v);
    return order;                 // shorter than n: a cycle
}

vector<long long> cheapest(
        const vector<vector<pair<int, int>>>& adj,
        int from) {
    vector<long long> dist(adj.size(), LLONG_MAX);
    using Item = pair<long long, int>;        // distance, node
    priority_queue<Item, vector<Item>, greater<>> heap;
    heap.push({dist[from] = 0, from});
    while (!heap.empty()) {
        auto [d, u] = heap.top();
        heap.pop();
        if (d > dist[u]) continue;            // an old entry
        for (auto [v, w] : adj[u])
            if (d + w < dist[v])
                heap.push({dist[v] = d + w, v});
    }
    return dist;
}

// Every group that adds up to left. Sort a first.
void combos(const vector<int>& a, int from, int left,
            vector<int>& pick, vector<vector<int>>& out) {
    if (left == 0) { out.push_back(pick); return; }
    for (int i = from; i < int(a.size()); ++i) {
        if (a[i] > left) break;               // sorted, positive
        if (i > from && a[i] == a[i - 1]) continue;
        pick.push_back(a[i]);                 // choose
        combos(a, i + 1, left - a[i], pick, out);
        pick.pop_back();                      // undo
    }
}

int longestRising(const vector<int>& a) {
    vector<int> tail;             // smallest end for each length
    for (int x : a) {
        auto it = lower_bound(tail.begin(), tail.end(), x);
        if (it == tail.end()) tail.push_back(x);
        else *it = x;
    }
    return int(tail.size());
}

inline int knap(const vector<int>& weight, const vector<int>& value, int cap) {
    int n = int(weight.size());
    vector<int> best(cap + 1);
    // best starts at 0 everywhere
    for (int i = 0; i < n; ++i)               // each item once: down
        for (int c = cap; c >= weight[i]; --c)
            best[c] = max(best[c],
                          best[c - weight[i]] + value[i]);
    return best[cap];
}
inline int coinsNeeded(const vector<int>& coins, int total) {
    vector<int> need(total + 1, total + 1);
    need[0] = 0;
    // need[0] = 0, and total + 1 everywhere else
    for (int coin : coins)                    // used again: up
        for (int s = coin; s <= total; ++s)
            need[s] = min(need[s], need[s - coin] + 1);
    return need[total] > total ? -1 : need[total];
}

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

class LruCache {
    int capacity;
    list<pair<int, int>> order;               // newest first
    unordered_map<int, list<pair<int, int>>::iterator> where;
public:
    // capacity: at least 1
    explicit LruCache(int capacity) : capacity(capacity) {}
    int get(int key) {
        auto it = where.find(key);
        if (it == where.end()) return -1;
        order.splice(order.begin(), order, it->second);
        return it->second->second;
    }
    void put(int key, int value) {
        if (get(key) != -1) {     // now it's at the front
            order.front().second = value;
            return;
        }
        if (int(order.size()) == capacity) {
            where.erase(order.back().first);
            order.pop_back();
        }
        order.emplace_front(key, value);
        where[key] = order.begin();
    }
};                                // values are never -1 here

Node* lca(Node* t, Node* a, Node* b) {
    if (!t || t == a || t == b) return t;
    Node* l = lca(t->left, a, b);
    Node* r = lca(t->right, a, b);
    return l && r ? t : l ? l : r;
}
int height(Node* t, int& diameter) {
    if (!t) return 0;
    int l = height(t->left, diameter);
    int r = height(t->right, diameter);
    diameter = max(diameter, l + r);          // turns at t
    return 1 + max(l, r);
}
bool isBst(Node* t, Node* lo = {}, Node* hi = {}) {
    if (!t) return true;
    if (lo && t->val <= lo->val) return false;
    if (hi && t->val >= hi->val) return false;
    return isBst(t->left, lo, t) && isBst(t->right, t, hi);
}

ListNode* reverseList(ListNode* head) {
    ListNode* done = nullptr;
    while (head) {
        ListNode* rest = head->next;
        head->next = done;
        done = head;
        head = rest;
    }
    return done;
}
bool hasLoop(ListNode* head) {
    ListNode *slow = head, *fast = head;
    while (fast && fast->next) {
        slow = slow->next;
        fast = fast->next->next;
        if (slow == fast) return true;
    }
    return false;                 // slow is now the middle
}

vector<pair<int, int>> mergeAll(
        vector<pair<int, int>> v) {
    sort(v.begin(), v.end());
    vector<pair<int, int>> out;
    for (auto [start, end] : v)
        if (!out.empty() && start <= out.back().second)
            out.back().second = max(out.back().second, end);
        else out.push_back({start, end});
    return out;
}

int findRotated(const vector<int>& a, int x) {
    int lo = 0, hi = int(a.size()) - 1;
    while (lo <= hi) {
        int mid = lo + (hi - lo) / 2;
        if (a[mid] == x) return mid;
        bool left = a[lo] <= a[mid]           // left half sorted
            ? a[lo] <= x && x < a[mid]
            : !(a[mid] < x && x <= a[hi]);
        if (left) hi = mid - 1;
        else lo = mid + 1;
    }
    return -1;
}
