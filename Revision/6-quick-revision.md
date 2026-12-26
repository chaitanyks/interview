# Quick revision

> Every area in one document, for frequent revision. Short lines, the words interviewers use, and the topics that your guides left out. Those are marked *(new)*.

### How to use this document

Cover the right side of a table, answer aloud, then look. Mark what you got wrong, and start there next time. **Every day,** add one block of code from part 16. **The evening before a round:** your company in `company-guide`, the cheat sheet, and part 1. **That morning:** part 1, one easy problem and one story, aloud. To learn something new, use the guides.

| Day | Parts to repeat | Minutes | 1 | 2 | 3 | 4 | 5 | 6 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Mon | 3 DSA | 20 | [ ] | [ ] | [ ] | [ ] | [ ] | [ ] |
| Tue | 6 System design | 20 | [ ] | [ ] | [ ] | [ ] | [ ] | [ ] |
| Wed | 4 Low-level design, 5 Java and Spring | 20 | [ ] | [ ] | [ ] | [ ] | [ ] | [ ] |
| Thu | 7 Computer science basics, 8 AI | 20 | [ ] | [ ] | [ ] | [ ] | [ ] | [ ] |
| Fri | 9 Behavioural, 10 Practical rounds | 15 | [ ] | [ ] | [ ] | [ ] | [ ] | [ ] |
| Sat | 1 and 2, then one of 11, 12, 13 and 17 | 20 | [ ] | [ ] | [ ] | [ ] | [ ] | [ ] |

**Contents**

- [1. The ten-minute page](#1-the-ten-minute-page)
- [2. In the room](#2-in-the-room)
- [3. DSA](#3-dsa)
- [4. Low-level design](#4-low-level-design)
- [5. Java, Spring and Hibernate](#5-java-spring-and-hibernate)
- [6. System design](#6-system-design)
- [7. Computer science basics](#7-computer-science-basics)
- [8. AI](#8-ai)
- [9. Behavioural](#9-behavioural)
- [10. Practical rounds](#10-practical-rounds)
- [11. Frontend: JavaScript, TypeScript and React (new)](#11-frontend-javascript-typescript-and-react-new)
- [12. C# and .NET (new)](#12-c-and-net-new)
- [13. Testing and delivery (new)](#13-testing-and-delivery-new)
- [14. Companies, the last week and the day](#14-companies-the-last-week-and-the-day)
- [15. What was missing, and where it is now](#15-what-was-missing-and-where-it-is-now)
- [16. Code to write from memory](#16-code-to-write-from-memory)
- [17. Tools for every day (new)](#17-tools-for-every-day-new)

## 1. The ten-minute page

Read this before every interview.

| Round | Remember |
| --- | --- |
| Every round | Ask, agree, then start. Say what you're doing and why. Test before you say "done" |
| Coding | How big? Negative, repeated or empty input? Name the pattern, give time and space, get a yes, then type. Trace one example by hand. Expect four follow-ups: too big for memory, a stream, many threads, many machines |
| Low-level design | In a one-hour round: scope by minute 5, interfaces by 18, one flow that works by 35. An interface only where a rule will change. Name the race. Never call another service while you hold a lock. Money in whole cents, a clock you pass in, a key for repeated requests |
| System design | A round of 45 minutes leaves you 35: scope by minute 4, numbers by 7, a complete simple design by 20, then one hard part in depth. Every box has a reason and a number. Without being asked: what fails, who notices, how you release it, what it costs |
| AI | "How will I measure it?" comes before "How will I build it?" Rules first, then one prompt, then search, then tools, then an agent. The model suggests and your code decides. Permissions live in code, never in the prompt |
| Behavioural | Situation 20 seconds, task 10, action 80, result 20, lesson 10. Say "I" for your own part, give a number, and tell an honest lesson. Then stop |
| Your project | Ready in 20 seconds, 10 minutes and 45 minutes. Your numbers. What you chose, what it cost, what you'd change |
| When you're stuck | "Let me step back. I know this part, and the hard part is that. I could try A, which is simple but slower, or B. I'd start with A. Does that sound right?" |

**Numbers to have ready**

| What | Number | What | Number |
| --- | --- | --- | --- |
| Seconds in a day | About 100,000 | One app server | 1,000 to 10,000 requests/s |
| Peak | 3 × the average | One database server, simple reads | 10,000 to 50,000/s |
| Read from memory | 100 ns | The same server, writes | 1,000 to 10,000/s |
| Random read, SSD | About 0.1 ms | One Redis server | About 100,000/s |
| Round trip in a data centre | 0.5 ms | 99.9% up | 43 minutes down a month |
| Europe to New York, to California and back | 80 ms, 150 ms | 99.99% up | 4 minutes down a month |

**Twelve mistakes that cost offers**

| In coding and design | In every round |
| --- | --- |
| Typing before the approach is agreed | Silent for more than a minute |
| "It works", without a test | Ignoring a hint |
| Naming a pattern or a product, but not the problem it solves | Pretending to know. Say how you'd find out |
| Numbers that change nothing | "We did..." for a whole story |
| A cache with no plan for old data, or a queue with no plan for repeats | A story without a number or a lesson |
| Never saying what happens when something fails | No questions at the end |

## 2. In the room

### What to do, and what to say

| It happens | Do this | You can say |
| --- | --- | --- |
| You hear the question | Say it back in your own words. Write the example down | "Let me check that I understood..." |
| You didn't understand it *(new)* | Ask at once. Nobody minds | "Could you say that again? I want to get it right." |
| You need time *(new)* | Ask for it, then really think | "May I think about this for a minute?" |
| You've seen it before | Tell them. They'll respect it, and they often notice anyway | "I've met something like this. Shall I go on, or would you like another one?" |
| You see no pattern | Do a tiny case by hand. Would sorting help? What do you work out twice? | "The slow way is this. It costs O(n²). Let me see what it repeats." |
| You get a hint | Take it, and say how it changes your plan | "Good point. Then I can drop the second loop." |
| You find your own bug | Stay calm and name it | "This breaks for one item. The condition should be <=." |
| You said something wrong | Correct it at once | "I said O(n) earlier. With the sort it's O(n log n)." |
| You don't know a tool | Say so, then reason | "I haven't used it in production. From how it works, I'd expect fast writes and slower scans." |
| They disagree | Ask what worries them, then compare on one measure | "If the worry is cost, B is better. If it's speed, I'd still choose A." |
| They interrupt *(new)* | Stop, listen, answer, then go on. It's often a hint | "Yes. Let me answer that first." |
| They ask for something confidential *(new)* | Give the idea and a rough size, and no names | "I can't share that, but the idea was this." |
| They say nothing | Check the direction | "Shall I go deeper here, or move on?" |
| Time runs out | Say what's left | "I'd finish this loop, then test empty input and one item." |
| You finish early *(new)* | Test more, then offer the next step | "Shall I make it safe for many threads?" |
| The call drops, or nobody comes *(new)* | Join again. After ten minutes, write to the recruiter | "The line dropped. I was at the second loop." |
| A round went badly | Leave it behind. The next interviewer starts fresh |   |

### Watch the clock

| If this is true | Then |
| --- | --- |
| Coding: minute 10, and no plan | Say the slow way, give its cost, and ask if they'd like you to start there |
| Coding: minute 25, and no code that works | Finish the main case. Say aloud what you leave out |
| Low-level design: minute 12, still listing classes | Write the interfaces now |
| System design: minute 8, still on numbers | Stop. Use the largest one and draw |
| Behavioural: you've talked for three minutes | Give the result and stop |

### Before you join

- **Online:** test the link, camera, sound and editor the day before. Close every other window. Practise in a plain editor without autocomplete.
- **In person:** bring your ID and water. On a whiteboard, start at the top left, write small, and leave a line free between lines of code.
- **Always:** paper for sketches, and two questions to ask them.

### The level you sound like

| Level | Your story | Your design |
| --- | --- | --- |
| Mid | "I built what was planned, and built it well" | Correct boxes |
| **Senior** | "I found the real problem, compared options, made the call and owned the result" | Every box has a reason, a cost and a failure plan |
| Staff | "I changed how several teams work, and it lasted" | What the company should build, and what it shouldn't |

## 3. DSA

### The 45 minutes

| Minute | Step | What you do |
| --- | --- | --- |
| 0 to 5 | Understand | Say it back. Ask about size, sign, repeats, order, "no answer" |
| 5 to 8 | Slow way | Say it and its cost. Don't code it |
| 8 to 15 | Plan | Find the pattern, give time and space, get a yes |
| 15 to 33 | Code | Clear names, small functions, talk as you go |
| 33 to 40 | Test | One example by hand, then the edge cases |
| 40 to 45 | Improve | Costs, and what you'd change for ten times the data |

With a hello and your own questions, a round of 45 minutes leaves you about 35: the idea by minute 10, the code by 25, tests until 30. Two questions in one round? Halve every step.

### From the clue to the pattern

| When you see | Use | Time |
| --- | --- | --- |
| A pair with a given sum | Hash map. If sorted, two pointers | O(n) |
| Three numbers with a sum | Sort, fix one, two pointers | O(n²) |
| Longest or shortest stretch (**subarray**, **substring**) with a rule | Sliding window | O(n) |
| Exactly k kinds | At most k, minus at most k - 1 | O(n) |
| Stretch with sum k, negatives allowed | Prefix sums in a map | O(n) |
| Shortest stretch with sum at least k, negatives allowed *(new)* | Prefix sums and a rising deque ([862](https://leetcode.com/problems/shortest-subarray-with-sum-at-least-k/)) | O(n) |
| Largest sum in one stretch | Carry on, or start again (Kadane) | O(n) |
| Many range updates, one read | Difference array | O(n) |
| Values 1 to n, no extra memory | The array is its own map | O(n) |
| First value that works, or sorted data | Binary search | O(log n) |
| "Smallest x that is enough" | Binary search over the answer | O(n log x) |
| Top k, k-th, merge k lists | Heap of size k. One k-th: quickselect | O(n log k) |
| Running median | Two heaps | O(log n) each |
| Next bigger, histogram | Monotonic stack | O(n) |
| Maximum of every window | Monotonic deque | O(n) |
| Window where maximum - minimum is limited *(new)* | Two deques, one for each ([1438](https://leetcode.com/problems/longest-continuous-subarray-with-absolute-diff-less-than-or-equal-to-limit/)) | O(n) |
| Bookings, overlaps, rooms | Merge: sort by start. Rooms: sweep +1 and -1. As many as possible: sort by end | O(n log n) |
| Fewest steps, each costs the same | BFS. Many starts: push them all | O(V + E) |
| Steps cost 0 or 1 | BFS with a deque | O(V + E) |
| Cheapest way, no negative cost | Dijkstra | O(E log V) |
| The worst step on the way, as small as possible | Dijkstra with the maximum and not the sum. The first cell counts too ([778](https://leetcode.com/problems/swim-in-rising-water/)) | O(E log V) |
| Negative cost, or at most k stops | Bellman-Ford. Still better in round n: a negative cycle | O(V × E) |
| Every pair, up to about 400 nodes | Floyd-Warshall | O(V³) |
| This before that | Topological sort | O(V + E) |
| Same group? Links only added | Union-find | About O(1) |
| Connect everything as cheaply as possible *(new)* | Minimum spanning tree: Kruskal | O(E log E) |
| A link that nothing can replace | Bridges | O(V + E) |
| Two teams, no fights inside a team *(new)* | Two colours (bipartite) | O(V + E) |
| Use every ticket once *(new)* | Euler path ([332](https://leetcode.com/problems/reconstruct-itinerary/)) | O(E log E) |
| Every combination, tiny input | Backtracking | O(2ⁿ) or O(n!) |
| About 40 items, any subset *(new)* | Meet in the middle: two halves of 20 | O(2ⁿᐟ²) × n |
| How many ways, or the best total | Dynamic programming | States × choices |
| Two players, both play well *(new)* | Win if a move leaves a losing state. With points: the best lead | States × moves |
| Words that start the same | Trie | O(length) |
| A word in a long text | KMP, or a rolling hash *(new)* | O(n + m) |
| Range sums while values change | Fenwick tree. For min or max: segment tree | O(log n) |
| Get, put and drop the oldest in O(1) | Map plus linked list | O(1) |
| Loop or middle of a list | Slow and fast pointer | O(n) |
| The one without a partner | XOR | O(n) |

### The size tells you the speed

| n up to 10 | 20 | 40 | 400 | 5,000 | 1 million | 100 million |
| --- | --- | --- | --- | --- | --- | --- |
| O(n!) | O(2ⁿ) | O(2ⁿᐟ²) | O(n³) | O(n²) | O(n log n) | O(n) |

### Dynamic programming on one table

| Family | What you store | How you fill it |
| --- | --- | --- |
| Take it or skip it | Best with the first i items | The better of the two |
| Knapsack | Best for each capacity | Each item once: go down. Again and again: go up |
| Number of ways | Ways for each total | Coins outside: combinations. Amounts outside: orderings |
| Two strings | Answer for two beginnings | Longest common: same letter, diagonal + 1. If not, the better side. Edit distance: same letter, diagonal. If not, 1 + the best of three |
| Rising subsequence | Smallest end for each length | `lower_bound`, then replace. Boxes that fit into each other: sort by width, equal widths from tall to short ([354](https://leetcode.com/problems/russian-doll-envelopes/)) |
| Grid | Best way to each cell | From above and from the left |
| Jobs that can't overlap | Best profit by each end time | Sort by end, binary search the start |
| Days with states | One value for holding, sold, free. At most k trades: these values for each k ([188](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-iv/)) | Write how you move between them |
| Stretches | Best for each [l, r] | Short ones first. Choose what goes last |
| Trees | Two answers for each node | With the node, and without it |
| Small sets | Best for each bitmask | Add one item at a time |
| Digits of a number *(new)* | Place, "still equal to the limit?", and what you count | One digit at a time ([233](https://leetcode.com/problems/number-of-digit-one/), [902](https://leetcode.com/problems/numbers-at-most-n-given-digit-set/)) |

Say four things aloud: the state in one sentence, the choices, the smallest case, and the order.

### Classics, one line each

| Task | The trick | Practise |
| --- | --- | --- |
| All paths, islands, separate parts | DFS: mark the place, then visit its neighbours. Very deep? Use your own stack | [200](https://leetcode.com/problems/number-of-islands/) |
| Subsets, permutations, queens, sudoku | Choose, go deeper, undo. Refuse a bad choice early | [46](https://leetcode.com/problems/permutations/), [51](https://leetcode.com/problems/n-queens/) |
| Palindromes | Grow from every middle, odd and even: O(n²). Manacher does it in O(n), and naming it is enough | [5](https://leetcode.com/problems/longest-palindromic-substring/) |
| Bits | `x & (x - 1)` drops the lowest 1. Write `(x & 1) == 0` with brackets, because `==` goes first | [338](https://leetcode.com/problems/counting-bits/) |
| Turn a picture | Swap across the diagonal, then reverse each row | [48](https://leetcode.com/problems/rotate-image/) |
| Rows and columns both sorted *(new)* | Start at the top right. Each step drops a row or a column: O(m + n) | [240](https://leetcode.com/problems/search-a-2d-matrix-ii/) |
| Next permutation | From the right, find the first number smaller than its right neighbour. Swap it with the smallest larger one behind it, then reverse everything behind it | [31](https://leetcode.com/problems/next-permutation/) |
| Calculator | A stack of parts to add. Finish × and ÷ at once. A bracket is the same task again | [224](https://leetcode.com/problems/basic-calculator/), [227](https://leetcode.com/problems/basic-calculator-ii/) |
| Word ladder | BFS over words that differ in one letter. From both ends it's faster | [127](https://leetcode.com/problems/word-ladder/) |
| Save a tree as text | The node, then left, then right, with a mark for "nothing" | [297](https://leetcode.com/problems/serialize-and-deserialize-binary-tree/) |
| Drop the least used (LFU) | One list for each use count, and the lowest count. Throw away a list once it's empty | [460](https://leetcode.com/problems/lfu-cache/) |
| Write an iterator *(new)* | Keep the next item ready, so asking `hasNext` twice changes nothing. Nested: a stack. Several in turn: a queue | [284](https://leetcode.com/problems/peeking-iterator/), [341](https://leetcode.com/problems/flatten-nested-list-iterator/) |
| Points on a line | The slope as a reduced fraction, never a `double` | [149](https://leetcode.com/problems/max-points-on-a-line/) |
| Is greedy right? | Put your choice into any best answer. If it never gets worse, it's right. Found a counterexample? Use DP | [435](https://leetcode.com/problems/non-overlapping-intervals/) |
| Cost of a recursion *(new)* | Two halves and a walk: O(n log n). One half and a walk: O(n). One half: O(log n). Two calls with n - 1: O(2ⁿ). Memory: how deep it goes | [912](https://leetcode.com/problems/sort-an-array/) |

### Details that break good solutions

These are two separate lists. Read each one from top to bottom.

| Always test | In C++ |
| --- | --- |
| Nothing, one item, two items | `v.size() - 1` is huge when `v` is empty |
| All equal, sorted, reversed | `lo + (hi - lo) / 2`, because `lo + hi` can overflow |
| Zero, negatives, sums beyond `int` | `accumulate(..., 0)` adds in `int`. Use `0LL` |
| No answer, or several | `m[key]` adds the key. Use `find` to look |
| Trees: no root, or one long chain | `ms.erase(x)` removes every copy. Use `erase(find(x))` |
| Graphs: separate parts, loops, two links between the same nodes | Comparisons use `<`, never `<=` |
| Intervals: do [1, 3] and [3, 5] touch or overlap? Ask | `priority_queue` has the largest on top. `greater<>` turns it round |
| BFS: mark a node when you push it. Dijkstra, Prim, 0-1 BFS: when you pop it | `push_back` can break pointers and iterators into a vector |
| Dijkstra with a negative cost is wrong | `substr` and `s = s + c` copy the text each time |
| "Multiple of k" with negative numbers | `-1 % 5` is -1. Use `((x % k) + k) % k` |

### Follow-ups

| They say | You answer |
| --- | --- |
| It doesn't fit in memory | Split by a hash of the key, or sort on disk and stream (external sort) |
| The data never stops | Keep what you need: a heap of size k, a window, counts, or a sketch |
| Many threads call it | What is shared? One lock, then a lock for each part of the keys |
| A hundred machines | Split by key, solve locally, merge small results |
| Use less memory | Change the input, keep one row, use bits |
| A million calls a second | Work it out in advance, cache it, or update it as data changes |
| How would you test it? | Edge cases, then random input against the slow version |

### C++ questions (new)

If you code in C++, they may ask how it works. Nvidia and D. E. Shaw are the most likely to.

| They ask | Short answer |
| --- | --- |
| `unique_ptr`, `shared_ptr`, `weak_ptr`? | One owner. Several, with a counter. A look without owning, which breaks circles |
| What is RAII? | The object that takes something also gives it back, in its destructor. So nothing leaks after an exception |
| Copy or move? | A move takes over the inside of an object you no longer need. `std::move` only gives permission |
| Why a virtual destructor? | Deleting a child through a pointer to its parent must run the child's destructor too |
| By value or `const&`? | Large things by `const&`. Small ones, and those you keep, by value |
| How does a `vector` grow? | It takes more room, often twice as much, and moves everything (or copies, if the move isn't `noexcept`). O(1) **amortised**: one call may be slow, but on average they're fast. Old pointers break. It never shrinks by itself |
| `map` or `unordered_map`? | A tree: sorted, O(log n). A hash table: O(1) on average, O(n) at worst |
| Undefined behaviour? | The language promises nothing: signed overflow, reading past the end, a reference to something that's gone |
| `[&]` or `[=]` in a lambda? | By reference or as a copy. Never keep `[&]` longer than the variables live |
| Locks? | `std::lock_guard` for one, `std::scoped_lock` for two at once, `condition_variable` with a `unique_lock` and a condition |
| `std::atomic`? | One safe step on one value. Two values together need a lock |
| How does `virtual` work? | Each object points to a table with its class's functions. The call looks up the function there |
| Rule of zero, rule of five? | Use members that clean up after themselves, and write none of the five. If you write a destructor, a copy or a move, think about all five |
| Slicing? | Copying a child into a parent by value cuts off the child's part. Pass a reference |

### Topics the DSA guide leaves out (new)

The code for the most useful ones is in part 16.

| Topic | What to know | Practise |
| --- | --- | --- |
| Sorting algorithms | Merge sort: O(n log n), stable, needs O(n) space, good for lists and disks. Quicksort: in place, O(n²) if the pivot is bad, so choose it at random, and put equal values in a group of their own. Heapsort: in place, not stable. Counting sort: O(n + range) for small whole numbers. Radix sort: counting sort for each digit | [912](https://leetcode.com/problems/sort-an-array/), [75](https://leetcode.com/problems/sort-colors/) |
| Pairs in the wrong order (**inversions**) | Count them while you merge: when a right item goes first, every item left in the left half is larger. [493](https://leetcode.com/problems/reverse-pairs/) compares with twice the value, so count in a loop of its own before you merge | [315](https://leetcode.com/problems/count-of-smaller-numbers-after-self/), [493](https://leetcode.com/problems/reverse-pairs/) |
| Cycle in a directed graph | Three colours: new, on the current path, finished. A link to "on the path" is a cycle. A plain "visited" mark isn't enough | [207](https://leetcode.com/problems/course-schedule/) |
| Minimum spanning tree | Kruskal: sort the links, join with union-find. Prim: grow from one node, with a heap. If nearly every pair is linked, the simple O(V²) version wins | [1584](https://leetcode.com/problems/min-cost-to-connect-all-points/) |
| Strongly connected groups | Groups where everyone can reach everyone. Tarjan needs one walk, Kosaraju two. Say the idea; you'll rarely write it | [1192](https://leetcode.com/problems/critical-connections-in-a-network/), a close relative |
| Your own hash map | Buckets with lists, a hash, and twice the buckets when it's 75% full. O(1) on average, O(n) if everything collides | [706](https://leetcode.com/problems/design-hashmap/) |
| Fair choices | Shuffle (**Fisher-Yates**): swap each place with a random one at or before it. From a stream (**reservoir sampling**): keep item i with a chance of k in i | [384](https://leetcode.com/problems/shuffle-an-array/), [382](https://leetcode.com/problems/linked-list-random-node/) |
| Numbers | gcd by remainders. Primes with a sieve in O(n log log n). Powers by squaring. "Modulo 1,000,000,007": reduce after every step, and use `long long` | [204](https://leetcode.com/problems/count-primes/), [50](https://leetcode.com/problems/powx-n/) |
| Rolling hash (**Rabin-Karp**) | Slide a window and update its hash in O(1). Compare the text when hashes match, because two texts can share one | [187](https://leetcode.com/problems/repeated-dna-sequences/), [1044](https://leetcode.com/problems/longest-duplicate-substring/) |
| Text to string and back | Put the length first: `5#hello`. Then any letter may appear in the text | [271](https://leetcode.com/problems/encode-and-decode-strings/) (P) |
| Games | Without points: a state wins if one move leads to a losing one. With points: my best lead = what I take - the other's best lead after it. Remember each state | [877](https://leetcode.com/problems/stone-game/), [486](https://leetcode.com/problems/predict-the-winner/) |
| Range minimum, no changes | Sparse table: store answers for lengths 1, 2, 4, 8. Two of them cover any range | [239](https://leetcode.com/problems/sliding-window-maximum/), as an exercise |

**Reported in 2026, with the idea**

| Problem | The idea | Where |
| --- | --- | --- |
| [432](https://leetcode.com/problems/all-oone-data-structure/) All O(1) data structure | A linked list of counts, each with its set of keys, and a map from each key to its place in that list | Atlassian, senior |
| [1438](https://leetcode.com/problems/longest-continuous-subarray-with-absolute-diff-less-than-or-equal-to-limit/) Longest stretch, limited difference | Two deques: one for the maximum, one for the minimum | Uber, 5a |
| [1101](https://leetcode.com/problems/the-earliest-moment-when-everyone-become-friends/) (P) When does everyone know everyone? | Sort by time, union-find, stop when one group is left | Uber, 5a |
| [1642](https://leetcode.com/problems/furthest-building-you-can-reach/) Furthest building | Use a ladder for each climb. When they run out, pay with bricks for the smallest climb so far (min-heap) | Salesforce |

These come from single candidate reports, so treat them as practice and not as a prediction.

## 4. Low-level design

### The 45 minutes

| Minute | Step | What you do |
| --- | --- | --- |
| 0 to 5 | Scope | Two or three flows. What do we leave out? How many threads? Memory or a database? |
| 5 to 10 | Model | Records for values, classes for things with an id, enums for states. Who protects each rule? |
| 10 to 18 | Interfaces | The service methods, and an interface for each rule that will change |
| 18 to 38 | Code | One flow from start to finish, then the next |
| 38 to 45 | Stress it | Two threads at once, a failure, a repeated request, one new requirement |

This is the working time of a one-hour round. A round of 45 minutes leaves you about 35: scope 3, model and interfaces 9, code 18, stress test 5.

**If they want a class diagram** *(new)***:** a box with name, fields and methods. A plain line means "knows", a filled diamond "owns", an empty triangle "is a kind of".

### Principles, with the words they use

| Word | In one line | Warning sign |
| --- | --- | --- |
| Single responsibility | One reason to change | You need "and" to describe the class |
| Open/closed | A new type is a new class | A `switch` that grows every month |
| Liskov substitution | A child works wherever its parent does | A method that throws "not supported" |
| Interface segregation | Small interfaces | Empty methods |
| Dependency inversion | Pass in what you need, behind an interface | `new MySqlRepo()` inside a service |
| Composition over inheritance *(new)* | Give a class parts. Don't make it a child | Deep class trees |
| DRY *(new)* | Each rule lives in one place | The same check in three services. But don't join code that only looks alike |
| KISS and YAGNI *(new)* | Build the simplest thing you need today | An interface with one class, and no second in sight |
| High cohesion, low coupling *(new)* | What changes together lives together. Few links between classes | One change touches ten files |
| Law of Demeter *(new)* | Talk to your direct neighbours only | `order.customer().address().city()` |
| Tell, don't ask *(new)* | Call a method on whoever has the data | You read a state, decide outside, and write it back |
| Immutable | A value that never changes is safe to share | A setter on an amount or a date |
| Entity, value object, aggregate *(new)* | It has an id. It's only its values. It's a group you save together through one main object | An order line changed without its order |

### Patterns: name the problem first

| The problem | Pattern | Seen in |
| --- | --- | --- |
| Several ways to do one thing | Strategy | Pricing |
| What you can do depends on the status | State, or a table of allowed moves | Orders, elevator |
| Undo, queue, log or repeat an action | Command | Editor, scheduler |
| Try checks in order | Chain of responsibility | Validation, approvals |
| Optional extras in any mix | Decorator | Retry, timing |
| Someone else's interface doesn't fit | Adapter | Payment providers |
| One thing and a group behave the same | Composite | Files and folders |
| Many optional values | Builder | Requests |
| Others want to know when it changes | Observer | Notifications |
| Choose which class to create | Factory | Channels, vehicles |
| Fixed steps, different details | Template method. Often better: strategy | Exporters |
| Exactly one instance | Singleton. Better: create one and pass it in | Settings |
| One simple door to a complicated part *(new)* | Facade | Booking service |
| Same interface, but check, cache or wait first *(new)* | Proxy | Access control, `@Transactional` |
| Storage behind an interface *(new)* | Repository | A map today, a database later |
| Rules joined with and, or, not *(new)* | Specification. In Java: `Predicate` | Filters |
| New operations on a fixed set of types *(new)* | Visitor. In Java 21: `switch` over a sealed type | Export, tax |
| Many objects that all talk to each other *(new)* | Mediator: they only talk to it | Chat room |
| Save a state and return to it *(new)* | Memento | Save points |
| Walk through without showing the inside *(new)* | Iterator | Paging |
| Parts that must match each other *(new)* | Abstract factory | Light and dark theme |
| Copy an object that's hard to build *(new)* | Prototype | Templates |
| Thousands of equal small objects *(new)* | Flyweight: share them | Map icons, letters |

### Threads: name the race

| Race | In one process | Across servers |
| --- | --- | --- |
| Check, then act | Both steps under one lock, or `putIfAbsent` | Unique key, or an update with a condition |
| Read, change, write | `AtomicLong`, `map.merge` | Version column, or `n = n + 1` in SQL |
| Two locks | Always lock in the same order | Lock the rows in id order |
| Wait for something | `BlockingQueue` with a limit | A message queue |
| Many readers, rare changes | `volatile` and a new copy | A cache with a version |
| Only one may run | One thread | A lease that ends, with a fencing token |

| You need | Use | Remember |
| --- | --- | --- |
| One thread at a time | `synchronized`, `ReentrantLock` | `tryLock` can give up. Unlock in `finally`, but only if you got the lock |
| Many readers, few writers *(new)* | `ReentrantReadWriteLock` | Only pays off when reads take long. `StampedLock` reads first and checks afterwards |
| At most n at a time | `Semaphore` | Release in `finally` |
| Wait until n jobs are done *(new)* | `CountDownLatch` | It works once |
| Threads that wait for each other, again and again *(new)* | `CyclicBarrier` | `Phaser` if their number changes |
| A busy counter *(new)* | `LongAdder` | Faster than `AtomicLong` with many threads |
| A map | `ConcurrentHashMap` | `merge` and `compute`. Never `get`, then `put` |
| A value for each thread *(new)* | `ThreadLocal` | Remove it, or the pool carries it into the next request |
| A calculation in parts *(new)* | `ForkJoinPool` | Free threads steal work from busy ones |
| Thousands of tasks that wait | Virtual threads (Java 21) | One for each task. Don't pool them |

**Words to know** *(new)*

| Word | Meaning |
| --- | --- |
| Deadlock | Each holds what the other needs. Break the circle: one order for all locks, or `tryLock` with a time limit |
| Livelock | Both keep giving way and nobody gets on. Wait a random time |
| Starvation | Someone never gets a turn. Use a fair lock or a queue |
| Happens-before | A promise that one thread sees what another wrote. You get it from unlock and lock, a `volatile` write and read, `start`, and `join` |
| Double-checked locking | Needs `volatile` to be safe. A holder class or an enum is simpler |
| ABA problem | A value goes from 5 to 3 and back to 5, and compare-and-set doesn't notice. A version number does |
| Interrupt | A request to stop. Clean up, and set the flag again if you catch it |

**Exercises they like** *(new)*

| Exercise | The idea |
| --- | --- |
| Print in turn ([1115](https://leetcode.com/problems/print-foobar-alternately/)), odd and even | One lock and a number that says whose turn it is. Wait in a loop, then `notifyAll`. Code in part 16 |
| Dining philosophers ([1226](https://leetcode.com/problems/the-dining-philosophers/)) | Everyone picks up the fork with the lower number first, so there's no circle. Or let only four sit down |
| Two H and one O ([1117](https://leetcode.com/problems/building-h2o/)) | A semaphore for each kind, and a barrier for three |
| Blocking queue, thread pool, read-write lock, jobs that wait for other jobs | LLD guide, section 6. Write the queue in ten minutes |

### The seventeen designs

| Design | Main parts | What they wait for |
| --- | --- | --- |
| Parking lot | A heap of free spots for each size, open tickets, pricing strategy | Take the spot under one lock. Work out the price before you change anything |
| Rate limiter | A token bucket for each client | Read the clock inside the lock. Remove full buckets, but only inside `compute` |
| Seat booking | Seat to hold or sold. Holds end by themselves | All seats or none. Pay without a lock. Paid too late: refund, and never book again under the same id. A timeout isn't a "no". The same booking twice at once: one waits |
| Splitwise | One balance for each person | Shares add up to the cent. The largest debt pays the largest credit |
| Job scheduler | A heap by time, one timer thread, workers | Wake up for an earlier job. Retries with growing, random waits. Cancelling also stops the retries, and a job that still waits |
| Loading cache | `LinkedHashMap` by last use, a map of futures | One thread loads and the rest wait. Look again before you load |
| Elevator | A sorted set of stops, a direction, a dispatch rule | Finish one direction before you turn |
| Key-value store | A small map of changes for each open transaction | A deleted key needs its own mark |
| Publish, subscribe | A ring of messages, a position for each group | Move the position after the work. A slow group blocks nobody |
| File search | `Predicate` filters, your own stack | Deep folders, and links in a circle |
| Food delivery | Order states, one job for each rider | Two orders want one rider. Free him if the order is cancelled. He says no: don't ask him again |
| Share trading | Sorted prices, a queue at each price | Best price, then oldest. One thread for each share |
| Logger | A queue with a limit, one writer | When it's full: drop debug lines and count them |
| Vending machine | Slots, coins, all checks first | Taking the largest coin first can fail |
| Snake | A queue of cells and a set | Move the tail before you check the head |
| Pizza prices | Price list, offers as strategies | Which offer goes first? Agree it |
| File system in memory | Folders and files, one map of children in each folder | A star can fit several folders: carry a set of them. Moving a folder into itself |

### More designs, one line each

| Design | The idea | The hard part |
| --- | --- | --- |
| Parcel lockers | Like parking, plus a code | The code works once and ends after three days |
| Meeting rooms | Sorted bookings for each room | Check and add under one lock |
| Snake and ladder, tic-tac-toe | A queue of players. Pass in the dice | A win in O(1): count each row, column and diagonal |
| Chess | Each piece knows its moves | No move may leave your own king in check |
| Notifications | One interface, a class for each channel | Never twice: a key from event, user, channel and device |
| Warehouse stock | Reserve, then confirm | Never below zero. Reservations end |
| Cricket scoreboard | Every ball is an event | Correcting an earlier ball |
| Feature flags | Rules in order: user, group, percentage | Same user, same answer: hash the flag's name with the id |
| Restaurant waitlist | A queue for each party size | Who fits, and came first? |
| Digital wallet | Two lines for each movement | Locks in one order |
| Cash machine | States, notes like coins | Largest note first can fail. The money is out but isn't booked: write the plan first |
| Leaderboard | A map and a sorted set | Equal scores must both stay |
| Library | A book isn't a copy | Reserving when every copy is out |
| Agent ratings *(new)* | Sum and count for each agent | Compare averages without dividing. Ties. Then weights. Reported at Atlassian in 2026 |
| Rule evaluator *(new)* | "Or" calls "and", "and" calls one condition | Brackets, and before or, missing fields. Reported at Stripe in 2026 |
| Region router *(new)* | Regions with a place, health and free capacity | The nearest one that's healthy and not full. Reported at Stripe in 2026 |
| Circuit breaker *(new)* | Closed, open, half open | Only one test call at a time. Ignore calls that started before it opened |
| Connection pool *(new)* | A semaphore and a list of idle ones | Give the slot back on every path, and close what failed |
| Text editor with undo *(new)* | Two stacks of commands | New typing clears redo. Join letters into one step |
| Spreadsheet *(new)* | A graph from each cell to the cells that use it ([631](https://leetcode.com/problems/design-excel-sum-formula/) (P)) | Work them out in topological order. Refuse circles |
| Calendar *(new)* | Events sorted by start, and repeat rules | Time zones, and "every month on the 31st" |
| Hotel or car rental *(new)* | One counter for each type and day | Every day free, taken in one step |
| Task board *(new)* | Board, list, card, allowed moves | The order inside a list: leave gaps between positions |
| Auction *(new)* | Highest bid and an end time | Two bids at once. A late bid extends the time |
| Questions and answers *(new)* | Question, answer, vote, tag | One vote for each person |
| Movie or music player *(new)* | A queue, a mode and a state | Shuffle without repeats |
| Traffic light, coffee machine *(new)* | A state machine with a timer | A safe state when a sensor fails |
| URL router *(new)* | A tree of path parts | Exact part first, then a variable, then `*` |
| Browser history *(new)* | Two stacks, or a list and a position ([1472](https://leetcode.com/problems/design-browser-history/)) | A new page drops everything ahead |
| Store that survives a restart *(new)* | Append every change to a file, call `fsync`, replay it at the start | A half-written last line: add a length and a checksum. To shorten it, write a new file and rename it in one step |

### Before you say "done"

| Check | Do this |
| --- | --- |
| Money | Whole cents in a `long`. Say how you round. Give the rest to someone |
| Time | Pass in a `Clock`. Measure with `nanoTime`. Store UTC |
| Expected outcomes | An `Optional` or an enum: full, declined, too late. Exceptions only for broken rules |
| Repeats | A key from the caller, saved with the result (an **idempotency key**) |
| Failure | What if the call before last worked, and the last one didn't? |
| Tables | "One seat, one booking" is a unique key. Edits need a version column. An index for the most common question |
| Status codes | 201 created, 202 accepted, 204 done, 400 wrong, 401 not signed in, 403 not allowed, 404 missing, 409 conflict, 429 too fast, 503 overloaded |
| Tests | Many threads at once, then check a rule that must always hold |

## 5. Java, Spring and Hibernate

Cover the right side. One or two sentences are enough. The deeper questions, a complete service and the traps with proof are in guide 15 of the folder Development.

### Java

| They ask | Short answer |
| --- | --- |
| `equals` without `hashCode`? | Equal keys land in different buckets, so the map can't find them. A record writes both |
| How does a `HashMap` work? | The hash picks a bucket, `equals` finds the key in it. It doubles when 75% full. Long buckets become trees |
| `==` or `equals`? | Same object, or same value. `Integer` looks right up to 127 and then fails |
| `ArrayList` or `LinkedList`? *(new)* | Nearly always `ArrayList`: its memory is in one piece. For a queue: `ArrayDeque` |
| `Comparable` or `Comparator`? *(new)* | One natural order inside the class, or any order from outside |
| `ConcurrentModificationException`? *(new)* | You changed a list while walking through it. Use `removeIf` |
| `HashMap`, `LinkedHashMap`, `TreeMap`? | No order. The order you added them, or last used them. Sorted, O(log n) |
| Interface or abstract class? | What it can do, and a class can have many. Shared state and code, and only one |
| Why can't a `String` change? *(new)* | So it's safe to share and to use as a key. In a loop, build with `StringBuilder` |
| `parallelStream`? *(new)* | Only for long calculations on much data. Everything shares one pool, so never wait inside it |
| `final`? | The variable can't move. The object can still change. Copy lists with `List.copyOf` |
| `? extends` or `? super`? | You read from the first and add to the second |
| Checked or unchecked? | Checked only if the caller can do something about it |
| `try` with resources? *(new)* | It closes everything in reverse order, even after an exception |
| Heap, stack, garbage collection? | Objects on the heap, calls on the stack. Most objects die young. G1 is the usual default, ZGC has the shortest pauses |
| Can Java leak? | Yes: a static map, a listener you never removed, a `ThreadLocal` in a pool |
| Out of memory, or slow? | Garbage collection log and a heap dump. For slowness, three thread dumps |
| Why are the first calls slow? *(new)* | Classes are still loading, and busy methods aren't compiled yet (JIT). Warm up before you take traffic |
| `synchronized` or `ReentrantLock`? | Simple and always released, or with a time limit, fairness and conditions |
| `volatile`? | Everyone sees the new value. It doesn't make `count++` safe |
| How big should a pool be? | One thread per core for calculations. Cores × (1 + waiting ÷ working) for waiting |
| What does a busy pool do? | Core threads, then the queue, then up to the maximum, then it refuses |
| `Future` or `CompletableFuture`? *(new)* | The first can wait, with a time limit, or cancel. The second can also chain, combine and recover |
| Virtual threads? | Cheap threads for work that waits. They don't make calculations faster. Before Java 24, waiting inside `synchronized` blocked a real thread |
| What's new since Java 11? | Records, sealed types, `switch` with patterns, text blocks, virtual threads. Java 25 is the current long-term version |

### Spring Boot

| They ask | Short answer |
| --- | --- |
| What does Spring Boot add? *(new)* | Ready-made settings (auto-configuration), starters, a server inside, and health checks (Actuator) |
| What changed after version 2? *(new)* | Version 3 needs Java 17, and `javax` became `jakarta`. Version 4 came in November 2025 with Spring 7 and Hibernate 7 |
| Dependency injection? | A class gets what it needs from outside. Use the constructor |
| Are beans safe for threads? | There's one of each, shared by all requests. Keep no request data in fields |
| The way of a request? *(new)* | Filters (security), `DispatcherServlet`, controller, service, repository, and back |
| One error format everywhere? *(new)* | `@RestControllerAdvice` with `@ExceptionHandler` |
| Checking the input? *(new)* | `@Valid` on the request, and rules such as `@NotNull` on its fields |
| `@Transactional` did nothing? | The method was called from the same class, or it's private. The call never went through the proxy |
| When does it roll back? | On unchecked exceptions. For checked ones, set `rollbackFor` |
| `REQUIRED` or `REQUIRES_NEW`? *(new)* | Join the open transaction, or start your own, for example for an audit line |
| How do you test it? *(new)* | Most tests without Spring. `@WebMvcTest` for a controller. A few `@SpringBootTest` with a real database in a container |

### Hibernate (new)

| They ask | Short answer |
| --- | --- |
| Lazy or eager? | Lazy loads when you touch it. Choose lazy, and fetch what you need in the query |
| `LazyInitializationException`? | You touched it after the session closed. Load it in the query, or build the answer inside the transaction |
| The N+1 problem? | One query for the list, one more for each row. Use `JOIN FETCH`, an entity graph or batches |
| First and second level cache? | The first belongs to one session and is always on. The second is shared and optional. Hazelcast can be one |
| States of an object? | New, managed, detached, removed. A managed one saves its changes by itself (dirty checking) |
| Two people edit one row? | `@Version`. The second save fails with an optimistic lock error, and you try again |
| Hazelcast? | A map spread over the memory of several servers. |

## 6. System design

### The 45 minutes

**You don't get 45 minutes.** Hello at the start and your questions at the end take about ten.

| Round of 45 | Round of 60 | Step | What you do |
| --- | --- | --- | --- |
| 0 to 4 | 0 to 5 | Requirements | Three features, how many people, how fast. What may be slightly old, and what never? What's out? |
| 4 to 7 | 5 to 9 | Numbers | Only those that decide something |
| 7 to 12 | 9 to 15 | API and data | Three endpoints. Tables with their keys |
| 12 to 20 | 15 to 27 | A simple design, complete | Draw it, then follow one write and one read |
| 20 to 31 | 27 to 45 | The hard part | "The interesting problem is... May I go into that?" |
| 31 to 35 | 45 to 50 | Running it | What fails, who notices, how you release it, what it costs |

After each choice: "I'm choosing X because of this number. It costs us Y. If Z changed, I'd choose the other one."

### Sums you can do in your head

| You want | Work it out | Example |
| --- | --- | --- |
| Requests a second | Per day ÷ 100,000, then × 3 for the peak | 1 billion a day: 10,000 and 30,000 |
| Storage | Items a day × size × days × copies | 100 million × 1 KB = 100 GB a day |
| Open at the same time *(new)* | Requests a second × seconds each (**Little's law**) | 2,000 × 5 s = 10,000 |
| Servers | Peak ÷ what one can do, and enough spare to lose a zone | 30,000 ÷ 5,000 = 6, so run 9 in three zones |
| Pages with a slow part | 1 - 0.99ⁿ for n calls | 100 calls: 63% |
| Services in a row | Multiply | 99.9% twice: 99.8% |

### Building blocks

| You need | Use | Watch for |
| --- | --- | --- |
| Traffic over many servers | Load balancer. Layer 4 sees connections, layer 7 sees paths | Keep servers stateless. Let old requests finish before you remove one |
| One door for many services *(new)* | **API gateway**: sign-in, limits, routing. **BFF**: one small backend for each app | No business rules in it. Run it in several zones |
| Files close to people | CDN, with a version in the address | You can't clear the copies in browsers |
| Fast repeated reads | Cache-aside with Redis | Old data. A popular key expires and all reload it (**stampede**): let one do it (**single flight**) |
| Slow or bursty work | A queue | Repeats, a **dead-letter queue**, the age of the oldest message |
| Many readers, or replay | An event log (Kafka) | Order only inside one partition. In one group, each partition has one reader, unless you use share groups (2026) |
| Transactions, joins | A relational database | Copies lag. Too many connections need a pool |
| Huge writes, one key | Cassandra, DynamoDB | Choose the key from the query. **Hot partitions** |
| Search in text | Elasticsearch, an **inverted index** | It's a second or two behind |
| Reports over everything | A column store, fed by **change data capture** | Never on the live database |
| Values over time | A time-series store | Too many labels (**cardinality**) |
| Pictures and files | Object storage and a signed link | Never through your own servers |
| Live updates | WebSocket. One way only: server-sent events | Who is connected where? Reconnect after a random wait |
| Places nearby | Geohash, H3, quadtree | Look into the neighbouring cells too |
| Ids | Snowflake, UUIDv7 | Clocks that jump back |
| Only one worker | A lease and a **fencing token** | A frozen worker that wakes up |
| One leader | etcd, ZooKeeper | 3 nodes survive one failure, 5 survive two |
| Save, and tell others | **Outbox** | The relay may send twice |
| One action, several services | **Saga** | Every step needs an opposite |
| "About how many?" "Seen before?" | HyperLogLog, count-min. Bloom filter | Know which way each one is wrong |

### The words they use (new)

Your guides explain these in plain English. Interviewers use the words, so know both.

| They say | It means | They say | It means |
| --- | --- | --- | --- |
| CAP | The network splits: refuse requests (**consistent**), or answer with old data (**available**) | Consistent hashing | Keys and servers on a ring. A new server moves only a few keys |
| Sharding | Split the data over servers by a key | Multi-tenancy | Many customers on one system |
| p99, tail latency | 99% of requests are faster than this | Quorum | Enough copies answered: R + W > N |
| SLI, SLO, SLA | What you measure, your goal, what you promised | PACELC | Network split: available or consistent. Otherwise: fast or consistent |
| Error budget | How much failure the goal still allows | Linearizable | Everyone sees the newest value |
| Jitter | A random extra wait | Eventual | Copies agree after a while |
| Thundering herd | All come back at the same moment | Read-your-writes | You see your own change |
| Backpressure | A full system slows down its senders | Split brain | Two leaders at once |
| Load shedding | Refuse the least important work | Gossip | Each server tells a few others what it knows |
| Circuit breaker | Stop calling what's broken for a while | Vector clock | A counter for each copy. Shows which changes were made without knowing about each other |
| Bulkhead | Separate pools, so one failure stays small | Write-ahead log | Changes go to a log first |
| Blast radius | How much one failure breaks | Compaction | Files are merged in the background |
| Graceful degradation | A simpler answer, not an error | Covering index | It holds every column the query needs |
| Canary | 1% of users first | Materialised view | The stored result of a query |
| Blue-green | Two full copies, and a switch | Denormalise | Store a copy to avoid a join |
| Shadow traffic | Copies of real requests go to the new version | Hot partition | One key gets most of the traffic |
| Idempotent | Twice has the same effect as once | Fan-out | One write goes to many places |
| Exactly once | At least once, minus the repeats | Sticky session | The same user, the same server |
| Service discovery | How services find each other's address | Cold start | The first call is slow |
| Service mesh, sidecar | A small proxy next to each service | Noisy neighbour | One customer slows down the rest |
| Strangler fig | Replace an old system piece by piece | Cell | A small, complete copy for some customers |
| CQRS | One model for writes, another for reads | Shuffle sharding | Each customer gets a different mix of servers |
| Event sourcing | Store every change. The state is their sum | RPO, RTO | Data you may lose, time you may be down |
| Write-through, write-back | Cache and database together. Or cache first, database later: fast, but you can lose data | Eviction: LRU, LFU | What leaves a full cache: unused for longest, or used least |
| Two-phase commit | All prepare, then all commit. If the coordinator dies in between, the others wait and hold their locks | B-tree, LSM tree | Sorted pages: fast reads. Append now, merge later: fast writes |
| Cursor, offset | "After this id" is always fast. "Skip 100,000" is slow, and pages shift | Merkle tree | A tree of hashes. It finds quickly where two copies differ |
| Hedged request | No answer after the usual time? Ask a second copy too, and take the first answer | Watermark | "Nothing older should come now." The window closes, and late events need a rule |
| Active-active, active-passive | Both regions work, so changes can collide. Or one waits | Lambda, kappa | Batch and stream side by side. Or only a stream that you can replay |
| Long polling | The server answers only when there's news | OAuth, OIDC | An app gets limited rights without your password. OIDC adds who you are |
| API versions | Add optional fields freely. `/v2` only for a change that breaks callers | OLTP, OLAP | Many small changes, stored by row. Large reports, stored by column |
| Tombstone | A mark for "deleted", so an old copy can't bring it back | Hinted handoff, read repair | A neighbour keeps a write for a server that's down. A read fixes an old copy |
| Orchestration, choreography | Two kinds of saga: one service leads the steps, or each one reacts to events | Consumer lag | How far a reader is behind |

### Topics the guide leaves out (new)

| Topic | What to say |
| --- | --- |
| How servers agree (Raft) | One leader takes every write and sends it to the others. Once more than half have saved it, it counts. If the leader goes quiet, another server asks for votes, and a majority makes it the leader. An old leader can't get a majority any more, so it can't save anything. It may still answer reads with old data, unless it asks a majority first. Name etcd as an example |
| CQRS and event sourcing | Use them when reads look very different from writes, or when history matters, as in a ledger. The price: the read side is a little behind, and old events must stay readable for years |
| One program or many services? | Start with one well-divided program (a **modular monolith**). Split a part when teams block each other, or when it must scale or fail on its own. The price: network calls, more deployments, data in several places |
| Kubernetes in short | A **pod** runs your containers. A **deployment** keeps n pods alive and rolls out new versions. A **service** gives them one address. An autoscaler adds pods under load. **Readiness**: may it get traffic? **Liveness**: should it be restarted? |
| Serverless | You pay for each call and it scales to zero. Good for bursts and small glue. Watch cold starts, time limits and database connections. |
| Webhooks | You call your customer's address. Sign each event and give it an id. Retry with growing waits for about a day, then show it as failed with a button to send again. One slow customer must not hold up the others |
| Delete a person's data | Know every copy: tables, search, caches, logs, files, backups, partners. Send one "delete" event and collect the answers. For backups: encrypt each person's data with their own key and destroy the key. GDPR asks for this in Europe, and India's DPDP Act from May 2027 |
| Backups | A backup you've never restored isn't one. Practise it, and time it against your RTO. With the change log, you can go back to any minute (**point-in-time restore**) |
| Schema of events | Only add optional fields. A **schema registry** refuses changes that would break old readers |
| Kafka in depth | Each partition has a leader and copies. With `acks=all`, a message counts once every copy that keeps up (**in-sync**) has it, and `min.insync.replicas=2` demands at least two. With three copies, one server may die. With `acks=1` you can lose the newest messages. When a reader joins or leaves, partitions are shared out again (**rebalance**), so save your position after the work |
| Redis in depth | When memory is full, it refuses writes unless you choose what leaves (`allkeys-lru`). A restart loses up to a second with the log, minutes with snapshots only. Copies lag, so a failover can lose the last writes. In a cluster, one command can only touch keys in the same slot. Pub/sub forgets whoever isn't connected: use streams for what must arrive |
| Permissions | Rights belong to **roles**, and people get roles, often through groups (RBAC). Rules on facts, such as "only the owner", are ABAC. Rights flow down from a space to its pages. Check on every request, and make sure that taking a right away works at once |
| The nearest region | DNS answers with the nearest one (**GeoDNS**), but old answers live until their time runs out. **Anycast** gives one address to many places, and the network picks, so a failover doesn't wait for DNS |

### The eighteen designs in one line

| System | The number that decides | The idea | The hard part |
| --- | --- | --- | --- |
| News feed | 60,000 reads/s | Copy post ids into followers' feeds | Celebrities: fetch on read, then merge |
| Chat | 600,000 messages/s | Save, then deliver. A counter for each chat | Order, repeats, devices that were offline |
| Ticket sales | A million people, 50,000 seats | A waiting room. Hold seats in one SQL update | Never twice. A payment that times out |
| Payments | 10/s, never wrong | Save first. Keys in three places. A ledger | "Unknown" after a timeout. Two refunds at once: lock the payment |
| Ride matching | 250,000 locations/s | Places in memory by map cell | One driver, one offer |
| Notifications | 14,000/s in a campaign | Separate queues: urgent, normal, bulk | Never twice: event, user, channel and device. Limits of the providers |
| Ad clicks | 300,000/s | Event log, totals for each minute, nightly recount | Late clicks. One viral ad: split by a hash of the impression id |
| File sync | 1,000 PB | Pieces named by their hash | Two devices edit: keep both |
| URL shortener | 12,000 reads/s | A counter in base 62, a cache, 302 | Codes nobody can guess. One hot link |
| Rate limiter | 100,000/s, within 5 ms | Token bucket in Redis, one script | Redis is down: let through or refuse? |
| Suggestions | 150,000/s, within 100 ms | The ten best for each prefix, made in advance | Fresh news, offensive text |
| Video | 10 Tbit/s | The CDN is the system. Pieces in many sizes | One job for each piece |
| Crawler | 400 pages/s | A queue for each site, a Bloom filter | Being polite. Endless links |
| Key-value store | A million/s, 100 TB | A ring, three copies, 2 + 2 > 3 | A server that comes back. Two writers |
| Job scheduler | 10,000/s at midnight | Due jobs with `SKIP LOCKED`, a queue, leases | It may run twice: an id for each run |
| Monitoring | A million values/s | Series with labels, less detail with age | Too many labels. Never average percentiles |
| Shared documents | A million people typing | One server for each document sets the order | Two type at once: OT or CRDT |
| Online shop | 5,000 orders/s on a sale | Hold stock in one SQL update, then a saga | One hot item: split its row in ten. A job gives back old holds |

### More systems, one line each

| System | The idea | The question that shows your level |
| --- | --- | --- |
| Leaderboard | A sorted set in memory | 100 million players. What's my exact place? |
| Hotel booking | One row for each room type and night | Are all three nights free, in one step? |
| Photo sharing | Object storage and a feed | When do you make the five sizes? |
| People nearby | Map cells | How do you hide exactly where someone is? |
| Live comments | One channel for each video | 100,000 watch. Who gets which comment? |
| Online judge | A queue and closed boxes | A program that never ends, or attacks you |
| Price alerts | Alerts sorted by price for each share | The price moves 100 times a second |
| Distributed cache | Keys on a ring | One key gets a million reads a second |
| Object storage | Details in a database, content in big files | A disk dies every hour |
| Log search | An index for each day | One team writes ten times more |
| Driver heat map | A count for each cell and minute | 500,000 locations a second |
| Most common errors | Counts for each minute, a top list | A new error must show within a minute |
| Voting | One vote for each person | How do you prove that the result is right? |
| Temporary e-mail | Addresses that end after an hour | A million messages of spam |
| Video calls *(new)* | WebRTC over UDP. For groups, a server (SFU) forwards each stream | 1,000 people in one call: send only those who speak |
| E-mail service *(new)* | Queue, spam check, one mailbox for each user, a search index | A mailbox with a million mails |
| Maps and routes *(new)* | Roads as a graph with shortcuts made in advance. Map tiles from a CDN | Traffic changes every minute. What do you work out again? |
| Kafka itself *(new)* | A log for each partition, with a leader and copies | A server dies. Who leads, and what's lost? |
| Feature flags *(new)* | Rules are pushed to every server and checked there | The flag service is down: keep the last rules |
| Sign-in service *(new)* | Short tokens, longer ones to renew them, keys that change | "Sign me out everywhere, now" |
| UPI payments *(new)* | NPCI in the middle asks one bank to debit and the other to credit | Debited, but no answer from the other bank: pending, ask, reverse |
| Food delivery *(new)* | Order states, and a rider when the food is nearly ready | Three parties, and each can cancel |
| Food for a moving train *(new)* | Work back from the arrival at the next stations | The train is late: another station, another kitchen. Reported at Uber in 2026 |
| Blocking bad addresses *(new)* | The list is pushed to every edge server and kept in memory as ranges | A change within seconds, and an office blocked by mistake. Reported at LinkedIn in 2026 |
| Stock exchange *(new)* | Number and log every order first, one thread for each share | The backup must reach the same result |
| Flight search *(new)* | Ask airlines at the same time, show what arrives | The price changed before payment |
| Sensors in a million devices *(new)* | A gateway, an event log, a time-series store | All come back online at once |
| Build service (CI) *(new)* | A queue, clean containers, results saved by content hash | One endless job, one test that fails at random |
| Stories for 24 hours *(new)* | They expire by themselves | "Who has seen it" is billions of tiny writes |
| Plagiarism check *(new)* | Hash overlapping pieces of text, compare a sample of the hashes | 100 million documents, and reworded text |
| Search over posts or products *(new)* | An inverted index, split by document. Ask every part, then merge | Rank by words, age and clicks. The slowest part decides the speed |

### When something breaks

| What breaks | What you do |
| --- | --- |
| The cache | Limit what reaches the database. Serve old copies |
| The main database | Promote a copy. If copying isn't immediate, the last writes may be lost |
| A service you call | Timeout, two retries with jitter if repeating is safe, circuit breaker, then a fallback |
| The queue grows | Add workers (Kafka: at most one for each partition). Alert on the age of the oldest message. Drop what can wait |
| One message always fails | A few tries, then the dead-letter queue and an alert |
| A region | Switch over. Know your RPO and RTO, and practise it |
| Ten times the traffic | Limit, queue, shed the least important work first |
| A bad release | Canary, automatic rollback, and a flag to switch it off |

## 7. Computer science basics

Cover the right side. D. E. Shaw, ServiceNow, Goldman Sachs and Apple ask these directly.

### Networks

| They ask | Short answer |
| --- | --- |
| What happens when you open a page? | DNS finds the address. TCP connects, TLS agrees on keys. A load balancer picks a server. It asks the cache and the database. The browser draws the page and gets files from a CDN |
| TCP or UDP? | Everything in order, or just send. UDP for calls, games, DNS and HTTP/3 |
| HTTP/1.1, 2 and 3? | One at a time. Many at once over one TCP connection. Many at once over QUIC, so a lost packet stops only one |
| What does a certificate prove? | Who the server is. Then both sides agree on a secret key |
| Why keep connections open? | A new one costs two round trips |
| 301 or 302? | For good (browsers remember it), or for now |
| Cookie, session, token? *(new)* | The browser sends a cookie by itself. A session is kept on the server. A signed token (JWT) carries its own data |
| Proxy or reverse proxy? *(new)* | In front of the users, or in front of the servers |
| REST, gRPC, GraphQL? | Public APIs. Fast calls between your services. Many screens with different needs |

### Operating systems

| They ask | Short answer |
| --- | --- |
| Process or thread? | Own memory, or shared memory. Threads are cheaper and need locks |
| Context switch? | The CPU saves one thread and loads another. A few microseconds, and cold caches |
| Which thread runs next? *(new)* | The scheduler gives short turns, by priority. A thread that waits gives its turn back |
| How does one thread serve thousands? | Non-blocking calls. It asks "who is ready?" (`epoll`) |
| Virtual memory, page fault? *(new)* | Each process sees its own addresses. If a page isn't in memory, the system loads it. **Thrashing**: more loading than working |
| Mutex, semaphore, spinlock? *(new)* | One gets in. Up to n get in. Wait by trying again and again, only for very short work |
| What is a system call? *(new)* | Your program asks the kernel, for example to read a file. It costs more than a normal call |
| Deadlock needs four things | Only one can hold it, hold one and wait for another, nobody can take it away, a circle |
| When is a write really safe? | After `fsync`. Before that it's only in memory |
| Why is reading in order faster? *(new)* | The CPU fetches 64 bytes at a time, so the next items are already there |
| High load, idle CPU? | Threads wait for the disk or a network drive |
| Where do you look first? | `top`, `iostat`, `ss`, `lsof`, then the logs |

### Databases and SQL

| They ask | Short answer |
| --- | --- |
| ACID? | All or nothing, rules hold, transactions don't disturb each other, saved means saved |
| What can go wrong between transactions? *(new)* | **Dirty read**: you see unsaved data. **Non-repeatable read**: a row changed. **Phantom**: a new row appeared. **Write skew**: both read, then each breaks what the other relied on |
| Isolation levels? | The usual one is read committed (PostgreSQL, Oracle, SQL Server) or repeatable read (MySQL). Serialisable is the safest, but some transactions must try again |
| How does an index work? | A sorted tree. One row in a billion in about four steps |
| An index on (a, b)? | Helps for a, and for a and b. For b alone only if a has few values (PostgreSQL 18, MySQL 8) |
| When isn't it used? | A function on the column, a wildcard at the start, or most rows match |
| Clustered index? *(new)* | The table itself lies in that order, so there's only one |
| How do readers not block writers? | Old versions of rows are kept (MVCC) |
| Optimistic or pessimistic? | Check a version when you save, or lock first |
| How does a join run? *(new)* | A loop in a loop, a hash table of the smaller side, or merging two sorted sides |
| Normal forms? *(new)* | One value in each cell. Every column depends on the whole key, and on nothing but the key |
| In which order does a query run? *(new)* | FROM, WHERE, GROUP BY, HAVING, SELECT, ORDER BY, LIMIT |
| `WHERE` or `HAVING`? | Rows, or groups |
| `UNION` or `UNION ALL`? *(new)* | Without repeats, or everything and faster |
| `DELETE`, `TRUNCATE`, `DROP`? *(new)* | Some rows, all rows at once, the whole table |
| `NULL`? | Never equal to anything. Use `IS NULL`. `NOT IN` with a `NULL` finds nothing |

**Eleven SQL tasks and their key.** The first eight are in the HLD guide, section 7.4. The last three are in part 16.

| Task | Key | Task | Key |
| --- | --- | --- | --- |
| Second highest in each group | `DENSE_RANK` | Delete repeated e-mails | Keep `MIN(id)`, skip `NULL` |
| Never ordered | `NOT EXISTS` | One column for each status | `SUM(CASE ...)` |
| Newest row for each customer | `ROW_NUMBER` = 1 | Everyone below a manager *(new)* | `WITH RECURSIVE` |
| Earns more than the manager | Join with itself | Longest run of days *(new)* | Day - `ROW_NUMBER` |
| Running total | `SUM() OVER` | Change since last month *(new)* | `LAG` |
| Three days in a row | `LAG(day, 2)` |   |   |

### Web security (new)

| Attack | What happens | What stops it |
| --- | --- | --- |
| Broken access control | `/orders/124` shows someone else's order | Check the owner on every request. It's first on OWASP's list |
| SQL injection | A user's text becomes part of the query | Parameters, never joined text |
| XSS | Someone's script runs in another person's page | Escape what you show (React does it), and a content security policy. `HttpOnly` cookies only limit the damage |
| CSRF | Another site makes your browser send a request with your cookie | `SameSite` cookies and a token in the form |
| SSRF | Your server is told to fetch an internal address | A list of allowed hosts |
| Stolen passwords | One leak opens many accounts | A slow, salted hash (Argon2, bcrypt), a second factor, a limit on tries |
| Leaked secrets | A key in the code or a log | A vault, short lifetimes, scanning |

**CORS isn't a protection for your server.** It tells browsers which other sites may read your answers.

## 8. AI

### First, ask which round it is

Coding with an assistant? AI system design? Machine learning design? Fundamentals? Your project? And: "May I use AI in the other rounds?" If nobody said yes, the answer is no.

### Models in one line each

| Word | In one line |
| --- | --- |
| Token | A piece of a word, about four letters. Price, speed and limits are counted in tokens |
| Embedding | A text as a list of numbers. Similar meanings are close together, measured with cosine |
| Context window *(new)* | All it can read at once: rules, history, documents and its answer. The middle of a long text gets the least attention |
| Attention | Each token asks (query), compares with itself and every earlier one (key), and mixes in what they offer (value) |
| Why divide by √d? | Otherwise the scores grow, and softmax puts almost everything on one token |
| Several heads, layers | Several kinds of "what matters" side by side. Each layer: attention, then a small network |
| Position | Attention alone doesn't know the order. RoPE turns queries and keys by their place |
| Temperature, top-p | Low is steady, high is varied. Top-p drops unlikely tokens. Temperature 0 can still differ a little |
| Greedy, beam search *(new)* | Always the most likely token, or keep the best few beginnings. Chat models usually sample |
| Reading and writing | The prompt is read at once. The answer comes token by token, so shorter answers are faster |
| KV cache | Saved keys and values. It grows with the chat, and limits how many users fit on one GPU |
| Reasoning model, chain of thought *(new)* | It writes steps before the answer. Better at maths and code, slower and more expensive |
| Mixture of experts | Only some parts of the network work on each token |
| How it's trained | Predict the next token. Then good examples. Then preferences (**RLHF** or DPO *(new)*). Then tasks with a checkable answer |
| Prompt, RAG or fine-tuning? | A better prompt first. RAG for facts. Fine-tuning for style or one narrow skill |
| Few-shot, structured output *(new)* | Two or three good examples in the prompt. A schema for the JSON, a check in code, and one retry with the error |
| Quantisation, LoRA, distillation | Fewer bits. Small extra matrices. A small model learns from a large one |
| Continuous batching, speculative decoding | Requests join at every token. A small model guesses, the large one checks |
| Hallucination, grounding | Fluent but wrong. Give sources, allow "I don't know", check each claim |
| Pictures in, pictures out *(new)* | A picture is cut into patches that become tokens (**multimodal**). Image models start from noise and remove it step by step (**diffusion**) |
| Perplexity *(new)* | How surprised a model is by real text. Lower is better, but it doesn't tell you if answers help |

### Answering from your own data (RAG)

Split by heading, search with words (**BM25**) and vectors, filter by permission inside the search, rerank 50 to 5, answer with sources, or say "I don't know".

| What you see | What to try |
| --- | --- |
| The right text is never found | Add word search to vector search. Rewrite the question. Bigger or smaller chunks |
| It's found, but too far down | Fetch 50, then rerank to 5 |
| A chunk makes no sense alone | Let a model write one line that says where it belongs, and put that in front (**contextual retrieval** *(new)*) |
| The answer ignores the source | Fewer chunks. Ask for quotes |
| It's out of date | Update the index on every change, and show the date |
| Someone sees what they shouldn't | Filter inside the search. Never share cached answers between people with different rights |
| The question needs several steps | Let the model search again after it has read (**agentic RAG** *(new)*) |
| "How is all of this connected?" | A graph of people, things and links, built in advance (**GraphRAG** *(new)*) |
| Same questions again and again | **Semantic cache** *(new)*, but carefully: "cancel" and "don't cancel" are close |

### Agents

- **Simplest first:** one prompt, then fixed steps in code, then an agent. Use an agent only when you can't know the steps.
- **Shapes to name** *(new)***:** a chain of steps, a router, parallel calls, one lead with helpers, and a writer with a critic.
- **Limits in code:** steps, money, time, and no third identical call. Risky actions need a person.
- **Good tools:** few, clear names, short results, errors that say what to do next. Every change has a key.
- **Long tasks** *(new)***:** when the chat gets too long, replace old steps with a short summary (**compaction**). Keep the goal, the decisions and what's open.
- **MCP** connects a model to tools and data. **A2A** *(new)* connects agents to other agents.
- **A framework or your own loop?** *(new)* The loop is about 20 lines (part 16). LangGraph and Microsoft Agent Framework add saved state, approvals and traces, and one more thing to learn and debug.
- If one run works 90% of the time, eight in a row work 43% of the time.

### Testing: say this before you design

| Part | How |
| --- | --- |
| Search | Recall@k: did we find it? MRR: how high? nDCG: is the order good? |
| Answers | Is each claim supported? A model as judge, checked against people on 200 to 300 answers (kappa above 0.6) |
| The judge's habits *(new)* | It likes the first answer, the longer one and its own style. Swap the order, and hide who wrote what |
| Agents | Is the end state right? Several runs for each task |
| How many examples? | 100 examples: about 8 points either way. 400: about 4 |
| Release | Test set, then **shadow** *(new)* (real requests, nobody sees the answer), 1%, 10%, all |
| Live | Sample and score every day. Watch edits, repeats, complaints. Keep a **trace** *(new)* of every step, tool call and cost |

### Security, cost and speed

- **Prompt injection can't be fully blocked.** Danger needs private data, text from outsiders and a way out. Take one away.
- **The answer can leak too** *(new)***:** hidden text can make it add an outside picture with private words in the link. Researchers showed this on Microsoft 365 Copilot in 2025 (EchoLeak), and Microsoft fixed it before any known attack. Block outside pictures and links.
- **Guardrails** *(new)* are checks on what goes in and comes out. **Red teaming** *(new)* means attacking your own system before others do.
- **Order for cost:** don't call the model, send less, cache the fixed start, use a smaller model, ask for shorter answers.
- **Reply time** = time to the first token + tokens ÷ speed. 0.6 s + 300 ÷ 80 = 4.4 s.
- **Will it fit?** 8 billion parameters: 16 GB at 16 bits, 4 GB at 4 bits, plus about 1 GB for each 8,000-token chat. Too large for one GPU? Split the layers, or each layer, over several *(new)*.

### Machine learning in two tables

| Model | Good for | Watch for |
| --- | --- | --- |
| Linear, logistic regression | A baseline you can explain | Only straight lines |
| Decision tree *(new)* | Rules you can read | It learns by heart |
| Random forest *(new)* | Many trees on random parts, then a vote | Large, and slower to answer |
| Boosted trees | Tables of numbers. Usually the best start | Many settings. Needs a clean split by time |
| k-means | Groups without labels | You choose k. Scale the columns first |
| Nearest neighbours *(new)* | "Find similar" | Slow with much data, so use an index |
| Naive Bayes *(new)* | Quick text sorting | Treats words as independent |
| PCA *(new)* | Fewer columns, most of the variation | Hard to explain afterwards |
| CNN *(new)* | Pictures: small filters slide over them | Needs many examples |
| RNN, LSTM *(new)* | Sequences, before transformers | Slow, and forgets long texts |
| Two towers *(new)* | Recommendations: one network for people, one for items, then nearest vectors | Rough, so rank again. New items need features and not only an id |
| Bandit *(new)* | Learn while you choose: mostly the best, sometimes another | Results that come late |

| Word | In one line |
| --- | --- |
| Precision, recall | Of those I flagged, how many were right? Of the real ones, how many did I find? |
| AUC, F1, calibration | Does it order well? Both in one number. Does "70%" happen 70% of the time? |
| MAE, RMSE *(new)* | The average mistake, or one that punishes large mistakes more |
| Bias, variance | Too simple (**underfitting**), or learned by heart (**overfitting**) |
| Loss, gradient descent | How wrong it is: cross-entropy for classes, squares for numbers. Follow the slope down in small steps (**learning rate**). **Backpropagation** works out the slopes |
| Cross-validation | Each part of the data is the test once. Good for little data, wrong for data over time |
| Missing values | Ask why they're missing. Fill them in, and add a mark that says so |
| L1, L2, dropout, early stopping | Four ways against overfitting (**regularisation**). L1 also drops columns |
| Batch norm, layer norm *(new)* | Keep values in a steady range, across the batch or inside each example. Transformers use the second |
| Activation (ReLU) *(new)* | A bend after each layer. Without it, many layers are only one straight line |
| Leakage, drift | Test information got into training. The world changed |
| Training and live facts differ | Same code for both. A **feature store** *(new)* keeps them in one place |
| p-value *(new)* | How often you'd see a difference this big if there were none. It isn't the chance that you're right |
| Confidence interval, power *(new)* | A range from a method that catches the true value 95 times in 100. The chance to notice a real effect |
| A/B test | Random groups, one main measure, and the size and end date fixed first. Don't stop early because it looks good |
| A rare case | 1 in 1,000, 99% found, 1% false alarms: only 9% of alarms are real. Extra weight for rare cases pushes up every chance, so calibrate again |

**Fair and lawful** *(new)***:** compare errors between groups of people. Keep a person in the loop for big decisions. Say when it's an AI. The EU's AI Act sorts systems by risk, and its rules for high-risk ones start in December 2027.

### Nine designs in one line

| Design | The idea | The hard part |
| --- | --- | --- |
| Company assistant | Search with permissions, answer with sources | Rights that changed a minute ago. Questions without an answer |
| Support agent with refunds | The model talks, rules in code decide | Money, and when to pass it to a person |
| Next best action | Rules drop the weak ones, a model scores the rest | What a score means. Feedback that fools you |
| Gateway for models | Budgets, masking, routing, fallback | Count tokens and not calls. Switch only to a tested model |
| Feed ranking | 1,000 candidates, a small model, a large one, then rules | Clicks reward what's on top. Save the facts at the moment you show it |
| Fraud | Hard rules, then a model, then decide by money | Few cases, and the truth up to four months later |
| Chat product | A worker writes numbered pieces into a store, and the phone reads them from there | The connection breaks: go on after piece 212. The GPUs are the cost |
| Service that runs a model | Requests join at every token. A router sends a chat to the server that has its cache | Long prompts disturb everyone. New servers need minutes to load |
| Platform for agents | Save every step. Every tool call goes through one gate | Rights of the user, limits, approvals that take days, code in a closed box |

**A round of 45 minutes leaves 35.** AI design: agree 4, how you'll measure it 4, simplest version 4, design 9, hard part 9, running it 5. Machine learning design: goal 5, data and labels 6, simplest version 4, features and model 8, testing 6, running it 6.

## 9. Behavioural

### "What would you do if...?" (new)

Google mixes these with "tell me about a time". Say what you'd check, what you'd do first, and how you'd know that it worked.

| The situation | A good answer |
| --- | --- |
| The task is unclear | Write down what I understood, who it's for and how we'd measure it. Check it with two people the same day. Start with the part that's needed either way |
| Two teams need you now | Compare what a delay costs each one. Propose an order, agree it with both leads together, and give the second one a date |
| "Skip the tests, we must ship" | Ask what the date protects. Offer a smaller, tested release behind a flag. Name the risk in numbers and decide together, in writing |
| You'll miss the date | Say so the day I know, with three options: less, later, or more help |
| A colleague doesn't deliver | Talk alone first: what's in the way? Agree one small step and a day. Help. If nothing changes, tell them before I talk to their manager |
| You lose the argument in a design review | Say my worry once, clearly, with a number. Then support the decision fully, and agree what would make us look again |
| Your release breaks production | Roll back first, tell people, then find the cause. Afterwards a review without blame, and the check that would have caught it |
| Features or technical debt? | Show what the debt costs each month. Pay back the part that slows the next feature, inside that feature's plan |
| Old code, no tests | Test what it does today around the part I must change. Then small steps. No big rewrite |
| Someone asks for something wrong | Say what worries me and for whom, and offer another way. If it breaks the law or our rules, I don't do it, and I go to the right people |
| A quiet person has the best idea | Ask for ideas in writing first, then invite them by name and give them the credit |
| Everyone loves a feature, the data doesn't | Agree which number would change our mind. Give it two more weeks. Then stop it |
| A customer is angry | Listen, say what I'll do and by when, do it, and call back |
| A new person joins | A real task on day one, someone to ask, and goals for the first week and month |

## 10. Practical rounds

### Which round, and how to run it

| Round | Steps | What decides |
| --- | --- | --- |
| Online test | Read everything. Start with what you know. A slow, right answer still gets marks. Test nothing, one, equal and largest | `long long`, and no other tabs |
| Machine coding, 90 min | 10 agree. 10 empty classes that compile. 40 one flow, then the second. 15 bad input. 10 demo and three tests. 5 clean up | It runs. Compile every ten minutes |
| Debugging | Get it running, run all tests, group the failures. One bug at a time: smallest input, read the error, say your guess, check it, fix the cause, run everything | How you search counts as much as the fix |
| Code review, 45 min | Purpose, then approach, then lines. Design, correct, failure, threads, security, data, tests, speed | Three blockers, well argued |
| With an AI assistant, 60 min | 8 read the code and tests. 10 fix the first bug alone. 27 build in pieces. 10 make it fast. 5 explain | You can explain every line |
| "Is this code right?" | Say what it should do. Try none, one, two equal, one inside another. Does every method exist? | Calm, small examples |
| Integration | Read the documents fast. Send one request, then errors, then pages | A working call after 15 minutes |
| Clean-up | A test for what it does today, then small steps | The test runs after each one |
| Karat screen *(new)* | About five short design questions in 20 minutes, then coding. Reported for Atlassian | Short answers: choice, reason, price |

### What the symptom tells you

| You see | Suspect | You see | Suspect |
| --- | --- | --- | --- |
| Fails only sometimes | A race, the clock, random order | Can't find a key that's there | `hashCode`, spaces, capitals |
| Fails only after other tests | Shared state | It hangs | Deadlock, full pool, no timeout |
| Wrong at the start or end | Off by one | Slower as data grows | Loop in a loop, missing index |
| Right once, then wrong | Something isn't reset | Memory keeps growing | A cache never cleared |
| Totals slightly off | `double` for money | Only on my machine | Versions, settings, time zone |
| Huge or negative | Overflow | Your fix changes nothing | An old build |

`git bisect` finds the commit that broke it. `git log -S "text"` finds when that text was added or removed.

### Code review: say how serious it is

**Blocker** must change. **Should** is worth fixing now. **Nit** is small. **Question** and **praise** belong there too. Talk about the code and never about the person: "If the list is empty, this throws. Could we return early?"

### Working with an assistant

- Ask narrow things: "Explain what lines 20 to 30 do with the discount. Don't change anything."
- Give it the signature, the limits and the edge cases. Run all tests after each change.
- After green tests, run them in another order. Hidden tests may find what's left.
- **Reported in autumn 2026** *(new)***:** Atlassian gave a Spring Boot project in which a PIN lost its leading zero. PINs, phone numbers and postcodes are text, never numbers. Walmart gave a broken Express and React project.
- Some rounds now use an assistant that edits files by itself *(new)*. Ask which one you'll get. Then read every change before you accept it.

## 11. Frontend: JavaScript, TypeScript and React (new)

Candidates at Uber and LinkedIn reported that they had to write `memoize`, at Uber for async calls. The code is in part 16. Four complete components and a frontend design from start to finish are in guide 13 of the folder Development.

### JavaScript

| They ask | Short answer |
| --- | --- |
| The event loop? | One thread. First the running code, then all **microtasks** (promises), then one **task** (timers, clicks), and again. That's why a promise beats `setTimeout(0)` |
| Closure? | A function remembers the variables around it, also after the outer function has ended |
| `this`? | Whoever called it: `user.name()` gives `user`. An arrow function has none of its own and takes it from outside. `bind` fixes it |
| `var`, `let`, `const`? | `var` belongs to the whole function. The others belong to their block and can't be used before their line |
| `==` or `===`? | Always `===`. The first one converts types: `0 == ""` is true |
| Prototype? | Objects look up missing properties in another object. `class` is a nicer way to write it |
| `Promise.all`, `allSettled`, `race`, `any`? | All, or the first error. All results, good or bad. The first to finish. The first success |
| Two `await`s in a row? | The second waits for the first. Start both, then `await Promise.all` |
| Debounce or throttle? | Wait until it's quiet (search box). At most once every so often, and the last call still counts (scrolling) |
| Copy an object? | `{...a}` copies one level. `structuredClone(a)` copies every level, but objects lose their class and methods, and a function inside throws an error |
| Event delegation? | One listener on the list, not one on each row |
| In which order do events run? | Down to the element (**capture**), then up again (**bubble**). `stopPropagation` ends that. `preventDefault` stops the browser's own action |
| Memory leaks? | Timers and listeners nobody removed, and closures that hold on to large data |
| `null` or `undefined`? | "Nothing" on purpose, or never set. `??` replaces only these two, `\|\|` also 0 and "" |
| Currying? | A function that takes its arguments one by one: `add(1)(2)` |
| `import` or `require`? | `import` is known before the code runs, so unused code can be dropped (**tree shaking**). `require` runs at that line |
| `Map` or `WeakMap`? | A `WeakMap` doesn't keep its keys alive. Good for notes about objects |

### TypeScript

| They ask | Short answer |
| --- | --- |
| `any`, `unknown`, `never`? | No checks. Check before you use it. Can't happen |
| `interface` or `type`? | Interfaces can be extended and merged. Types can also be unions |
| Union with a tag? | `{kind: "ok", data} \| {kind: "error", message}`. After you check `kind`, TypeScript knows the rest |
| Generics? | A type as a parameter: `first<T>(items: T[]): T \| undefined` |
| When do two types match? | When they have the same shape. The name doesn't matter (**structural**) |
| `keyof`, mapped, conditional? | The names of the fields. A new type made from each field. `T extends U ? X : Y` |
| Useful helpers? | `Partial`, `Pick`, `Omit`, `Record`, `ReturnType` |
| Does it check at run time? | No. Types are gone after the build, so check data from outside yourself |

### React and Redux

| They ask | Short answer |
| --- | --- |
| When does a component render again? | Its state changed, its parent rendered, or its context changed |
| Why keys in a list? | They tell React which item is which. With the index as key, state jumps to the wrong row when you sort or delete |
| `useEffect`? | It syncs with something outside: a request, a listener, a timer. Return a clean-up. Don't use it for values you can work out while rendering |
| Old answers overwrite new ones? | Stop the old request in the clean-up with an `AbortController` |
| `useMemo`, `useCallback`, `memo`? | Remember a value, a function, a rendered result. Measure first. React's compiler can now do most of it for you |
| State or ref? | A state change draws again. A ref keeps a value quietly |
| Why is my state still old? | It changes with the next render. And never edit the old object: `setItems(old => [...old, x])` |
| A timer still sees the old value? | A **stale closure**: it remembers the render that made it. Use `setCount(c => c + 1)`, or the right dependencies |
| Several changes in one click? | One render for all of them (**batching**) |
| Why does my effect run twice? | Only in development. `StrictMode` does it to show a missing clean-up |
| Custom hook? | A function called `use...`. It shares logic, not state |
| Rules of hooks? | Only at the top level, never in a condition or a loop |
| How does React update the page? | It compares the new tree with the old one and changes only the difference (**reconciliation**) |
| Controlled input? | React state holds the value. Uncontrolled: the page holds it, and you read it with a ref |
| Error boundary? | Shows something else when rendering fails. It doesn't catch errors in event handlers or async code |
| `lazy` and `Suspense`? | Load code when it's needed, and show a placeholder until it's there |
| Where does state live? | As low as you can, as high as you must. Server data in a query cache, forms local, few things global |
| Redux? | One store. Components send actions, pure reducers return a new state, selectors read it. Use Redux Toolkit. Good for state that many screens change, too much for a small app |
| Server or client rendering? | Server: the first view comes fast, and search engines see it. The page works once it's **hydrated** |
| What's new in React 19? | Server Components run on the server and send no code for themselves. Actions handle forms. `use` reads a promise or a context |

### The browser, speed and access

| Topic | Know this |
| --- | --- |
| The three measures | **LCP** under 2.5 s: the largest part is there. **INP** under 200 ms: it reacts. **CLS** under 0.1: nothing jumps |
| A slow first load | Load the main picture first and those further down later. Split the code by page, compress, use a CDN |
| A long list | Draw only the rows you can see (**virtualisation**) |
| Slow typing | Debounce, less work on each key, `useDeferredValue` |
| Layout and paint | Changing size costs most. `transform` and `opacity` are cheap |
| CSS | Inline beats id, id beats class, class beats tag, then the last one wins. Flexbox for one direction, grid for two. `border-box` counts padding in the width |
| Micro-frontends | Each team releases its part of the page alone. The price: libraries loaded twice, and looks that drift apart |
| Where to store things | `HttpOnly` cookie for the session. Local storage for small settings, never for secrets |
| Accessibility | Real buttons and labels, everything works with the keyboard, focus moves into a dialog and back, enough contrast. |

### Things they ask you to build

| Task | What they check |
| --- | --- |
| Search box with suggestions | Debounce, old answers, loading and error, arrow keys, `Escape` |
| Endless list | `IntersectionObserver`, no double loading, keeps its place |
| Board with drag and drop | Component split, state in one place, a keyboard way to move cards. Reported at Uber |
| Form with checks | Errors next to the field, no double submit |
| Star rating, tabs, dialog | Keyboard and focus |
| File tree | Recursion, open and closed state by id |
| Countdown, stopwatch | Clean up the timer. Use the clock, because intervals drift |
| `memoize` for async calls | All arguments as the key, share the running promise, forget failures. With callbacks: wrap them in a promise first |
| Many async tasks | At most n at once. Tasks that wait for others. A batch after 10 items or 50 ms. Retry with growing waits |
| Built-in functions | `map`, `reduce`, `flat`, `bind`, `Promise.all`, deep equal. Think of `this`, holes, `NaN` and circles |

**A frontend design round:** who and what (5), screens and components (8), data and state (8), API with paging and live updates (8), the hard part (10), then speed, access, errors, offline and measuring (6).

## 12. C# and .NET (new)

A Walmart candidate reported C# basics in 2026. **Have this ready:** Microsoft ended support for .NET 8 in November 2026. The long-term version is .NET 10. Support for the newer .NET 11 ends on the same day, in November 2028. Say which one you'd choose, and how you'd plan the upgrade. A complete service with tests is in guide 14 of the folder Development.

| They ask | Short answer |
| --- | --- |
| What does `await` do? | It gives the thread back while it waits, and goes on later. It doesn't start a new thread |
| Why never `.Result` or `.Wait()`? | They block a thread. Many of them starve the pool, and in older ASP.NET or a desktop app it can deadlock |
| `ConfigureAwait(false)`? | "I don't need to come back to the same context." Useful in libraries. ASP.NET Core has no such context |
| `async void`? | Only for event handlers. Nobody can wait for it or catch its errors |
| `Task` or `ValueTask`? | `ValueTask` saves memory when the answer is often there already. Await it only once |
| `CancellationToken`? | Pass it to every call, so work stops when the user leaves |
| Limit parallel calls? | `Parallel.ForEachAsync` or `SemaphoreSlim`. A `lock` can't contain an `await` |
| Class, struct, record? | Reference. Copied value. Compares by its values |
| `virtual`, `override`, `new`? | With `override` the child's version runs, also through the parent type. `new` only hides the old one |
| Boxing? | A value copied into an object on the heap. Generics avoid it |
| Delegate, event? | A type for a function. With an event, others can only subscribe. Unsubscribe, or it leaks |
| `string` or `StringBuilder`? | A string never changes, so each `+` in a loop makes a new one |
| `IEnumerable` or `IQueryable`? | Runs in memory. Becomes SQL. Filter before you call `ToList` |
| When does LINQ run? | When you walk through it, and again each time. `ToList` runs it once |
| Lifetimes in dependency injection? | **Transient** each time, **scoped** per request, **singleton** once. Never put a scoped service (such as a `DbContext`) into a singleton |
| `using` and `IDisposable`? | Frees files and connections at once and doesn't wait for the garbage collector |
| Garbage collection? | Generations 0, 1 and 2. Objects over 85,000 bytes go to the large object heap |
| The middleware pipeline? | Each part handles the request and passes it on. Order matters: errors, routing, sign-in, permission, endpoint |
| `HttpClient`? | Don't make a new one for each call, or you run out of sockets. Use `IHttpClientFactory` |
| EF Core is slow? | `AsNoTracking` for reading, `Include` or a projection against N+1, look at the SQL |
| Two people edit one row in EF Core? | A row version. The second save throws `DbUpdateConcurrencyException` |
| `Dictionary` with many threads? | `ConcurrentDictionary`. `GetOrAdd` may run your function twice, so use `Lazy` for expensive work |
| Azure Functions? | Triggers and bindings, cold start, time limits, and Durable Functions for long flows. Use the isolated worker model: the in-process one ended together with .NET 8 |

**From Java to C#:** `final` is `readonly` or `sealed`, `Optional` is a nullable type, streams are LINQ, `CompletableFuture` is `Task`, `synchronized` is `lock`, and generics keep their type at run time.

## 13. Testing and delivery (new)

More is in guide 8 of the folder Development.

| Topic | Say this |
| --- | --- |
| Test pyramid | Many fast unit tests, fewer integration tests, few tests through the screen |
| What to test | Behaviour and not code. Borders, failure, repeats, permission. Would it fail if the code were wrong? |
| Mock, stub, fake | A mock checks how it was called. A stub gives fixed answers. A fake is a small working version. Prefer fakes |
| TDD | Write a failing test, make it pass, tidy up. Good for rules and bugs, less for exploring |
| Tests that fail at random (**flaky**) | Move them out of the way the same day, then fix: waiting by time, shared data, order, the clock. In Playwright, wait for what you expect and never for seconds |
| Contract tests | Both services check the same agreement, so you find a break without starting everything |
| Coverage | It shows what's untested. It doesn't prove that the tests are good |
| Load tests | Normal, peak, far too much, and hours of normal. Watch p99 and errors |
| CI and CD | Small changes to one main branch, checked in minutes. The same build goes through every stage |
| Release and deploy | Deploying puts the code there. A **feature flag** releases it. Remove old flags |
| Rollback | Easy for code, hard for data. So first add the column, then use it, then remove the old one |
| Five numbers for delivery | How often you deploy, how long a change takes, how many fail, how fast you recover, how many deployments are unplanned repairs (**DORA**) |
| An incident | Stop the harm, one person leads, tell people every 30 minutes. Then a review without blame: what happened, why, and which check would have caught it |
| Logs, metrics, traces | What happened, how much, and where the time went. One id joins logs and traces, but never put it into a metric |

## 14. Companies, the last week and the day

### Company by company

| Company | What decides | Revise |
| --- | --- | --- |
| Google, L5 | Design sets the level. Follow-ups in coding. Then a committee reads the notes, and you look for a team | Graphs, intervals, binary search. Rate limiter, monitoring, documents. "What would you do if...?" |
| Amazon, SDE III | Leadership stories in every interview. The **Bar Raiser** *(new)* comes from outside the team | 8 to 10 stories. Real code in 30 minutes. File search, pizza, lockers. Shop, job scheduler |
| Meta, E5 | Speed: two problems in 40 minutes | Prefix sums, trees, intervals. Feed, chat, live comments. An assistant round. Conflict with numbers |
| Uber, 5a | Code that runs, and one big project | Graphs, windows, union-find. Rides, heat map, prices. Some design rounds are only a drawing |
| Atlassian, P50 | Small programs that grow, and their values | Time map, rate limiter, snake, agent ratings. Shared documents, permissions. Often a round with an assistant |
| Salesforce, LMTS | Software for sales teams | Many customers on one system, a full program, job scheduler |
| Apple, ICT4 | The team | Loading cache, publish and subscribe, file sync |
| LinkedIn, IC3 | Known problems with changes | LRU, intervals. Feed, suggestions, blocking bad addresses. Often a round with an assistant |
| Databricks, Rubrik | Threads | Your own queue, pool and lock. Key-value store, batches |
| Stripe, L3 | Real code | Bug hunt, unknown API, rule evaluator, region router. Webhooks, payments |
| Confluent, L4 | Practical coding | Last lines of a huge file, event logs |
| Nvidia, IC4 | C++ and the machine | Memory, operating systems |
| Intuit, staff | A project from home | Small, finished, tested |
| ServiceNow, Oracle | Business systems | Workflows, databases, a design in 20 minutes |
| Walmart | Java, and a test with an assistant | Spring, stock, C# if it's your language |
| Adobe, Goldman Sachs, D. E. Shaw | Basics as well as design | Part 7, Java, threads, core problems |
| Flipkart, SDE 3 | Machine coding | Splitwise, food delivery, seat booking, with a demo |

Loops change. **Ask your recruiter:** which level and rounds, in person or not, which editor and can I run code, is AI allowed, is there a low-level design or frontend round, and what is the pay range?

### The last week

| When | What to do |
| --- | --- |
| 5 days before | The company's part in `company-guide`, with its problems and designs |
| 3 days before | Nothing new any more. Your log of mistakes, the cheat sheet, that round's part here, two mocks |
| The evening before | The company's part again, the cheat sheet, and part 1. Link, camera, editor, or the way there. Paper, water, ID. Sleep |
| That morning | Part 1, one easy problem aloud, one story aloud |
| Between rounds | Eat, walk, don't discuss the last one |
| Within an hour after it | Write down the questions, at the end of `company-guide`. Thank the recruiter |
| The next day | Look up what you missed, and add it to `my-mistakes` |
| After a "no" | Ask what was missing, and when you may try again. Write it down. Then prepare the next one |

## 15. What was missing, and where it is now

I compared the guides and sheets with more than 400 interview topics and with reports from candidates in 2026. Tick a line once you can explain it aloud.

|   | Added | Where |
| --- | --- | --- |
| [ ] | JavaScript, TypeScript, React and Redux | Part 11, guide 13 |
| [ ] | C# and .NET, and the end of support for .NET 8 | Part 12, guide 14 |
| [ ] | Testing, releases and incidents, as questions | Part 13, guide 8 |
| [ ] | Spring Boot 3 and 4, Hibernate, more Java | Part 5, guide 15 |
| [ ] | Questions about C++ itself | Part 3 |
| [ ] | Sorting, spanning trees, cycles in three colours, Euler path, games, your own hash map, cost of recursion | Part 3 |
| [ ] | Problems reported in 2026: 432, 1438, 1101, 1642 | Part 3 |
| [ ] | Eleven more patterns, principles beyond SOLID, class diagrams, latches, barriers, livelock | Part 4 |
| [ ] | Seventeen more low-level designs, three of them reported in 2026 | Part 4 |
| [ ] | Sixty-four words used in system design, and seventeen more systems | Part 6 |
| [ ] | Raft, CQRS, Kubernetes, webhooks, deleting personal data, Kafka and Redis in depth, permissions, regions | Part 6 |
| [ ] | Web security: XSS, CSRF, SSRF and the others | Part 7 |
| [ ] | Agent shapes, frameworks, A2A, GraphRAG, guardrails, traces, more machine learning basics, three more designs | Part 8 |
| [ ] | "What would you do if...?", and six more moments in the room | Parts 9 and 2 |
| [ ] | Project repair with an assistant and the Karat screen, as reported by candidates | Part 10 |
| [ ] | Tools for every day, from Git and SQL to Docker, cloud and Kafka | Part 17, guides 1 to 12 |

### Corrected in the guides

Independent checks found mistakes in the guides and sheets, and they're corrected. These matter most, and interviewers like exactly these traps.

| Topic | What's right |
| --- | --- |
| Parking, daily limit | Price each 24 hours alone. 25 hours cost one full limit plus one hour, and 61 minutes are two hours |
| Seat booking | After a refund, the same booking id must never book again. A payment service charges nothing for a key it knows |
| Seats in a table | An old hold still blocks its seats. Cancel that booking first, and only then delete its seats, in one transaction. If you just delete the seats, the first customer may still pay, and the seat is sold twice |
| `tryLock` | Call `unlock` only if you got the lock. Otherwise it throws |
| Token bucket | Read the clock inside the lock, or a slow thread brings an old time |
| Comparing text in an `AtomicReference` | `compareAndSet` looks for the same object and not the same text. Use an enum |
| Notes and coins | The largest first can fail: 600 from one 500 and three 200s. Try fewer of the large ones |
| Smallest worst step ([778](https://leetcode.com/problems/swim-in-rising-water/)) | Dijkstra with the maximum. The first cell counts too, and it's marked when it leaves the queue |
| Boxes in boxes ([354](https://leetcode.com/problems/russian-doll-envelopes/)) | Equal widths from tall to short, or two of the same width count as nested |
| Job scheduler | Cancelling a job that runs right now must also stop its retries |
| Thread pool | Wait for the workers without holding the lock. A task that calls `submit` needs it |
| Logger | An interrupted thread must not lose its warning, and `close` must wait for calls that are halfway through |
| Loading cache | Catch every `Throwable`, or the waiting threads hang forever |
| Sorting riders | Measure each distance once. If values change during a sort, the order is wrong, and with 32 items or more Java may throw an error |
| Common ancestor with jumps | First lift the deeper one to the same level. Same node? Done. If not, from the largest jump down, lift both only when their ancestors differ. Then take the parent |
| Two refunds at once | Lock the payment's row first, then add them up. And use another key than the payment's |
| Save, then send an event | A crash in between loses the event. Save both in one transaction (outbox), and send it from there |
| Notifications | The key needs the channel and the device too, or an e-mail or a second phone looks like a repeat |
| Feature flags | Hash the flag's name with the user id, or the same people get every new feature first |
| Reading from Kafka | One reader for each partition is the limit inside one group. Other groups read everything again |
| Held stock | A small job must give back old holds. Refuse a count below 1, because reserving -5 would add stock |
| One viral ad | Split by a hash of the impression id and not at random, or repeats aren't noticed |
| Deleting repeated e-mails | `NULL` isn't a repeated address. Leave those rows alone |
| Posts in a feed | Keep the author with each post id, because posts are split by author |
| A company assistant | Its answer can leak data through a link or a picture |
| Fraud model | Replay a month that's at least four months old. Complaints come late |
| Judge against people (kappa) | If every label is the same, it has no answer. It isn't 1 |

**No document covers every question.** The method carries you through: ask, plan aloud, start simple, test, and say what you'd do next.

## 16. Code to write from memory

One block a day is enough. Cover it, write it on paper or in a plain editor, then compare. Everything here was run and tested: C++17, Java 17, Python, JavaScript, React, C#, and SQL on SQLite.

### C++: the core

#### First value that works

If even `hi` may fail, check `works(hi)` first.

```cpp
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
```

#### Longest stretch that keeps a rule

```cpp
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
```

#### Stretches that add up to k

```cpp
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
```

#### Next greater item

```cpp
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
```

#### Maximum of every window

```cpp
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
```

#### BFS

```cpp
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
```

#### Topological sort

```cpp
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
```

#### Union-find

```cpp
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
```

#### Dijkstra

```cpp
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
```

#### Backtracking without repeats

```cpp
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
```

#### Longest rising subsequence

```cpp
int longestRising(const vector<int>& a) {
    vector<int> tail;             // smallest end for each length
    for (int x : a) {
        auto it = lower_bound(tail.begin(), tail.end(), x);
        if (it == tail.end()) tail.push_back(x);
        else *it = x;
    }
    return int(tail.size());
}
```

#### Knapsack, and fewest coins

```cpp
// best starts at 0 everywhere
for (int i = 0; i < n; ++i)       // each item once: down
  for (int c = cap; c >= weight[i]; --c)
    best[c] = max(best[c],
           best[c - weight[i]] + value[i]);
// need[0] = 0, and total + 1 everywhere else
for (int coin : coins)                  // used again: up
  for (int s = coin; s <= total; ++s)
    need[s] = min(need[s], need[s - coin] + 1);
```

#### Edit distance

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

#### Trees

```cpp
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
```

#### Lists

```cpp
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
```

#### Merge intervals

```cpp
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
```

#### Search a rotated array

```cpp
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
```

#### Trie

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

#### LRU cache

```cpp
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
```

### C++: the new topics (new)

#### Merge sort that counts pairs in the wrong order

```cpp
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
```

#### Shortest stretch with a sum of at least k

```cpp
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
```

#### Cycle in a directed graph

```cpp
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
```

#### Two sides

```cpp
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
```

#### Cheapest way to connect everything

```cpp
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
```

#### Every pair of nodes

```cpp
// d[i][i] = 0. No link: 1e15, so a sum can't overflow
for (int k = 0; k < n; ++k)   // the middle stop first
    for (int i = 0; i < n; ++i)
        for (int j = 0; j < n; ++j)
            d[i][j] = min(d[i][j], d[i][k] + d[k][j]);
```

#### Use every ticket once

```cpp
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
```

#### Your own hash map

```cpp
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
```

#### gcd, powers, primes

```cpp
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
```

#### Fair choices

```cpp
// A fair shuffle. pick includes both ends.
for (int i = n - 1; i > 0; --i)
  swap(a[i], a[pick(0, i)]);
// Keep k items of a stream, each equally likely.
if (seen < k) kept.push_back(x);
else if (int i = pick(0, seen); i < k) kept[i] = x;
++seen;
```

#### Texts in one string

```cpp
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
```

### Java: threads and design

#### Blocking queue

```java
class BlockingQ<T> {
    private final Deque<T> items = new ArrayDeque<>();
    private final int capacity;
    private final Lock lock = new ReentrantLock();
    private final Condition notFull = lock.newCondition();
    private final Condition notEmpty = lock.newCondition();
    BlockingQ(int capacity) { this.capacity = capacity; }

    void put(T item) throws InterruptedException {
        lock.lock();
        try {
            while (items.size() == capacity) notFull.await();
            items.addLast(item);
            notEmpty.signal();
        } finally { lock.unlock(); }
    }
    T take() throws InterruptedException {
        lock.lock();
        try {
            while (items.isEmpty()) notEmpty.await();
            T item = items.removeFirst();
            notFull.signal();
            return item;
        } finally { lock.unlock(); }
    }
}
```

#### Never below zero

```java
class Stock {
    private final AtomicInteger left;
    Stock(int count) { left = new AtomicInteger(count); }
    boolean reserve(int count) {         // never below zero
        if (count < 1)
            throw new IllegalArgumentException("count");
        int now = left.get();
        while (now >= count) {
            if (left.compareAndSet(now, now - count))
                return true;
            now = left.get();            // someone was faster
        }
        return false;
    }
}
```

#### Token bucket

```java
class TokenBucket {                      // one for each client
    private final double size, perNano;
    private double tokens;
    private long last;
    TokenBucket(double size, double perSecond, long now) {
        this.size = tokens = size;
        this.perNano = perSecond / 1e9;
        last = now;
    }
    synchronized boolean allow(LongSupplier clock) {
        long now = clock.getAsLong();    // inside the lock
        tokens += (now - last) * perNano;
        tokens = Math.min(size, tokens);
        last = now;
        if (tokens < 1) return false;
        tokens--;
        return true;
    }
}
```

#### LRU cache in eight lines

```java
class Lru<K, V> extends LinkedHashMap<K, V> {
    private final int capacity;
    Lru(int capacity) {
        super(16, 0.75f, true);          // true: order of last use
        this.capacity = capacity;
    }
    @Override
    protected boolean removeEldestEntry(
            Map.Entry<K, V> eldest) {
        return size() > capacity;
    }
}   // even get changes the order, so lock reads as well
```

#### Threads that take turns (new)

```java
class InTurn {                           // threads 0 to n - 1
    private final int threads;
    private int turn;
    InTurn(int threads) { this.threads = threads; }

    synchronized void run(int me, Runnable print)
            throws InterruptedException {
        while (turn != me) wait();
        try { print.run(); }
        finally {                        // even if it fails
            turn = (turn + 1) % threads;
            notifyAll();                 // notify: wrong one
        }
    }
}
```

#### Circuit breaker (new)

```java
class CircuitBreaker {
    private final int limit;             // failures in a row
    private final long rest;             // nanoseconds
    private final LongSupplier clock;
    private int failures, round;
    private long openedAt;
    private boolean open, trial;

    CircuitBreaker(int limit, Duration rest,
                   LongSupplier clock) {
        this.limit = limit;
        this.rest = rest.toNanos();
        this.clock = clock;
    }
    <T> T call(Supplier<T> work, Supplier<T> fallback) {
        int mine = enter();
        if (mine < 0) return fallback.get();
        T result = null;
        boolean ok = false;
        try {
            result = work.get();         // no lock held here
            ok = true;
        } catch (RuntimeException e) {   // plan B comes below
        } finally { finished(mine, ok); }     // Errors too
        return ok ? result : fallback.get();
    }
    private synchronized int enter() {   // -1: don't call
        if (!open) return round;
        if (trial || clock.getAsLong() - openedAt < rest)
            return -1;
        trial = true;                    // half open: one test
        return ++round;
    }
    private synchronized void finished(int mine,
                                       boolean ok) {
        if (mine != round) return;       // an old call
        trial = false;
        failures = ok ? 0 : failures + 1;
        open = failures >= limit;        // or open again
        if (open) {
            openedAt = clock.getAsLong();
            round++;
        }
    }
}
```

#### Connection pool (new)

```java
class Pool<T> {
    private final Semaphore free;
    private final Deque<T> idle =
        new ConcurrentLinkedDeque<>();
    private final Supplier<T> open;
    private final Predicate<T> healthy;
    private final Consumer<T> close;

    Pool(int size, Supplier<T> open,
         Predicate<T> healthy, Consumer<T> close) {
        free = new Semaphore(size);
        this.open = open;
        this.healthy = healthy;
        this.close = close;
    }

    // Pass the work in: nobody forgets to give it back.
    <R> R use(Duration wait, Function<T, R> work)
            throws InterruptedException {
        if (!free.tryAcquire(wait.toNanos(),
                             TimeUnit.NANOSECONDS))
            throw new IllegalStateException("all are busy");
        try {
            T c = idle.pollFirst();
            if (c != null && !healthy.test(c)) {
                close.accept(c);
                c = null;
            }
            if (c == null) c = open.get();
            boolean ok = false;
            try {
                R result = work.apply(c);
                ok = true;
                return result;
            } finally {
                if (ok) idle.addFirst(c);
                else close.accept(c);    // or it leaks
            }
        } finally {
            free.release();              // always, or the pool shrinks
        }
    }
}
```

#### Agent ratings (new)

```java
class Ratings {
    private record Score(long sum, long count) {
        Score plus(Score s) {
            return new Score(sum + s.sum, count + s.count);
        }
    }
    private final Map<String, Score> byAgent =
        new HashMap<>();

    synchronized void add(String agent, int stars) {
        if (stars < 1 || stars > 5)
            throw new IllegalArgumentException("stars");
        byAgent.merge(agent, new Score(stars, 1),
                      Score::plus);
    }
    synchronized List<String> best(int k) {
        return byAgent.entrySet().stream()
            .sorted(Ratings::compare).limit(k)
            .map(Map.Entry::getKey).toList();
    }
    private static int compare(Map.Entry<String, Score> a,
                               Map.Entry<String, Score> b) {
        Score x = a.getValue(), y = b.getValue();
        int c = Long.compare(y.sum * x.count,
                             x.sum * y.count);
        if (c == 0) c = Long.compare(y.count, x.count);
        return c != 0 ? c : a.getKey().compareTo(b.getKey());
    }   // averages without dividing, then votes, then name
}
```

#### Rule evaluator (new)

```java
// country == IN AND (amount > 500 OR new == yes)
class Rule {
    private final Deque<String> words;
    private Rule(String text) {
        text = text.replace("(", " ( ").replace(")", " ) ");
        words = new ArrayDeque<>(
            List.of(text.trim().split("\\s+")));
    }
    static Predicate<Map<String, String>> parse(
            String text) {
        Rule r = new Rule(text);
        var rule = r.either();
        if (!r.words.isEmpty())
            throw new IllegalArgumentException("extra words");
        return rule;
    }
    private Predicate<Map<String, String>> either() {
        var left = both();               // OR binds loosest
        while (take("OR")) left = left.or(both());
        return left;
    }
    private Predicate<Map<String, String>> both() {
        var left = one();
        while (take("AND")) left = left.and(one());
        return left;
    }
    private Predicate<Map<String, String>> one() {
        if (take("(")) {
            var inner = either();
            if (!take(")"))
                throw new IllegalArgumentException("no )");
            return inner;
        }
        String field = next(), op = next(), value = next();
        return switch (op) {
            case "==" -> row -> value.equals(row.get(field));
            case "!=" -> row -> !value.equals(row.get(field));
            case ">" -> {
                long min = Long.parseLong(value);
                yield row -> row.containsKey(field)
                    && Long.parseLong(row.get(field)) > min;
            }
            default -> throw new IllegalArgumentException(op);
        };
    }
    private boolean take(String word) {
        if (!word.equals(words.peek())) return false;
        words.pop();
        return true;
    }
    private String next() {
        if (words.isEmpty())
            throw new IllegalArgumentException("too short");
        return words.pop();
    }
}
```

### JavaScript and React (new)

#### What does this print?

```js
console.log(1);
setTimeout(() => console.log(2), 0);
Promise.resolve().then(() => console.log(3));
queueMicrotask(() => console.log(4));
console.log(5);              // prints 1 5 3 4 2
```

#### Debounce and throttle

```js
function debounce(fn, ms) {            // wait until it's quiet
  let timer;
  return function (...args) {
    clearTimeout(timer);
    timer = setTimeout(() => fn.apply(this, args), ms);
  };
}
function throttle(fn, ms) {            // first now, last later
  let last = -Infinity, timer;
  return function (...args) {
    clearTimeout(timer);
    const run = () => {
      last = performance.now();
      fn.apply(this, args);
    };
    const wait = last + ms - performance.now();
    if (wait <= 0) run();
    else timer = setTimeout(run, wait);
  };
}
```

#### Remember async results

```js
function memoizeAsync(load) {          // asked at Uber
  const saved = new Map();
  return (...args) => {                // plain values
    const key = JSON.stringify(args);
    if (!saved.has(key)) {
      const p = (async () => load(...args))();
      saved.set(key, p);               // the promise itself
      p.catch(() => saved.delete(key)); // not a failure
    }
    return saved.get(key);
  };
}
```

#### Promise.all

```js
function all(items) {                  // Promise.all
  return new Promise((resolve, reject) => {
    items = [...items];                // a Set works too
    const out = new Array(items.length);
    let left = items.length;
    if (left === 0) resolve(out);
    items.forEach((item, i) =>
      Promise.resolve(item).then((value) => {
        out[i] = value;                // keep the order
        if (--left === 0) resolve(out);
      }, reject));
  });
}
```

#### At most n at a time

```js
async function runLimited(tasks, limit) {
  if (!(limit >= 1)) throw new RangeError("limit");
  const out = new Array(tasks.length);
  let next = 0;
  const worker = async () => {
    while (next < tasks.length) {
      const i = next++;                // safe: one thread
      try { out[i] = await tasks[i](); }
      catch (e) { next = tasks.length; throw e; } // stop
    }
  };
  const count = Math.min(limit, tasks.length);
  const all = Array.from({ length: count }, worker);
  await Promise.all(all);
  return out;
}
```

#### Events

```js
class Emitter {
  #handlers = new Map();
  on(name, fn) {
    const list = this.#handlers.get(name) ?? new Set();
    const entry = { fn };              // may come twice
    this.#handlers.set(name, list.add(entry));
    return () => list.delete(entry);   // to unsubscribe
  }
  emit(name, ...args) {
    const list = this.#handlers.get(name) ?? [];
    for (const { fn } of [...list]) fn(...args);
  }
}
```

#### Search box: no old answers

```js
function useSuggestions(text, wait = 300) {
  const [state, setState] = useState({ items: [] });
  useEffect(() => {
    if (!text) { setState({ items: [] }); return; }
    setState(({ items }) => ({ items, loading: true }));
    const stop = new AbortController();
    const timer = setTimeout(async () => {
      try {
        const answer = await fetch(
          "/suggest?q=" + encodeURIComponent(text),
          { signal: stop.signal });
        if (!answer.ok) throw new Error(answer.status);
        setState({ items: await answer.json() });
      } catch (error) {
        if (error.name !== "AbortError")
          setState({ items: [], error });
      }
    }, wait);
    return () => {               // runs before the next effect
      clearTimeout(timer);       // still typing: don't ask
      stop.abort();              // old request: ignore its answer
    };
  }, [text, wait]);
  return state;                  // items, loading, error
}
```

### C# (new)

#### LINQ runs late

```csharp
var numbers = new List<int> { 1, 2, 3 };
var big = numbers.Where(n => n > 1);   // not run yet
numbers.Add(4);
print(big.Count());                    // 3: it runs now
```

#### Wait for two things at once

```csharp
// Start both, then wait for both.
var user = GetUserAsync(id, token);
var orders = GetOrdersAsync(id, token);
await Task.WhenAll(user, orders);
return new Page(await user, await orders);
```

#### At most 10 at a time

```csharp
// At most 10 calls at a time.
var options = new ParallelOptions {
    MaxDegreeOfParallelism = 10,
    CancellationToken = token
};
await Parallel.ForEachAsync(ids, options,
    async (id, stop) => await SendAsync(id, stop));
```

### Python for AI rounds

#### Attention

```python
def softmax(x):
    e = np.exp(x - x.max(axis=-1, keepdims=True))
    return e / e.sum(axis=-1, keepdims=True)

def self_attention(x, Wq, Wk, Wv):   # one row per token
    q, k, v = x @ Wq, x @ Wk, x @ Wv
    scores = q @ k.T / np.sqrt(k.shape[-1])
    later = np.triu(np.ones(scores.shape, dtype=bool), 1)
    scores = np.where(later, -np.inf, scores)
    return softmax(scores) @ v       # no look at the future
```

#### Join two result lists

```python
def fuse(rankings, k=60):            # reciprocal rank fusion
    score = defaultdict(float)
    for ranking in rankings:
        for place, doc in enumerate(ranking, 1):
            score[doc] += 1 / (k + place)
    return sorted(score, key=score.get, reverse=True)
```

#### Agreement beyond luck

```python
def kappa(a, b):                     # agreement beyond luck
    n = len(a)
    agree = sum(x == y for x, y in zip(a, b)) / n
    left, right = Counter(a), Counter(b)
    luck = sum(left[t] * right[t] for t in left) / n ** 2
    if luck == 1:                    # one label: no answer
        return float("nan")
    return (agree - luck) / (1 - luck)
```

#### Agent loop

```python
def run_agent(model, tools, goal, max_steps=8):
    chat = [{"role": "user", "content": goal}]
    seen = Counter()
    for _ in range(max_steps):       # and money, time
        reply = model(chat)
        chat.append({"role": "assistant", **reply})
        if not reply["calls"]:
            return reply["text"]
        for call in reply["calls"]:
            name, args = call["name"], call["args"]
            key = json.dumps([name, args], sort_keys=True)
            seen[key] += 1
            try:
                if seen[key] > 2:
                    raise ValueError("tried twice")
                # check rights and ask for approval here
                result = tools[name](**args)
            except Exception as e:   # tell the model
                result = f"error: {e!r}"
            chat.append({"role": "tool", "id": call["id"],
                         "content": str(result)})
    raise RuntimeError("too many steps")
```

### SQL (new)

```sql
-- Everyone below manager 1, with their level
WITH RECURSIVE team AS (
    SELECT id, name, 0 AS level
    FROM employees WHERE id = 1
    UNION ALL
    SELECT e.id, e.name, t.level + 1
    FROM employees AS e
    JOIN team AS t ON e.manager_id = t.id
)
SELECT name, level FROM team WHERE level > 0;
-- Longest run of days in a row, for each user
-- PostgreSQL. In MySQL: DATE_SUB(day, INTERVAL n DAY)
SELECT user_id, MAX(days) AS longest
FROM (SELECT user_id, COUNT(*) AS days
      FROM (SELECT user_id,
                   day - CAST(ROW_NUMBER() OVER (
                       PARTITION BY user_id
                       ORDER BY day) AS INTEGER) AS run
            FROM (SELECT DISTINCT user_id, day
                  FROM logins) AS d) AS marked
      GROUP BY user_id, run) AS runs
GROUP BY user_id;       -- the difference stays the same
-- Change since the month before. Needs every month
SELECT month, cents,
       cents - LAG(cents) OVER (ORDER BY month) AS diff
FROM sales;
```

## 17. Tools for every day (new)

The short form of guides 1 to 12 in the folder Development. The number in front is the guide. Guides 13, 14 and 15 belong to parts 11, 12 and 5.

### What do you do when...?

|   | It happens | Do this |
| --- | --- | --- |
| 1 | You've lost a commit | `git reflog`, then `git branch rescue "HEAD@{1}"`. After a bad rebase: `"mybranch@{1}"` |
| 1 | A bad commit is on `main` | `git revert`. Never `reset` a branch that others use |
| 1 | You must force a push | `git push --force-with-lease --force-if-includes`, on your own branch only |
| 1 | Something broke, nobody knows when | `git bisect run ./test.sh`: a thousand commits, ten tests |
| 1 | You pushed a password | Change the password first. Only then clean the history |
| 2 | A query is slow | `EXPLAIN (ANALYZE, BUFFERS)`, which really runs it. Look for a full scan, a wrong guess about the rows, a sort on disk |
| 2 | Two people buy the last piece | `SET pieces = pieces - 1 WHERE id = 5 AND pieces >= 1`. "UPDATE 0" means sold out. Or `FOR UPDATE`. Or a version column |
| 2 | Many workers share one list of jobs | `FOR UPDATE SKIP LOCKED` |
| 2 | A huge table must change | Add the new column, write both, fill it in parts, read the new one, remove the old one |
| 3 | Refused, timeout or reset? | Nobody listens there. No answer, often a firewall. It was open, and the other side cut it |
| 3 | 502, 503 or 504? | The proxy got no usable answer. Nobody is available. It waited too long |
| 3 | A CORS error, but `curl` works | Only browsers check it. The server must allow the other site, by its exact address if cookies are used |
| 4 | The disk is full, although you deleted the log | A process still has it open: `lsof +L1`, then restart that process |
| 4 | High load, but the CPU has nothing to do | Threads wait for the disk: `iostat -xz 1`, state `D` |
| 5 | A server is slow. The first minute | `uptime`, `dmesg`, `vmstat 1`, `top`, `free -h`, `iostat -xz 1`, `df -h`, `ss -s`. Then the last errors in the log |
| 5 | Who sends the most requests? | `awk '{print $1}' access.log \| sort \| uniq -c \| sort -rn \| head` |
| 6 | A container can't be reached | Is the port published? Does the program listen on `0.0.0.0`? Inside, `localhost` is the container itself |
| 6 | It ended with 137 | 128 + 9: killed. Too little memory, or too slow to stop |
| 7 | `CrashLoopBackOff` | `kubectl logs --previous`. A missing setting, no database, or a liveness check that's too strict |
| 7 | `Pending`, `ImagePullBackOff` | No node fits: look at the events. A wrong name, or no password for the registry |
| 7 | Errors during each release | `preStop` for five seconds, then finish the work after `SIGTERM`. And `maxUnavailable: 0` |
| 8 | The release is bad | Go back first, look for the reason afterwards. A flag is the fastest way |
| 9 | The errors jump up | Since when? What was released just before? Take it back. Who has it, and which part does it come from? |
| 9 | Java hangs | `jcmd <pid> Thread.print`, three times. A deadlock is named at the very end |
| 10 | The same request comes twice | A key from the client, saved with the customer and the answer in the same transaction |
| 11 | The bill has doubled | Costs by service and by day. A test nobody switched off, logs at the finest level, data between regions |
| 12 | The lag in Kafka grows | One partition: a busy key, or a message that always fails. All: more readers, up to the number of partitions |
| 12 | 10,000 requests miss the same key | Let one load it, and the others wait or get the old value |

### Questions they ask

|   | They ask | Short answer |
| --- | --- | --- |
| 1 | Merge or rebase? | Merge keeps what really happened. Rebase makes a straight line of new commits. Rebase only your own work |
| 2 | Which index? | First the columns you compare with `=`, then the one you sort by or search a range in |
| 3 | You type an address. What happens? | DNS. TCP (SYN, SYN-ACK, ACK). TLS. HTTP to a load balancer. The app asks cache and database |
| 4 | When is there a deadlock? | Only one can hold it, hold one and wait, nobody can take it away, a circle. Always lock in the same order |
| 4 | Why are rows faster than columns? | The CPU loads 64 bytes at once, so the neighbours come for free. Measured: 15 times |
| 6 | What is a container? | A normal process. Namespaces limit what it sees, and cgroups what it uses |
| 6 | What makes a good Dockerfile? | Two `FROM`. Libraries before the source. Not root. Fixed versions. No secret in any layer |
| 7 | What happens after `kubectl apply`? | API server, etcd, deployment, replica set, scheduler, kubelet, readiness check, service |
| 7 | Liveness or readiness? | Restart it, or send no traffic. Liveness must never check the database |
| 8 | Rolling, blue-green, canary? | Piece by piece. All at once, with a fast way back. A few people first, if you have numbers to judge by |
| 9 | SLI, SLO, error budget? | What you measure. Your goal. What's left: 99.9% allows 43 minutes a month with everything down |
| 10 | 401, 403 or 404? | I don't know you. You may not. And 404 if nobody should learn that it exists |
| 10 | How does OAuth with PKCE work? | Send the user away with the hash of a secret. A code comes back. Exchange the code and the secret for tokens |
| 10 | Is this webhook genuine? | HMAC over time and body, as bytes. Compare in constant time. Refuse what's older than five minutes |
| 11 | RTO and RPO? | How soon you're back. How much data you may lose |
| 12 | Is a lock in Redis safe? | `SET key id NX PX 30000`, and delete only your own. Good against double work. For money, use the database |
| 12 | How does Kafka keep the order? | Within a partition. The same key goes to the same partition |

### The same thing at Azure, AWS and Google

| What it is | Azure | AWS | Google Cloud |
| --- | --- | --- | --- |
| Containers, Kubernetes | Container Apps, AKS | ECS on Fargate, EKS | Cloud Run, GKE |
| Functions | Azure Functions | Lambda | Cloud Run functions |
| Files | Blob Storage | S3 | Cloud Storage |
| SQL, key-value | Azure SQL, Cosmos DB | Aurora, DynamoDB | Cloud SQL, Bigtable |
| Queue, tell many, event log | Service Bus, Event Grid, Event Hubs | SQS, SNS, Kinesis | Pub/Sub, Eventarc |
| Cache, CDN, DNS | Managed Redis, Front Door, Azure DNS | ElastiCache, CloudFront, Route 53 | Memorystore, Cloud CDN, Cloud DNS |
| Rights, secrets, logs | Entra ID, Key Vault, Monitor | IAM, Secrets Manager, CloudWatch | IAM, Secret Manager, Observability |
