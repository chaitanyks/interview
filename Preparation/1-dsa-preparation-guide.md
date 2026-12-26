# DSA interview preparation guide

> Everything for the coding rounds at Amazon, Google, Meta and similar companies: a six-week plan for full-time study, 20 topics with tested C++17 code, and 176 problems.

**Contents**

- [1. How the round works](#1-how-the-round-works)
  - [What each company does](#what-each-company-does)
  - [How you are scored](#how-you-are-scored)
  - [An interview isn't a contest](#an-interview-isnt-a-contest)
- [2. Your plan](#2-your-plan)
  - [Test yourself before you start](#test-yourself-before-you-start)
  - [Six weeks, three hours a day](#six-weeks-three-hours-a-day)
  - [How to practise one problem](#how-to-practise-one-problem)
  - [How to spot the pattern](#how-to-spot-the-pattern)
  - [C++ to have ready](#c-to-have-ready)
- [3. A full answer, minute by minute](#3-a-full-answer-minute-by-minute)
- [4. Topics in detail](#4-topics-in-detail)
  - [4.1 Arrays and matrices](#41-arrays-and-matrices)
  - [4.2 Hashing and prefix sums](#42-hashing-and-prefix-sums)
  - [4.3 Strings](#43-strings)
  - [4.4 Two pointers and sliding windows](#44-two-pointers-and-sliding-windows)
  - [4.5 Binary search](#45-binary-search)
  - [4.6 Stacks and monotonic queues](#46-stacks-and-monotonic-queues)
  - [4.7 Linked lists and caches](#47-linked-lists-and-caches)
  - [4.8 Trees](#48-trees)
  - [4.9 Heaps](#49-heaps)
  - [4.10 Graph search](#410-graph-search)
  - [4.11 Ordering and groups](#411-ordering-and-groups)
  - [4.12 Shortest paths](#412-shortest-paths)
  - [4.13 Intervals](#413-intervals)
  - [4.14 Backtracking](#414-backtracking)
  - [4.15 Tries](#415-tries)
  - [4.16 Greedy](#416-greedy)
  - [4.17 Designing data structures](#417-designing-data-structures)
  - [4.18 Bits and maths](#418-bits-and-maths)
  - [4.19 Dynamic programming](#419-dynamic-programming)
  - [4.20 Rarely needed](#420-rarely-needed)
- [5. Follow-ups for senior candidates](#5-follow-ups-for-senior-candidates)
  - [Practise in ladders](#practise-in-ladders)
- [6. Online tests](#6-online-tests)
- [7. Aim at each company](#7-aim-at-each-company)
- [8. The last week](#8-the-last-week)

## 1. How the round works

### What each company does

| Company | Format | What stands out |
| --- | --- | --- |
| Google | A 45-minute screen, then two coding rounds, often on the same day in the Bengaluru or Hyderabad office. Usually one problem with several follow-ups | Open-ended. The follow-ups matter as much as the first answer. You use a plain editor and can't run the code |
| Meta | A 45-minute screen with two problems. Later one round like it, and a 60-minute round with an AI assistant | Speed: about 20 minutes for each problem. Running the code is switched off, except with the assistant |
| Amazon | 55-minute interviews that mix coding with leadership principles. SDE II also starts with an online test | Real code, not pseudocode. They look for scalable, robust and well-tested code |
| Uber | A live screen, then one or two coding rounds, plus a low-level design round | Medium to hard, with many graphs. Then "what if there are tens of millions?" |
| LinkedIn | A screen, one or two coding rounds, and often one with an AI assistant | Well-known problems, then follow-ups such as threads or expiry |
| Atlassian | A data structures round and a code design round, in any language | A small problem that grows as you go |
| Adobe, Oracle, Walmart, Goldman Sachs, ServiceNow | An online test or a live screen, then one to three rounds | Mostly medium problems. Expect questions on Java, operating systems or databases too |

The Amazon and Atlassian rows come from their own websites. The others come from 2026 candidate reports, so confirm the format with your recruiter. The rounds with an AI assistant are in section 4 of the AI guide.

### How you are scored

| They score | A weak answer | A strong senior answer |
| --- | --- | --- |
| Problem solving | Jumps to code, or waits for hints | Finds the pattern, explains why it fits and what else was possible |
| Code quality | One long function, `i`, `j`, `tmp` | Small functions, clear names, no dead code |
| Checking | "I think it works" | Traces an example by hand and finds the bug before the interviewer does |
| Communication | Long silences | Says the plan, agrees it, then talks while coding |

### An interview isn't a contest

| In a contest you... | In an interview you... |
| --- | --- |
| Let the judge tell you if you're right | Prove it yourself, by tracing an example aloud |
| Read the limits in the problem | Ask for them. They're left out on purpose |
| Solve in silence | Explain before you type, and keep talking |
| Use global arrays, macros and one-letter names | Write functions and names a colleague could review |
| Stop once it's accepted | Get follow-ups: more data, more threads, less memory |
| Reach for a segment tree | Start with the simplest idea that is fast enough |

## 2. Your plan

### Test yourself before you start

Do this on the weekend before week 1. Solve these four aloud, with 20 minutes for each and no running of code: [560](https://leetcode.com/problems/subarray-sum-equals-k/), [236](https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-tree/), [994](https://leetcode.com/problems/rotting-oranges/) and [139](https://leetcode.com/problems/word-break/).

| You solved | Then |
| --- | --- |
| All four | Do the starred problems at speed, and use the time you save for hard ones and mock interviews |
| Two or three | Follow the plan as written |
| None or one | Take two extra weeks for topics 4.1 to 4.9. Ask for interview dates four weeks later |

### Six weeks, three hours a day

The numbers are topics in section 4. This is the DSA column of the full plan in `0-start-here`.

| Week | Monday | Tuesday | Wednesday | Thursday | Friday |
| --- | --- | --- | --- | --- | --- |
| 1 | 4.1 Arrays and matrices | Section 3, then 4.2 Hashing, prefix sums | 4.3 Strings | 4.4 Windows | 4.5 Binary search |
| 2 | 4.6 Stacks | 4.7 Linked lists, caches | 4.8 Trees: core | 4.8 Trees: the rest | 4.9 Heaps |
| 3 | 4.10 Graph search: core | 4.10 Graph search: the rest | 4.11 Ordering | 4.11 Groups, bridges | 4.12 Shortest paths |
| 4 | 4.13 Intervals | 4.14 Backtracking | 4.15 Tries, 4.16 Greedy | 4.17 Designing data structures | 4.18 Bits and maths, then one online test (section 6) |
| 5 | 4.19 DP: basic tables | 4.19 DP: the families | 4.19 DP: hard ones | 4.20 Rare topics, or redo weak ones | Four rows of follow-ups (section 5) |
| 6 | Company set (section 7) | Company set | Company set | Your log of mistakes | Two easy ones, then rest |

**Your three hours each day:**

| Time | What to do |
| --- | --- |
| 20 minutes | Solve again what you got wrong yesterday and three days ago |
| 40 minutes | Read the topic. Close the guide and write its code from memory |
| 2 hours | Four or five problems, 25 minutes each. Starred ones first |

**Saturday, 90 minutes:** two problems you've never seen, aloud and without running them. Do one alone, in 25 minutes. From week 2 on, a person chooses the other one from those without a ★, listens, and gives points.

There are 78 starred problems (★) and 98 others. At this pace you'll solve about 120: all the starred ones, and some of the rest. That's enough. Solving 120 problems properly, twice, beats rushing through 300.

**Only two weeks?** Do the starred problems for windows, trees, heaps, graph search, ordering and intervals: 31 problems. In one 2026 question bank covering 25 big tech companies (TrueInterview), graphs were the most common coding topic in both phone screens and onsites.

### How to practise one problem

1. Read it, then plan aloud for five minutes. Don't touch the keyboard.
2. Stuck after 15 minutes? Read only the idea, close the page and write the code yourself.
3. Trace one example by hand before you run anything.
4. Write one line in your log, the file `my-mistakes` in the folder Progress: what gave the pattern away, and what you got wrong.
5. Solve it again after three days, and again after two weeks.

| Problem | What gave it away | My mistake |
| --- | --- | --- |
| 1293 Obstacles | Fewest steps, and a limit on something | Marked the cell as visited, but not the removals left |
| 239 Window maximum | "Maximum of every window" | Stored values, then couldn't tell when one left the window |

The log is the most useful thing you'll make. Read it before every mock.

### How to spot the pattern

| The problem says | Try first |
| --- | --- |
| A stretch that adds up to k, and numbers may be negative | Prefix sums in a map (4.2) |
| The longest or shortest stretch that follows a rule | Sliding window (4.4) |
| The smallest value that works | Binary search over the answer (4.5) |
| The next larger item, the nearest smaller item | Monotonic stack (4.6) |
| The top k, the k-th, merge k lists | Heap (4.9) |
| The fewest steps, and every step costs the same | BFS (4.10) |
| The cheapest way, with different costs | Dijkstra (4.12) |
| This must come before that | Topological sort (4.11) |
| Are these two connected? Links are only added | Union-find (4.11) |
| Rooms, bookings, overlaps | Sort by start, or sweep (4.13) |
| Every combination, and the input is tiny | Backtracking (4.14) |
| How many ways, or the best total, and choices repeat | Dynamic programming (4.19) |
| Words that start with... | Trie (4.15) |
| Values from 1 to n, and no extra memory | Use the array as its own map (4.1) |
| Design a class where everything is O(1) | Join two structures (4.17) |

**The size of the input tells you a lot.** Ask for it, then look here:

| Largest n | You can afford | Usually means |
| --- | --- | --- |
| 10 | O(n!) | Every ordering |
| 20 | O(2ⁿ) | Every subset, or DP over a set |
| 400 | O(n³) | DP over stretches, Floyd-Warshall |
| 5,000 | O(n²) | DP over pairs |
| 1 million | O(n log n) | Sorting, a heap, binary search |
| 100 million | O(n) | One pass, two pointers, counting |
| Far more | O(log n) or O(√n) | Binary search over the answer, or maths |

### C++ to have ready

You'll type these in almost every round. Practise until you don't need to think about them:

```cpp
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
```

## 3. A full answer, minute by minute

**The problem.** You have a grid of 0s and 1s, where 1 is a wall. Go from the top left to the bottom right in the fewest steps, moving up, down, left or right. You may knock down at most k walls. Return the number of steps, or -1. (This is [LeetCode 1293](https://leetcode.com/problems/shortest-path-in-a-grid-with-obstacles-elimination/).)

| Minute | What you say and do |
| --- | --- |
| 0 to 5 | "Do I count moves or cells? Can the start or the end be a wall? How big can the grid and k be?" They say: moves, no, and up to 40 by 40 with k up to 1,600. You draw a grid with two rows and three columns and a wall in the middle of each row. With k = 0 there's no way across. With k = 1 it takes 3 steps. |
| 5 to 8 | "I could try every path, but that's exponential, so I won't code it." |
| 8 to 15 | "Fewest steps where every step costs the same means BFS. But reaching a cell isn't the whole story: arriving with more removals left can be better, even if it's later. So my state is the cell plus the removals left. That's at most 40 × 40 × 1,601 states, about 2.6 million, which is fine." |
|   | "I can skip more. For each cell I'll keep the most removals I've ever had left there. If I come back later with the same or fewer, it can't help. Shall I code that?" |
| 15 to 33 | You write the function below, and say what each part does. |
| 33 to 40 | You trace the small grid with k = 1, then k = 0. Then you check a single cell, where the answer is 0. |
| 40 to 45 | "Time and space are O(rows × columns × k). If k is at least rows + columns - 3, I can return rows + columns - 2 straight away, because the direct path can't have more walls than that." |

```cpp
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
```

**Is your round 45 minutes long?** It often starts with a hello and ends with your own questions. Then you have about 35 minutes for the problem: the right idea by minute 10, code by minute 25, and tests until 30.

> [!NOTE]
> What earned the points: finding the right state, saying why a later visit can still be useful, asking before coding, and finding the shortcut at the end without a hint.

> **They may ask**
>
> - "Return the path too." Store the previous state for each state, then walk back from the end.
> - "Each wall costs a different amount to remove, and you have a budget." Same idea: the state is the cell plus the budget left.
> - "The grid has a billion cells." Use one flat array with two bytes for each cell, about 2 GB, and A\* so you visit fewer of them.

## 4. Topics in detail

Each topic has the idea, code you can rely on, and practice problems. Most also have the traps, and the follow-ups that a senior candidate gets. ★ marks the core problems. "Premium" needs a paid LeetCode account, and none of the core problems do.

### 4.1 Arrays and matrices

**Use it when** you get a plain list or grid and need one pass with almost no extra memory.

**The idea.** Remember very little, and make each step decide something for good. For the largest sum, ask at every item: is it better to carry on, or to start again here?

```cpp
int maxSubarray(const vector<int>& a) {               // at least one item
    int best = a[0], here = a[0];                     // here: best sum that ends at this item
    for (size_t i = 1; i < a.size(); ++i) {
        here = max(a[i], here + a[i]);                // start again, or carry on
        best = max(best, here);
    }
    return best;
}
```

For the largest *product*, keep the smallest one as well. A negative number turns it into the largest.

**When the values are 1 to n, the array can be its own map.** Send each value to its own place, then look for the first place that's wrong:

```cpp
int firstMissingPositive(vector<int> a) {
    const int n = int(a.size());
    for (int i = 0; i < n; ++i)                       // send value v to place v - 1
        while (a[i] > 0 && a[i] <= n && a[a[i] - 1] != a[i]) swap(a[i], a[a[i] - 1]);
    for (int i = 0; i < n; ++i) if (a[i] != i + 1) return i + 1;
    return n + 1;
}
```

There's a loop in a loop, but every swap puts one value in its final place. So there are at most n swaps, and the total is O(n). Interviewers often ask about this.

**Three groups in one pass.** Everything before `low` is 0, everything after `high` is 2:

```cpp
void sortThree(vector<int>& a) {                      // the values are 0, 1 and 2
    int low = 0, i = 0, high = int(a.size()) - 1;
    while (i <= high) {
        if (a[i] == 0) swap(a[low++], a[i++]);        // what comes back is 1 or itself: go on
        else if (a[i] == 2) swap(a[i], a[high--]);    // something new comes back: look at it
        else ++i;
    }
}
```

**The product of all the others,** without dividing. Go once from the left and once from the right:

```cpp
vector<int> productExceptSelf(const vector<int>& a) {
    vector<int> out(a.size());
    int left = 1, right = 1;
    for (size_t i = 0; i < a.size(); ++i) { out[i] = left; left *= a[i]; }
    for (size_t i = a.size(); i-- > 0;) { out[i] *= right; right *= a[i]; }
    return out;
}
```

**The next larger ordering.** Go from right to left while the numbers get larger. The first smaller number must change. Swap it with the smallest larger number on its right. Then reverse everything on its right:

```cpp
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
```

**Matrices** are about careful borders. To rotate a square by 90 degrees, swap rows with columns and then reverse each row. To walk in a spiral, close in four borders:

```cpp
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
```

**Many range updates and one read at the end:** note where each change starts and stops, then add everything up once.

```cpp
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
```

> [!WARNING]
> - If every number is negative, the largest sum is the largest number. Start from the first item and not from 0.
> - After swapping with the end, look at the new item before you move on.
> - In the spiral, check whether only one row or column is left. Otherwise you read cells twice.

> **They may ask**
>
> - "Where does the best stretch start and end?" Remember the place each time you start again.
> - "The array is circular." The best stretch that wraps round is the total minus the smallest stretch. If every number is negative, use the normal answer.
> - "The image doesn't fit in memory." Work on it in square blocks, so that you never jump across the whole file for each pixel.

| Problem | Level | What it teaches |
| --- | --- | --- |
| ★ [53. Maximum Subarray](https://leetcode.com/problems/maximum-subarray/) | Medium | Start again, or carry on |
| ★ [238. Product of Array Except Self](https://leetcode.com/problems/product-of-array-except-self/) | Medium | Products from the left and right, no division |
| ★ [31. Next Permutation](https://leetcode.com/problems/next-permutation/) | Medium | Find where the falling tail starts |
| ★ [75. Sort Colors](https://leetcode.com/problems/sort-colors/) | Medium | Three groups in one pass |
| ★ [41. First Missing Positive](https://leetcode.com/problems/first-missing-positive/) | Hard | Use the array itself as the map |
| [54. Spiral Matrix](https://leetcode.com/problems/spiral-matrix/) | Medium | Four borders that close in |
| [48. Rotate Image](https://leetcode.com/problems/rotate-image/) | Medium | Transpose, then reverse each row |
| [73. Set Matrix Zeroes](https://leetcode.com/problems/set-matrix-zeroes/) | Medium | Keep the marks in the first row and column |
| [287. Find the Duplicate Number](https://leetcode.com/problems/find-the-duplicate-number/) | Medium | Treat values as links and find the cycle |
| [152. Maximum Product Subarray](https://leetcode.com/problems/maximum-product-subarray/) | Medium | Keep the smallest as well, because signs flip |

### 4.2 Hashing and prefix sums

**Use it when** you need to know if you've seen something before, count things, or add up stretches of an array.

**The idea.** A prefix sum is the total so far. The sum of any stretch is one prefix minus an earlier one. So to find stretches that add up to k, walk once and ask how many earlier prefixes equal the current one minus k. For 1, 2, -1, 2 and k = 3 the prefixes are 1, 3, 2, 4. Both 3 - 3 = 0 and 4 - 3 = 1 came earlier, so the answer is 2.

```cpp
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
```

Start the map with one zero, for stretches that begin at the first item. To find the longest stretch, store the first place each prefix appeared and not how often.

**Two useful twists:**

- **Multiples of k:** store the remainder of each prefix. If the same remainder appears twice, the stretch in between is a multiple of k. In C++, `-1 % 5` is -1, so with negative numbers use `((sum % k) + k) % k`.
- **As many 0s as 1s:** count each 0 as -1. Now you're looking for a stretch that adds up to 0.

**Cost.** O(n) time and space. A hash map is O(1) on average, but O(n) in the worst case when keys collide. Say both.

> [!WARNING]
> - Sliding windows don't work for sums when numbers can be negative. That's what the map is for.
> - Use `long long` for sums.
> - `map[key]` adds the key if it's missing. Use `find` when you only want to look.

> **They may ask**
>
> - "The array changes between questions." A Fenwick tree: O(log n) for both an update and a sum.
> - "It's a matrix." Two-dimensional prefix sums: add two rectangles, subtract two.
> - "Do it on ten machines." Each machine sums its own part, then you pass along the running totals. To count the pairs, send each prefix sum with its place to the machine that owns this value, and ask the owner of "sum minus k" how many came earlier.

| Problem | Level | What it teaches |
| --- | --- | --- |
| ★ [560. Subarray Sum Equals K](https://leetcode.com/problems/subarray-sum-equals-k/) | Medium | Prefix sums in a map, so negatives are fine |
| ★ [128. Longest Consecutive Sequence](https://leetcode.com/problems/longest-consecutive-sequence/) | Medium | Count only from the left end of a run |
| ★ [49. Group Anagrams](https://leetcode.com/problems/group-anagrams/) | Medium | Choosing a good key |
| [523. Continuous Subarray Sum](https://leetcode.com/problems/continuous-subarray-sum/) | Medium | Prefix sums, remembered by remainder |
| [525. Contiguous Array](https://leetcode.com/problems/contiguous-array/) | Medium | Count 0 as -1, then find a repeated prefix |
| [304. Range Sum Query 2D - Immutable](https://leetcode.com/problems/range-sum-query-2d-immutable/) | Medium | Prefix sums in two dimensions |

### 4.3 Strings

**Use it when** text has to be read, checked, cleaned or laid out.

**The idea.** These questions are rarely about a clever algorithm. They test whether you find all the rules. So list the rules with the interviewer before you code: empty text, spaces, signs, capital letters, other alphabets.

**Palindromes grow from the middle.** There are 2n - 1 middles: each letter, and each gap between two letters. That's O(n²) time and no extra memory:

```cpp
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
```

Manacher's algorithm does it in O(n). Say that it exists. Nobody expects you to write it.

**With one mistake allowed,** close in from both ends. At the first difference, skip the left letter or the right one, and check whether what remains is a palindrome.

**Reading a number** looks easy, and most people miss one case:

```cpp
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
```

**Laying out text** is all about counting. Say the rule for the spaces first: divide them evenly, and give the first gaps one more.

```cpp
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
```

> [!WARNING]
> - `substr` makes a copy. In a loop it can turn O(n) into O(n²). Pass positions, or use `string_view`.
> - `s = s + c` copies the whole text every time. `s += c` doesn't.
> - A `char` can be negative. Convert it to `unsigned char` before you call `isalpha` or `tolower`.

> **They may ask**
>
> - "The text contains Hindi or emoji." One visible character can be several bytes. Ask what counts as a character, and work with whole characters and not bytes.
> - "The file is 10 GB." Read it in blocks, and keep the unfinished word at the end of each block for the next one.
> - "Compare two versions of a text." Edit distance, in 4.19.

| Problem | Level | What it teaches |
| --- | --- | --- |
| ★ [680. Valid Palindrome II](https://leetcode.com/problems/valid-palindrome-ii/) | Easy | One mistake allowed: try both sides |
| ★ [5. Longest Palindromic Substring](https://leetcode.com/problems/longest-palindromic-substring/) | Medium | Grow from every centre |
| [8. String to Integer (atoi)](https://leetcode.com/problems/string-to-integer-atoi/) | Medium | Signs, spaces and overflow |
| [68. Text Justification](https://leetcode.com/problems/text-justification/) | Hard | Careful counting of spaces |
| [273. Integer to English Words](https://leetcode.com/problems/integer-to-english-words/) | Hard | Groups of three digits |
| [65. Valid Number](https://leetcode.com/problems/valid-number/) | Hard | Write the rules down before the code |

### 4.4 Two pointers and sliding windows

**Use it when** the data is sorted and you need a pair, or when you need the longest or shortest stretch that follows a rule.

**The idea.** A window works when making it bigger can only move you one way: closer to breaking the rule, or closer to meeting it. Both ends only move forward, so the total work is O(n) even though there's a loop inside a loop. Say this aloud, because interviewers often ask.

There are two shapes:

- **Longest:** grow by one, shrink while the rule is broken, then record.
- **Shortest:** grow by one, and while the rule is met, record and shrink.

```cpp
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
```

`need` goes below zero for letters you have too many of. That's how the code knows a letter can be given back safely.

**"Exactly k" is hard, "at most k" is easy.** Subtract one from the other:

```cpp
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
```

**The most water between two walls.** Start with the widest pair. The lower wall decides how much fits. Every narrower pair with it holds less, so you can leave it behind:

```cpp
int mostWater(const vector<int>& wall) {
    int best = 0;
    for (int l = 0, r = int(wall.size()) - 1; l < r;) {
        best = max(best, (r - l) * min(wall[l], wall[r]));
        if (wall[l] < wall[r]) ++l;                   // the lower wall can't do better
        else --r;
    }
    return best;
}
```

**For three numbers with a given sum,** sort, fix the first number, and close in from both ends for the other two:

```cpp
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
```

> [!WARNING]
> - Skip repeated values in 3Sum, or you return the same answer twice.
> - Know what your window means. Here it's [l, r], with both ends included, so its length is r - l + 1.
> - An array of 128 counts is only right for plain ASCII text. Ask, and use a map if it isn't.

> **They may ask**
>
> - "The text is huge and the pattern is short." First keep only the positions of letters you need, then slide over that list.
> - "The text arrives as a stream." The window still works. Keep only the letters inside it.

| Problem | Level | What it teaches |
| --- | --- | --- |
| ★ [15. 3Sum](https://leetcode.com/problems/3sum/) | Medium | Sort, fix one number, skip repeats |
| ★ [42. Trapping Rain Water](https://leetcode.com/problems/trapping-rain-water/) | Hard | Move the pointer on the lower side |
| ★ [76. Minimum Window Substring](https://leetcode.com/problems/minimum-window-substring/) | Hard | Shrink while the window is valid |
| ★ [424. Longest Repeating Character Replacement](https://leetcode.com/problems/longest-repeating-character-replacement/) | Medium | Window length minus the top count |
| [3. Longest Substring Without Repeating Characters](https://leetcode.com/problems/longest-substring-without-repeating-characters/) | Medium | Shrink until the window is valid again |
| [11. Container With Most Water](https://leetcode.com/problems/container-with-most-water/) | Medium | The lower wall decides, so move it |
| [209. Minimum Size Subarray Sum](https://leetcode.com/problems/minimum-size-subarray-sum/) | Medium | Shortest window with a large enough sum |
| [1004. Max Consecutive Ones III](https://leetcode.com/problems/max-consecutive-ones-iii/) | Medium | At most k zeros in the window |
| [992. Subarrays with K Different Integers](https://leetcode.com/problems/subarrays-with-k-different-integers/) | Hard | Exactly k is at most k, minus at most k - 1 |

### 4.5 Binary search

**Use it when** there's a yes-or-no question whose answer changes only once: no, no, no, yes, yes. Sorted arrays are just one example.

**The idea.** Find the first yes. Keep the answer inside [lo, hi] and halve it. If the middle works, it may be the answer, so keep it. If it doesn't, drop it. The loop ends when one value is left.

**Searching over the answer** is the version companies like. Three signs: they ask for the smallest or largest value that works, checking one value is easy, and if x works then so does everything above it.

```cpp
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
```

**In sorted data with repeats,** let the library do both searches:

```cpp
pair<int, int> firstAndLast(const vector<int>& a, int x) {
    auto [from, to] = equal_range(a.begin(), a.end(), x);         // two binary searches
    if (from == to) return {-1, -1};
    return {int(from - a.begin()), int(to - a.begin()) - 1};
}
```

**The hard one is the median of two sorted arrays.** You search for a cut and not a value. Take i items from the shorter array and the rest of the half from the other. The cut is right when everything on the left is no bigger than everything on the right.

```cpp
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
```

**Cost.** O(log n) steps, times the cost of one check. For the piles that's O(n log m), where m is the biggest pile.

> [!WARNING]
> - `lo = mid` with a middle that rounds down never ends when two values are left. If you need the last yes, find the first no and subtract one.
> - Write `lo + (hi - lo) / 2`, because `lo + hi` can overflow.
> - Check the edges: what if nothing works, or the first value already works?

> **They may ask**
>
> - "The rotated array has repeated values." The worst case becomes O(n), because equal ends tell you nothing.
> - "Each check is a slow call to another service." Run several checks at once and split the range into more parts.

| Problem | Level | What it teaches |
| --- | --- | --- |
| ★ [34. Find First and Last Position of Element in Sorted Array](https://leetcode.com/problems/find-first-and-last-position-of-element-in-sorted-array/) | Medium | First place, and first place after |
| ★ [33. Search in Rotated Sorted Array](https://leetcode.com/problems/search-in-rotated-sorted-array/) | Medium | One half is always sorted |
| ★ [875. Koko Eating Bananas](https://leetcode.com/problems/koko-eating-bananas/) | Medium | Search over the answer |
| ★ [528. Random Pick with Weight](https://leetcode.com/problems/random-pick-with-weight/) | Medium | Prefix sums plus upper_bound |
| ★ [4. Median of Two Sorted Arrays](https://leetcode.com/problems/median-of-two-sorted-arrays/) | Hard | Binary search for a cut, not a value |
| [410. Split Array Largest Sum](https://leetcode.com/problems/split-array-largest-sum/) | Hard | Search over the answer, greedy check |
| [162. Find Peak Element](https://leetcode.com/problems/find-peak-element/) | Medium | Works even when the data isn't sorted |
| [153. Find Minimum in Rotated Sorted Array](https://leetcode.com/problems/find-minimum-in-rotated-sorted-array/) | Medium | Compare with the last item |
| [378. Kth Smallest Element in a Sorted Matrix](https://leetcode.com/problems/kth-smallest-element-in-a-sorted-matrix/) | Medium | Search over values, count per row |

### 4.6 Stacks and monotonic queues

**Use it when** you need the next bigger or smaller item, the maximum of a moving window, or nested structure such as brackets.

**The idea.** Keep only the items that can still matter. A new item is the answer for every smaller item that still waits, so take those off the stack. Each item goes in once and out once, so the total is O(n).

```cpp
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
```

**The histogram** uses the same idea twice. When a bar is popped, the current bar is the first lower one on its right, and the bar now on top of the stack is the first lower one on its left. That gives the widest rectangle of that height.

```cpp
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
```

**For the maximum of every window,** use a deque, because old items also leave from the front:

```cpp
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
```

**For brackets,** keep positions on the stack and not the brackets themselves. A closing bracket takes its partner off the stack. If there's no partner, it goes on the stack too. At the end, everything still there has no partner, so those are the ones to remove.

**A stack that knows its smallest value.** Store the smallest value up to here next to each item. Then nothing has to be searched when you remove one:

```cpp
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
```

Do they also want to remove the largest one from the middle (Max Stack)? Then keep the items in a list, and a map from each value to its places in the list.

> [!WARNING]
> - Store positions, not values. You need them for distances and to know what has left the window.
> - `<` or `<=` decides how equal values are treated. Try an example with two equal bars.
> - The zero added at the end of the histogram closes every open bar. Without it you need a second loop.

> **They may ask**
>
> - "The array is circular." Go round it twice, and use the position modulo n.
> - "Values arrive one at a time." It already works that way, which is worth pointing out.
> - "Add brackets to the calculator." Push the current result and sign, start again, and pop at the closing bracket.

| Problem | Level | What it teaches |
| --- | --- | --- |
| ★ [739. Daily Temperatures](https://leetcode.com/problems/daily-temperatures/) | Medium | Next greater element |
| ★ [1249. Minimum Remove to Make Valid Parentheses](https://leetcode.com/problems/minimum-remove-to-make-valid-parentheses/) | Medium | Keep positions on the stack |
| ★ [227. Basic Calculator II](https://leetcode.com/problems/basic-calculator-ii/) | Medium | Operators with different priority |
| ★ [84. Largest Rectangle in Histogram](https://leetcode.com/problems/largest-rectangle-in-histogram/) | Hard | Nearest smaller bar on both sides |
| ★ [239. Sliding Window Maximum](https://leetcode.com/problems/sliding-window-maximum/) | Hard | Monotonic deque |
| [155. Min Stack](https://leetcode.com/problems/min-stack/) | Medium | Store the smallest value with each item |
| [394. Decode String](https://leetcode.com/problems/decode-string/) | Medium | A stack for nested parts |
| [735. Asteroid Collision](https://leetcode.com/problems/asteroid-collision/) | Medium | Each new item may destroy several |
| [402. Remove K Digits](https://leetcode.com/problems/remove-k-digits/) | Medium | Drop a digit when a smaller one comes |
| [224. Basic Calculator](https://leetcode.com/problems/basic-calculator/) | Hard | Push the result and sign at each bracket |
| [907. Sum of Subarray Minimums](https://leetcode.com/problems/sum-of-subarray-minimums/) | Medium | How many ranges each item is the minimum of |

### 4.7 Linked lists and caches

**Use it when** you must insert, remove or reorder in O(1), or when you're asked to design a cache.

**The idea.** Join two structures so that each covers the other's weakness. A hash map finds a key in O(1) but has no order. A doubly linked list keeps an order and moves an item in O(1), but can't find anything. Store the list position in the map and you have both.

```cpp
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
```

**LFU removes the least used item,** and the oldest one if there's a tie. Keep one list for each use count. The lowest count is easy to track. A new key makes it 1. When the lowest list becomes empty, its last key has just moved to the next count, so the lowest count goes up by one.

```cpp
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
```

**Reversing in groups** is the hardest pointer question you're likely to get. Draw four boxes before you code: the node before the group, its first node, its last node and the node after it.

```cpp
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
```

> [!WARNING]
> - `splice` moves a node without copying it, and iterators stay valid. Erasing and inserting would break the map.
> - The list must store the key too, or you can't remove the evicted item from the map.
> - Returning -1 for "not found" is LeetCode's rule. In real code, use `optional`, because -1 may be a real value.
> - For pointer problems, use a dummy first node. It removes the special case for the head.

> **They may ask**
>
> - "Make it safe for threads." Even `get` changes the order, so one lock covers everything. If that's too slow, split the keys across many small caches, each with its own lock.
> - "Add an expiry time." Store it with the value, check it when reading, and sweep old items in the background.
> - "One machine isn't enough." Spread keys with consistent hashing. See the HLD guide.

| Problem | Level | What it teaches |
| --- | --- | --- |
| ★ [146. LRU Cache](https://leetcode.com/problems/lru-cache/) | Medium | Hash map plus doubly linked list |
| ★ [25. Reverse Nodes in k-Group](https://leetcode.com/problems/reverse-nodes-in-k-group/) | Hard | Careful pointer work |
| [138. Copy List with Random Pointer](https://leetcode.com/problems/copy-list-with-random-pointer/) | Medium | Map from old node to new node |
| [2. Add Two Numbers](https://leetcode.com/problems/add-two-numbers/) | Medium | Carry, and lists of different length |
| [143. Reorder List](https://leetcode.com/problems/reorder-list/) | Medium | Middle, reverse, then weave |
| [148. Sort List](https://leetcode.com/problems/sort-list/) | Medium | Merge sort without an array |
| [460. LFU Cache](https://leetcode.com/problems/lfu-cache/) | Hard | One list for each use count |

### 4.8 Trees

**Use it when** the data has a hierarchy, or when each answer can be built from the answers for two smaller parts.

**The idea.** Ask one question: what does my parent need from me? Return that, and record anything else on the side. For the largest path sum, a parent can only continue down one side, so return the better side. But the best path may turn at this node and use both, so record that separately.

```cpp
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
```

**Level by level** is asked at many companies. Take exactly as many nodes as wait in the queue at the start of a round. Those are one level:

```cpp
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
```

For a zigzag, reverse every second row. For the view from the right, take the last of each row. For columns, put the number of the column into the queue together with the node.

**Paths that go down** are stretches of a line, so the prefix sums from 4.2 work here too. Undo your change on the way back up:

```cpp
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
```

**Saving and loading** works with preorder as long as you also mark the empty places. Without the marks, different trees would give the same text.

```cpp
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
```

**Know one walk without recursion.** A tree that is one long chain of 100,000 nodes can overflow the call stack:

```cpp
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
```

**With no extra memory at all,** leave a temporary link back to where you came from. This is called Morris traversal, and Uber candidates have reported it:

```cpp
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
```

> [!WARNING]
> - Start the best value at `INT_MIN`, not 0. Every node might be negative.
> - To check a search tree, pass limits down. Comparing each node with its children isn't enough.
> - Ask if values can repeat, and if both nodes are guaranteed to be in the tree.

> **They may ask**
>
> - "Nodes have a link to their parent." The common ancestor is now the meeting point of two linked lists.
> - "There are a million ancestor questions on the same tree." Store each node's 1st, 2nd, 4th, 8th... ancestor, so each question takes O(log n). The code is in 4.20.
> - "Find the k-th smallest, with many updates." Store the size of each subtree.

| Problem | Level | What it teaches |
| --- | --- | --- |
| ★ [236. Lowest Common Ancestor of a Binary Tree](https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-tree/) | Medium | Return what the parent needs |
| ★ [98. Validate Binary Search Tree](https://leetcode.com/problems/validate-binary-search-tree/) | Medium | Pass the limits down |
| ★ [437. Path Sum III](https://leetcode.com/problems/path-sum-iii/) | Medium | Prefix sums along a path, undone on the way back |
| ★ [124. Binary Tree Maximum Path Sum](https://leetcode.com/problems/binary-tree-maximum-path-sum/) | Hard | Return one side, record both |
| ★ [297. Serialize and Deserialize Binary Tree](https://leetcode.com/problems/serialize-and-deserialize-binary-tree/) | Hard | Preorder, with a mark for empty |
| ★ [863. All Nodes Distance K in Binary Tree](https://leetcode.com/problems/all-nodes-distance-k-in-binary-tree/) | Medium | Treat the tree as a graph |
| [102. Binary Tree Level Order Traversal](https://leetcode.com/problems/binary-tree-level-order-traversal/) | Medium | One whole level for each round |
| [103. Binary Tree Zigzag Level Order Traversal](https://leetcode.com/problems/binary-tree-zigzag-level-order-traversal/) | Medium | Turn every second level round |
| [230. Kth Smallest Element in a BST](https://leetcode.com/problems/kth-smallest-element-in-a-bst/) | Medium | Inorder. Store sizes if the tree changes |
| [199. Binary Tree Right Side View](https://leetcode.com/problems/binary-tree-right-side-view/) | Medium | Last node of each level |
| [105. Construct Binary Tree from Preorder and Inorder Traversal](https://leetcode.com/problems/construct-binary-tree-from-preorder-and-inorder-traversal/) | Medium | Map from value to place |
| [173. Binary Search Tree Iterator](https://leetcode.com/problems/binary-search-tree-iterator/) | Medium | Inorder that pauses after each node |
| [987. Vertical Order Traversal of a Binary Tree](https://leetcode.com/problems/vertical-order-traversal-of-a-binary-tree/) | Hard | Sort by column, then row, then value |
| [834. Sum of Distances in Tree](https://leetcode.com/problems/sum-of-distances-in-tree/) | Hard | Move the root and adjust the answer |
| [968. Binary Tree Cameras](https://leetcode.com/problems/binary-tree-cameras/) | Hard | Three states for each node |

### 4.9 Heaps

**Use it when** you keep needing the smallest or largest item while the data changes.

**The idea.** Four uses cover nearly everything:

- **Top k:** keep a min-heap of size k. Its top is the weakest of the best, so replace it when something better arrives. That's O(n log k) time and only k items in memory.
- **The middle:** two heaps that meet at the median.
- **What happens next:** a heap ordered by time, to simulate rooms, tasks or events.
- **What must rest:** take the best item out, and put it into a queue with the round in which it may come back. Start each round by moving the rested ones back to the heap. Google asked for a job queue like this.

```cpp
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
```

**One k-th value, no stream?** Quickselect is O(n) on average, and you may be asked to write it. Split into larger, equal and smaller, then continue in the part that holds the answer:

```cpp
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
```

The worst case is O(n²), but a random pivot makes that very unlikely. Putting equal values in their own group keeps it fast when many values repeat.

> [!WARNING]
> - `priority_queue` puts the largest on top. For the smallest, use `greater<>`.
> - The comparison is the reverse of what you expect: return true when `a` should come out after `b`.
> - You can't change an item inside it. Push a new version and skip the old one when it comes out, or use a `set`.

> **They may ask**
>
> - "Doesn't the library have quickselect?" Yes, `nth_element`. Say so first, then write your own if they want it.
> - "The numbers are all between 0 and 100." Count each value. No heap needed.
> - "The top 10 across 50 machines." Each machine sends its own top 10. That's only right if every item lives on one machine, so split by item first.

| Problem | Level | What it teaches |
| --- | --- | --- |
| ★ [215. Kth Largest Element in an Array](https://leetcode.com/problems/kth-largest-element-in-an-array/) | Medium | Heap of size k, or quickselect |
| ★ [347. Top K Frequent Elements](https://leetcode.com/problems/top-k-frequent-elements/) | Medium | Count, then a heap or buckets |
| ★ [23. Merge k Sorted Lists](https://leetcode.com/problems/merge-k-sorted-lists/) | Hard | A heap of list heads |
| ★ [295. Find Median from Data Stream](https://leetcode.com/problems/find-median-from-data-stream/) | Hard | Two heaps that share the middle |
| ★ [2402. Meeting Rooms III](https://leetcode.com/problems/meeting-rooms-iii/) | Hard | One heap for free rooms, one for busy |
| [973. K Closest Points to Origin](https://leetcode.com/problems/k-closest-points-to-origin/) | Medium | Heap of size k, no square root |
| [621. Task Scheduler](https://leetcode.com/problems/task-scheduler/) | Medium | Count the gaps |
| [632. Smallest Range Covering Elements from K Lists](https://leetcode.com/problems/smallest-range-covering-elements-from-k-lists/) | Hard | Heap of one item from each list, and track the maximum |
| [502. IPO](https://leetcode.com/problems/ipo/) | Hard | One heap for what you can afford |

### 4.10 Graph search

**Use it when** things are connected, or when you move between states one step at a time. Grids, word changes, puzzles and routes are all graphs.

**The idea.** First decide what a node is and what an edge is. Most hard graph problems become easy once you've chosen the state well. In Bus Routes the node should be the bus and not the stop. In the obstacles problem it's the cell plus the removals left.

- **BFS** finds the fewest steps when every step costs the same.
- **DFS** explores everything reachable, and is shorter to write.
- **Many starting points?** Put them all in the queue at the start. It's still one BFS.

```cpp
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
```

**Cost.** O(nodes + edges). Count your states honestly: a grid with k removals has rows × columns × k nodes.

> [!WARNING]
> - Mark a node when you push it, not when you pop it. Otherwise it's added many times.
> - Deep recursion on a large grid can overflow the stack. Offer a queue or your own stack.
> - Two or more separate pieces: loop over every node, and start a search from each new one.

> **They may ask**
>
> - "It's too slow for a big word list." Search from both ends and always grow the smaller side.
> - "The graph doesn't fit in memory." Split nodes across machines and run BFS in rounds: each round sends the new frontier to whoever owns those nodes.

| Problem | Level | What it teaches |
| --- | --- | --- |
| ★ [200. Number of Islands](https://leetcode.com/problems/number-of-islands/) | Medium | Flood fill |
| ★ [994. Rotting Oranges](https://leetcode.com/problems/rotting-oranges/) | Medium | Start from every source at once |
| ★ [399. Evaluate Division](https://leetcode.com/problems/evaluate-division/) | Medium | Turn equations into weighted edges |
| ★ [127. Word Ladder](https://leetcode.com/problems/word-ladder/) | Hard | Find neighbours by pattern, not by pairs |
| ★ [1293. Shortest Path in a Grid with Obstacles Elimination](https://leetcode.com/problems/shortest-path-in-a-grid-with-obstacles-elimination/) | Hard | The state is more than the cell |
| ★ [815. Bus Routes](https://leetcode.com/problems/bus-routes/) | Hard | Choose what a node is: the bus, not the stop |
| [417. Pacific Atlantic Water Flow](https://leetcode.com/problems/pacific-atlantic-water-flow/) | Medium | Search backwards from the edges |
| [133. Clone Graph](https://leetcode.com/problems/clone-graph/) | Medium | Map from old node to new node |
| [542. 01 Matrix](https://leetcode.com/problems/01-matrix/) | Medium | Start from every zero at once |
| [785. Is Graph Bipartite](https://leetcode.com/problems/is-graph-bipartite/) | Medium | Colour neighbours differently |
| [827. Making A Large Island](https://leetcode.com/problems/making-a-large-island/) | Hard | Label islands, then join them around one cell |

### 4.11 Ordering and groups

**Topological sort: use it when** some things must come before others. Take anything that isn't waiting, remove it, and repeat. If something never becomes free, there's a cycle.

The sort is the easy part. In Alien Dictionary the hard part is finding the edges: only the first difference between two neighbouring words tells you anything.

```cpp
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
```

**Union-find: use it when** connections are only ever added and you only ask "are these two in the same group?" Each operation is so close to O(1) that you can call it constant.

```cpp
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
```

**Links that hold everything together.** A link is a bridge if removing it cuts the graph in two. Walk the graph once and note, for each node, the earliest node you can still get back to. If a child can't get back above the link, that link is a bridge:

```cpp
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
```

| You need | Use | Because |
| --- | --- | --- |
| Same group, links only added | Union-find | Shortest code, nearly constant time |
| The path, or links removed too | BFS or DFS | Union-find can't split a group |
| Longest chain, no cycles | DFS with memory | Each node is worked out once |
| Links that nothing can replace | Bridges | One walk finds them all |

> [!WARNING]
> - Count an edge exactly as often as you store it. The set keeps one copy, so the count goes up once.
> - "abc" before "ab" has no valid order. Most people miss this case.
> - Comparing `parent[a] == parent[b]` is a bug. Compare `find(a)` with `find(b)`.
> - If two nodes have two links between them, neither is a bridge. That's why the code skips the parent only once.

> **They may ask**
>
> - "Which jobs can run at the same time?" Everything that's free in the same round of the sort. If every job takes the same time, the number of rounds is the shortest possible time. If not, it's the longest chain of times.
> - "Links get removed." If you know the whole list in advance, go backwards, so that removals become additions.
> - "The last link can be taken back." Join by size, don't shorten the paths, and keep a list of the joined roots. To undo, cut the last one off again. Finding a root is then O(log n).

| Problem | Level | What it teaches |
| --- | --- | --- |
| ★ [210. Course Schedule II](https://leetcode.com/problems/course-schedule-ii/) | Medium | Topological sort |
| ★ [802. Find Eventual Safe States](https://leetcode.com/problems/find-eventual-safe-states/) | Medium | Topological sort on reversed edges |
| ★ [721. Accounts Merge](https://leetcode.com/problems/accounts-merge/) | Medium | Union-find on shared e-mails |
| ★ [329. Longest Increasing Path in a Matrix](https://leetcode.com/problems/longest-increasing-path-in-a-matrix/) | Hard | DFS with memory, because there are no cycles |
| ★ [1192. Critical Connections in a Network](https://leetcode.com/problems/critical-connections-in-a-network/) | Hard | Links with no other way round |
| [684. Redundant Connection](https://leetcode.com/problems/redundant-connection/) | Medium | The edge that closes a cycle |
| [1584. Min Cost to Connect All Points](https://leetcode.com/problems/min-cost-to-connect-all-points/) | Medium | Minimum spanning tree |
| [2115. Find All Possible Recipes from Given Supplies](https://leetcode.com/problems/find-all-possible-recipes-from-given-supplies/) | Medium | Topological sort with ingredients |
| [947. Most Stones Removed with Same Row or Column](https://leetcode.com/problems/most-stones-removed-with-same-row-or-column/) | Medium | Join rows and columns, not stones |
| [269. Alien Dictionary](https://leetcode.com/problems/alien-dictionary/) (Premium) | Hard | Find the edges by comparing neighbours |
| [305. Number of Islands II](https://leetcode.com/problems/number-of-islands-ii/) (Premium) | Hard | Union-find as cells appear |

### 4.12 Shortest paths

Choose by the weights:

| Weights | Algorithm | Time |
| --- | --- | --- |
| All the same | BFS | O(V + E) |
| Only 0 or 1 | BFS with a deque: 0 goes to the front | O(V + E) |
| Zero or more | Dijkstra | O(E log V) |
| Some negative, or a limit on edges | Bellman-Ford | O(V × E) |
| No cycles | Topological order | O(V + E) |
| Every pair, up to about 400 nodes | Floyd-Warshall | O(V³) |

```cpp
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
```

**Free and paid moves** don't need a heap. Use a deque: a free move goes to the front, and a paid one to the back.

```cpp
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
```

**When the number of steps is limited,** plain Dijkstra breaks, because a cheaper route may use too many flights. Bellman-Ford fits perfectly: after round i, you have the cheapest routes with at most i flights.

```cpp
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
```

**To make the worst step as small as possible** (Swim in Rising Water), use Dijkstra with `max(d, w)` in place of `d + w`. Start with the height of the first cell and not with 0, because you stand on it too. (In Path With Minimum Effort you do start with 0, because only the steps count.)

**Which places are on a shortest way?** Run Dijkstra from both ends. A place is on one if its two distances add up to the whole. "Go through my favourite city" is the same: the way there plus the way on.

```cpp
vector<int> onShortestWay(const vector<vector<pair<int, int>>>& adj, int a, int b) {
    auto fromA = distances(adj, a), fromB = distances(adj, b);    // links go both ways here
    vector<int> places;
    for (int v = 0; v < int(adj.size()); ++v)
        if (fromA[v] < LLONG_MAX && fromB[v] < LLONG_MAX && fromA[v] + fromB[v] == fromA[b])
            places.push_back(v);
    return places;
}
```

With one-way links, turn them all round for the second search.

> [!WARNING]
> - Dijkstra assumes a finished node can't get better. One negative weight breaks that, so the answer can be wrong or very slow to find.
> - Skip old heap entries. Without that line, the answer is still right but it can be very slow.
> - In Bellman-Ford, read from the last round's copy. Otherwise one round can use two flights.
> - Without a limit on edges, n - 1 rounds are enough. If round n still improves something, there's a negative cycle.

> **They may ask**
>
> - "Give me the route." Remember the previous node for each node.
> - "It's a real road map." A\* with straight-line distance as the estimate, plus shortcuts worked out in advance.

| Problem | Level | What it teaches |
| --- | --- | --- |
| ★ [743. Network Delay Time](https://leetcode.com/problems/network-delay-time/) | Medium | Plain Dijkstra |
| ★ [787. Cheapest Flights Within K Stops](https://leetcode.com/problems/cheapest-flights-within-k-stops/) | Medium | Bellman-Ford, one round for each flight |
| ★ [778. Swim in Rising Water](https://leetcode.com/problems/swim-in-rising-water/) | Hard | Make the worst step as small as possible |
| ★ [1368. Minimum Cost to Make at Least One Valid Path in a Grid](https://leetcode.com/problems/minimum-cost-to-make-at-least-one-valid-path-in-a-grid/) | Hard | Free moves go to the front of a deque |
| [1631. Path With Minimum Effort](https://leetcode.com/problems/path-with-minimum-effort/) | Medium | The same idea with height differences |
| [332. Reconstruct Itinerary](https://leetcode.com/problems/reconstruct-itinerary/) | Hard | Use every edge once |

### 4.13 Intervals

**Use it when** you see bookings, meetings, ranges or schedules.

**The idea.** Two tools solve almost all of them:

- **Sort by start.** Overlapping intervals are now next to each other, so you only compare with the last one you kept.
- **Sweep.** Turn each interval into two events: plus one at the start, minus one at the end. The running total is how many are active.

```cpp
int roomsNeeded(const vector<pair<int, int>>& meetings) {
    map<int, int> change;                             // time -> rooms taken minus rooms freed
    for (auto [start, end] : meetings) { ++change[start]; --change[end]; }
    int now = 0, most = 0;
    for (auto& entry : change) most = max(most, now += entry.second);
    return most;
}
```

To keep as many intervals as possible without overlap, sort by end and always take the one that ends first. It leaves the most room for the rest.

**When bookings arrive one at a time,** keep them in order and check only the two neighbours. That's O(log n) for each booking:

```cpp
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
```

> [!WARNING]
> - Does [1, 3] overlap [3, 5]? Always ask. This code says no: a room freed at 3 can be used at 3. If they do overlap, take one away at end + 1.
> - Two intervals overlap when `a.start < b.end && b.start < a.end`. Learn this line.

> **They may ask**
>
> - "Two bookings may overlap, but not three." Keep a second list with the parts that are already double. A new booking fails if it touches one of those.
> - "There are tens of millions, too many for memory." Sort on disk by start, then sweep through once.

| Problem | Level | What it teaches |
| --- | --- | --- |
| ★ [56. Merge Intervals](https://leetcode.com/problems/merge-intervals/) | Medium | Sort by start, then extend |
| ★ [986. Interval List Intersections](https://leetcode.com/problems/interval-list-intersections/) | Medium | Two pointers, drop the one that ends first |
| ★ [435. Non-overlapping Intervals](https://leetcode.com/problems/non-overlapping-intervals/) | Medium | Keep the one that ends first |
| ★ [729. My Calendar I](https://leetcode.com/problems/my-calendar-i/) | Medium | Ordered map, check two neighbours |
| ★ [2406. Divide Intervals Into Minimum Number of Groups](https://leetcode.com/problems/divide-intervals-into-minimum-number-of-groups/) | Medium | Sweep over starts and ends |
| [57. Insert Interval](https://leetcode.com/problems/insert-interval/) | Medium | Before, overlapping, after |
| [253. Meeting Rooms II](https://leetcode.com/problems/meeting-rooms-ii/) (Premium) | Medium | The same idea, as companies ask it |
| [759. Employee Free Time](https://leetcode.com/problems/employee-free-time/) (Premium) | Hard | Merge everyone, then read the gaps |
| [218. The Skyline Problem](https://leetcode.com/problems/the-skyline-problem/) | Hard | Sweep with a multiset of heights |

### 4.14 Backtracking

**Use it when** you must produce every combination, or when the input is very small (up to about 20).

**The idea.** Choose, explore, undo. Before you write code, answer three questions aloud: what can I choose here, when is an answer finished, and when can I give up early?

```cpp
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
```

**Skipping repeats** is what most people get wrong. Sort first. Then at each depth, use a value only the first time you see it:

```cpp
void combine(const vector<int>& a, int left, int from, vector<int>& now, vector<vector<int>>& out) {
    if (left == 0) { out.push_back(now); return; }
    for (int i = from; i < int(a.size()) && a[i] <= left; ++i) {  // a is sorted, so stop early
        if (i > from && a[i] == a[i - 1]) continue;   // same value at the same depth
        now.push_back(a[i]);                          // choose
        combine(a, left - a[i], i + 1, now, out);     // explore
        now.pop_back();                               // undo
    }
}
```

**Cost.** Multiply the number of choices at each step. Here you have at most 4 choices for the second letter and 3 for each one after that, because you can't go straight back. That's O(cells × 3ᴸ) for a word of L letters. Writing out all subsets costs n × 2ⁿ, and all orderings n × n!.

> [!WARNING]
> - Undo on every way out, also when you've found the answer. That's why the result is saved before the cell is restored.
> - Pass the current path by reference and copy it only when an answer is finished.
> - For repeated values: sort, then skip a value equal to the one before it at the same depth.

> **They may ask**
>
> - "Just count them." Then you don't need each one. Look for a DP.
> - "Make it faster." Give up earlier. First check whether the board has all the letters. If the last letter is rarer on the board than the first, search for the word backwards.

| Problem | Level | What it teaches |
| --- | --- | --- |
| ★ [22. Generate Parentheses](https://leetcode.com/problems/generate-parentheses/) | Medium | Stop when a prefix can't be fixed |
| ★ [40. Combination Sum II](https://leetcode.com/problems/combination-sum-ii/) | Medium | Skip repeats at the same depth |
| ★ [79. Word Search](https://leetcode.com/problems/word-search/) | Medium | Mark the cell, then unmark it |
| ★ [51. N-Queens](https://leetcode.com/problems/n-queens/) | Hard | Remember columns and diagonals |
| [78. Subsets](https://leetcode.com/problems/subsets/) | Medium | Take it or leave it |
| [46. Permutations](https://leetcode.com/problems/permutations/) | Medium | Swap or mark as used |
| [131. Palindrome Partitioning](https://leetcode.com/problems/palindrome-partitioning/) | Medium | Cut only where the left part is valid |
| [37. Sudoku Solver](https://leetcode.com/problems/sudoku-solver/) | Hard | Try the cell with the fewest options |
| [282. Expression Add Operators](https://leetcode.com/problems/expression-add-operators/) | Hard | Carry the last term for multiplication |
| [301. Remove Invalid Parentheses](https://leetcode.com/problems/remove-invalid-parentheses/) | Hard | Remove as few as possible, skip repeats |

### 4.15 Tries

**Use it when** many words share beginnings: autocomplete, or searching a board for a whole dictionary.

**The idea.** Words with the same start share the same path. When you search for many words at once, one step rules out every word that doesn't start that way. For whole-word lookups a hash set is simpler, so say why you need more.

```cpp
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
```

> [!WARNING]
> - Memory: 26 numbers for each node adds up. For large alphabets, use a small map in each node.
> - Mark each word as found, or you'll report it twice.

> **They may ask**
>
> - "Show the three best words for what I've typed." Store the best three in each node. Then a search only walks down the letters.
> - "Delete a word." Count how many words go through each node. Subtract one on the way down, and cut off the branch where the count becomes 0.

| Problem | Level | What it teaches |
| --- | --- | --- |
| ★ [212. Word Search II](https://leetcode.com/problems/word-search-ii/) | Hard | The trie cuts off dead ends |
| [208. Implement Trie (Prefix Tree)](https://leetcode.com/problems/implement-trie-prefix-tree/) | Medium | The basic structure |
| [211. Design Add and Search Words Data Structure](https://leetcode.com/problems/design-add-and-search-words-data-structure/) | Medium | Branch on the wildcard |
| [1268. Search Suggestions System](https://leetcode.com/problems/search-suggestions-system/) | Medium | Sorted list or a trie |

### 4.16 Greedy

**Use it when** the best local choice is always part of some best answer. The risk is that greedy code looks right even when it isn't.

**Prove it by swapping.** Take any best answer. Replace its first choice with yours. If the result is never worse, greedy is safe. If you can't show that in a minute or two, look for a small counterexample, then use DP.

```cpp
int fewestJumps(const vector<int>& a) {               // the end can always be reached
    int jumps = 0, end = 0, furthest = 0;
    for (int i = 0; i + 1 < int(a.size()); ++i) {
        furthest = max(furthest, i + a[i]);
        if (i == end) { ++jumps; end = furthest; }    // this jump is used up
    }
    return jumps;
}
```

Here, `end` is as far as the current jump could take you. When you get there you must jump again, and `furthest` is the best you've seen on the way.

> [!WARNING]
> - Greedy code passes the small examples even when it's wrong. Compare it with a slow version on random input.

> **They may ask**
>
> - "Each jump has its own price." Then the furthest reach isn't enough. Use Dijkstra, or a DP over the places.

| Problem | Level | What it teaches |
| --- | --- | --- |
| ★ [45. Jump Game II](https://leetcode.com/problems/jump-game-ii/) | Medium | Furthest reach for each jump |
| ★ [134. Gas Station](https://leetcode.com/problems/gas-station/) | Medium | If you run out, start after that point |
| ★ [763. Partition Labels](https://leetcode.com/problems/partition-labels/) | Medium | Last place of each letter |
| [55. Jump Game](https://leetcode.com/problems/jump-game/) | Medium | Furthest reach |
| [767. Reorganize String](https://leetcode.com/problems/reorganize-string/) | Medium | Place the most common letter first |
| [135. Candy](https://leetcode.com/problems/candy/) | Hard | One pass from each side |

### 4.17 Designing data structures

**Use it when** they give you a class with a few methods and a speed for each. This is a favourite at Google, and a natural start for follow-ups about threads and expiry.

**The idea.** One structure is rarely enough. Write the methods in a table, and next to each one the structure that makes it fast. Then keep the structures in step with each other: every change must update all of them.

| You need | Use |
| --- | --- |
| Find by key, and pick at random | Map plus array (below) |
| Find by key, and drop the oldest | Map plus linked list (4.7) |
| The value at an earlier time | Map from key to a list sorted by time (below) |
| The smallest or largest, and changes to old values | Map plus `multiset` (below) |
| Most common, then most recent | A stack for each count (below) |
| How many in the last five minutes | A queue of times, or one counter for each second |

**A set with a random pick.** Removing from the middle of an array is slow, but removing the last item is instant. So swap the item with the last one first:

```cpp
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
```

**Values over time.** Times arrive in order, so each list is already sorted and you can binary search it:

```cpp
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
```

**Snapshots.** Copying the whole array for each snapshot is too slow. Save only what changed:

```cpp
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
```

**Prices that get corrected.** Two structures hold the same prices: one by time, one by value. When a price is corrected, change both:

```cpp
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
```

**Most common first.** Think of coins in piles. The first copy of each value goes on level 0, the second on level 1, and so on. The top level always holds the most common values:

```cpp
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
```

> [!WARNING]
> - `prices.erase(value)` on a `multiset` removes every copy. Use `erase(find(value))` to remove one.
> - Update all the structures or none. If one step can fail, do that step first.
> - Ask what should happen for a missing key, before you return a strange value.

> **They may ask**
>
> - "Times can arrive out of order." Use a `map` for each key and not a list. Adding is now O(log n).
> - "Delete everything older than a week." Use a deque and drop from the front, a little at every write. But keep the newest value before the cut-off, because it's still the right answer for the start of the week.
> - "Many threads use it." Start with one lock for the whole class. Then split the keys into groups, each with its own lock. The LLD guide has a chapter on this.

| Problem | Level | What it teaches |
| --- | --- | --- |
| ★ [380. Insert Delete GetRandom O(1)](https://leetcode.com/problems/insert-delete-getrandom-o1/) | Medium | Array plus map: swap with the last item |
| ★ [981. Time Based Key-Value Store](https://leetcode.com/problems/time-based-key-value-store/) | Medium | Latest value at or before a time |
| ★ [895. Maximum Frequency Stack](https://leetcode.com/problems/maximum-frequency-stack/) | Hard | One stack for each count |
| ★ [1146. Snapshot Array](https://leetcode.com/problems/snapshot-array/) | Medium | Save only what changed |
| [355. Design Twitter](https://leetcode.com/problems/design-twitter/) | Medium | Merge the latest posts of a few people |
| [341. Flatten Nested List Iterator](https://leetcode.com/problems/flatten-nested-list-iterator/) | Medium | An iterator that keeps a stack |
| [2034. Stock Price Fluctuation](https://leetcode.com/problems/stock-price-fluctuation/) | Medium | Prices that get corrected later |
| [1396. Design Underground System](https://leetcode.com/problems/design-underground-system/) | Medium | Two maps: open trips and totals |
| [362. Design Hit Counter](https://leetcode.com/problems/design-hit-counter/) (Premium) | Medium | Count per second, forget after five minutes |

### 4.18 Bits and maths

Short problems that suit a round with two questions.

| You want | Write |
| --- | --- |
| Is bit i set? | `x >> i & 1` |
| Remove the lowest set bit | `x & (x - 1)` |
| Keep only the lowest set bit | `x & -x` |
| Is it a power of two? | `x > 0 && (x & (x - 1)) == 0` |
| Count the set bits | `__builtin_popcount(x)`, or `popcount(unsigned(x))` in C++20 |
| Every subset of the bits in m, except the empty one | `for (int s = m; s; s = (s - 1) & m)` |
| The one number without a pair | XOR all of them |

**Powers** by squaring. Halve n at each step, so it takes O(log n):

```cpp
double power(double x, long long n) {                 // long long, so -INT_MIN is safe
    if (n < 0) { x = 1 / x; n = -n; }
    double result = 1;
    for (; n > 0; n /= 2, x *= x)
        if (n % 2) result *= x;
    return result;
}
```

**A fair result from an unfair range.** Two rolls of a seven-sided die give 49 equal results. Keep the first 40 and roll again for the rest:

```cpp
int rand10() {                                        // rand7() gives 1 to 7
    while (true) {
        int n = (rand7() - 1) * 7;                    // two steps, because the order of two
        n += rand7();                                 // calls in one line isn't fixed
        if (n <= 40) return (n - 1) % 10 + 1;         // 41 to 49: throw it away, try again
    }
}
```

**Picking fairly from a stream** comes up often: keep the first item, then replace it with the i-th item with a chance of 1 in i. Every item ends up equally likely, and you never need to know how many there are.

> [!WARNING]
> - `1 << 40` overflows, because 1 is an `int`. Write `1LL << 40`.

> **They may ask**
>
> - "How many calls does your rand10 need?" Each try takes two calls, and 40 of 49 tries work. That's 2 × 49 ÷ 40, so about 2.45 on average.

| Problem | Level | What it teaches |
| --- | --- | --- |
| ★ [50. Pow(x, n)](https://leetcode.com/problems/powx-n/) | Medium | Square and halve |
| [137. Single Number II](https://leetcode.com/problems/single-number-ii/) | Medium | Count each bit |
| [43. Multiply Strings](https://leetcode.com/problems/multiply-strings/) | Medium | Digit times digit lands in place i + j + 1 |
| [470. Implement Rand10() Using Rand7()](https://leetcode.com/problems/implement-rand10-using-rand7/) | Medium | Throw away and try again |
| [149. Max Points on a Line](https://leetcode.com/problems/max-points-on-a-line/) | Hard | Slopes as reduced fractions |

### 4.19 Dynamic programming

**Use it when** they ask for the number of ways, the best total or whether something is possible, and choices affect what comes later.

**The idea.** DP is a brute-force search that remembers its answers. Do it in this order and you'll never stare at an empty table:

1. Ask what the last decision is. Write the plain recursion.
2. The function's arguments are the state. Are there few enough to store?
3. Add a memory. This is already a full answer.
4. If they ask, turn it into loops, then keep only the rows you need.

**First, the four basic tables.** Learn these until you can write each one in five minutes.

**One line.** The best answer for each total, built from smaller totals:

```cpp
int fewestCoins(const vector<int>& coins, int amount) {
    vector<int> need(amount + 1, amount + 1);         // amount + 1 stands for "not possible"
    need[0] = 0;
    for (int total = 1; total <= amount; ++total)
        for (int coin : coins)
            if (coin <= total) need[total] = min(need[total], need[total - coin] + 1);
    return need[amount] > amount ? -1 : need[amount];
}
```

**Each item once.** Can some of the numbers add up to the target? Go down through the sums, so that an item can't be used twice:

```cpp
bool canReach(const vector<int>& a, int target) {
    vector<char> reach(target + 1);
    reach[0] = 1;
    for (int x : a)
        for (int sum = target; sum >= x; --sum)       // downwards, so x is used only once
            if (reach[sum - x]) reach[sum] = 1;
    return reach[target];
}
```

**Two strings.** The state is how much of each string you've used. One row is enough if you remember the corner:

```cpp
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
```

**A grid.** A square can only be as large as the smallest of its three neighbours, plus one:

```cpp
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
```

**Then six families that cover most of what's left.**

**1. Along a line.** For the longest rising subsequence, keep the smallest possible end for each length. A smaller end is always at least as good, and the list stays sorted, so you can binary search it:

```cpp
int longestRising(const vector<int>& a) {
    vector<int> tail;                                 // tail[i]: smallest end of a run of i + 1
    for (int x : a) {
        auto it = lower_bound(tail.begin(), tail.end(), x);
        if (it == tail.end()) tail.push_back(x);      // x makes the longest run longer
        else *it = x;                                 // same length, better end
    }
    return int(tail.size());
}
```

**2. Line plus search.** For jobs that can't overlap, sort by end time. The best profit with this job is its own profit plus the best that had finished when it starts:

```cpp
int bestProfit(vector<array<int, 3>> jobs) {          // end, start, profit
    sort(jobs.begin(), jobs.end());                   // by end time
    map<int, int> best{{0, 0}};                       // time -> best profit by then
    for (auto [end, start, profit] : jobs) {
        int total = prev(best.upper_bound(start))->second + profit;
        if (total > best.rbegin()->second) best[end] = total;     // keep only improvements
    }
    return best.rbegin()->second;
}
```

**3. A small state machine.** Name the situations you can be in at the end of each day, then write how you move between them:

```cpp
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
```

**With at most k trades** (Stock III and IV), keep these two numbers for each trade:

```cpp
int maxProfit(const vector<int>& prices, int trades) {            // at most this many
    vector<int> holding(trades + 1, INT_MIN / 2), sold(trades + 1);
    for (int price : prices)
        for (int t = 1; t <= trades; ++t) {
            holding[t] = max(holding[t], sold[t - 1] - price);    // buying starts trade t
            sold[t] = max(sold[t], holding[t] + price);
        }
    return sold[trades];
}
```

**4. Stretches.** When removing something changes its neighbours, choose what goes last and not first. The two sides are then independent:

```cpp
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
```

**5. Trees.** Return one answer for each choice at this node:

```cpp
pair<int, int> rob(Node* t) {                         // best without t, best with t
    if (!t) return {0, 0};
    auto [leftWithout, leftWith] = rob(t->left);
    auto [rightWithout, rightWith] = rob(t->right);
    return {max(leftWithout, leftWith) + max(rightWithout, rightWith),
            t->val + leftWithout + rightWithout};
}
```

**6. Sets.** With up to about 20 items, one number can hold the whole set, one bit for each item:

```cpp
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
```

> [!WARNING]
> - Loop order changes the meaning. Coins outside and amounts inside counts combinations. The other way round counts orderings.
> - Each item used once: go down through the capacities. Used many times: go up.
> - Don't start from `INT_MAX` and add to it. Use a large value that can't overflow.

> **They may ask**
>
> - "Show me which items you chose." Walk back through the table and see which choice gave each value.
> - "Use less memory." Most tables only need the row before.
> - "How do you know it's right?" Say what the state means in one sentence, then check the smallest case.

| Problem | Level | What it teaches |
| --- | --- | --- |
| ★ [322. Coin Change](https://leetcode.com/problems/coin-change/) | Medium | Fewest items for each total |
| ★ [139. Word Break](https://leetcode.com/problems/word-break/) | Medium | Can the first i letters be split? |
| ★ [416. Partition Equal Subset Sum](https://leetcode.com/problems/partition-equal-subset-sum/) | Medium | Each item used once |
| ★ [300. Longest Increasing Subsequence](https://leetcode.com/problems/longest-increasing-subsequence/) | Medium | Smallest end for each length |
| ★ [1143. Longest Common Subsequence](https://leetcode.com/problems/longest-common-subsequence/) | Medium | Answers for two prefixes |
| ★ [72. Edit Distance](https://leetcode.com/problems/edit-distance/) | Medium | Answers for two prefixes |
| ★ [221. Maximal Square](https://leetcode.com/problems/maximal-square/) | Medium | The smallest of three neighbours, plus one |
| ★ [1235. Maximum Profit in Job Scheduling](https://leetcode.com/problems/maximum-profit-in-job-scheduling/) | Hard | DP plus binary search |
| [198. House Robber](https://leetcode.com/problems/house-robber/) | Medium | Take this one or the last best |
| [91. Decode Ways](https://leetcode.com/problems/decode-ways/) | Medium | One digit or two |
| [518. Coin Change II](https://leetcode.com/problems/coin-change-ii/) | Medium | Loop order decides what you count |
| [309. Best Time to Buy and Sell Stock with Cooldown](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-with-cooldown/) | Medium | A small state machine |
| [188. Best Time to Buy and Sell Stock IV](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-iv/) | Hard | One pair of numbers for each trade |
| [337. House Robber III](https://leetcode.com/problems/house-robber-iii/) | Medium | Two answers for each node |
| [312. Burst Balloons](https://leetcode.com/problems/burst-balloons/) | Hard | Choose which one goes last |
| [1335. Minimum Difficulty of a Job Schedule](https://leetcode.com/problems/minimum-difficulty-of-a-job-schedule/) | Hard | Split a line into d parts |
| [354. Russian Doll Envelopes](https://leetcode.com/problems/russian-doll-envelopes/) | Hard | Equal widths from tall to short, then the longest rise |
| [847. Shortest Path Visiting All Nodes](https://leetcode.com/problems/shortest-path-visiting-all-nodes/) | Hard | A set of nodes as the state |
| [10. Regular Expression Matching](https://leetcode.com/problems/regular-expression-matching/) | Hard | Two strings, with a star to handle |

### 4.20 Rarely needed

Learn these last. You probably remember them from contests, and most interviewers don't expect them. Google sometimes does.

**A Fenwick tree** gives running totals when the values keep changing:

```cpp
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
```

**KMP** finds a word in a text without ever going back in the text. The table says how much of the word still matches after a mismatch:

```cpp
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
```

**A segment tree** does the same for the maximum or minimum, where a Fenwick tree doesn't help:

```cpp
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
```

**Jumping up a tree.** Store the ancestor 1, 2, 4, 8... steps above each node. Any distance is then a sum of a few jumps. For the common ancestor, lift the deeper node to the same level. If they aren't the same node now, go from the largest jump down, and lift both only when their ancestors differ. Their parent is the answer.

```cpp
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
```

**A set of ranges** that can grow and shrink. Google candidates have reported this one. The short way to remove a range: add it first, so that a single range covers it, and then cut it out.

```cpp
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
```

| Problem | Level | What it teaches |
| --- | --- | --- |
| [307. Range Sum Query - Mutable](https://leetcode.com/problems/range-sum-query-mutable/) | Medium | Fenwick tree |
| [315. Count of Smaller Numbers After Self](https://leetcode.com/problems/count-of-smaller-numbers-after-self/) | Hard | Fenwick tree over values, from the right |
| [715. Range Module](https://leetcode.com/problems/range-module/) | Hard | Ordered map of ranges that never touch |
| [28. Find the Index of the First Occurrence in a String](https://leetcode.com/problems/find-the-index-of-the-first-occurrence-in-a-string/) | Easy | KMP |

## 5. Follow-ups for senior candidates

At your level the first solution is expected. These questions decide whether you're hired as a senior engineer.

| They say | A good answer |
| --- | --- |
| "The data doesn't fit in memory" | Split it by a hash of the key into files that do fit, and solve each one. Or sort on disk and stream through it |
| "The data never stops" | Keep only what you need: a heap of size k, a window, or a count for each value. If a close answer is enough, use a sketch such as count-min |
| "Many threads will call this" | Say what is shared. Then one lock, a lock for each part of the keys, or a copy that readers can use freely |
| "Run it on 100 machines" | Split by key so each key lives in one place, solve locally, then merge the small results |
| "Use less memory" | Change the input in place, keep one row, or use bits. Say what you give up |
| "It's called a million times a second" | Work out the answers in advance, cache them, or update them as data changes |
| "How would you test this?" | Edge cases by hand, then random inputs compared with the brute-force version |

### Practise in ladders

A Google round often starts with something you know and then changes the rules twice. Take four rows on Friday of week 5, and then one a day in week 6. Solve the first, then change your own code for the next two.

| Start with | Then | Then |
| --- | --- | --- |
| Count the islands (200) | Land appears one cell at a time. *Union-find, 4.11* | Count the lakes inside one island. *Mark the island. Fill from the edge through every cell that isn't on it, other islands too. Each separate part that's left and has water is one lake* |
| Merge intervals (56) | They arrive one at a time. *Ordered map, 4.13* | Some are cancelled again. *Count +1 and -1 at the borders in a map, then sweep* |
| Order the courses (210) | How many terms do you need? *One round of the sort for each term* | Each course takes a different time. *Longest path: finish = longest wait + own time* |
| Shortest way in a grid | You may break k walls (1293). *The state is cell and walls left* | Return the way itself. *Store where each state came from* |
| The k most common (347) | The input never stops. *Counts in a map. Build the heap of k when somebody asks, or keep a set of (count, item) and move the item each time* | Only the last hour counts. *Counts for each minute, subtract the oldest* |
| LRU cache (146) | Items expire. *Store a time, check it on every read* | Many threads use it. *One lock, then many small caches* |
| Value at a time (981) | Times arrive out of order. *Ordered map for each key* | Forget everything older than a week. *Drop from the front of a deque, but keep the newest value before the cut-off* |
| The k-th largest (215) | It's a stream. *Heap of size k* | It's on 100 machines. *Each sends its own top k, then merge* |

**C++ details they like to check:** when iterators become invalid, why `unordered_map` can be slow, signed overflow, passing by `const&`, and what `sort` needs from a comparison (`<`, never `<=`). These are all on your C++ STL sheet.

## 6. Online tests

Many companies send you a test before you meet anyone. A computer marks it with hidden cases.

| Company | What candidates get |
| --- | --- |
| Amazon, SDE II | 90 minutes for two problems, then 20 minutes of design situations and a short survey about how you work. Some people now get one problem plus a broken project to repair with Amazon's own AI assistant: see section 4 of the AI guide. SDE III has a live 60-minute screen instead |
| Google | A questionnaire about how you work, with no code. Sometimes a coding test too |
| Goldman Sachs | HackerRank: two or three problems in 60 to 90 minutes |
| Walmart | HackerRank: about 90 minutes |
| D. E. Shaw | Two or three problems, plus multiple choice on aptitude, operating systems, databases and networks |
| Salesforce, ServiceNow | A coding test, sometimes with multiple choice |

Amazon describes its test on its own website. The rest is from 2026 candidate reports.

**How to score well:**

1. Read every problem first. Start with the one you know.
2. Look at the limits, and pick the speed you need from the table in section 2.
3. Stuck? Submit a slow solution that's right. You usually get marks for each case that passes.
4. Before you submit, try no items, one item, all equal, and the largest size.
5. Check for overflow. In C++, use `long long` for every sum and product.

Do it in one quiet sitting, with your camera ready. Don't open other tabs or an AI tool unless the rules allow it: these tests record what you do.

## 7. Aim at each company

In week 6, do four or five problems a day from Monday to Wednesday, for the company you'll meet first. Start with the ones that are new to you. (P) needs LeetCode Premium. **One month of it is worth the money before Meta and LinkedIn,** because many of their problems need it.

| Company | New to you, so do these first | Then these ★ again | Change this about how you work |
| --- | --- | --- | --- |
| Google | [715](https://leetcode.com/problems/range-module/), [2034](https://leetcode.com/problems/stock-price-fluctuation/), [354](https://leetcode.com/problems/russian-doll-envelopes/), [1101](https://leetcode.com/problems/the-earliest-moment-when-everyone-become-friends/) (P) | [200](https://leetcode.com/problems/number-of-islands/), [815](https://leetcode.com/problems/bus-routes/), [329](https://leetcode.com/problems/longest-increasing-path-in-a-matrix/), [778](https://leetcode.com/problems/swim-in-rising-water/), [2402](https://leetcode.com/problems/meeting-rooms-iii/), [729](https://leetcode.com/problems/my-calendar-i/), [1146](https://leetcode.com/problems/snapshot-array/), [1235](https://leetcode.com/problems/maximum-profit-in-job-scheduling/), [528](https://leetcode.com/problems/random-pick-with-weight/) | After each one, change a rule and solve it again. Use a plain editor and don't run the code |
| Amazon | [973](https://leetcode.com/problems/k-closest-points-to-origin/), [394](https://leetcode.com/problems/decode-string/), [273](https://leetcode.com/problems/integer-to-english-words/), [767](https://leetcode.com/problems/reorganize-string/), [253](https://leetcode.com/problems/meeting-rooms-ii/) (P) | [210](https://leetcode.com/problems/course-schedule-ii/), [347](https://leetcode.com/problems/top-k-frequent-elements/), [146](https://leetcode.com/problems/lru-cache/), [236](https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-tree/), [200](https://leetcode.com/problems/number-of-islands/), [994](https://leetcode.com/problems/rotting-oranges/), [139](https://leetcode.com/problems/word-break/), [863](https://leetcode.com/problems/all-nodes-distance-k-in-binary-tree/), [127](https://leetcode.com/problems/word-ladder/), [721](https://leetcode.com/problems/accounts-merge/), [380](https://leetcode.com/problems/insert-delete-getrandom-o1/), [399](https://leetcode.com/problems/evaluate-division/) | Finish in 30 minutes, because every interview also has leadership questions. Check for bad input aloud |
| Meta | [199](https://leetcode.com/problems/binary-tree-right-side-view/), [162](https://leetcode.com/problems/find-peak-element/), [1004](https://leetcode.com/problems/max-consecutive-ones-iii/), [71](https://leetcode.com/problems/simplify-path/), [129](https://leetcode.com/problems/sum-root-to-leaf-numbers/), [921](https://leetcode.com/problems/minimum-add-to-make-parentheses-valid/), [938](https://leetcode.com/problems/range-sum-of-bst/), [1091](https://leetcode.com/problems/shortest-path-in-binary-matrix/), [973](https://leetcode.com/problems/k-closest-points-to-origin/). Premium: [1762](https://leetcode.com/problems/buildings-with-an-ocean-view/), [314](https://leetcode.com/problems/binary-tree-vertical-order-traversal/), [408](https://leetcode.com/problems/valid-word-abbreviation/), [339](https://leetcode.com/problems/nested-list-weight-sum/), [270](https://leetcode.com/problems/closest-binary-search-tree-value/), [249](https://leetcode.com/problems/group-shifted-strings/), [1650](https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-tree-iii/) | [680](https://leetcode.com/problems/valid-palindrome-ii/), [1249](https://leetcode.com/problems/minimum-remove-to-make-valid-parentheses/), [227](https://leetcode.com/problems/basic-calculator-ii/), [146](https://leetcode.com/problems/lru-cache/), [76](https://leetcode.com/problems/minimum-window-substring/), [380](https://leetcode.com/problems/insert-delete-getrandom-o1/), [528](https://leetcode.com/problems/random-pick-with-weight/), [215](https://leetcode.com/problems/kth-largest-element-in-an-array/), [863](https://leetcode.com/problems/all-nodes-distance-k-in-binary-tree/), [50](https://leetcode.com/problems/powx-n/), [560](https://leetcode.com/problems/subarray-sum-equals-k/), [236](https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-tree/) | Two problems in 40 minutes. Agree your approach within five minutes. Trace by hand, because you can't run it |
| Uber | [973](https://leetcode.com/problems/k-closest-points-to-origin/), [1438](https://leetcode.com/problems/longest-continuous-subarray-with-absolute-diff-less-than-or-equal-to-limit/), [362](https://leetcode.com/problems/design-hit-counter/) (P), [269](https://leetcode.com/problems/alien-dictionary/) (P), [305](https://leetcode.com/problems/number-of-islands-ii/) (P), [1101](https://leetcode.com/problems/the-earliest-moment-when-everyone-become-friends/) (P) | [399](https://leetcode.com/problems/evaluate-division/), [49](https://leetcode.com/problems/group-anagrams/), [1368](https://leetcode.com/problems/minimum-cost-to-make-at-least-one-valid-path-in-a-grid/), [815](https://leetcode.com/problems/bus-routes/), [787](https://leetcode.com/problems/cheapest-flights-within-k-stops/), [994](https://leetcode.com/problems/rotting-oranges/), [239](https://leetcode.com/problems/sliding-window-maximum/), [729](https://leetcode.com/problems/my-calendar-i/), [295](https://leetcode.com/problems/find-median-from-data-stream/) | Answer the streaming and "tens of millions" versions |
| LinkedIn | [65](https://leetcode.com/problems/valid-number/), [1004](https://leetcode.com/problems/max-consecutive-ones-iii/), [752](https://leetcode.com/problems/open-the-lock/), [103](https://leetcode.com/problems/binary-tree-zigzag-level-order-traversal/). Premium: [364](https://leetcode.com/problems/nested-list-weight-sum-ii/), [272](https://leetcode.com/problems/closest-binary-search-tree-value-ii/), [716](https://leetcode.com/problems/max-stack/), [1197](https://leetcode.com/problems/minimum-knight-moves/), [253](https://leetcode.com/problems/meeting-rooms-ii/) | [146](https://leetcode.com/problems/lru-cache/), [56](https://leetcode.com/problems/merge-intervals/), [297](https://leetcode.com/problems/serialize-and-deserialize-binary-tree/), [236](https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-tree/), [49](https://leetcode.com/problems/group-anagrams/), [215](https://leetcode.com/problems/kth-largest-element-in-an-array/), [210](https://leetcode.com/problems/course-schedule-ii/), [127](https://leetcode.com/problems/word-ladder/) | They repeat questions more than others. Explain two approaches before you choose one |
| Atlassian | [432](https://leetcode.com/problems/all-oone-data-structure/), [208](https://leetcode.com/problems/implement-trie-prefix-tree/), [68](https://leetcode.com/problems/text-justification/), [355](https://leetcode.com/problems/design-twitter/), [362](https://leetcode.com/problems/design-hit-counter/) (P) | [981](https://leetcode.com/problems/time-based-key-value-store/), [380](https://leetcode.com/problems/insert-delete-getrandom-o1/), [200](https://leetcode.com/problems/number-of-islands/), [56](https://leetcode.com/problems/merge-intervals/), [347](https://leetcode.com/problems/top-k-frequent-elements/) | Build small things and extend them: a rate limiter, a snake game. Test after each change |
| Oracle, Walmart, Adobe, Goldman Sachs | [767](https://leetcode.com/problems/reorganize-string/) | [300](https://leetcode.com/problems/longest-increasing-subsequence/), [23](https://leetcode.com/problems/merge-k-sorted-lists/), [146](https://leetcode.com/problems/lru-cache/), [49](https://leetcode.com/problems/group-anagrams/), [56](https://leetcode.com/problems/merge-intervals/), [42](https://leetcode.com/problems/trapping-rain-water/), [322](https://leetcode.com/problems/coin-change/), [994](https://leetcode.com/problems/rotting-oranges/), [4](https://leetcode.com/problems/median-of-two-sorted-arrays/) | Know why each one works, and the Java or C++ behind it |

These sets follow what candidates described in public in 2025 and 2026. Most of the new ones for Meta and LinkedIn were reported two to five times. They're practice, not a prediction. (Try 1004 in a circle too, and 146 with items that expire.)

## 8. The last week

- Stop learning new topics three days before.
- Read your log of mistakes and the two cheat sheets. The whole list for the last days is in `0-start-here`, section 10.
- Do one easy problem you know on the morning of the interview, to warm up your hands and voice.
- Have paper, water and a quiet room. Check the shared editor link the day before.

**You're ready when:**

- You solve a new medium problem in 25 minutes, talking all the way, four times out of five.
- You can name the pattern within five minutes for eight out of ten problems you've never seen.
- You find your own bugs by tracing, before you run anything.
- You can answer two follow-ups without starting again.
- You've done at least five mock interviews with another person.

**Good resources:** the [Competitive Programmer's Handbook](https://cses.fi/book/book.pdf) (free), the [NeetCode](https://neetcode.io/practice) problem lists, and the [Tech Interview Handbook](https://www.techinterviewhandbook.org/software-engineering-interview-guide/).
