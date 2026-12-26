/* LLD guide, section 6 */
package threads;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;

/** The pool of section 6.3, with "stop at once". Differences to SmallPool are marked "new". */
class StoppablePool {
    private static final Runnable STOP = () -> {};
    private final DrainQueue<Runnable> tasks;
    private final List<Thread> workers = new ArrayList<>();
    private boolean closed;
    private volatile boolean stopping;                      // new

    StoppablePool(int threads, int waiting) {
        tasks = new DrainQueue<>(waiting);
        for (int i = 0; i < threads; i++) {
            Thread worker = new Thread(this::work, "worker-" + i);
            workers.add(worker);
            worker.start();
        }
    }

    synchronized <T> Future<T> submit(Callable<T> work) throws InterruptedException {
        if (closed || stopping) throw new RejectedExecutionException("closed");      // new
        var task = new FutureTask<>(work);
        tasks.put(task);
        return task;
    }

    private void work() {
        try {
            for (Runnable task = tasks.take(); task != STOP; task = tasks.take()) {
                task.run();
                Thread.interrupted();
                if (stopping) return;                       // new
            }
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    void shutDown() throws InterruptedException {
        synchronized (this) {
            if (closed) return;
            closed = true;
        }
        for (int i = 0; i < workers.size() && !stopping; i++) tasks.put(STOP);      // new
        for (Thread worker : workers) worker.join();
    }

    boolean isStopped() { return workers.stream().noneMatch(Thread::isAlive); }

    /** Interrupts what's running, and returns the tasks that never ran. */
    List<Runnable> stopNow() {
        stopping = true;
        workers.forEach(Thread::interrupt);
        var neverRan = new ArrayList<Runnable>(tasks.drain());      // room for a waiting submit
        synchronized (this) { closed = true; }              // that submit has ended now
        neverRan.addAll(tasks.drain());                     // so take its task out as well
        neverRan.removeIf(task -> task == STOP);
        return neverRan;
    }

    static class DrainQueue<T> {
        private final Deque<T> items = new ArrayDeque<>();
        private final int capacity;
        private final Lock lock = new ReentrantLock();
        private final Condition notFull = lock.newCondition(), notEmpty = lock.newCondition();

        DrainQueue(int capacity) { this.capacity = capacity; }

        void put(T item) throws InterruptedException {
            lock.lockInterruptibly();
            try {
                while (items.size() == capacity) notFull.await();
                items.addLast(item);
                notEmpty.signal();
            } finally { lock.unlock(); }
        }

        T take() throws InterruptedException {
            lock.lockInterruptibly();
            try {
                while (items.isEmpty()) notEmpty.await();
                T item = items.pollFirst();
                notFull.signal();
                return item;
            } finally { lock.unlock(); }
        }

        List<T> drain() {                                       // in the queue: take everything out
            lock.lock();
            try {
                var all = new ArrayList<>(items);
                items.clear();
                notFull.signalAll();
                return all;
            } finally { lock.unlock(); }
        }
    }
}
