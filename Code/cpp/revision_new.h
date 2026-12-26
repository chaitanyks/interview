// New topics for the revision document. Everything between [name] markers is printed.
#pragma once
#include "bits.h"

struct UnionFind {
    vector<int> parent, size;
    explicit UnionFind(int n) : parent(n), size(n, 1) {
        iota(parent.begin(), parent.end(), 0);
    }
    int find(int x) {
        while (parent[x] != x)
            x = parent[x] = parent[parent[x]];
        return x;
    }
    bool unite(int a, int b) {    // false if already joined
        a = find(a), b = find(b);
        if (a == b) return false;
        if (size[a] < size[b]) swap(a, b);
        parent[b] = a;
        size[a] += size[b];
        return true;
    }
};

// Sorts a[lo, hi) and counts pairs in the wrong order.
long long mergeSort(vector<int>& a, int lo, int hi) {
    if (hi - lo < 2) return 0;
    int mid = lo + (hi - lo) / 2;
    long long pairs = mergeSort(a, lo, mid)
                    + mergeSort(a, mid, hi);
    vector<int> out;
    for (int l = lo, r = mid; l < mid || r < hi;) {
        if (r == hi || (l < mid && a[l] <= a[r]))
            out.push_back(a[l++]);
        else {
            pairs += mid - l;     // all of these are larger
            out.push_back(a[r++]);
        }
    }
    copy(out.begin(), out.end(), a.begin() + lo);
    return pairs;
}

long long gcd(long long a, long long b) {
    return b ? gcd(b, a % b) : a;
}
long long powMod(long long x, long long n, long long m) {
    long long r = 1 % m;          // m up to about 3 billion
    for (x %= m; n > 0; n /= 2, x = x * x % m)
        if (n % 2) r = r * x % m;
    return r;
}
vector<int> primesUpTo(int n) {
    vector<char> crossed(n + 1);
    vector<int> primes;
    for (long long p = 2; p <= n; ++p) {
        if (crossed[p]) continue;
        primes.push_back(int(p));
        for (long long k = p * p; k <= n; k += p)
            crossed[k] = 1;
    }
    return primes;
}

template <class Pick>
void shuffleAll(vector<int>& a, Pick pick) {
    int n = int(a.size());
    // A fair shuffle. pick includes both ends.
    for (int i = n - 1; i > 0; --i)
        swap(a[i], a[pick(0, i)]);
}
template <class Pick>
vector<int> keepFair(const vector<int>& stream, int k, Pick pick) {
    vector<int> kept;
    int seen = 0;
    for (int x : stream) {
        // Keep k items of a stream, each equally likely.
        if (seen < k) kept.push_back(x);
        else if (int i = pick(0, seen); i < k) kept[i] = x;
        ++seen;
    }
    return kept;
}

// 0 = new, 1 = on the current path, 2 = finished.
// Call it for every node that's still 0.
bool hasCycle(const vector<vector<int>>& adj, int u,
              vector<int>& state) {
    state[u] = 1;
    for (int v : adj[u]) {
        if (state[v] == 1) return true;
        if (state[v] == 0 && hasCycle(adj, v, state))
            return true;
    }
    state[u] = 2;
    return false;
}

// An edge is {cost, a, b}.
long long cheapestLinks(int n,
                        vector<array<int, 3>> edges) {
    sort(edges.begin(), edges.end());
    UnionFind groups(n);
    long long total = 0;
    int used = 0;
    for (auto [cost, a, b] : edges)
        if (groups.unite(a, b)) total += cost, ++used;
    return used == n - 1 ? total : -1;    // -1: in pieces
}

// Use every ticket exactly once (332).
void fly(const string& at, vector<string>& route,
         map<string, multiset<string>>& to) {
    while (!to[at].empty()) {
        string next = *to[at].begin();
        to[at].erase(to[at].begin());
        fly(next, route, to);
    }
    route.push_back(at);          // reverse it at the end
}

class HashMap {                   // a list in each bucket
    vector<list<pair<int, int>>> buckets{16};
    size_t count = 0;
    list<pair<int, int>>& bucket(int key) {
        return buckets[hash<int>()(key) % buckets.size()];
    }
    void grow() {
        vector<list<pair<int, int>>> old(2 * buckets.size());
        old.swap(buckets);
        for (auto& b : old)
            for (auto& e : b) bucket(e.first).push_back(e);
    }
public:
    void put(int key, int value) {
        for (auto& e : bucket(key))
            if (e.first == key) { e.second = value; return; }
        if (4 * (count + 1) > 3 * buckets.size()) grow();
        bucket(key).push_back({key, value});
        ++count;                  // at most 75% full
    }
    optional<int> get(int key) {
        for (auto& e : bucket(key))
            if (e.first == key) return e.second;
        return nullopt;
    }
};

// Sum of at least k, negatives allowed (862).
int shortestStretch(const vector<int>& a, long long k) {
    int n = int(a.size()), best = n + 1;
    vector<long long> pre(n + 1);
    for (int i = 0; i < n; ++i) pre[i + 1] = pre[i] + a[i];
    deque<int> starts;            // prefix sums only rise
    for (int end = 0; end <= n; ++end) {
        while (!starts.empty()
               && pre[end] - pre[starts.front()] >= k) {
            best = min(best, end - starts.front());
            starts.pop_front();
        }
        while (!starts.empty()
               && pre[starts.back()] >= pre[end])
            starts.pop_back();
        starts.push_back(end);
    }
    return best <= n ? best : -1;
}

string encode(const vector<string>& words) {
    string out;                   // length first
    for (auto& w : words)
        out += to_string(w.size()) + '#' + w;
    return out;
}
vector<string> decode(const string& s) {
    vector<string> words;
    for (size_t i = 0; i < s.size();) {
        size_t mark = s.find('#', i);
        size_t length = stoul(s.substr(i, mark - i));
        words.push_back(s.substr(mark + 1, length));
        i = mark + 1 + length;
    }
    return words;
}

inline void everyPair(vector<vector<long long>>& d) {
    int n = int(d.size());
    // d[i][i] = 0. No link: 1e15, so a sum can't overflow
    for (int k = 0; k < n; ++k)   // the middle stop first
        for (int i = 0; i < n; ++i)
            for (int j = 0; j < n; ++j)
                d[i][j] = min(d[i][j], d[i][k] + d[k][j]);
}

bool twoSides(const vector<vector<int>>& adj, int u,
              vector<int>& side, int mine = 1) {
    side[u] = mine;               // 0 = not visited yet
    for (int v : adj[u]) {
        if (side[v] == mine) return false;
        if (side[v] == 0 && !twoSides(adj, v, side, -mine))
            return false;
    }
    return true;                  // once for each part
}
