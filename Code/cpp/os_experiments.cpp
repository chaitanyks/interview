// Small experiments for the operating systems guide: a queue between threads, and why the order in memory matters.
// Windows, in the "x64 Native Tools" prompt:  cl /O2 /EHsc /std:c++17 os_experiments.cpp
// Linux and Mac:  g++ -O2 -std=c++17 -pthread os_experiments.cpp -o os_experiments
#include <algorithm>
#include <chrono>
#include <condition_variable>
#include <iostream>
#include <mutex>
#include <queue>
#include <set>
#include <thread>
#include <vector>
using namespace std;

template <class T>
class BlockingQueue {
    queue<T> items;
    size_t capacity;
    mutex m;
    condition_variable notFull, notEmpty;
public:
    explicit BlockingQueue(size_t capacity) : capacity(capacity) {}
    void put(T item) {
        unique_lock lock(m);
        notFull.wait(lock, [&] { return items.size() < capacity; });    // looks again after waking
        items.push(move(item));
        notEmpty.notify_one();
    }
    T take() {
        unique_lock lock(m);
        notEmpty.wait(lock, [&] { return !items.empty(); });
        T item = move(items.front());
        items.pop();
        notFull.notify_one();
        return item;
    }
};

long long byRows(const vector<vector<int>>& a) {
    long long sum = 0;
    for (size_t r = 0; r < a.size(); ++r)
        for (size_t c = 0; c < a[0].size(); ++c) sum += a[r][c];     // neighbours in memory
    return sum;
}
long long byColumns(const vector<vector<int>>& a) {
    long long sum = 0;
    for (size_t c = 0; c < a[0].size(); ++c)
        for (size_t r = 0; r < a.size(); ++r) sum += a[r][c];        // jumps to another row each time
    return sum;
}

template <class F>
double best(F work) {                                                // the best of five runs, in milliseconds
    double ms = 1e9;
    for (int i = 0; i < 5; ++i) {
        auto start = chrono::steady_clock::now();
        work();
        ms = min(ms, chrono::duration<double, milli>(chrono::steady_clock::now() - start).count());
    }
    return ms;
}

bool queueWorks() {                                                  // 4 threads put, 4 take: nothing lost, nothing twice
    BlockingQueue<int> q(5);
    mutex m;
    multiset<int> got;
    vector<thread> all;
    for (int p = 0; p < 4; ++p)
        all.emplace_back([&, p] { for (int i = 0; i < 5000; ++i) q.put(p * 5000 + i); });
    for (int c = 0; c < 4; ++c)
        all.emplace_back([&] {
            for (int i = 0; i < 5000; ++i) {
                int x = q.take();
                lock_guard lock(m);
                got.insert(x);
            }
        });
    for (auto& t : all) t.join();
    return got.size() == 20000 && set<int>(got.begin(), got.end()).size() == 20000;
}

int main() {
    cout << "queue: " << (queueWorks() ? "20,000 items, each exactly once" : "FAILED") << endl;

    vector<vector<int>> a(8000, vector<int>(8000, 1));
    volatile long long sink = 0;
    double rows = best([&] { sink = byRows(a); }), columns = best([&] { sink = byColumns(a); });
    cout << "64 million numbers: by rows " << rows << " ms, by columns " << columns << " ms, " << columns / rows << " times slower" << endl;

    struct alignas(64) Own { volatile long long value = 0; };        // each on its own cache line
    vector<Own> apart(4);
    volatile long long together[4] = {};
    auto count = [](auto add) {
        vector<thread> all;
        for (int i = 0; i < 4; ++i) all.emplace_back([=] { for (int k = 0; k < 50'000'000; ++k) add(i); });
        for (auto& t : all) t.join();
    };
    double near = best([&] { count([&](int i) { together[i] = together[i] + 1; }); });
    double far = best([&] { count([&](int i) { apart[i].value = apart[i].value + 1; }); });
    cout << "4 counters side by side " << near << " ms, each on its own cache line " << far << " ms" << endl;
}
