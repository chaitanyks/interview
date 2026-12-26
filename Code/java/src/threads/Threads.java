/* LLD guide, section 6 */
package threads;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;
import java.util.function.Function;

class BoundedQueue<T> {
    private final Deque<T> items = new ArrayDeque<>();
    private final int capacity;
    private final Lock lock = new ReentrantLock();
    private final Condition notFull = lock.newCondition(), notEmpty = lock.newCondition();

    BoundedQueue(int capacity) { this.capacity = capacity; }

    void put(T item) throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (items.size() == capacity) notFull.await();       // while, never if
            items.addLast(item);
            notEmpty.signal();                              // one item came: wake one reader
        } finally { lock.unlock(); }
    }

    T take() throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (items.isEmpty()) notEmpty.await();
            T item = items.pollFirst();
            notFull.signal();                               // one place is free: wake one writer
            return item;
        } finally { lock.unlock(); }
    }
}

class SmallPool {
    private static final Runnable STOP = () -> {};
    private final BoundedQueue<Runnable> tasks;
    private final List<Thread> workers = new ArrayList<>();
    private boolean closed;

    SmallPool(int threads, int waiting) {
        tasks = new BoundedQueue<>(waiting);
        for (int i = 0; i < threads; i++) {
            Thread worker = new Thread(this::work, "worker-" + i);
            workers.add(worker);
            worker.start();
        }
    }

    synchronized <T> Future<T> submit(Callable<T> work) throws InterruptedException {
        if (closed) throw new RejectedExecutionException("the pool is closed");
        var task = new FutureTask<>(work);                  // carries the result, or the error
        tasks.put(task);                                    // waits when full: the sender slows
        return task;
    }

    private void work() {
        try {
            for (Runnable task = tasks.take(); task != STOP; task = tasks.take()) {
                task.run();
                Thread.interrupted();                       // forget a cancelled task's interrupt
            }
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    /** Finishes all accepted work. */
    void shutDown() throws InterruptedException {
        synchronized (this) {                               // same lock as submit
            if (closed) return;
            closed = true;                                  // nothing can slip in behind STOP
        }
        for (int i = 0; i < workers.size(); i++) tasks.put(STOP);           // one for each worker
        for (Thread worker : workers) worker.join();        // no lock: a task may call submit
    }
}

class ReadWriteGate {                                       // many readers, or one writer
    private int readers, writersWaiting;
    private boolean writing;

    synchronized void lockRead() throws InterruptedException {
        while (writing || writersWaiting > 0) wait();       // let waiting writers go first
        readers++;
    }
    synchronized void unlockRead() {
        if (--readers == 0) notifyAll();
    }
    synchronized void lockWrite() throws InterruptedException {
        writersWaiting++;
        try {
            while (writing || readers > 0) wait();
            writing = true;
        } catch (InterruptedException e) {
            notifyAll();                                    // readers may be waiting because of us
            throw e;
        } finally { writersWaiting--; }
    }
    synchronized void unlockWrite() {
        writing = false;
        notifyAll();                                        // readers and writers: they decide
    }
}

class Crawler {
    private final Function<String, List<String>> links;     // loads a page, returns its links
    private final Executor pool;
    private final Set<String> seen = ConcurrentHashMap.newKeySet();

    Crawler(Function<String, List<String>> links, Executor pool) {
        this.links = links;
        this.pool = pool;
    }

    Set<String> crawl(String start) {
        seen.add(start);
        visit(start).join();                                // done when every page is done
        return seen;
    }

    private CompletableFuture<Void> visit(String page) {
        return CompletableFuture.supplyAsync(() -> links.apply(page), pool)
            .exceptionally(error -> List.of())              // one broken page doesn't stop the rest
            .thenCompose(found -> CompletableFuture.allOf(found.stream()
                .filter(seen::add)                          // true only for the first who adds it
                .map(this::visit)
                .toArray(CompletableFuture<?>[]::new)));
    }
}

class Wallet {
    final int id;
    private long cents;
    private final Lock lock = new ReentrantLock();
    Wallet(int id, long cents) { this.id = id; this.cents = cents; }

    static boolean move(Wallet from, Wallet to, long cents) {
        if (from == to || cents <= 0) return false;
        Wallet first = from.id < to.id ? from : to, second = first == from ? to : from;
        first.lock.lock();                                  // always the lower id first
        try {
            second.lock.lock();
            try {
                if (from.cents < cents) return false;
                from.cents -= cents;
                to.cents += cents;
                return true;
            } finally { second.lock.unlock(); }
        } finally { first.lock.unlock(); }
    }

    long cents() {
        lock.lock();
        try { return cents; } finally { lock.unlock(); }
    }
}
