/* LLD guide, section 5.13 */
package logger;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.*;
import java.util.function.Supplier;

enum Level { DEBUG, INFO, WARN, ERROR }
record Line(Instant time, Level level, String thread, String text) {}
interface Output {                                          // console, file, network...
    void write(Line line);
    default void close() {}                                 // a file writes what it still holds
}

class Logger implements AutoCloseable {
    private static final Line STOP = new Line(Instant.EPOCH, Level.ERROR, "", "stop");

    private final BlockingQueue<Line> queue;
    private final AtomicLong dropped = new AtomicLong();
    private final List<Output> outputs;
    private final Clock clock;
    private final Thread writer = new Thread(this::writeAll, "log-writer");
    private final ReadWriteLock gate = new ReentrantReadWriteLock();        // close waits for log
    private volatile Level lowest;                          // can be changed while it runs
    private boolean closed;                                 // guarded by gate

    Logger(Level lowest, int size, List<Output> outputs, Clock clock) {
        this.lowest = lowest;
        this.queue = new ArrayBlockingQueue<>(size);        // no limit = no memory left
        this.outputs = List.copyOf(outputs);
        this.clock = clock;
        writer.start();
    }

    void level(Level lowest) { this.lowest = lowest; }
    long dropped() { return dropped.get(); }

    void log(Level level, Supplier<String> text) {          // text is only built if it's needed
        if (level.compareTo(lowest) < 0) return;
        var line = new Line(clock.instant(), level, Thread.currentThread().getName(), text.get());
        gate.readLock().lock();
        try {
            if (closed) dropped.incrementAndGet();          // too late, but count it
            else if (level.compareTo(Level.WARN) >= 0) put(line);           // wait for a place
            else if (!queue.offer(line)) dropped.incrementAndGet();         // full: skip it
        } finally { gate.readLock().unlock(); }
    }

    private void put(Line line) {                           // gets in, even if we're interrupted
        boolean interrupted = false;
        while (true)
            try {
                queue.put(line);
                if (interrupted) Thread.currentThread().interrupt();        // pass it on
                return;
            } catch (InterruptedException e) { interrupted = true; }
    }

    private void writeAll() {
        try {
            for (Line line = queue.take(); line != STOP; line = queue.take())
                for (Output output : outputs) {
                    try { output.write(line); }
                    catch (Throwable e) { dropped.incrementAndGet(); }      // others go on
                }
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        for (Output output : outputs)
            try { output.close(); } catch (Throwable e) { dropped.incrementAndGet(); }
    }

    @Override public void close() {                         // writes what is left, then ends
        gate.writeLock().lock();                            // no call to log is halfway through
        try {
            if (closed) return;
            closed = true;
        } finally { gate.writeLock().unlock(); }
        put(STOP);
        try { writer.join(); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }      // it still ends
    }
}
