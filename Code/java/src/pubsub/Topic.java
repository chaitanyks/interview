/* LLD guide, section 5.9 */
package pubsub;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.LongStream;

record Message(long offset, String key, String body) {}

class Topic {
    private final Message[] ring;                           // message n is at n % length
    private final Map<String, Long> done = new HashMap<>(); // group -> first message it still needs
    private long end;                                       // number of the next message

    Topic(int keep) { ring = new Message[keep]; }

    synchronized long publish(String key, String body) {
        ring[(int) (end % ring.length)] = new Message(end, key, body);      // replaces the oldest
        notifyAll();
        return end++;
    }

    /** New messages, or an empty list if nothing came in time. Doesn't mark them as done. */
    synchronized List<Message> poll(String group, int max, long waitMillis)
            throws InterruptedException {
        long giveUp = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(waitMillis);
        while (next(group) == end) {
            long left = giveUp - System.nanoTime();
            if (left <= 0) return List.of();
            TimeUnit.NANOSECONDS.timedWait(this, left);
        }
        long from = next(group), to = Math.min(end, from + max);
        return LongStream.range(from, to).mapToObj(n -> ring[(int) (n % ring.length)]).toList();
    }

    synchronized void commit(String group, long offset) {   // everything up to here is done
        if (offset >= end) throw new IllegalArgumentException("no message " + offset + " yet");
        done.merge(group, offset + 1, Math::max);
    }

    private long next(String group) {                       // a very slow group misses the oldest
        return Math.max(done.getOrDefault(group, 0L), end - ring.length);
    }
}
