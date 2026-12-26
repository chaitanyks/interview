// Runs every function of the DSA guide. Most are compared with a slow version that is easy to trust.
#include "dsa_guide.h"
#include <cmath>
#include <cstdio>

static long long checks = 0;
static mt19937 rng(20261224);
static int pick(int lo, int hi) { return uniform_int_distribution<int>(lo, hi)(rng); }
#define CHECK(...) do { ++checks; if (!(__VA_ARGS__)) { printf("FAILED line %d: %s\n", __LINE__, #__VA_ARGS__); exit(1); } } while (0)

static long long calls7 = 0;
int rand7() { ++calls7; return pick(1, 7); }

static vector<int> randomArray(int n, int lo, int hi) { vector<int> a(n); for (int& x : a) x = pick(lo, hi); return a; }
static string randomWord(int n, char last) { string s(n, 'a'); for (char& c : s) c = char(pick('a', last)); return s; }

static vector<Node*> randomTree(int n, int lo, int hi) {
    vector<Node*> all;
    for (int i = 0; i < n; ++i) {
        Node* t = new Node(pick(lo, hi));
        while (!all.empty()) {
            Node* p = all[pick(0, int(all.size()) - 1)];
            Node*& side = pick(0, 1) ? p->left : p->right;
            if (!side) { side = t; break; }
        }
        all.push_back(t);
    }
    return all;
}
static void walk(Node* t, vector<int>& out) { if (t) { walk(t->left, out); out.push_back(t->val); walk(t->right, out); } }
static int slowPaths(Node* t, long long left) {            // paths that start exactly here
    if (!t) return 0;
    return (t->val == left) + slowPaths(t->left, left - t->val) + slowPaths(t->right, left - t->val);
}

static void first() {
    CHECK(fewestSteps({{0, 0, 0}, {1, 1, 0}, {0, 0, 0}, {0, 1, 1}, {0, 0, 0}}, 1) == 6);
    CHECK(fewestSteps({{0, 1, 1}, {1, 1, 1}, {1, 0, 0}}, 1) == -1 && fewestSteps({{0}}, 0) == 0);
    CHECK(fewestSteps({{0, 1, 0}, {0, 1, 0}}, 1) == 3 && fewestSteps({{0, 1, 0}, {0, 1, 0}}, 0) == -1);
    for (int round = 0; round < 1500; ++round) {
        auto a = randomArray(pick(1, 9), -4, 4);
        int k = pick(-6, 6), slow = 0;
        for (size_t i = 0; i < a.size(); ++i) for (int j = int(i), s = 0; j < int(a.size()); ++j) slow += (s += a[j]) == k;
        CHECK(subarraysWithSum(a, k) == slow);
        auto p = randomArray(pick(1, 9), 1, 4);
        int kinds = pick(1, 4);
        long long most = 0;
        for (size_t i = 0; i < p.size(); ++i) { set<int> in; for (size_t j = i; j < p.size(); ++j) { in.insert(p[j]); most += int(in.size()) <= kinds; } }
        CHECK(atMostKinds(p, kinds) == most);
        set<array<int, 3>> triples;
        for (size_t i = 0; i < a.size(); ++i) for (size_t j = i + 1; j < a.size(); ++j) for (size_t l = j + 1; l < a.size(); ++l)
            if (a[i] + a[j] + a[l] == 0) { array<int, 3> t{a[i], a[j], a[l]}; sort(t.begin(), t.end()); triples.insert(t); }
        auto got = threeSum(a);
        CHECK(got.size() == triples.size() && set<array<int, 3>>(got.begin(), got.end()) == triples);
        auto x = randomArray(pick(0, 5), -9, 9), y = randomArray(pick(1, 5), -9, 9);
        sort(x.begin(), x.end()); sort(y.begin(), y.end());
        vector<int> all(x); all.insert(all.end(), y.begin(), y.end()); sort(all.begin(), all.end());
        double mid = all.size() % 2 ? all[all.size() / 2] : (all[all.size() / 2 - 1] + all[all.size() / 2]) / 2.0;
        CHECK(medianOfTwo(x, y) == mid);
        auto h = randomArray(pick(1, 9), 0, 6);
        int area = 0;
        for (size_t i = 0; i < h.size(); ++i) for (int j = int(i), low = 99; j < int(h.size()); ++j) { low = min(low, h[j]); area = max(area, low * (j - int(i) + 1)); }
        CHECK(largestRectangle(h) == area);
        int w = pick(1, int(a.size()));
        vector<int> tops;
        for (size_t i = 0; i + w <= a.size(); ++i) tops.push_back(*max_element(a.begin() + i, a.begin() + i + w));
        CHECK(windowMax(a, w) == tops);
        vector<int> wait(h.size());
        for (size_t i = 0; i < h.size(); ++i) for (size_t j = i + 1; j < h.size(); ++j) if (h[j] > h[i]) { wait[i] = int(j - i); break; }
        CHECK(daysUntilWarmer(h) == wait);
        vector<int> rise(a.size(), 1);
        for (size_t i = 0; i < a.size(); ++i) for (size_t j = 0; j < i; ++j) if (a[j] < a[i]) rise[i] = max(rise[i], rise[j] + 1);
        CHECK(longestRising(a) == *max_element(rise.begin(), rise.end()));
        auto o = randomArray(pick(1, 6), 1, 4), n = o;
        nextOrder(o);
        next_permutation(n.begin(), n.end());
        CHECK(o == n);
        MedianFinder mf;
        vector<int> so;
        for (int v : a) { mf.add(v); so.insert(upper_bound(so.begin(), so.end(), v), v); size_t m = so.size(); CHECK(mf.median() == (m % 2 ? so[m / 2] : (so[m / 2 - 1] + so[m / 2]) / 2.0)); }
        Fenwick f(int(a.size()));
        for (size_t i = 0; i < a.size(); ++i) f.add(int(i), a[i]);
        for (size_t i = 0; i <= a.size(); ++i) CHECK(f.sum(int(i)) == accumulate(a.begin(), a.begin() + i, 0));
        string t(pick(1, 12), 'a'), q(pick(1, 3), 'a');
        for (char& c : t) c = char(pick('a', 'b'));
        for (char& c : q) c = char(pick('a', 'b'));
        CHECK(findFirst(t, q) == (t.find(q) == string::npos ? -1 : int(t.find(q))));
    }
    CHECK(minWindow("ADOBECODEBANC", "ABC") == "BANC" && minWindow("a", "aa").empty() && minWindow("a", "a") == "a");
    CHECK(slowestSpeed({3, 6, 7, 11}, 8) == 4 && slowestSpeed({30, 11, 23, 4, 20}, 5) == 30 && slowestSpeed({30, 11, 23, 4, 20}, 6) == 23);
    LruCache lru(2); lru.put(1, 1); lru.put(2, 2); CHECK(lru.get(1) == 1); lru.put(3, 3); CHECK(lru.get(2) == -1); lru.put(4, 4); CHECK(lru.get(1) == -1 && lru.get(3) == 3 && lru.get(4) == 4);
    LfuCache lfu(2); lfu.put(1, 1); lfu.put(2, 2); CHECK(lfu.get(1) == 1); lfu.put(3, 3); CHECK(lfu.get(2) == -1 && lfu.get(3) == 3); lfu.put(4, 4); CHECK(lfu.get(1) == -1 && lfu.get(3) == 3 && lfu.get(4) == 4);
    RandomSet rs; CHECK(rs.insert(1) && !rs.erase(2) && rs.insert(2) && !rs.insert(2) && rs.erase(1) && rs.random() == 2);
    Node *root = new Node(-10), *twenty = new Node(20);
    root->left = new Node(9); root->right = twenty; twenty->left = new Node(15); twenty->right = new Node(7);
    CHECK(maxPathSum(root) == 42 && maxPathSum(new Node(-3)) == -3 && inorder(root) == (vector<int>{9, -10, 15, 20, 7}));
    string saved; save(root, saved); stringstream in(saved); string again; save(load(in), again); CHECK(saved == again);
    CHECK(busiestRoom(2, {{0, 10}, {1, 5}, {2, 7}, {3, 4}}) == 0 && busiestRoom(3, {{1, 20}, {2, 10}, {3, 5}, {4, 9}, {6, 8}}) == 1);
    auto list = [](vector<int> v) { ListNode s(0), *t = &s; for (int x : v) t = t->next = new ListNode(x); return s.next; };
    vector<int> merged; for (ListNode* t = mergeLists({list({1, 4, 5}), list({1, 3, 4}), nullptr, list({2, 6})}); t; t = t->next) merged.push_back(t->val);
    CHECK((merged == vector<int>{1, 1, 2, 3, 4, 4, 5, 6}));
    CHECK(minutesToRot({{2, 1, 1}, {1, 1, 0}, {0, 1, 1}}) == 4 && minutesToRot({{2, 1, 1}, {0, 1, 1}, {1, 0, 1}}) == -1 && minutesToRot({{0, 2}}) == 0);
    CHECK(letterOrder({"wrt", "wrf", "er", "ett", "rftt"}) == "wertf" && letterOrder({"z", "x", "z"}).empty() && letterOrder({"abc", "ab"}).empty() && letterOrder({"z", "x"}) == "zx");
    UnionFind uf(4); CHECK(uf.unite(0, 1) && !uf.unite(1, 0) && uf.unite(2, 3) && uf.groups == 2 && uf.find(0) != uf.find(3));
    CHECK((distances({{{1, 4}, {2, 1}}, {}, {{1, 2}}, {}}, 0) == vector<long long>{0, 3, 1, LLONG_MAX}));
    CHECK(cheapest(4, {{0, 1, 100}, {1, 2, 100}, {2, 0, 100}, {1, 3, 600}, {2, 3, 200}}, 0, 3, 1) == 700 && cheapest(3, {{0, 1, 100}, {1, 2, 100}, {0, 2, 500}}, 0, 2, 0) == 500);
    CHECK(roomsNeeded({{0, 30}, {5, 10}, {15, 20}}) == 2 && roomsNeeded({{7, 10}, {2, 4}}) == 1 && roomsNeeded({{1, 3}, {3, 5}}) == 1);
    vector<string> board{"ABCE", "SFCS", "ADEE"};
    auto spells = [&](string w) { for (int r = 0; r < 3; ++r) for (int c = 0; c < 4; ++c) if (canSpell(board, w, r, c)) return true; return false; };
    CHECK(spells("ABCCED") && spells("SEE") && !spells("ABCB") && board[0] == "ABCE");
    CHECK(bestProfit({{3, 1, 50}, {4, 2, 10}, {5, 3, 40}, {6, 3, 70}}) == 120 && bestProfit({{2, 1, 5}, {3, 1, 6}, {4, 1, 4}}) == 6);
    CHECK(maxProfit({1, 2, 3, 0, 2}) == 3 && maxProfit({1}) == 0 && maxCoins({3, 1, 5, 8}) == 167 && maxCoins({1, 5}) == 10);
    Node* house = new Node(3); house->left = new Node(2); house->right = new Node(3); house->left->right = new Node(3); house->right->right = new Node(1);
    CHECK(max(rob(house).first, rob(house).second) == 7);
    CHECK(shortestTour({{1, 2, 3}, {0}, {0}, {0}}) == 4 && shortestTour({{1}, {0, 2, 4}, {1, 3, 4}, {2}, {1, 2}}) == 4 && shortestTour({{}}) == 0);
    auto words = findWords({"oaan", "etae", "ihkr", "iflv"}, {"oath", "pea", "eat", "rain"}); sort(words.begin(), words.end());
    CHECK((words == vector<string>{"eat", "oath"}));
    CHECK(fewestJumps({2, 3, 1, 1, 4}) == 2 && fewestJumps({2, 3, 0, 1, 4}) == 2 && fewestJumps({0}) == 0);
    CHECK(fabs(power(2, 10) - 1024) < 1e-9 && fabs(power(2, -2) - 0.25) < 1e-12 && fabs(power(1, INT_MIN) - 1) < 1e-12);
    CHECK(maxSubarray({-3, -1}) == -1 && editDistance("horse", "ros") == 3 && largestSquare({"10100", "10111", "11111", "10010"}) == 4);
}

static void second() {
    for (int round = 0; round < 4000; ++round) {           // arrays
        auto a = randomArray(pick(1, 9), -6, 6);
        int best = INT_MIN;
        for (size_t i = 0; i < a.size(); ++i) for (size_t j = i, sum = 0; j < a.size(); ++j) { sum += a[j]; best = max(best, int(sum)); }
        CHECK(maxSubarray(a) == best);
        vector<int> others(a.size(), 1);
        for (size_t i = 0; i < a.size(); ++i) for (size_t j = 0; j < a.size(); ++j) if (i != j) others[i] *= a[j];
        CHECK(productExceptSelf(a) == others);
        set<int> have(a.begin(), a.end());
        int gap = 1;
        while (have.count(gap)) ++gap;
        CHECK(firstMissingPositive(a) == gap);
        auto c = randomArray(pick(0, 9), 0, 2), sorted = c;
        sort(sorted.begin(), sorted.end());
        sortThree(c);
        CHECK(c == sorted);
        int k = pick(1, int(a.size()));
        auto down = a;
        sort(down.rbegin(), down.rend());
        CHECK(kthLargest(a, k) == down[k - 1]);
        auto up = a;
        sort(up.begin(), up.end());
        int x = pick(-7, 7);
        auto at = find(up.begin(), up.end(), x);
        pair<int, int> want{-1, -1};
        if (at != up.end()) want = {int(at - up.begin()), int(up.rend() - find(up.rbegin(), up.rend(), x)) - 1};
        CHECK(firstAndLast(up, x) == want);
    }
    CHECK(firstMissingPositive({}) == 1);
    CHECK(maxSubarray({-2, 1, -3, 4, -1, 2, 1, -5, 4}) == 6);
    CHECK((firstAndLast({5, 7, 7, 8, 8, 10}, 8) == pair<int, int>{3, 4}));

    for (int rows = 1; rows <= 6; ++rows) for (int cols = 1; cols <= 6; ++cols) {
        vector<vector<int>> m(rows, vector<int>(cols));
        int id = 0;
        for (auto& row : m) for (int& v : row) v = id++;
        vector<int> slow;
        vector<vector<char>> seen(rows, vector<char>(cols));
        int r = 0, c = 0, dr = 0, dc = 1;
        for (int i = 0; i < rows * cols; ++i) {
            slow.push_back(m[r][c]);
            seen[r][c] = 1;
            int nr = r + dr, nc = c + dc;
            if (nr < 0 || nc < 0 || nr == rows || nc == cols || seen[nr][nc]) { swap(dr, dc); dc = -dc; nr = r + dr; nc = c + dc; }
            r = nr; c = nc;
        }
        CHECK(spiral(m) == slow);
    }

    for (int round = 0; round < 2000; ++round) {           // range updates
        int n = pick(1, 8);
        vector<array<int, 3>> updates;
        vector<long long> slow(n);
        for (int i = pick(0, 6); i > 0; --i) {
            int l = pick(0, n - 1), r = pick(l, n - 1), v = pick(-5, 5);
            updates.push_back({l, r, v});
            for (int j = l; j <= r; ++j) slow[j] += v;
        }
        CHECK(applyAll(n, updates) == slow);
    }

    for (int round = 0; round < 4000; ++round) {           // strings
        string s = randomWord(pick(1, 9), pick(0, 1) ? 'b' : 'd');
        size_t longest = 0;
        for (size_t i = 0; i < s.size(); ++i) for (size_t len = 1; i + len <= s.size(); ++len) {
            string t = s.substr(i, len);
            if (t == string(t.rbegin(), t.rend())) longest = max(longest, len);
        }
        string got = longestPalindrome(s);
        CHECK(got.size() == longest && got == string(got.rbegin(), got.rend()) && s.find(got) != string::npos);
    }
    CHECK(parseInt("42") == 42 && parseInt("   -042") == -42 && parseInt("1337c0d3") == 1337 && parseInt("0-1") == 0);
    CHECK(parseInt("words and 987") == 0 && parseInt("") == 0 && parseInt("+-12") == 0 && parseInt("-") == 0);
    CHECK(parseInt("-91283472332") == INT_MIN && parseInt("91283472332") == INT_MAX);
    CHECK(parseInt("2147483647") == INT_MAX && parseInt("2147483648") == INT_MAX && parseInt("-2147483648") == INT_MIN && parseInt("-2147483647") == -INT_MAX);
    CHECK(parseInt("99999999999999999999999999") == INT_MAX);
    CHECK((justify({"This", "is", "an", "example", "of", "text", "justification."}, 16) == vector<string>{"This    is    an", "example  of text", "justification.  "}));
    CHECK((justify({"What", "must", "be", "acknowledgment", "shall", "be"}, 16) == vector<string>{"What   must   be", "acknowledgment  ", "shall be        "}));
    CHECK((justify({"Science", "is", "what", "we", "understand", "well", "enough", "to", "explain", "to", "a", "computer.", "Art", "is", "everything", "else", "we", "do"}, 20)
        == vector<string>{"Science  is  what we", "understand      well", "enough to explain to", "a  computer.  Art is", "everything  else  we", "do                  "}));
    for (int round = 0; round < 3000; ++round) {           // text: rules that must always hold
        int width = pick(5, 14);
        vector<string> words;
        for (int i = pick(1, 10); i > 0; --i) words.push_back(randomWord(pick(1, 5), 'z'));
        auto lines = justify(words, width);
        vector<string> back;
        for (size_t l = 0; l < lines.size(); ++l) {
            CHECK(int(lines[l].size()) == width && lines[l][0] != ' ');
            stringstream in(lines[l]);
            size_t before = back.size();
            for (string w; in >> w;) back.push_back(w);
            if (l + 1 < lines.size()) {                    // greedy: the next word didn't fit
                size_t used = back.size() - before - 1;
                for (size_t i = before; i < back.size(); ++i) used += back[i].size();
                CHECK(used + 1 + words[back.size()].size() > size_t(width));
                if (back.size() - before > 1) CHECK(lines[l].back() != ' ');
                vector<int> gaps;                          // gaps differ by at most 1, wider ones first
                for (size_t i = 0; i < lines[l].size();) { size_t j = i; while (j < lines[l].size() && lines[l][j] == ' ') ++j; if (j > i && j < lines[l].size()) gaps.push_back(int(j - i)); i = max(j, i + 1); }
                for (size_t i = 1; i < gaps.size(); ++i) CHECK(gaps[i - 1] >= gaps[i] && gaps[0] - gaps[i] <= 1);
            }
        }
        CHECK(back == words);
    }

    for (int n = 0; n <= 12; ++n) for (int k = 1; k <= 13; ++k) {     // lists
        ListNode start(0), *tail = &start;
        vector<int> slow(n);
        for (int i = 0; i < n; ++i) { tail = tail->next = new ListNode(i); slow[i] = i; }
        for (int i = 0; i + k <= n; i += k) reverse(slow.begin() + i, slow.begin() + i + k);
        vector<int> got;
        for (ListNode* t = reverseGroups(start.next, k); t; t = t->next) got.push_back(t->val);
        CHECK(got == slow);
    }

    for (int round = 0; round < 3000; ++round) {           // trees
        auto nodes = randomTree(pick(1, 12), -3, 3);
        long long target = pick(-5, 5);
        int slow = 0;
        for (Node* t : nodes) slow += slowPaths(t, target);
        unordered_map<long long, int> seen{{0, 1}};
        CHECK(pathsWithSum(nodes[0], target, 0, seen) == slow);
        vector<int> order, after;
        walk(nodes[0], order);
        CHECK(inorderNoStack(nodes[0]) == order);
        walk(nodes[0], after);
        CHECK(after == order);                             // the tree is as it was
        for (Node* t : nodes) delete t;
    }
    CHECK(inorderNoStack(nullptr).empty());

    for (int round = 0; round < 2000; ++round) {           // arrows: compare with Bellman-Ford
        int rows = pick(1, 5), cols = pick(1, 5);
        vector<vector<int>> g(rows, vector<int>(cols));
        for (auto& row : g) for (int& v : row) v = pick(1, 4);
        const int dr[] = {0, 0, 1, -1}, dc[] = {1, -1, 0, 0};
        vector<int> cost(rows * cols, 1000);
        cost[0] = 0;
        for (int i = 0; i < rows * cols; ++i) for (int r = 0; r < rows; ++r) for (int c = 0; c < cols; ++c) for (int d = 0; d < 4; ++d) {
            int nr = r + dr[d], nc = c + dc[d];
            if (nr < 0 || nc < 0 || nr == rows || nc == cols) continue;
            cost[nr * cols + nc] = min(cost[nr * cols + nc], cost[r * cols + c] + (g[r][c] != d + 1));
        }
        CHECK(fewestChanges(g) == cost.back());
    }

    for (int round = 0; round < 2000; ++round) {           // bridges: remove a link and count the pieces
        int n = pick(1, 8);
        set<pair<int, int>> links;
        for (int i = pick(0, 12); i > 0; --i) { int a = pick(0, n - 1), b = pick(0, n - 1); if (a != b) links.insert({min(a, b), max(a, b)}); }
        auto pieces = [&](pair<int, int> skip) {
            vector<int> group(n);
            iota(group.begin(), group.end(), 0);
            for (int i = 0; i < n; ++i) for (auto [a, b] : links) if (pair(a, b) != skip) group[a] = group[b] = min(group[a], group[b]);
            return set<int>(group.begin(), group.end()).size();
        };
        vector<vector<int>> adj(n);
        for (auto [a, b] : links) { adj[a].push_back(b); adj[b].push_back(a); }
        set<pair<int, int>> slow, got;
        for (auto e : links) if (pieces(e) > pieces({-1, -1})) slow.insert(e);
        for (auto [a, b] : Bridges(adj).found) got.insert({min(a, b), max(a, b)});
        CHECK(got == slow);
    }

    for (int round = 0; round < 500; ++round) {            // bookings
        Calendar calendar;
        vector<char> busy(40);
        for (int i = 0; i < 20; ++i) {
            int s = pick(0, 38), e = pick(s + 1, 39);
            bool open = none_of(busy.begin() + s, busy.begin() + e, [](char b) { return b != 0; });
            CHECK(calendar.book(s, e) == open);
            if (open) fill(busy.begin() + s, busy.begin() + e, char(1));
        }
    }

    for (int round = 0; round < 1500; ++round) {           // choosing
        auto a = randomArray(pick(1, 9), 1, 6);
        sort(a.begin(), a.end());
        int target = pick(1, 15);
        set<vector<int>> slow;
        bool reach = false;
        for (int bits = 0; bits < 1 << a.size(); ++bits) {
            vector<int> chosen;
            for (size_t i = 0; i < a.size(); ++i) if (bits >> i & 1) chosen.push_back(a[i]);
            if (accumulate(chosen.begin(), chosen.end(), 0) == target) { slow.insert(chosen); reach = true; }
        }
        vector<int> now;
        vector<vector<int>> out;
        combine(a, target, 0, now, out);
        CHECK(out.size() == slow.size() && set<vector<int>>(out.begin(), out.end()) == slow);
        CHECK(canReach(a, target) == reach);
        CHECK(canReach(a, 0));
        set<int> kinds(a.begin(), a.end());
        vector<int> coins(kinds.begin(), kinds.end()), level(target + 1, -1);
        level[0] = 0;                                      // BFS over totals
        queue<int> q({0});
        while (!q.empty()) { int t = q.front(); q.pop(); for (int c : coins) if (t + c <= target && level[t + c] < 0) { level[t + c] = level[t] + 1; q.push(t + c); } }
        CHECK(fewestCoins(coins, target) == level[target]);
    }
    CHECK(fewestCoins({2}, 3) == -1 && fewestCoins({1, 2, 5}, 11) == 3 && fewestCoins({5}, 0) == 0);

    function<int(const string&, const string&)> slowEdit = [&](const string& a, const string& b) -> int {
        if (a.empty() || b.empty()) return int(a.size() + b.size());
        if (a.back() == b.back()) return slowEdit(a.substr(0, a.size() - 1), b.substr(0, b.size() - 1));
        return 1 + min({slowEdit(a.substr(0, a.size() - 1), b), slowEdit(a, b.substr(0, b.size() - 1)), slowEdit(a.substr(0, a.size() - 1), b.substr(0, b.size() - 1))});
    };
    for (int round = 0; round < 800; ++round) {
        string a = randomWord(pick(0, 6), 'c'), b = randomWord(pick(0, 6), 'c');
        CHECK(editDistance(a, b) == slowEdit(a, b));
    }
    CHECK(editDistance("horse", "ros") == 3 && editDistance("intention", "execution") == 5);

    for (int round = 0; round < 1500; ++round) {
        int rows = pick(1, 6), cols = pick(1, 6), slow = 0;
        vector<string> g(rows, string(cols, '0'));
        for (auto& row : g) for (char& c : row) c = pick(0, 3) ? '1' : '0';
        for (int r = 0; r < rows; ++r) for (int c = 0; c < cols; ++c) for (int s = 1; r + s <= rows && c + s <= cols; ++s) {
            bool full = true;
            for (int i = r; i < r + s; ++i) for (int j = c; j < c + s; ++j) full &= g[i][j] == '1';
            if (full) slow = max(slow, s * s);
        }
        CHECK(largestSquare(g) == slow);
    }

    for (int round = 0; round < 300; ++round) {            // designed structures against plain copies
        TimeMap tm;
        vector<tuple<string, string, int>> log;
        for (int time = 1, i = 0; i < 40; ++i) {
            string key(1, char(pick('a', 'c')));
            if (pick(0, 1)) { time += pick(1, 3); string v = to_string(pick(1, 99)); tm.set(key, v, time); log.push_back({key, v, time}); }
            int ask = pick(0, time + 2);
            string want;
            for (auto& [k, v, t] : log) if (k == key && t <= ask) want = v;
            CHECK(tm.get(key, ask) == want);
        }
        int n = pick(1, 5);
        SnapshotArray sa(n);
        vector<int> now(n);
        vector<vector<int>> saved;
        for (int i = 0; i < 60; ++i) {
            int what = pick(0, 3), at = pick(0, n - 1);
            if (what < 2) { now[at] = pick(0, 99); sa.set(at, now[at]); }
            else if (what == 2) { CHECK(sa.snap() == int(saved.size())); saved.push_back(now); }
            else if (!saved.empty()) { int s = pick(0, int(saved.size()) - 1); CHECK(sa.get(at, s) == saved[s][at]); }
        }
        FreqStack fs;
        vector<int> pushed;
        for (int i = 0; i < 60; ++i) {
            if (pushed.empty() || pick(0, 2)) { int x = pick(1, 4); fs.push(x); pushed.push_back(x); continue; }
            map<int, int> count;
            int most = 0;
            for (int x : pushed) most = max(most, ++count[x]);
            size_t at = pushed.size();
            while (count[pushed[--at]] != most) {}
            int want = pushed[at];
            pushed.erase(pushed.begin() + long(at));
            CHECK(fs.pop() == want);
        }
        StockPrice sp;
        map<int, int> prices;
        for (int i = 0; i < 40; ++i) {
            int time = pick(1, 12), price = pick(1, 20);
            sp.update(time, price);
            prices[time] = price;
            int lo = INT_MAX, hi = 0;
            for (auto [t, p] : prices) { lo = min(lo, p); hi = max(hi, p); }
            CHECK(sp.current() == prices.rbegin()->second && sp.lowest() == lo && sp.highest() == hi);
        }
    }

    vector<int> seen(11);                                  // rand10 should be even
    for (int i = 0; i < 200000; ++i) { int r = rand10(); CHECK(r >= 1 && r <= 10); ++seen[r]; }
    for (int r = 1; r <= 10; ++r) CHECK(abs(seen[r] - 20000) < 800);
    CHECK(calls7 > 200000 * 2.40 && calls7 < 200000 * 2.50);          // 2 * 49 / 40 = 2.45 calls each

    for (int round = 0; round < 600; ++round) {
        auto a = randomArray(pick(1, 14), -50, 50);
        MaxTree tree(a);
        for (int i = 0; i < 30; ++i) {
            if (pick(0, 1)) { int at = pick(0, int(a.size()) - 1); a[at] = pick(-50, 50); tree.set(at, a[at]); }
            int l = pick(0, int(a.size()) - 1), r = pick(l + 1, int(a.size()));
            CHECK(tree.best(l, r) == *max_element(a.begin() + l, a.begin() + r));
        }
        int n = pick(1, 20);
        vector<int> parent(n, -1);
        for (int v = 1; v < n; ++v) parent[v] = pick(0, v - 1);
        Ancestors up(parent);
        for (int v = 0; v < n; ++v) for (int k = 0; k <= n + 3; ++k) {
            int at = v;
            for (int i = 0; i < k && at >= 0; ++i) at = parent[at];
            CHECK(up.kth(v, k) == at);
        }
        vector<int> depth(n);
        for (int v = 1; v < n; ++v) depth[v] = depth[parent[v]] + 1;
        for (int a = 0; a < n; ++a) for (int b = 0; b < n; ++b) {
            int x = a, y = b;
            while (x != y) if (depth[x] >= depth[y]) x = parent[x]; else y = parent[y];
            CHECK(up.common(a, b, depth) == x);
        }
        RangeModule rm;
        vector<char> on(30);
        for (int i = 0; i < 40; ++i) {
            int l = pick(0, 28), r = pick(l + 1, 29), what = pick(0, 2);
            if (what == 0) { rm.add(l, r); fill(on.begin() + l, on.begin() + r, char(1)); }
            if (what == 1) { rm.remove(l, r); fill(on.begin() + l, on.begin() + r, char(0)); }
            int x = pick(0, 28), y = pick(x + 1, 29);
            CHECK(rm.has(x, y) == all_of(on.begin() + x, on.begin() + y, [](char c) { return c != 0; }));
        }
    }
    CHECK((split("a,b,,c", ',') == vector<string>{"a", "b", "", "c"}));
    unordered_set<pair<int, int>, PairHash> cells{{1, 2}, {2, 1}, {-1, 5}};
    CHECK(cells.count({2, 1}) && cells.count({-1, 5}) && !cells.count({5, -1}));
    PairHash h;
    unordered_set<size_t> hashes;
    for (int r = -50; r < 50; ++r) for (int c = -50; c < 50; ++c) hashes.insert(h({r, c}));
    CHECK(hashes.size() == 10000);
    vector<pair<string, int>> people{{"bo", 3}, {"al", 3}, {"cy", 9}};
    map<int, string> m{{1, "one"}, {7, "seven"}};
    examples(people, m);
    CHECK(people[0].first == "cy" && people[1].first == "al" && people[2].first == "bo");
}

static void third() {
    for (int round = 0; round < 2000; ++round) {           // trees, level by level
        auto nodes = randomTree(pick(1, 12), 0, 9);
        vector<vector<int>> slow;
        function<void(Node*, size_t)> go = [&](Node* t, size_t depth) {
            if (!t) return;
            if (slow.size() == depth) slow.emplace_back();
            slow[depth].push_back(t->val);
            go(t->left, depth + 1); go(t->right, depth + 1);
        };
        go(nodes[0], 0);
        CHECK(levels(nodes[0]) == slow);
        for (Node* t : nodes) delete t;
    }
    CHECK(levels(nullptr).empty());

    for (int round = 0; round < 500; ++round) {            // stack with its smallest value
        MinStack fast;
        vector<int> slow;
        for (int i = 0; i < 30; ++i) {
            if (slow.empty() || pick(0, 2)) { int x = pick(-9, 9); fast.push(x); slow.push_back(x); }
            else { fast.pop(); slow.pop_back(); }
            if (!slow.empty()) CHECK(fast.top() == slow.back() && fast.smallest() == *min_element(slow.begin(), slow.end()));
        }
    }

    for (int round = 0; round < 3000; ++round) {
        auto w = randomArray(pick(1, 9), 0, 9);            // water between two walls
        int most = 0;
        for (int l = 0; l < int(w.size()); ++l) for (int r = l + 1; r < int(w.size()); ++r) most = max(most, (r - l) * min(w[l], w[r]));
        CHECK(mostWater(w) == most);
        auto p = randomArray(pick(1, 7), 1, 9);            // at most k trades: try them all
        int k = pick(0, 4);
        function<int(size_t, int)> trade = [&](size_t from, int left) {
            int best = 0;
            if (left) for (size_t i = from; i < p.size(); ++i) for (size_t j = i + 1; j < p.size(); ++j) best = max(best, p[j] - p[i] + trade(j, left - 1));
            return best;
        };
        CHECK(maxProfit(p, k) == trade(0, k));
        CHECK(atMostKinds(w, -1) == 0 && atMostKinds(w, 0) == 0);
    }
    CHECK(threeSum({INT_MAX, INT_MAX, 2}).empty() && threeSum({0, 0, 0, 0}).size() == 1);

    for (int round = 0; round < 1500; ++round) {           // places on a shortest way: walk every way
        int n = pick(2, 6);
        vector<vector<pair<int, int>>> adj(n);
        for (int i = pick(1, 9); i > 0; --i) { int u = pick(0, n - 1), v = pick(0, n - 1), w = pick(1, 4); if (u != v) { adj[u].push_back({v, w}); adj[v].push_back({u, w}); } }
        int a = pick(0, n - 1), b = pick(0, n - 1);
        long long best = LLONG_MAX;
        set<int> slow, way;
        function<void(int, long long)> go = [&](int u, long long cost) {
            way.insert(u);
            if (u == b) { if (cost < best) { best = cost; slow.clear(); } if (cost == best) slow.insert(way.begin(), way.end()); }
            else for (auto [v, w] : adj[u]) if (!way.count(v)) go(v, cost + w);
            way.erase(u);
        };
        go(a, 0);
        auto got = onShortestWay(adj, a, b);
        CHECK(set<int>(got.begin(), got.end()) == slow);
    }

    for (int round = 0; round < 3000; ++round) {           // the hint for 778: max(d, w), and the first cell counts
        int n = pick(1, 4), cells = n * n;
        vector<int> h(cells);
        iota(h.begin(), h.end(), 0);
        shuffle(h.begin(), h.end(), rng);
        const int dr[] = {0, 0, 1, -1}, dc[] = {1, -1, 0, 0};
        vector<int> dist(cells, INT_MAX);
        priority_queue<pair<int, int>, vector<pair<int, int>>, greater<>> heap;
        heap.push({dist[0] = h[0], 0});
        while (!heap.empty()) {
            auto [d, u] = heap.top();
            heap.pop();
            if (d > dist[u]) continue;
            for (int i = 0; i < 4; ++i) {
                int r = u / n + dr[i], c = u % n + dc[i];
                if (r < 0 || c < 0 || r == n || c == n) continue;
                int v = r * n + c;
                if (max(d, h[v]) < dist[v]) heap.push({dist[v] = max(d, h[v]), v});
            }
        }
        int time = 0;                                      // slow: raise the water one step at a time
        for (;; ++time) {
            vector<char> seen(cells);
            function<void(int)> swim = [&](int u) {
                if (h[u] > time || seen[u]) return;
                seen[u] = 1;
                for (int i = 0; i < 4; ++i) { int r = u / n + dr[i], c = u % n + dc[i]; if (r >= 0 && c >= 0 && r < n && c < n) swim(r * n + c); }
            };
            swim(0);
            if (seen[cells - 1]) break;
        }
        CHECK(dist[cells - 1] == time);
    }

    for (int round = 0; round < 3000; ++round) {           // the hint for 354: equal widths from tall to short
        vector<pair<int, int>> e(pick(1, 7));
        for (auto& [w, h] : e) { w = pick(1, 4); h = pick(1, 4); }
        int slow = 0;
        for (int bits = 1; bits < 1 << e.size(); ++bits) {
            vector<pair<int, int>> in;
            for (size_t i = 0; i < e.size(); ++i) if (bits >> i & 1) in.push_back(e[i]);
            sort(in.begin(), in.end());
            bool fits = true;
            for (size_t i = 1; i < in.size(); ++i) fits &= in[i - 1].first < in[i].first && in[i - 1].second < in[i].second;
            if (fits) slow = max(slow, int(in.size()));
        }
        sort(e.begin(), e.end(), [](auto& x, auto& y) { return x.first != y.first ? x.first < y.first : x.second > y.second; });
        vector<int> heights;
        for (auto& [w, h] : e) heights.push_back(h);
        CHECK(longestRising(heights) == slow);
    }

    auto lakes = [](vector<string> g, int r0, int c0) {    // the ladder: lakes inside the island at r0, c0
        for (auto& row : g) row = "." + row + ".";         // a border of water, so that one fill is enough
        g.insert(g.begin(), string(g[0].size(), '.'));
        g.push_back(g[0]);
        const int rows = int(g.size()), cols = int(g[0].size());
        vector<vector<char>> seen(rows, vector<char>(cols));
        bool water = false;
        function<void(int, int, bool)> fill = [&](int r, int c, bool land) {
            if (r < 0 || c < 0 || r == rows || c == cols || seen[r][c] || (land && g[r][c] != '#')) return;
            seen[r][c] = 1;
            water |= g[r][c] == '.';
            fill(r + 1, c, land); fill(r - 1, c, land); fill(r, c + 1, land); fill(r, c - 1, land);
        };
        fill(r0 + 1, c0 + 1, true);
        fill(0, 0, false);
        int count = 0;
        for (int r = 0; r < rows; ++r) for (int c = 0; c < cols; ++c) if (!seen[r][c]) { water = false; fill(r, c, false); count += water; }
        return count;
    };
    CHECK(lakes({"###", "#.#", "###"}, 0, 0) == 1 && lakes({"###", "#.#", "#.#"}, 0, 0) == 0);
    CHECK(lakes({"#####", "#...#", "#.#.#", "#...#", "#####"}, 0, 0) == 1);      // an island in the lake: still one lake
    CHECK(lakes({"#####", "#.#.#", "#####"}, 0, 0) == 2 && lakes({"..#", ".#.", "#.."}, 1, 1) == 0);
    CHECK(lakes({"##.##", "#.#.#", "##.##"}, 1, 0) == 0);  // water behind another island isn't a lake

    for (int round = 0; round < 2000; ++round) {           // the ladder: k most common in a stream
        map<int, int> count;
        set<pair<int, int>> byCount;
        int k = pick(1, 3);
        for (int i = 0; i < 12; ++i) {
            int x = pick(1, 5);
            if (count[x]) byCount.erase({count[x], x});
            byCount.insert({++count[x], x});
            vector<int> fast, slow;
            for (auto it = byCount.rbegin(); it != byCount.rend() && int(fast.size()) < k; ++it) fast.push_back(it->first);
            for (auto& [v, n] : count) slow.push_back(n);
            sort(slow.rbegin(), slow.rend());
            slow.resize(min(slow.size(), size_t(k)));
            CHECK(fast == slow);
        }
    }

    for (int round = 0; round < 1500; ++round) {           // both caches against slow copies
        int size = pick(1, 4);
        LruCache lru(size);
        LfuCache lfu(size);
        struct Slow { int key, value, uses, last; };
        vector<Slow> a, b;
        for (int now = 1; now <= 40; ++now) {
            int key = pick(1, 6), value = pick(1, 99);
            auto find = [&](vector<Slow>& s) { return find_if(s.begin(), s.end(), [&](Slow& e) { return e.key == key; }); };
            auto x = find(a), y = find(b);
            if (pick(0, 1)) {
                CHECK(lru.get(key) == (x == a.end() ? -1 : x->value) && lfu.get(key) == (y == b.end() ? -1 : y->value));
                if (x != a.end()) x->last = now;
                if (y != b.end()) { y->last = now; ++y->uses; }
                continue;
            }
            lru.put(key, value);
            lfu.put(key, value);
            if (x != a.end()) { x->value = value; x->last = now; }
            else {
                if (int(a.size()) == size) a.erase(min_element(a.begin(), a.end(), [](Slow& p, Slow& q) { return p.last < q.last; }));
                a.push_back({key, value, 1, now});
            }
            if (y != b.end()) { y->value = value; y->last = now; ++y->uses; }
            else {
                if (int(b.size()) == size) b.erase(min_element(b.begin(), b.end(), [](Slow& p, Slow& q) { return pair(p.uses, p.last) < pair(q.uses, q.last); }));
                b.push_back({key, value, 1, now});
            }
        }
    }

    for (int round = 0; round < 2000; ++round) {           // bridges, also with two links between the same nodes
        int n = pick(2, 6);
        vector<pair<int, int>> links;
        for (int i = pick(1, 9); i > 0; --i) { int u = pick(0, n - 1), v = pick(0, n - 1); if (u != v) links.push_back({min(u, v), max(u, v)}); }
        auto pieces = [&](size_t skip) { UnionFind groups(n); for (size_t i = 0; i < links.size(); ++i) if (i != skip) groups.unite(links[i].first, links[i].second); return groups.groups; };
        vector<vector<int>> adj(n);
        for (auto [u, v] : links) { adj[u].push_back(v); adj[v].push_back(u); }
        set<pair<int, int>> slow, got;
        for (size_t i = 0; i < links.size(); ++i) if (pieces(i) > pieces(links.size())) slow.insert(links[i]);
        for (auto [u, v] : Bridges(adj).found) got.insert({min(u, v), max(u, v)});
        CHECK(got == slow);
    }

    CHECK((split("a,,b,", ',') == vector<string>{"a", "", "b", ""}) && split("", ',') == vector<string>{""} && split("a", ',') == vector<string>{"a"});
    CHECK(spiral({}).empty());
    bool refused = false;
    try { justify({"ok", "too-long-for-this"}, 5); } catch (const invalid_argument& e) { refused = string(e.what()) == "too-long-for-this"; }
    CHECK(refused);
}

int main() {
    first();
    second();
    third();
    printf("\nDSA guide: all %lld checks passed\n", checks);
}
