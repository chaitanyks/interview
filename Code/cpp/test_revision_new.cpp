#undef NDEBUG
#include "revision_new.h"
#define CHECK(x) do { if (!(x)) { cerr << "FAILED line " << __LINE__ << ": " #x "\n"; exit(1); } } while (0)
mt19937 rng(7);
int rnd(int lo, int hi) { return uniform_int_distribution<int>(lo, hi)(rng); }
int main() {
    for (int round = 0; round < 3000; ++round) {                  // merge sort against brute force
        vector<int> a(rnd(0, 12));
        for (int& x : a) x = rnd(-5, 5);
        long long bad = 0;
        for (size_t i = 0; i < a.size(); ++i) for (size_t j = i + 1; j < a.size(); ++j) bad += a[i] > a[j];
        auto b = a, c = a;
        sort(c.begin(), c.end());
        CHECK(mergeSort(b, 0, int(b.size())) == bad && b == c);
    }
    for (int a = 0; a < 60; ++a) for (int b = 0; b < 60; ++b) CHECK(::gcd(a, b) == std::gcd(a, b));
    for (int x = 0; x < 20; ++x) for (int n = 0; n < 12; ++n) for (int m = 1; m < 30; ++m) {
        long long r = 1 % m; for (int i = 0; i < n; ++i) r = r * x % m;
        CHECK(powMod(x, n, m) == r);
    }
    CHECK(powMod(3'000'000'000LL, 5, 3'000'000'019LL) > 0);
    CHECK(primesUpTo(30) == vector<int>({2, 3, 5, 7, 11, 13, 17, 19, 23, 29}));
    CHECK(primesUpTo(0).empty() && primesUpTo(1).empty() && primesUpTo(1'000'000).size() == 78498);
    map<vector<int>, int> orders;                                 // every order equally likely
    for (int i = 0; i < 60000; ++i) { vector<int> a{1, 2, 3}; shuffleAll(a, rnd); ++orders[a]; }
    CHECK(orders.size() == 6); for (auto& o : orders) CHECK(abs(o.second - 10000) < 500);
    map<int, int> kept;
    for (int i = 0; i < 50000; ++i) for (int x : keepFair({0, 1, 2, 3, 4, 5, 6, 7, 8, 9}, 3, rnd)) ++kept[x];
    CHECK(kept.size() == 10); for (auto& k : kept) CHECK(abs(k.second - 15000) < 600);
    for (int round = 0; round < 4000; ++round) {                  // cycles against a topological sort
        int n = rnd(1, 6); vector<vector<int>> adj(n); vector<int> in(n);
        for (int e = rnd(0, 7); e > 0; --e) { int u = rnd(0, n - 1), v = rnd(0, n - 1); adj[u].push_back(v); ++in[v]; }
        vector<int> order; for (int u = 0; u < n; ++u) if (!in[u]) order.push_back(u);
        for (size_t i = 0; i < order.size(); ++i) for (int v : adj[order[i]]) if (--in[v] == 0) order.push_back(v);
        vector<int> state(n); bool cyc = false;
        for (int u = 0; u < n; ++u) if (!state[u] && hasCycle(adj, u, state)) { cyc = true; break; }
        CHECK(cyc == (int(order.size()) < n));
    }
    for (int round = 0; round < 3000; ++round) {                  // two sides, against all colourings
        int n = rnd(1, 7); vector<vector<int>> adj(n); vector<pair<int, int>> es;
        for (int e = rnd(0, 9); e > 0; --e) { int u = rnd(0, n - 1), v = rnd(0, n - 1); adj[u].push_back(v); adj[v].push_back(u); es.push_back({u, v}); }
        bool can = false;
        for (int m = 0; m < 1 << n && !can; ++m) { can = true; for (auto [u, v] : es) if ((m >> u & 1) == (m >> v & 1)) can = false; }
        vector<int> side(n); bool got = true;
        for (int u = 0; u < n && got; ++u) if (!side[u]) got = twoSides(adj, u, side);
        CHECK(got == can);
    }
    for (int round = 0; round < 2000; ++round) {                  // cheapest links against every subset
        int n = rnd(1, 5); vector<array<int, 3>> es;
        for (int e = rnd(0, 8); e > 0; --e) es.push_back({rnd(1, 9), rnd(0, n - 1), rnd(0, n - 1)});
        long long best = -1;
        for (int m = 0; m < 1 << es.size(); ++m) {
            UnionFind u(n); int left = n; long long cost = 0;
            for (size_t i = 0; i < es.size(); ++i) if (m >> i & 1) { cost += es[i][0]; left -= u.unite(es[i][1], es[i][2]); }
            if (left == 1 && (best < 0 || cost < best)) best = cost;
        }
        CHECK(cheapestLinks(n, es) == best);
    }
    { map<string, multiset<string>> to{{"JFK", {"SFO", "ATL"}}, {"SFO", {"ATL"}}, {"ATL", {"JFK", "SFO"}}}; vector<string> r;
      fly("JFK", r, to); reverse(r.begin(), r.end()); CHECK(r == vector<string>({"JFK", "ATL", "JFK", "SFO", "ATL", "SFO"})); }
    { map<string, multiset<string>> to{{"JFK", {"KUL", "NRT"}}, {"NRT", {"JFK"}}}; vector<string> r;       // dead end first
      fly("JFK", r, to); reverse(r.begin(), r.end()); CHECK(r == vector<string>({"JFK", "NRT", "JFK", "KUL"})); }
    { HashMap h; unordered_map<int, int> real; for (int i = 0; i < 20000; ++i) { int k = rnd(-3000, 3000), v = rnd(0, 99); h.put(k, v); real[k] = v; }
      for (int k = -3100; k <= 3100; ++k) { auto g = h.get(k); auto it = real.find(k); CHECK(g.has_value() == (it != real.end())); if (g) CHECK(*g == it->second); } }
    for (int round = 0; round < 6000; ++round) {                  // shortest stretch against brute force
        vector<int> a(rnd(0, 9)); for (int& x : a) x = rnd(-6, 8); int k = rnd(1, 14), best = -1;
        for (size_t i = 0; i < a.size(); ++i) { long long s = 0; for (size_t j = i; j < a.size(); ++j) if ((s += a[j]) >= k) { int len = int(j - i + 1); if (best < 0 || len < best) best = len; } }
        CHECK(shortestStretch(a, k) == best);
    }
    for (auto& w : vector<vector<string>>{{}, {""}, {"a#b", "", "12#", "#"}, {"hello", "world"}}) CHECK(decode(encode(w)) == w);
    { const long long INF = LLONG_MAX / 4; vector<vector<long long>> d{{0, 5, INF}, {INF, 0, 2}, {1, INF, 0}}; everyPair(d); CHECK(d[0][2] == 7 && d[1][0] == 3 && d[2][1] == 6); }
    cout << "new C++ code: all tests passed\n";
}
