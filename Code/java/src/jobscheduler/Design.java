/* LLD guide, section 5.5: Job scheduler */
package jobscheduler;

import java.math.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;
import java.util.function.*;
import java.util.stream.*;

class Scheduler implements AutoCloseable {
    private record Job(long id, Runnable work, long due, int attempt) {}

    private final PriorityQueue<Job> waiting =              // compare nanoTime by difference
        new PriorityQueue<>((a, b) -> Long.signum(a.due() - b.due()));
    private final Set<Long> live = new HashSet<>();         // jobs that may still run
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition changed = lock.newCondition();
    private final ExecutorService workers;
    private final Duration retryAfter;
    private final Consumer<Throwable> gaveUp;               // tell someone: never fail in silence
    private boolean closed;
    private long nextId = 1;

    Scheduler(int threads, Duration retryAfter, Consumer<Throwable> gaveUp) {
        this.workers = Executors.newFixedThreadPool(threads);
        this.retryAfter = retryAfter;
        this.gaveUp = gaveUp;
        new Thread(this::handOut, "scheduler").start();
    }

    long schedule(Runnable work, Duration delay) {
        lock.lock();
        try {
            if (closed) throw new IllegalStateException("the scheduler is closed");
            live.add(nextId);
            add(new Job(nextId, work, System.nanoTime() + delay.toNanos(), 1));
            return nextId++;
        } finally { lock.unlock(); }
    }

    boolean cancel(long id) {                               // a running try isn't repeated
        lock.lock();
        try {
            waiting.removeIf(job -> job.id() == id);
            return live.remove(id);                         // false if it's already finished
        } finally { lock.unlock(); }
    }

    private void add(Job job) {                             // call with the lock held
        waiting.add(job);
        if (waiting.peek() == job) changed.signal();        // new earliest job: wake the thread
    }

    private void handOut() {
        lock.lock();
        try {
            while (!closed) {
                Job next = waiting.peek();
                if (next == null) { changed.await(); continue; }
                long wait = next.due() - System.nanoTime();
                if (wait > 0) { changed.awaitNanos(wait); continue; }       // then look again
                waiting.poll();
                workers.execute(() -> run(next));           // the work never runs under the lock
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally { lock.unlock(); }
    }

    private void run(Job job) {
        if (!isLive(job.id())) return;                      // cancelled while it waited
        Throwable problem = null;
        try { job.work().run(); } catch (Throwable e) { problem = e; }
        if (!tryAgain(job, problem)) gaveUp.accept(problem);
    }

    private boolean isLive(long id) {
        lock.lock();
        try { return live.contains(id); } finally { lock.unlock(); }
    }

    private boolean tryAgain(Job job, Throwable problem) {  // false if somebody must be told
        long pause = retryAfter.toNanos() << (job.attempt() - 1);           // doubles each time
        pause += ThreadLocalRandom.current().nextLong(pause / 2 + 1);       // spread retries out
        lock.lock();
        try {
            if (!live.contains(job.id())) return true;      // cancelled while it ran
            boolean last = job.attempt() == 4 || closed;
            if (problem == null || last) { live.remove(job.id()); return problem == null; }
            add(new Job(job.id(), job.work(), System.nanoTime() + pause, job.attempt() + 1));
            return true;
        } finally { lock.unlock(); }
    }

    @Override public void close() {                         // waiting jobs are dropped
        lock.lock();
        try { closed = true; changed.signalAll(); }
        finally { lock.unlock(); }
        workers.shutdown();
    }
}
