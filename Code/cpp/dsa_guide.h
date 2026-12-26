// Every C++ block of the DSA guide, in its order.
#pragma once
#include "base.h"
int rand7();      // LeetCode gives you this one

// ===== C++ to have ready =====
struct PairHash {                                     // unordered_set<pair<int, int>, PairHash>
    size_t operator()(const pair<int, int>& p) const {
        return hash<long long>()((unsigned long long)p.first << 32 ^ unsigned(p.second));
    }
};

vector<string> split(const string& s, char at) {      // "a,,b," -> a, empty, b, empty
    vector<string> parts(1);
    for (char c : s)
        if (c == at) parts.emplace_back();
        else parts.back() += c;
    return parts;
}

void examples(vector<pair<string, int>>& a, map<int, string>& m) {
    // most points first, then by name
    sort(a.begin(), a.end(), [](const auto& x, const auto& y) {
        return x.second != y.second ? x.second > y.second : x.first < y.first;
    });
    priority_queue<int, vector<int>, greater<>> smallestFirst;
    smallestFirst.push(3);
    auto atOrAfter = m.lower_bound(5);                // first key that is 5 or more
    if (atOrAfter != m.begin()) cout << prev(atOrAfter)->second;  // last key below 5
}

// ===== 3. A full answer, minute by minute =====
int fewestSteps(const vector<vector<int>>& grid, int k) {
    const int rows = int(grid.size()), cols = int(grid[0].size());
    const int dr[] = {1, -1, 0, 0}, dc[] = {0, 0, 1, -1};
    // most removals we have had left when standing on each cell
    vector<vector<int>> best(rows, vector<int>(cols, -1));
    queue<array<int, 3>> q;                           // row, column, removals left
    q.push({0, 0, k});
    best[0][0] = k;
    for (int steps = 0; !q.empty(); ++steps)
        for (int left = int(q.size()); left > 0; --left) {
            auto [r, c, removals] = q.front();
            q.pop();
            if (r == rows - 1 && c == cols - 1) return steps;
            for (int d = 0; d < 4; ++d) {
                int nr = r + dr[d], nc = c + dc[d];
                if (nr < 0 || nc < 0 || nr == rows || nc == cols) continue;
                int rest = removals - grid[nr][nc];
                if (rest <= best[nr][nc]) continue;   // been here with as many or more
                best[nr][nc] = rest;
                q.push({nr, nc, rest});
            }
        }
    return -1;
}

// ===== 4.1 Arrays and matrices =====
int maxSubarray(const vector<int>& a) {               // at least one item
    int best = a[0], here = a[0];                     // here: best sum that ends at this item
    for (size_t i = 1; i < a.size(); ++i) {
        here = max(a[i], here + a[i]);                // start again, or carry on
        best = max(best, here);
    }
    return best;
}

// ===== 4.1 Arrays and matrices =====
int firstMissingPositive(vector<int> a) {
    const int n = int(a.size());
    for (int i = 0; i < n; ++i)                       // send value v to place v - 1
        while (a[i] > 0 && a[i] <= n && a[a[i] - 1] != a[i]) swap(a[i], a[a[i] - 1]);
    for (int i = 0; i < n; ++i) if (a[i] != i + 1) return i + 1;
    return n + 1;
}

// ===== 4.1 Arrays and matrices =====
void sortThree(vector<int>& a) {                      // the values are 0, 1 and 2
    int low = 0, i = 0, high = int(a.size()) - 1;
    while (i <= high) {
        if (a[i] == 0) swap(a[low++], a[i++]);        // what comes back is 1 or itself: go on
        else if (a[i] == 2) swap(a[i], a[high--]);    // something new comes back: look at it
        else ++i;
    }
}

// ===== 4.1 Arrays and matrices =====
vector<int> productExceptSelf(const vector<int>& a) {
    vector<int> out(a.size());
    int left = 1, right = 1;
    for (size_t i = 0; i < a.size(); ++i) { out[i] = left; left *= a[i]; }
    for (size_t i = a.size(); i-- > 0;) { out[i] *= right; right *= a[i]; }
    return out;
}

// ===== 4.1 Arrays and matrices =====
void nextOrder(vector<int>& a) {
    int i = int(a.size()) - 2;
    while (i >= 0 && a[i] >= a[i + 1]) --i;           // the tail after i only falls
    if (i >= 0) {
        int j = int(a.size()) - 1;
        while (a[j] <= a[i]) --j;                     // smallest larger value in the tail
        swap(a[i], a[j]);
    }
    reverse(a.begin() + (i + 1), a.end());            // i may be -1, so add first
}

// ===== 4.1 Arrays and matrices =====
vector<int> spiral(const vector<vector<int>>& m) {
    if (m.empty()) return {};
    int top = 0, bottom = int(m.size()) - 1, left = 0, right = int(m[0].size()) - 1;
    vector<int> out;
    while (top <= bottom && left <= right) {
        for (int c = left; c <= right; ++c) out.push_back(m[top][c]);
        for (int r = top + 1; r <= bottom; ++r) out.push_back(m[r][right]);
        if (top < bottom && left < right) {           // one row or one column is already done
            for (int c = right - 1; c >= left; --c) out.push_back(m[bottom][c]);
            for (int r = bottom - 1; r > top; --r) out.push_back(m[r][left]);
        }
        ++top; --bottom; ++left; --right;
    }
    return out;
}

// ===== 4.1 Arrays and matrices =====
vector<long long> applyAll(int n, const vector<array<int, 3>>& updates) {     // from, to, amount
    vector<long long> change(n + 1);
    for (auto [from, to, amount] : updates) {         // both ends are included
        change[from] += amount;
        change[to + 1] -= amount;
    }
    partial_sum(change.begin(), change.end(), change.begin());
    change.pop_back();
    return change;
}

// ===== 4.2 Hashing and prefix sums =====
int subarraysWithSum(const vector<int>& a, int k) {
    unordered_map<long long, int> seen{{0, 1}};       // prefix sum -> times seen
    long long sum = 0;
    int count = 0;
    for (int x : a) {
        sum += x;
        auto it = seen.find(sum - k);                 // an earlier prefix that leaves k
        if (it != seen.end()) count += it->second;
        ++seen[sum];
    }
    return count;
}

// ===== 4.3 Strings =====
string longestPalindrome(const string& s) {
    const int n = int(s.size());
    int start = 0, best = 0;
    for (int centre = 0; centre < 2 * n - 1; ++centre) {          // on a letter, or between two
        int l = centre / 2, r = l + centre % 2;
        while (l >= 0 && r < n && s[l] == s[r]) { --l; ++r; }
        if (r - l - 1 > best) { best = r - l - 1; start = l + 1; }
    }
    return s.substr(start, best);
}

// ===== 4.3 Strings =====
int parseInt(const string& s) {
    size_t i = 0;
    while (i < s.size() && s[i] == ' ') ++i;
    int sign = 1;
    if (i < s.size() && (s[i] == '+' || s[i] == '-')) sign = s[i++] == '-' ? -1 : 1;
    long long value = 0;
    for (; i < s.size() && s[i] >= '0' && s[i] <= '9'; ++i) {
        value = value * 10 + (s[i] - '0');
        if (value > INT_MAX) return sign > 0 ? INT_MAX : INT_MIN;     // stop before it overflows
    }
    return int(sign * value);
}

// ===== 4.3 Strings =====
vector<string> justify(const vector<string>& words, int width) {
    vector<string> lines;
    for (size_t i = 0, j; i < words.size(); i = j) {
        if (int(words[i].size()) > width) throw invalid_argument(words[i]);       // ask: split it?
        int letters = 0;
        for (j = i; j < words.size() && letters + int(words[j].size() + j - i) <= width; ++j)
            letters += int(words[j].size());          // words i to j - 1 fit on this line
        int gaps = int(j - i) - 1, spaces = width - letters;
        string line = words[i];
        for (size_t w = i + 1; w < j; ++w) {
            int extra = int(w - i) <= spaces % gaps;  // the first gaps get one more
            line += string(j == words.size() ? 1 : spaces / gaps + extra, ' ') + words[w];
        }
        line.resize(width, ' ');                      // the last line, or a single word
        lines.push_back(line);
    }
    return lines;
}

// ===== 4.4 Two pointers and sliding windows =====
string minWindow(const string& s, const string& t) {
    array<int, 128> need{};
    for (char c : t) ++need[c];
    int missing = int(t.size()), bestStart = 0, bestLen = INT_MAX;
    for (int l = 0, r = 0; r < int(s.size()); ++r) {
        if (need[s[r]]-- > 0) --missing;              // this letter was still needed
        while (missing == 0) {                        // valid: record it, then shrink
            if (r - l + 1 < bestLen) { bestStart = l; bestLen = r - l + 1; }
            if (++need[s[l++]] > 0) ++missing;        // gave back a needed letter
        }
    }
    return bestLen == INT_MAX ? "" : s.substr(bestStart, bestLen);
}

// ===== 4.4 Two pointers and sliding windows =====
long long atMostKinds(const vector<int>& a, int k) {
    if (k < 0) return 0;
    unordered_map<int, int> inside;
    long long count = 0;
    for (int l = 0, r = 0; r < int(a.size()); ++r) {
        ++inside[a[r]];
        while (int(inside.size()) > k) {              // too many: shrink until valid
            if (--inside[a[l]] == 0) inside.erase(a[l]);
            ++l;
        }
        count += r - l + 1;                           // every window that ends at r
    }
    return count;
}
// exactly k kinds = atMostKinds(a, k) - atMostKinds(a, k - 1)

// ===== 4.4 Two pointers and sliding windows =====
int mostWater(const vector<int>& wall) {
    int best = 0;
    for (int l = 0, r = int(wall.size()) - 1; l < r;) {
        best = max(best, (r - l) * min(wall[l], wall[r]));
        if (wall[l] < wall[r]) ++l;                   // the lower wall can't do better
        else --r;
    }
    return best;
}

// ===== 4.4 Two pointers and sliding windows =====
vector<array<int, 3>> threeSum(vector<int> a) {
    sort(a.begin(), a.end());
    vector<array<int, 3>> out;
    for (int i = 0; i + 2 < int(a.size()); ++i) {
        if (i > 0 && a[i] == a[i - 1]) continue;      // same first number again
        int l = i + 1, r = int(a.size()) - 1;
        while (l < r) {
            long long sum = 0LL + a[i] + a[l] + a[r];             // three ints can overflow
            if (sum < 0) ++l;
            else if (sum > 0) --r;
            else {
                out.push_back({a[i], a[l], a[r]});
                while (l < r && a[l] == a[l + 1]) ++l;    // same second number again
                ++l; --r;
            }
        }
    }
    return out;
}

// ===== 4.5 Binary search =====
template <class Check>
long long firstTrue(long long lo, long long hi, Check works) {
    while (lo < hi) {                                 // the answer is in [lo, hi]
        long long mid = lo + (hi - lo) / 2;
        if (works(mid)) hi = mid;                     // mid may be the answer: keep it
        else lo = mid + 1;                            // mid fails: drop it
    }
    return lo;
}

int slowestSpeed(const vector<int>& piles, int hours) {
    int fastest = *max_element(piles.begin(), piles.end());
    return int(firstTrue(1, fastest, [&](long long speed) {
        long long need = 0;
        for (int p : piles) need += (p + speed - 1) / speed;      // round up
        return need <= hours;
    }));
}

// ===== 4.5 Binary search =====
pair<int, int> firstAndLast(const vector<int>& a, int x) {
    auto [from, to] = equal_range(a.begin(), a.end(), x);         // two binary searches
    if (from == to) return {-1, -1};
    return {int(from - a.begin()), int(to - a.begin()) - 1};
}

// ===== 4.5 Binary search =====
double medianOfTwo(const vector<int>& a, const vector<int>& b) {  // at least one number
    if (a.size() > b.size()) return medianOfTwo(b, a);            // search the shorter one
    int n = int(a.size()), m = int(b.size()), half = (n + m + 1) / 2;
    int lo = 0, hi = n;
    while (true) {
        int i = lo + (hi - lo) / 2, j = half - i;     // take i from a and j from b
        int aLeft = i ? a[i - 1] : INT_MIN, aRight = i < n ? a[i] : INT_MAX;
        int bLeft = j ? b[j - 1] : INT_MIN, bRight = j < m ? b[j] : INT_MAX;
        if (aLeft > bRight) hi = i - 1;               // took too many from a
        else if (bLeft > aRight) lo = i + 1;          // took too few
        else if ((n + m) % 2) return max(aLeft, bLeft);
        else return (double(max(aLeft, bLeft)) + min(aRight, bRight)) / 2;
    }
}

// ===== 4.6 Stacks and monotonic queues =====
vector<int> daysUntilWarmer(const vector<int>& t) {
    vector<int> wait(t.size()), open;                 // open: days still waiting
    for (int i = 0; i < int(t.size()); ++i) {
        while (!open.empty() && t[open.back()] < t[i]) {
            wait[open.back()] = i - open.back();      // day i answers this one
            open.pop_back();
        }
        open.push_back(i);
    }
    return wait;
}

// ===== 4.6 Stacks and monotonic queues =====
int largestRectangle(vector<int> h) {
    h.push_back(0);                                   // makes every bar close at the end
    vector<int> open;
    int best = 0;
    for (int i = 0; i < int(h.size()); ++i) {
        while (!open.empty() && h[open.back()] >= h[i]) {
            int height = h[open.back()];
            open.pop_back();
            int left = open.empty() ? -1 : open.back();           // nearest lower bar
            best = max(best, height * (i - left - 1));
        }
        open.push_back(i);
    }
    return best;
}

// ===== 4.6 Stacks and monotonic queues =====
vector<int> windowMax(const vector<int>& a, int k) {
    deque<int> best;                                  // indexes, values going down
    vector<int> out;
    for (int i = 0; i < int(a.size()); ++i) {
        while (!best.empty() && a[best.back()] <= a[i]) best.pop_back();
        best.push_back(i);
        if (best.front() == i - k) best.pop_front();  // slid out of the window
        if (i >= k - 1) out.push_back(a[best.front()]);
    }
    return out;
}

// ===== 4.6 Stacks and monotonic queues =====
class MinStack {
    vector<pair<int, int>> items;                     // value, and the smallest up to here
public:
    void push(int x) {
        items.push_back({x, items.empty() ? x : min(x, items.back().second)});
    }
    void pop() { items.pop_back(); }
    int top() const { return items.back().first; }
    int smallest() const { return items.back().second; }
};

// ===== 4.7 Linked lists and caches =====
class LruCache {
    int capacity;                                     // at least 1
    list<pair<int, int>> order;                       // key and value, newest first
    unordered_map<int, list<pair<int, int>>::iterator> where;
public:
    explicit LruCache(int capacity) : capacity(capacity) {}
    int get(int key) {
        auto it = where.find(key);
        if (it == where.end()) return -1;
        order.splice(order.begin(), order, it->second);           // move to the front
        return it->second->second;
    }
    void put(int key, int value) {
        auto it = where.find(key);
        if (it != where.end()) {
            it->second->second = value;
            order.splice(order.begin(), order, it->second);
            return;
        }
        if (int(order.size()) == capacity) {
            where.erase(order.back().first);          // this is why the list keeps keys
            order.pop_back();
        }
        order.emplace_front(key, value);
        where[key] = order.begin();
    }
};

// ===== 4.7 Linked lists and caches =====
class LfuCache {
    struct Entry { int value, uses; list<int>::iterator spot; };
    int capacity, lowest = 0;                         // capacity: at least 1
    unordered_map<int, Entry> entries;
    unordered_map<int, list<int>> byUses;             // use count -> keys, newest first

    void use(int key, Entry& e) {
        auto& old = byUses[e.uses];
        old.erase(e.spot);
        if (old.empty()) {
            if (e.uses == lowest) ++lowest;           // this key moves up one
            byUses.erase(e.uses);                     // or an empty list stays for each count
        }
        auto& next = byUses[++e.uses];
        next.push_front(key);
        e.spot = next.begin();
    }
public:
    explicit LfuCache(int capacity) : capacity(capacity) {}
    int get(int key) {
        auto it = entries.find(key);
        if (it == entries.end()) return -1;
        use(key, it->second);
        return it->second.value;
    }
    void put(int key, int value) {
        auto it = entries.find(key);
        if (it != entries.end()) {
            it->second.value = value;
            use(key, it->second);
            return;
        }
        if (int(entries.size()) == capacity) {
            auto& least = byUses[lowest];
            entries.erase(least.back());              // least used, then oldest
            least.pop_back();
            if (least.empty()) byUses.erase(lowest);
        }
        lowest = 1;                                   // a new key always has one use
        byUses[1].push_front(key);
        entries[key] = {value, 1, byUses[1].begin()};
    }
};

// ===== 4.7 Linked lists and caches =====
ListNode* reverseGroups(ListNode* head, int k) {
    ListNode start(0);
    start.next = head;
    for (ListNode* before = &start;;) {               // the node just before this group
        ListNode* end = before;
        for (int i = 0; i < k && end; ++i) end = end->next;
        if (!end) return start.next;                  // fewer than k left: leave them alone
        ListNode *first = before->next, *after = end->next, *prev = after;
        for (ListNode* now = first; now != after;) {
            ListNode* next = now->next;
            now->next = prev;                         // turn the arrow round
            prev = now;
            now = next;
        }
        before->next = end;
        before = first;                               // the first node is now the last
    }
}

// ===== 4.8 Trees =====
int bestBranch(Node* t, int& best) {
    if (!t) return 0;
    int l = max(0, bestBranch(t->left, best));        // drop a branch that only hurts
    int r = max(0, bestBranch(t->right, best));
    best = max(best, t->val + l + r);                 // the path may turn at this node
    return t->val + max(l, r);                        // a parent can use one side only
}
int maxPathSum(Node* root) {
    int best = INT_MIN;
    bestBranch(root, best);
    return best;
}

// ===== 4.8 Trees =====
vector<vector<int>> levels(Node* root) {
    vector<vector<int>> out;
    queue<Node*> q;
    if (root) q.push(root);
    while (!q.empty()) {
        out.emplace_back();
        for (int left = int(q.size()); left > 0; --left) {        // exactly one level
            Node* t = q.front();
            q.pop();
            out.back().push_back(t->val);
            if (t->left) q.push(t->left);
            if (t->right) q.push(t->right);
        }
    }
    return out;
}

// ===== 4.8 Trees =====
int pathsWithSum(Node* t, long long target, long long sum, unordered_map<long long, int>& seen) {
    if (!t) return 0;
    sum += t->val;
    auto it = seen.find(sum - target);
    int count = it == seen.end() ? 0 : it->second;    // paths that end at this node
    ++seen[sum];
    count += pathsWithSum(t->left, target, sum, seen) + pathsWithSum(t->right, target, sum, seen);
    --seen[sum];                                      // this node leaves the path again
    return count;
}
// first call: seen is {{0, 1}} and sum is 0

// ===== 4.8 Trees =====
void save(Node* t, string& out) {
    if (!t) { out += "# "; return; }                  // marks keep the shape
    out += to_string(t->val) + ' ';
    save(t->left, out);
    save(t->right, out);
}
Node* load(istream& in) {
    string token;
    in >> token;
    if (token == "#") return nullptr;
    Node* t = new Node(stoi(token));
    t->left = load(in);
    t->right = load(in);
    return t;
}

// ===== 4.8 Trees =====
vector<int> inorder(Node* t) {
    vector<int> out;
    vector<Node*> path;                               // nodes we still have to visit
    while (t || !path.empty()) {
        while (t) { path.push_back(t); t = t->left; }
        t = path.back();
        path.pop_back();
        out.push_back(t->val);
        t = t->right;
    }
    return out;
}

// ===== 4.8 Trees =====
vector<int> inorderNoStack(Node* t) {
    vector<int> out;
    while (t) {
        if (!t->left) { out.push_back(t->val); t = t->right; continue; }
        Node* last = t->left;                         // the node that comes just before t
        while (last->right && last->right != t) last = last->right;
        if (!last->right) { last->right = t; t = t->left; }       // leave a way back, go left
        else { last->right = nullptr; out.push_back(t->val); t = t->right; }      // remove it
    }
    return out;
}

// ===== 4.9 Heaps =====
class MedianFinder {
    priority_queue<int> low;                                      // smaller half, largest on top
    priority_queue<int, vector<int>, greater<>> high;             // larger half, smallest on top
public:
    void add(int x) {
        low.push(x);
        high.push(low.top());                         // pass the largest small one over
        low.pop();
        if (high.size() > low.size()) {               // keep low the same size or one more
            low.push(high.top());
            high.pop();
        }
    }
    double median() const {                           // add at least one number first
        if (low.size() > high.size()) return low.top();
        return (double(low.top()) + high.top()) / 2;
    }
};

// ===== 4.9 Heaps =====
int busiestRoom(int n, vector<pair<int, int>> meetings) {
    sort(meetings.begin(), meetings.end());
    priority_queue<int, vector<int>, greater<>> idle;             // lowest number on top
    using Busy = pair<long long, int>;                            // free again at, room
    priority_queue<Busy, vector<Busy>, greater<>> busy;
    for (int room = 0; room < n; ++room) idle.push(room);
    vector<int> used(n);
    for (auto [start, end] : meetings) {
        while (!busy.empty() && busy.top().first <= start) {      // rooms that are free now
            idle.push(busy.top().second);
            busy.pop();
        }
        int room;
        long long finish = end;
        if (!idle.empty()) {
            room = idle.top();
            idle.pop();
        } else {                                      // wait for the first room to free up
            room = busy.top().second;
            finish = busy.top().first + (end - start);
            busy.pop();
        }
        ++used[room];
        busy.push({finish, room});
    }
    return int(max_element(used.begin(), used.end()) - used.begin());
}

// ===== 4.9 Heaps =====
ListNode* mergeLists(const vector<ListNode*>& lists) {
    auto later = [](ListNode* a, ListNode* b) { return a->val > b->val; };
    priority_queue<ListNode*, vector<ListNode*>, decltype(later)> heads(later);
    for (ListNode* head : lists) if (head) heads.push(head);
    ListNode start(0), *tail = &start;                // a dummy node avoids special cases
    while (!heads.empty()) {
        tail = tail->next = heads.top();
        heads.pop();
        if (tail->next) heads.push(tail->next);
    }
    return start.next;
}

// ===== 4.9 Heaps =====
int kthLargest(vector<int> a, int k) {                // k = 1 is the largest
    mt19937 rng{random_device{}()};
    int l = 0, r = int(a.size()) - 1;
    while (true) {
        int pivot = a[uniform_int_distribution<int>(l, r)(rng)];
        int lo = l, i = l, hi = r;
        while (i <= hi) {                             // larger, then equal, then smaller
            if (a[i] > pivot) swap(a[lo++], a[i++]);
            else if (a[i] < pivot) swap(a[i], a[hi--]);
            else ++i;
        }
        if (k - 1 < lo) r = lo - 1;
        else if (k - 1 > hi) l = hi + 1;
        else return pivot;
    }
}

// ===== 4.10 Graph search =====
int minutesToRot(vector<vector<int>> g) {             // 0 empty, 1 fresh, 2 rotten
    const int rows = int(g.size()), cols = int(g[0].size());
    const int dr[] = {1, -1, 0, 0}, dc[] = {0, 0, 1, -1};
    queue<pair<int, int>> q;
    int fresh = 0, minutes = 0;
    for (int r = 0; r < rows; ++r)
        for (int c = 0; c < cols; ++c)
            if (g[r][c] == 2) q.push({r, c});         // every source goes in first
            else fresh += g[r][c];
    for (; !q.empty() && fresh > 0; ++minutes)
        for (int left = int(q.size()); left > 0; --left) {        // one level at a time
            auto [r, c] = q.front();
            q.pop();
            for (int d = 0; d < 4; ++d) {
                int nr = r + dr[d], nc = c + dc[d];
                if (nr < 0 || nc < 0 || nr == rows || nc == cols) continue;
                if (g[nr][nc] != 1) continue;
                g[nr][nc] = 2;                        // mark it when you push it
                --fresh;
                q.push({nr, nc});
            }
        }
    return fresh == 0 ? minutes : -1;
}

// ===== 4.11 Ordering and groups =====
string letterOrder(const vector<string>& words) {
    map<char, set<char>> after;                       // letter -> letters that come later
    map<char, int> waiting;                           // letter -> how many must come first
    for (auto& w : words) for (char c : w) waiting[c];            // every letter appears
    for (size_t i = 0; i + 1 < words.size(); ++i) {
        const string &a = words[i], &b = words[i + 1];
        auto [x, y] = mismatch(a.begin(), a.end(), b.begin(), b.end());
        if (x == a.end()) continue;                   // a is the start of b: no new fact
        if (y == b.end()) return "";                  // "abc" before "ab" can't happen
        if (after[*x].insert(*y).second) ++waiting[*y];           // count each edge once
    }
    string order;
    for (auto [c, n] : waiting) if (n == 0) order += c;
    for (size_t i = 0; i < order.size(); ++i)         // the string is also the queue
        for (char next : after[order[i]])
            if (--waiting[next] == 0) order += next;
    return order.size() == waiting.size() ? order : "";           // shorter means a cycle
}

// ===== 4.11 Ordering and groups =====
struct UnionFind {
    vector<int> parent, size;
    int groups;
    explicit UnionFind(int n) : parent(n), size(n, 1), groups(n) {
        iota(parent.begin(), parent.end(), 0);
    }
    int find(int x) {
        while (parent[x] != x) x = parent[x] = parent[parent[x]];  // halve the path
        return x;
    }
    bool unite(int a, int b) {                        // false if already together
        a = find(a), b = find(b);
        if (a == b) return false;
        if (size[a] < size[b]) swap(a, b);
        parent[b] = a;                                // the smaller joins the larger
        size[a] += size[b];
        --groups;
        return true;
    }
};

// ===== 4.11 Ordering and groups =====
class Bridges {
    const vector<vector<int>>& adj;
    vector<int> order, low;                           // low: earliest node we can get back to
    int clock = 0;

    void visit(int u, int parent) {
        order[u] = low[u] = ++clock;
        for (int v : adj[u]) {
            if (v == parent) { parent = -1; continue; }           // our own link: skip it once
            if (order[v]) { low[u] = min(low[u], order[v]); continue; }       // a way back
            visit(v, u);
            low[u] = min(low[u], low[v]);
            if (low[v] > order[u]) found.push_back({u, v});       // v has no other way back
        }
    }
public:
    vector<pair<int, int>> found;
    explicit Bridges(const vector<vector<int>>& adj)
        : adj(adj), order(adj.size()), low(adj.size()) {
        for (int u = 0; u < int(adj.size()); ++u) if (!order[u]) visit(u, -1);
    }
};

// ===== 4.12 Shortest paths =====
vector<long long> distances(const vector<vector<pair<int, int>>>& adj, int source) {
    vector<long long> dist(adj.size(), LLONG_MAX);
    using Item = pair<long long, int>;                // distance so far, node
    priority_queue<Item, vector<Item>, greater<>> heap;
    heap.push({dist[source] = 0, source});
    while (!heap.empty()) {
        auto [d, u] = heap.top();
        heap.pop();
        if (d > dist[u]) continue;                    // an old entry, already beaten
        for (auto [v, w] : adj[u])
            if (d + w < dist[v]) heap.push({dist[v] = d + w, v});
    }
    return dist;
}

// ===== 4.12 Shortest paths =====
int fewestChanges(const vector<vector<int>>& arrow) {             // 1 right, 2 left, 3 down, 4 up
    const int rows = int(arrow.size()), cols = int(arrow[0].size());
    const int dr[] = {0, 0, 1, -1}, dc[] = {1, -1, 0, 0};
    vector<vector<int>> cost(rows, vector<int>(cols, INT_MAX));
    deque<pair<int, int>> q{{0, 0}};
    cost[0][0] = 0;
    while (!q.empty()) {
        auto [r, c] = q.front();
        q.pop_front();
        for (int d = 0; d < 4; ++d) {
            int nr = r + dr[d], nc = c + dc[d];
            if (nr < 0 || nc < 0 || nr == rows || nc == cols) continue;
            int pay = arrow[r][c] == d + 1 ? 0 : 1;   // following the arrow is free
            if (cost[r][c] + pay >= cost[nr][nc]) continue;
            cost[nr][nc] = cost[r][c] + pay;
            if (pay) q.push_back({nr, nc});
            else q.push_front({nr, nc});              // same cost as now, so do it next
        }
    }
    return cost[rows - 1][cols - 1];
}

// ===== 4.12 Shortest paths =====
int cheapest(int n, const vector<array<int, 3>>& flights, int from, int to, int stops) {
    const int INF = 1'000'000'000;
    vector<int> cost(n, INF);
    cost[from] = 0;
    for (int leg = 0; leg <= stops; ++leg) {          // k stops means k + 1 flights
        vector<int> next = cost;                      // read old costs, write new ones
        for (auto [u, v, price] : flights)
            if (cost[u] < INF) next[v] = min(next[v], cost[u] + price);
        cost = next;
    }
    return cost[to] == INF ? -1 : cost[to];
}

// ===== 4.12 Shortest paths =====
vector<int> onShortestWay(const vector<vector<pair<int, int>>>& adj, int a, int b) {
    auto fromA = distances(adj, a), fromB = distances(adj, b);    // links go both ways here
    vector<int> places;
    for (int v = 0; v < int(adj.size()); ++v)
        if (fromA[v] < LLONG_MAX && fromB[v] < LLONG_MAX && fromA[v] + fromB[v] == fromA[b])
            places.push_back(v);
    return places;
}

// ===== 4.13 Intervals =====
int roomsNeeded(const vector<pair<int, int>>& meetings) {
    map<int, int> change;                             // time -> rooms taken minus rooms freed
    for (auto [start, end] : meetings) { ++change[start]; --change[end]; }
    int now = 0, most = 0;
    for (auto& entry : change) most = max(most, now += entry.second);
    return most;
}

// ===== 4.13 Intervals =====
class Calendar {
    map<int, int> booked;                             // start -> end, never overlapping
public:
    bool book(int start, int end) {                   // the end is not included
        auto next = booked.lower_bound(start);
        if (next != booked.end() && next->first < end) return false;
        if (next != booked.begin() && prev(next)->second > start) return false;
        booked[start] = end;
        return true;
    }
};

// ===== 4.14 Backtracking =====
bool canSpell(vector<string>& board, const string& word, int r, int c, size_t i = 0) {
    if (i == word.size()) return true;
    if (r < 0 || c < 0 || r == int(board.size()) || c == int(board[0].size())) return false;
    if (board[r][c] != word[i]) return false;
    char kept = board[r][c];
    board[r][c] = '#';                                // choose: this cell is in use
    bool found = canSpell(board, word, r + 1, c, i + 1) || canSpell(board, word, r - 1, c, i + 1)
              || canSpell(board, word, r, c + 1, i + 1) || canSpell(board, word, r, c - 1, i + 1);
    board[r][c] = kept;                               // undo
    return found;
}

// ===== 4.14 Backtracking =====
void combine(const vector<int>& a, int left, int from, vector<int>& now, vector<vector<int>>& out) {
    if (left == 0) { out.push_back(now); return; }
    for (int i = from; i < int(a.size()) && a[i] <= left; ++i) {  // a is sorted, so stop early
        if (i > from && a[i] == a[i - 1]) continue;   // same value at the same depth
        now.push_back(a[i]);                          // choose
        combine(a, left - a[i], i + 1, now, out);     // explore
        now.pop_back();                               // undo
    }
}

// ===== 4.15 Tries =====
struct TrieNode {
    array<int, 26> next;
    int word = -1;                                    // which word ends here
    TrieNode() { next.fill(-1); }
};
vector<string> findWords(vector<string> board, const vector<string>& words) {
    vector<TrieNode> trie(1);
    for (int w = 0; w < int(words.size()); ++w) {
        int t = 0;
        for (char c : words[w]) {
            if (trie[t].next[c - 'a'] < 0) {
                trie[t].next[c - 'a'] = int(trie.size());
                trie.emplace_back();
            }
            t = trie[t].next[c - 'a'];
        }
        trie[t].word = w;
    }
    vector<string> found;
    function<void(int, int, int)> walk = [&](int r, int c, int t) {
        if (r < 0 || c < 0 || r == int(board.size()) || c == int(board[0].size())) return;
        char letter = board[r][c];
        if (letter == '#') return;
        t = trie[t].next[letter - 'a'];
        if (t < 0) return;                            // no word starts like this: stop
        if (trie[t].word >= 0) {
            found.push_back(words[trie[t].word]);
            trie[t].word = -1;                        // report each word once
        }
        board[r][c] = '#';
        walk(r + 1, c, t); walk(r - 1, c, t); walk(r, c + 1, t); walk(r, c - 1, t);
        board[r][c] = letter;
    };
    for (int r = 0; r < int(board.size()); ++r)
        for (int c = 0; c < int(board[0].size()); ++c) walk(r, c, 0);
    return found;
}

// ===== 4.16 Greedy =====
int fewestJumps(const vector<int>& a) {               // the end can always be reached
    int jumps = 0, end = 0, furthest = 0;
    for (int i = 0; i + 1 < int(a.size()); ++i) {
        furthest = max(furthest, i + a[i]);
        if (i == end) { ++jumps; end = furthest; }    // this jump is used up
    }
    return jumps;
}

// ===== 4.17 Designing data structures =====
class RandomSet {
    vector<int> items;
    unordered_map<int, int> place;                    // value -> index in items
    mt19937 rng{random_device{}()};
public:
    bool insert(int x) {
        if (!place.emplace(x, int(items.size())).second) return false;
        items.push_back(x);
        return true;
    }
    bool erase(int x) {
        auto it = place.find(x);
        if (it == place.end()) return false;
        int gap = it->second, last = items.back();
        items[gap] = last;                            // the last item fills the gap
        place[last] = gap;
        items.pop_back();
        place.erase(x);
        return true;
    }
    int random() {                                    // the set must not be empty
        return items[uniform_int_distribution<size_t>(0, items.size() - 1)(rng)];
    }
};

// ===== 4.17 Designing data structures =====
class TimeMap {
    unordered_map<string, vector<pair<int, string>>> values;      // times only ever go up
public:
    void set(const string& key, const string& value, int time) {
        values[key].push_back({time, value});
    }
    string get(const string& key, int time) const {   // the value at that time, or before it
        auto it = values.find(key);
        if (it == values.end()) return "";
        auto after = upper_bound(it->second.begin(), it->second.end(), time,
                                 [](int t, const auto& entry) { return t < entry.first; });
        return after == it->second.begin() ? "" : prev(after)->second;
    }
};

// ===== 4.17 Designing data structures =====
class SnapshotArray {
    vector<vector<pair<int, int>>> changes;           // for each place: snapshot number, value
    int now = 0;
public:
    explicit SnapshotArray(int length) : changes(length, vector<pair<int, int>>{{0, 0}}) {}
    void set(int i, int value) {
        auto& last = changes[i].back();
        if (last.first == now) last.second = value;
        else changes[i].push_back({now, value});
    }
    int snap() { return now++; }
    int get(int i, int snapshot) const {              // the last change up to that snapshot
        auto& c = changes[i];
        return prev(upper_bound(c.begin(), c.end(), make_pair(snapshot, INT_MAX)))->second;
    }
};

// ===== 4.17 Designing data structures =====
class StockPrice {
    map<int, int> at;                                 // time -> price
    multiset<int> prices;                             // the same prices, in order
public:
    void update(int time, int price) {
        auto [it, added] = at.try_emplace(time, price);
        if (!added) {                                 // a correction: the old price must go
            prices.erase(prices.find(it->second));
            it->second = price;
        }
        prices.insert(price);
    }
    int current() const { return at.rbegin()->second; }
    int highest() const { return *prices.rbegin(); }
    int lowest() const { return *prices.begin(); }
};

// ===== 4.17 Designing data structures =====
class FreqStack {
    unordered_map<int, int> times;
    vector<vector<int>> level;                        // level[0]: first copies, level[1]: second...
public:
    void push(int x) {
        size_t n = times[x]++;
        if (n == level.size()) level.emplace_back();
        level[n].push_back(x);
    }
    int pop() {                                       // the most common, then the most recent
        int x = level.back().back();
        level.back().pop_back();
        if (level.back().empty()) level.pop_back();
        --times[x];
        return x;
    }
};

// ===== 4.18 Bits and maths =====
double power(double x, long long n) {                 // long long, so -INT_MIN is safe
    if (n < 0) { x = 1 / x; n = -n; }
    double result = 1;
    for (; n > 0; n /= 2, x *= x)
        if (n % 2) result *= x;
    return result;
}

// ===== 4.18 Bits and maths =====
int rand10() {                                        // rand7() gives 1 to 7
    while (true) {
        int n = (rand7() - 1) * 7;                    // two steps, because the order of two
        n += rand7();                                 // calls in one line isn't fixed
        if (n <= 40) return (n - 1) % 10 + 1;         // 41 to 49: throw it away, try again
    }
}

// ===== 4.19 Dynamic programming =====
int fewestCoins(const vector<int>& coins, int amount) {
    vector<int> need(amount + 1, amount + 1);         // amount + 1 stands for "not possible"
    need[0] = 0;
    for (int total = 1; total <= amount; ++total)
        for (int coin : coins)
            if (coin <= total) need[total] = min(need[total], need[total - coin] + 1);
    return need[amount] > amount ? -1 : need[amount];
}

// ===== 4.19 Dynamic programming =====
bool canReach(const vector<int>& a, int target) {
    vector<char> reach(target + 1);
    reach[0] = 1;
    for (int x : a)
        for (int sum = target; sum >= x; --sum)       // downwards, so x is used only once
            if (reach[sum - x]) reach[sum] = 1;
    return reach[target];
}

// ===== 4.19 Dynamic programming =====
int editDistance(const string& a, const string& b) {
    vector<int> row(b.size() + 1);                    // row[j]: a's start into b's first j letters
    iota(row.begin(), row.end(), 0);
    for (size_t i = 1; i <= a.size(); ++i) {
        int corner = row[0];                          // the answer for i - 1 and j - 1
        row[0] = int(i);
        for (size_t j = 1; j <= b.size(); ++j) {
            int above = row[j];
            row[j] = a[i - 1] == b[j - 1] ? corner : 1 + min({corner, above, row[j - 1]});
            corner = above;
        }
    }
    return row[b.size()];
}

// ===== 4.19 Dynamic programming =====
int largestSquare(const vector<string>& g) {          // area of the largest block of '1'
    vector<int> side(g[0].size() + 1);                // side of the largest square ending here
    int best = 0;
    for (const string& row : g) {
        int corner = 0;
        for (size_t c = 0; c < row.size(); ++c) {
            int above = side[c + 1];
            side[c + 1] = row[c] == '1' ? 1 + min({corner, above, side[c]}) : 0;
            corner = above;
            best = max(best, side[c + 1]);
        }
    }
    return best * best;
}

// ===== 4.19 Dynamic programming =====
int longestRising(const vector<int>& a) {
    vector<int> tail;                                 // tail[i]: smallest end of a run of i + 1
    for (int x : a) {
        auto it = lower_bound(tail.begin(), tail.end(), x);
        if (it == tail.end()) tail.push_back(x);      // x makes the longest run longer
        else *it = x;                                 // same length, better end
    }
    return int(tail.size());
}

// ===== 4.19 Dynamic programming =====
int bestProfit(vector<array<int, 3>> jobs) {          // end, start, profit
    sort(jobs.begin(), jobs.end());                   // by end time
    map<int, int> best{{0, 0}};                       // time -> best profit by then
    for (auto [end, start, profit] : jobs) {
        int total = prev(best.upper_bound(start))->second + profit;
        if (total > best.rbegin()->second) best[end] = total;     // keep only improvements
    }
    return best.rbegin()->second;
}

// ===== 4.19 Dynamic programming =====
int maxProfit(const vector<int>& prices) {
    int holding = INT_MIN / 2, soldToday = 0, free = 0;
    for (int price : prices) {
        int sale = holding + price;
        holding = max(holding, free - price);         // keep it, or buy today
        free = max(free, soldToday);                  // yesterday's sale has cooled down
        soldToday = sale;
    }
    return max(free, soldToday);
}

// ===== 4.19 Dynamic programming =====
int maxProfit(const vector<int>& prices, int trades) {            // at most this many
    vector<int> holding(trades + 1, INT_MIN / 2), sold(trades + 1);
    for (int price : prices)
        for (int t = 1; t <= trades; ++t) {
            holding[t] = max(holding[t], sold[t - 1] - price);    // buying starts trade t
            sold[t] = max(sold[t], holding[t] + price);
        }
    return sold[trades];
}

// ===== 4.19 Dynamic programming =====
int maxCoins(vector<int> a) {
    a.insert(a.begin(), 1);
    a.push_back(1);
    int n = int(a.size());
    vector<vector<int>> best(n, vector<int>(n));      // best[l][r]: burst all between l and r
    for (int gap = 2; gap < n; ++gap)                 // short stretches first
        for (int l = 0, r = gap; r < n; ++l, ++r)
            for (int last = l + 1; last < r; ++last)  // the last one to burst
                best[l][r] = max(best[l][r], best[l][last] + best[last][r]
                                             + a[l] * a[last] * a[r]);
    return best[0][n - 1];
}

// ===== 4.19 Dynamic programming =====
pair<int, int> rob(Node* t) {                         // best without t, best with t
    if (!t) return {0, 0};
    auto [leftWithout, leftWith] = rob(t->left);
    auto [rightWithout, rightWith] = rob(t->right);
    return {max(leftWithout, leftWith) + max(rightWithout, rightWith),
            t->val + leftWithout + rightWithout};
}

// ===== 4.19 Dynamic programming =====
int shortestTour(const vector<vector<int>>& adj) {
    int n = int(adj.size()), all = (1 << n) - 1;
    vector<vector<char>> seen(n, vector<char>(size_t(1) << n));
    queue<pair<int, int>> q;                          // node, set of nodes visited
    for (int u = 0; u < n; ++u) { q.push({u, 1 << u}); seen[u][1 << u] = 1; }
    for (int steps = 0; !q.empty(); ++steps)
        for (int left = int(q.size()); left > 0; --left) {
            auto [u, visited] = q.front();
            q.pop();
            if (visited == all) return steps;
            for (int v : adj[u]) {
                int next = visited | 1 << v;
                if (seen[v][next]) continue;
                seen[v][next] = 1;
                q.push({v, next});
            }
        }
    return -1;                                        // the graph is in pieces
}

// ===== 4.20 Rarely needed =====
struct Fenwick {
    vector<long long> tree;
    explicit Fenwick(int n) : tree(n + 1) {}
    void add(int i, long long delta) {                // i starts at 0
        for (++i; i < int(tree.size()); i += i & -i) tree[i] += delta;
    }
    long long sum(int count) const {                  // total of the first `count` items
        long long total = 0;
        for (; count > 0; count -= count & -count) total += tree[count];
        return total;
    }
};

// ===== 4.20 Rarely needed =====
int findFirst(const string& text, const string& word) {           // word is not empty
    vector<int> back(word.size());                    // longest start that is also an end
    for (int i = 1, k = 0; i < int(word.size()); ++i) {
        while (k > 0 && word[i] != word[k]) k = back[k - 1];
        if (word[i] == word[k]) ++k;
        back[i] = k;
    }
    for (int i = 0, k = 0; i < int(text.size()); ++i) {
        while (k > 0 && text[i] != word[k]) k = back[k - 1];
        if (text[i] == word[k]) ++k;
        if (k == int(word.size())) return i - k + 1;
    }
    return -1;
}

// ===== 4.20 Rarely needed =====
struct MaxTree {
    int n;
    vector<int> t;                                    // t[n] to t[2n - 1] are the values
    explicit MaxTree(const vector<int>& a) : n(int(a.size())), t(2 * a.size()) {
        copy(a.begin(), a.end(), t.begin() + n);
        for (int i = n - 1; i > 0; --i) t[i] = max(t[2 * i], t[2 * i + 1]);
    }
    void set(int i, int value) {
        t[i += n] = value;
        for (; i > 1; i /= 2) t[i / 2] = max(t[i], t[i ^ 1]);     // i ^ 1 is the sibling
    }
    int best(int from, int to) const {                // to is not included
        int result = INT_MIN;
        for (from += n, to += n; from < to; from /= 2, to /= 2) {
            if (from % 2) result = max(result, t[from++]);
            if (to % 2) result = max(result, t[--to]);
        }
        return result;
    }
};

// ===== 4.20 Rarely needed =====
class Ancestors {
    vector<vector<int>> up;                           // up[j][v]: 2^j steps above v, or -1
public:
    explicit Ancestors(const vector<int>& parent) : up{parent} {  // the root's parent is -1
        for (size_t step = 1; step < parent.size(); step *= 2) {
            vector<int> next(parent.size(), -1);
            for (size_t v = 0; v < parent.size(); ++v)
                if (up.back()[v] >= 0) next[v] = up.back()[up.back()[v]];
            up.push_back(next);
        }
    }
    int kth(int v, int k) const {                     // k steps up, or -1
        for (size_t j = 0; k > 0 && v >= 0; ++j, k /= 2)
            if (k % 2) v = j < up.size() ? up[j][v] : -1;
        return v;
    }
    int common(int a, int b, const vector<int>& depth) const {    // lowest common ancestor
        if (depth[a] < depth[b]) swap(a, b);
        a = kth(a, depth[a] - depth[b]);              // same level now
        if (a == b) return a;
        for (int j = int(up.size()) - 1; j >= 0; --j) // big jumps first
            if (up[j][a] != up[j][b]) a = up[j][a], b = up[j][b];
        return up[0][a];                              // both are just below it
    }
};

// ===== 4.20 Rarely needed =====
class RangeModule {
    map<int, int> ranges;                             // start -> end, never touching each other
public:
    void add(int l, int r) {                          // r is not included
        auto it = ranges.upper_bound(l);
        if (it != ranges.begin() && prev(it)->second >= l) --it;
        while (it != ranges.end() && it->first <= r) {            // swallow all it touches
            l = min(l, it->first);
            r = max(r, it->second);
            it = ranges.erase(it);
        }
        ranges[l] = r;
    }
    bool has(int l, int r) const {
        auto it = ranges.upper_bound(l);
        return it != ranges.begin() && prev(it)->second >= r;
    }
    void remove(int l, int r) {
        add(l, r);                                    // now a single range covers all of it
        auto it = prev(ranges.upper_bound(l));
        auto [start, end] = *it;
        ranges.erase(it);
        if (start < l) ranges[start] = l;             // keep what sticks out on each side
        if (r < end) ranges[r] = end;
    }
};
