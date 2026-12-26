#pragma once
#include <algorithm>
#include <array>
#include <climits>
#include <cstdint>
#include <deque>
#include <functional>
#include <iostream>
#include <iterator>
#include <list>
#include <map>
#include <numeric>
#include <queue>
#include <random>
#include <set>
#include <sstream>
#include <stack>
#include <stdexcept>
#include <string>
#include <unordered_map>
#include <unordered_set>
#include <utility>
#include <vector>
using namespace std;

struct Node { int val; Node *left = nullptr, *right = nullptr; explicit Node(int v) : val(v) {} };
struct ListNode { int val; ListNode* next = nullptr; explicit ListNode(int v) : val(v) {} };
