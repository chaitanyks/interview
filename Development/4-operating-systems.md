# Operating systems

> Processes, memory, threads and files: how they work, what you see when something goes wrong, and what interviewers ask. The measured numbers come from the small program in `Code\cpp`.

**Contents**

- [1. The big picture](#1-the-big-picture)
- [2. Processes and threads](#2-processes-and-threads)
  - [2.1 The difference](#21-the-difference)
  - [2.2 The states](#22-the-states)
  - [2.3 Who runs next?](#23-who-runs-next)
  - [2.4 How a program starts and ends on Linux](#24-how-a-program-starts-and-ends-on-linux)
  - [2.5 How processes talk to each other](#25-how-processes-talk-to-each-other)
- [3. Memory](#3-memory)
  - [3.1 Virtual memory](#31-virtual-memory)
  - [3.2 Stack and heap](#32-stack-and-heap)
  - [3.3 When memory is full](#33-when-memory-is-full)
  - [3.4 Why the order in memory matters](#34-why-the-order-in-memory-matters)
- [4. Threads that work together](#4-threads-that-work-together)
  - [4.1 The tools](#41-the-tools)
  - [4.2 A queue between threads, in C++](#42-a-queue-between-threads-in-c)
  - [4.3 Deadlock](#43-deadlock)
  - [4.4 Three classic puzzles](#44-three-classic-puzzles)
- [5. Files, and waiting for them](#5-files-and-waiting-for-them)
  - [5.1 What a file is](#51-what-a-file-is)
  - [5.2 What happens when you write](#52-what-happens-when-you-write)
  - [5.3 Four ways to wait](#53-four-ways-to-wait)
- [6. Virtual machines and containers](#6-virtual-machines-and-containers)
- [7. "What do you do when...?"](#7-what-do-you-do-when)
  - [7.1 The CPU is at 100%](#71-the-cpu-is-at-100)
  - [7.2 There's hardly any free memory](#72-theres-hardly-any-free-memory)
  - [7.3 The load is high, but the CPU has nothing to do](#73-the-load-is-high-but-the-cpu-has-nothing-to-do)
  - [7.4 "Too many open files"](#74-too-many-open-files)
  - [7.5 The disk is full, but I've deleted the large log](#75-the-disk-is-full-but-ive-deleted-the-large-log)
  - [7.6 A process won't stop](#76-a-process-wont-stop)
  - [7.7 My container ended with code 137](#77-my-container-ended-with-code-137)
  - [7.8 How many threads should the pool have?](#78-how-many-threads-should-the-pool-have)
- [8. Questions they ask](#8-questions-they-ask)
- [9. Practise: 30 minutes](#9-practise-30-minutes)

## 1. The big picture

The **kernel** is the part of the operating system that may touch the hardware. Your program runs in **user mode**, and asks the kernel for everything else: files, memory, network, new processes. Such a request is a **system call**. It costs more than a normal call, because the CPU switches to the kernel and back.

| Job | What the system does for you |
| --- | --- |
| CPU | Decides who runs next, and for how long |
| Memory | Gives each process its own space, and keeps others out |
| Files | Turns blocks on a disk into files and folders with rights |
| Devices | Hides the differences behind the same few calls: open, read, write, close |

## 2. Processes and threads

### 2.1 The difference

|   | Process | Thread |
| --- | --- | --- |
| Memory | Its own | Shared with the other threads of the process |
| Has its own | Address space, open files, rights | Stack, registers, place in the program |
| To make one | Slower | Faster |
| To talk to another | Through the system: pipe, socket, shared memory | Through a variable, so you need locks |
| If it crashes | The others live on | A memory fault ends the whole process |

**When do you use which?** Processes for safety, as a browser does for its tabs. Threads when they work on the same data.

### 2.2 The states

![A process is new, then ready, then running. From running it goes back to ready when its time is up, or to waiting when it needs the disk or a lock, and from waiting to ready when the answer is there. In the end it has finished.](images/operating-the-states.png)

*Most threads of a web server are waiting nearly all the time.*

- **Zombie:** it has finished, but its parent hasn't asked for the result yet. It only takes up a line in the table. Many of them mean that the parent has a bug.
- **Orphan:** the parent died first. Process 1 takes over and cleans up.

### 2.3 Who runs next?

The system lets each thread run for a few milliseconds, then takes the CPU away again (**preemptive**).

| Idea | In one line |
| --- | --- |
| First come, first served | Simple. One long job makes everybody wait |
| Shortest job first | The shortest average wait. But you don't know the length, and long jobs may never run |
| Round robin | Everybody gets a short turn. Too short, and only switching is left |
| Priority | Important ones first. Waiting must raise the priority, or some never run (**starvation**) |
| Fair share | Whoever has had the least gets the next turn. Linux did this until 6.6. Now the earliest deadline wins, among those that are still owed time (*EEVDF*) |

A **context switch** costs a few microseconds. The larger price comes afterwards: the caches are full of the other thread's data.

### 2.4 How a program starts and ends on Linux

`fork` makes a copy of the process, and `exec` loads the new program into it. The copy is cheap, because both share the same memory until one of them writes (**copy-on-write**).

| Signal | Number | Sent by | Can the program react? |
| --- | --- | --- | --- |
| SIGTERM | 15 | `kill`, `docker stop`, Kubernetes | Yes: finish your work and go |
| SIGINT | 2 | Ctrl and C | Yes |
| SIGKILL | 9 | `kill -9`, out of memory | **No.** It can't tidy up |
| SIGSEGV | 11 | The kernel | It touched memory that isn't its own |
| SIGHUP | 1 | The terminal closes | Yes. Many servers read their settings again |

An exit code above 128 means "ended by a signal": **137** = 128 + 9, **143** = 128 + 15, **139** = 128 + 11.

### 2.5 How processes talk to each other

| Way | Good for |
| --- | --- |
| Pipe | One writes, one reads: `cat log \| grep error` |
| Socket | Also between machines. The usual way between services |
| Shared memory | The fastest, because nothing is copied. You need locks |
| Message queue | Complete messages, and the reader may come later |
| File | Simple, slow, and good for large results |

## 3. Memory

### 3.1 Virtual memory

Each process believes that it has the whole memory to itself. The system cuts memory into **pages** of 4 KB, and a **page table** says where each page really is. The CPU remembers recent answers in a small, fast table, the **TLB**.

What it's good for: processes can't see each other's memory, a program may use more than there is, and shared libraries are loaded only once.

A **page fault** happens when a page isn't there yet. If it only has to be connected, that's quick. If it must come from the disk, it's about a thousand times slower than memory. When the system does almost nothing else but load pages, that's **thrashing**.

### 3.2 Stack and heap

|   | Stack | Heap |
| --- | --- | --- |
| Holds | Local variables and return addresses | Everything that lives longer |
| Cleaned up | By itself, when the function ends | By you, or by the garbage collector |
| Speed | Very fast: only a pointer moves | Slower: it must look for a free place |
| Size | Small and fixed, 1 to 8 MB for each thread | As much as the machine has |
| Typical fault | Stack overflow after deep recursion | A leak, or using memory that's already freed |

### 3.3 When memory is full

The system first drops file pages that it can read again. Then it moves pages to the disk (**swap**). In the end, Linux picks a process and ends it (**OOM killer**). In a container, the same happens at the container's own limit.

**Which page has to go?** The best choice would be the one that's needed last, but nobody knows the future. **LRU** takes the one that wasn't used for the longest time. Real systems use a cheaper version with one mark for each page (**clock**). With the simple rule "oldest first", more memory can even mean more faults (Bélády's anomaly).

### 3.4 Why the order in memory matters

| From | Takes about | From | Takes about |
| --- | --- | --- | --- |
| L1 cache | 1 ns | SSD | 100,000 ns |
| L2 cache | 4 ns | Same data centre and back | 500,000 ns |
| Memory | 100 ns | Another continent and back | 150,000,000 ns |

The CPU always fetches **64 bytes** at once, a cache line (128 on Apple's chips). So neighbours come for free. We added up 64 million numbers in a table, once along the rows and once along the columns:

```cpp
for (size_t r = 0; r < a.size(); ++r)
    for (size_t c = 0; c < a[0].size(); ++c) sum += a[r][c];     // neighbours: 43 ms

for (size_t c = 0; c < a[0].size(); ++c)
    for (size_t r = 0; r < a.size(); ++r) sum += a[r][c];        // jumps: 646 ms
```

The same number of steps, and **15 times slower**. That's also why a `vector` usually beats a `list`.

**False sharing:** four threads each counted in their own variable. With the four variables next to each other, it took 3 to 20 times as long as with 64 bytes between them. The CPUs kept taking the same cache line away from each other.

## 4. Threads that work together

### 4.1 The tools

A **race** means that the result depends on who's faster. The lines that only one thread may run at a time are the **critical section**.

| Tool | What it does | Use it for |
| --- | --- | --- |
| Mutex | One gets in, and only the owner opens it again | Almost everything |
| Semaphore | Up to n get in, and anyone can add a place | A pool of ten connections |
| Condition variable | Sleep until something is true | "Wait until the queue isn't empty" |
| Read-write lock | Many readers, or one writer | Long reads, rare writes |
| Spinlock | Tries again and again without sleeping | A few instructions, inside the kernel |
| Atomic | One step that nobody can interrupt | Counters and flags |

### 4.2 A queue between threads, in C++

This is the classic exercise. The LLD guide has it in Java.

```cpp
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
```

**Why the condition?** A thread can wake up without a reason, or another one was faster. So it must look again before it goes on. In Java, you write the same thing as a `while` loop around `await`.

### 4.3 Deadlock

Two threads wait for each other forever. It needs **four things at once**, and it's enough to take away one:

| It needs | How to break it |
| --- | --- |
| Only one can hold it | Use copies, or data that never changes |
| Hold one and wait for another | Take all locks at once, or none |
| Nobody can take it away | `tryLock` with a time limit, then let go of everything |
| A circle | **Always lock in the same order.** That's the usual answer |

- **Livelock:** both keep stepping aside, and nobody gets on. Wait a random time.
- **Starvation:** one never gets a turn. Use a fair lock or a queue.
- **Priority inversion:** an important thread waits for a lock that an unimportant one holds, and that one never gets to run. On Mars, it kept restarting the Pathfinder lander. The cure: lend the holder the higher priority.

### 4.4 Three classic puzzles

| Puzzle | The idea |
| --- | --- |
| Dining philosophers | Everyone takes the fork with the lower number first, or only four may sit down |
| Readers and writers | Count the readers. The first one locks out the writers. Let a waiting writer go first, or it starves |
| Sleeping barber | A queue with a limit. If it's full, the customer leaves |

## 5. Files, and waiting for them

### 5.1 What a file is

- An **inode** holds everything about a file except its name: size, owner, rights, and where the blocks are. A folder is a list of names with inode numbers.
- A **hard link** is a second name for the same inode. A **soft link** is a small file with a path in it, and it breaks if the target moves.
- A **file descriptor** is the number your process gets for something open. Sockets count too.
- **A deleted file still takes up space** as long as a process has it open.

### 5.2 What happens when you write

`write` only copies the data into memory (the **page cache**), and the system saves it later. After a power cut it may be gone. `fsync` waits until it's really on the disk. Databases call it before they say "saved". A file system with a **journal** first writes down what it's going to do, so it can repair itself after a crash.

### 5.3 Four ways to wait

| Way | How | Example |
| --- | --- | --- |
| Blocking | The thread sleeps until the data is there | One thread for each connection |
| Non-blocking | "Nothing there yet", and you ask again | Seldom used alone |
| "Tell me who's ready" | One thread watches thousands of connections | `epoll` on Linux: Nginx, Node.js, Redis |
| "Tell me when it's done" | The system does the work and reports back | `io_uring` on Linux, IOCP on Windows |

10,000 threads for 10,000 connections reserve gigabytes of addresses for their stacks. They really use much less, but the system is busy switching between them. One thread with `epoll` handles them easily, as long as it never does anything slow. Java's **virtual threads** give you both: simple blocking code, and few real threads.

## 6. Virtual machines and containers

|   | Virtual machine | Container |
| --- | --- | --- |
| Has its own | Kernel and complete system | Files and settings. The kernel is shared |
| Starts in | Under a minute, and minutes until it takes traffic | Under a second, plus your app's own start |
| Size | Gigabytes | Megabytes |
| Separation | Strong | Weaker. A hole in the kernel concerns all |

A container is a normal process with blinkers and a budget. **Namespaces** limit what it can see: its own processes, network and files. **Cgroups** limit what it can use: CPU and memory.

## 7. "What do you do when...?"

### 7.1 The CPU is at 100%

`top` shows which process. `top -H -p <pid>` shows which thread. Then take three snapshots of its stack, a few seconds apart. What's in all three is the culprit. And look at the kind of time: *user* is your code, *system* is the kernel, *wait* is the disk, and *steal* means that the cloud gives your CPU to someone else.

### 7.2 There's hardly any free memory

That's usually fine. Linux uses free memory as a cache for files, and gives it back when needed. Look at **available** in `free -h` and not at *free*. It's a leak if the memory of one process keeps growing after every load.

### 7.3 The load is high, but the CPU has nothing to do

The load counts threads that want to run **and** those that wait for the disk. So look at the disks with `iostat -x 1`, and for processes in the state `D`.

### 7.4 "Too many open files"

Every connection counts as a file. Count them with `ls /proc/<pid>/fd | wc -l`. If the number keeps growing, something isn't closed: a leak. If it's just a busy server, raise the limit: `LimitNOFILE=` in a systemd service, or Docker's option `ulimit`. The command `ulimit -n` only counts for your own shell and what it starts. Since Docker 29, containers can start with a limit of only 1,024.

### 7.5 The disk is full, but I've deleted the large log

A process still has it open. `lsof +L1` shows deleted files that are still in use. Restart that process, and the space is free. If `df -h` shows free space and writing still fails, look at `df -i`: too many small files have used up the inodes.

### 7.6 A process won't stop

`kill <pid>` asks nicely, so wait a few seconds. `kill -9 <pid>` doesn't ask, and the program can't tidy up. If even that doesn't help, look at its state. `Z`: it has already ended, and its parent has to pick up the result, so restart the parent. `D`: it waits inside the kernel for a disk or network drive, and you must repair that.

### 7.7 My container ended with code 137

It was killed, usually because it reached its memory limit. In Java, look at the heap first: it takes at most 25% of the memory by default, and often somebody has set `-XX:MaxRAMPercentage`. More than 75 is too much, because threads, buffers and classes need room outside the heap. Then find out whether it needs more or leaks.

### 7.8 How many threads should the pool have?

For calculations: as many as there are cores. For work that waits: cores × (1 + time waiting ÷ time working). With 8 cores, 90 ms of waiting and 10 ms of work, that's 8 × 10 = 80. Then measure. The database behind it often sets the real limit.

## 8. Questions they ask

| They ask | Short answer |
| --- | --- |
| Process or thread? | Own memory, or shared memory. Threads are cheaper and need locks |
| Why is switching threads cheaper? | They share their memory, so the page table stays the same. Goroutines and virtual threads switch without the kernel, which is cheaper still |
| Why is a system call slower than a function call? | The CPU switches into the kernel, checks what you asked for, and switches back |
| What does virtual memory give you? | Separation, more than the real memory, and shared pages |
| What happens on a page fault? | The program stops, the kernel finds or loads the page, updates the table, and lets it go on |
| Why does a page table have levels? | A flat one would take 512 GB for each process. With levels, only the parts in use exist. *Huge pages* of 2 MB need fewer entries, which helps databases |
| Page or segment? | Pieces of the same size, or pieces with a meaning. Today it's pages |
| Inner and outer fragmentation? | Unused space inside a block. Or enough free space, but in pieces that are too small |
| Mutex or semaphore with 1? | A mutex has an owner, and only the owner opens it. Anyone can open a semaphore |
| Mutex or spinlock? | Sleep, or keep trying. Spinning only pays if the wait is shorter than a context switch |
| What happens inside a mutex? | If it's free, one atomic step takes it (*compare and swap*), without the kernel. Only if it's taken, the thread goes to sleep in the kernel, on Linux with a *futex* |
| How do you find a deadlock? | A thread dump shows who holds what and who waits. Then look for the circle |
| Concurrent or parallel? | Taking turns on one core, or really at the same time on several |
| Blocking or asynchronous? | Wait for the answer, or go on and be told later |
| `select` or `epoll`? | `select` and `poll` hand over the whole list each time. `epoll` remembers it, and returns only who's ready. *Edge-triggered* means that it tells you once, so read until nothing is left |
| What are `mmap` and zero copy? | A file appears as memory, and its pages come when you touch them. With zero copy (`sendfile`), the kernel sends a file without passing it through your program. That's one reason why Kafka is fast |
| What's a race condition? How do you find one? | The result depends on timing. Run many threads many times, use a race detector, and look for shared data without a lock |
| Why is reading in order faster than jumping? | The next bytes come with the same cache line, and the CPU guesses what you'll want next |
| What happens when you start a program? | Fork, exec, map the file into memory, load the libraries, jump to the start. Pages come when they're touched |
| Is `i++` safe with several threads? | No. It reads, adds and writes, and another thread can get in between |
| Why does a container start faster than a virtual machine? | It starts one process. No kernel has to boot |

## 9. Practise: 30 minutes

1. Compile `Code\cpp\os_experiments.cpp`, and run it. Its first lines say how. How large is the difference on your computer?
2. Write the blocking queue from memory. Then replace the condition with a plain `if`, and explain why that's wrong.
3. Draw the states of a process, and say what moves it from one to the next.
4. Open the task manager. Which process has the most threads? How many of them are really working?
5. Explain aloud why a server with one thread for each connection gets into trouble at 10,000 connections.
