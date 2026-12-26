#undef NDEBUG
#include <memory>
#include "revision_core.h"
#define CHECK(x) do { if (!(x)) { cerr << "FAILED line " << __LINE__ << ": " #x "\n"; exit(1); } } while (0)
mt19937 rng(11);
int rnd(int lo, int hi) { return uniform_int_distribution<int>(lo, hi)(rng); }
vector<int> arr(int n, int lo, int hi) { vector<int> a(n); for (int& x : a) x = rnd(lo, hi); return a; }
int main() {
    for (int x = 0; x <= 30; ++x) CHECK(firstTrue(0, 30, [&](long long v) { return v >= x; }) == x);
    for (int t = 0; t < 4000; ++t) {
        string s; for (int i = rnd(0, 10); i > 0; --i) s += char('a' + rnd(0, 3)); int best = 0;
        for (size_t i = 0; i < s.size(); ++i) { set<char> in; for (size_t j = i; j < s.size() && in.insert(s[j]).second; ++j) best = max(best, int(j - i + 1)); }
        CHECK(longestWithoutRepeat(s) == best);
        auto a = arr(rnd(0, 9), -4, 4); int k = rnd(-5, 5), c = 0;
        for (size_t i = 0; i < a.size(); ++i) { int sum = 0; for (size_t j = i; j < a.size(); ++j) c += (sum += a[j]) == k; }
        CHECK(stretchesWithSum(a, k) == c);
        vector<int> ng(a.size(), -1); for (size_t i = 0; i < a.size(); ++i) for (size_t j = i + 1; j < a.size(); ++j) if (a[j] > a[i]) { ng[i] = int(j); break; }
        CHECK(nextGreater(a) == ng);
        if (!a.empty()) { int w = rnd(1, int(a.size())); vector<int> m; for (size_t i = 0; i + w <= a.size(); ++i) m.push_back(*max_element(a.begin() + i, a.begin() + i + w)); CHECK(windowMax(a, w) == m); }
        int lis = 0; for (int m = 0; m < 1 << a.size(); ++m) { int last = INT_MIN, len = 0; bool ok = true; for (size_t i = 0; i < a.size(); ++i) if (m >> i & 1) { ok = ok && a[i] > last; last = a[i]; ++len; } if (ok) lis = max(lis, len); }
        CHECK(longestRising(a) == lis);
    }
    for (int t = 0; t < 1500; ++t) {
        int n = rnd(1, 6); vector<vector<int>> adj(n); vector<vector<pair<int, int>>> w(n); const long long INF = LLONG_MAX / 4; vector<vector<long long>> d(n, vector<long long>(n, INF)), e = d;
        for (int i = 0; i < n; ++i) d[i][i] = e[i][i] = 0;
        for (int k = rnd(0, 9); k > 0; --k) { int u = rnd(0, n - 1), v = rnd(0, n - 1), c = rnd(0, 9); adj[u].push_back(v); w[u].push_back({v, c}); if (u != v) { d[u][v] = min<long long>(d[u][v], c); e[u][v] = 1; } }
        everyPair(d); everyPair(e); auto s = steps(adj, 0); auto c = cheapest(w, 0);
        for (int v = 0; v < n; ++v) { CHECK(s[v] == (e[0][v] >= INF ? -1 : int(e[0][v]))); CHECK(c[v] == (d[0][v] >= INF ? LLONG_MAX : d[0][v])); }
        auto o = topoSort(adj); vector<int> at(n, -1); for (size_t i = 0; i < o.size(); ++i) at[o[i]] = int(i); vector<int> st(n); bool cyc = false; for (int u = 0; u < n && !cyc; ++u) if (!st[u]) cyc = hasCycle(adj, u, st);
        CHECK((int(o.size()) < n) == cyc); if (!cyc) for (int u = 0; u < n; ++u) for (int v : adj[u]) CHECK(at[u] < at[v]);
    }
    for (int t = 0; t < 1500; ++t) {
        auto a = arr(rnd(0, 8), 1, 6); sort(a.begin(), a.end()); int target = rnd(1, 14); set<vector<int>> want; for (int m = 1; m < 1 << a.size(); ++m) { vector<int> p; int s = 0; for (size_t i = 0; i < a.size(); ++i) if (m >> i & 1) { p.push_back(a[i]); s += a[i]; } if (s == target) want.insert(p); }
        vector<int> pick; vector<vector<int>> out; combos(a, 0, target, pick, out); CHECK(set<vector<int>>(out.begin(), out.end()) == want && out.size() == want.size());
        vector<int> v = arr(int(a.size()), 0, 9); int cap = rnd(0, 15), best = 0; for (int m = 0; m < 1 << a.size(); ++m) { int s = 0, g = 0; for (size_t i = 0; i < a.size(); ++i) if (m >> i & 1) { s += a[i]; g += v[i]; } if (s <= cap) best = max(best, g); } CHECK(knap(a, v, cap) == best);
    }
    CHECK(coinsNeeded({1, 2, 5}, 11) == 3 && coinsNeeded({2}, 3) == -1 && coinsNeeded({1}, 0) == 0 && coinsNeeded({186, 419, 83, 408}, 6249) == 20);
    CHECK(editDistance("horse", "ros") == 3 && editDistance("intention", "execution") == 5 && editDistance("", "abc") == 3 && editDistance("", "") == 0);
    { Trie t; t.add("car"); t.add("cat"); CHECK(t.next[2]->next[0]->next[17]->isWord && !t.next[2]->isWord && !t.next[2]->next[0]->next[1]); }
    { LruCache c(2); c.put(1, 1); c.put(2, 2); CHECK(c.get(1) == 1); c.put(3, 3); CHECK(c.get(2) == -1); c.put(4, 4); CHECK(c.get(1) == -1 && c.get(3) == 3 && c.get(4) == 4); c.put(3, 9); c.put(5, 5); CHECK(c.get(4) == -1 && c.get(3) == 9); }
    for (int t = 0; t < 300; ++t) { LruCache c(3); vector<pair<int, int>> real; for (int i = 0; i < 60; ++i) { int k = rnd(0, 5); auto it = find_if(real.begin(), real.end(), [&](auto& p) { return p.first == k; }); if (rnd(0, 1)) { int v = rnd(0, 99); if (it != real.end()) real.erase(it); else if (real.size() == 3) real.erase(real.begin()); real.push_back({k, v}); c.put(k, v); } else { int want = -1; if (it != real.end()) { auto p = *it; want = p.second; real.erase(it); real.push_back(p); } CHECK(c.get(k) == want); } } }
    { Node a(5), b(3), c(8), d(2), e(4), f(9); a.left = &b; a.right = &c; b.left = &d; b.right = &e; c.right = &f; CHECK(lca(&a, &d, &e) == &b && lca(&a, &d, &f) == &a && lca(&a, &b, &e) == &b && isBst(&a)); int dia = 0; CHECK(height(&a, dia) == 3 && dia == 4); e.val = 6; CHECK(!isBst(&a)); e.val = 3; CHECK(!isBst(&a)); CHECK(isBst(nullptr)); }
    { ListNode a(1), b(2), c(3); a.next = &b; b.next = &c; CHECK(!hasLoop(&a)); auto* r = reverseList(&a); CHECK(r == &c && r->next == &b && b.next == &a && !a.next); a.next = &c; CHECK(hasLoop(&c)); CHECK(!reverseList(nullptr) && !hasLoop(nullptr)); }
    CHECK(mergeAll({{8, 10}, {1, 3}, {2, 6}, {15, 18}, {10, 11}}) == (vector<pair<int, int>>{{1, 6}, {8, 11}, {15, 18}}) && mergeAll({{1, 10}, {2, 3}}).size() == 1 && mergeAll({}).empty());
    for (int n = 0; n < 9; ++n) for (int k = 0; k < max(n, 1); ++k) { vector<int> a(n); for (int i = 0; i < n; ++i) a[i] = 2 * i; rotate(a.begin(), a.begin() + (n ? k : 0), a.end()); for (int x = -1; x <= 2 * n; ++x) { auto it = find(a.begin(), a.end(), x); CHECK(findRotated(a, x) == (it == a.end() ? -1 : int(it - a.begin()))); } }
    cout << "core C++ templates: all tests passed\n";
}
