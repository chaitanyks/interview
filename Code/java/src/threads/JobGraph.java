/* LLD guide, section 6 */
package threads;

import java.util.*;

class JobGraph {
    private record Ended(String job, Throwable error) {}

    /** Runs each job once all the jobs it needs have ended. After an error nothing new starts. */
    static void run(Map<String, List<String>> needs, Map<String, Runnable> work, SmallPool pool)
            throws InterruptedException {
        var waitsFor = new HashMap<String, Integer>();
        var unlocks = new HashMap<String, List<String>>();
        var ready = new ArrayDeque<String>();
        needs.forEach((job, before) -> {
            waitsFor.put(job, before.size());
            if (before.isEmpty()) ready.add(job);
            for (String b : before) unlocks.computeIfAbsent(b, k -> new ArrayList<>()).add(job);
        });
        var ended = new BoundedQueue<Ended>(needs.size() + 1);      // room for all: no worker waits
        for (int left = needs.size(), running = 0; left > 0; left--, running--) {
            for (; !ready.isEmpty(); running++)             // only this thread starts jobs
                start(ready.poll(), work, pool, ended);
            if (running == 0) throw new IllegalStateException("some jobs wait for each other");
            Ended e = ended.take();
            if (e.error() != null) throw new IllegalStateException(e.job() + " failed", e.error());
            for (String next : unlocks.getOrDefault(e.job(), List.of()))
                if (waitsFor.merge(next, -1, Integer::sum) == 0) ready.add(next);
        }
    }

    private static void start(String job, Map<String, Runnable> work, SmallPool pool,
                              BoundedQueue<Ended> ended) throws InterruptedException {
        pool.submit(() -> {
            Throwable error = null;
            try { work.get(job).run(); } catch (Throwable e) { error = e; }
            ended.put(new Ended(job, error));               // always, or we'd wait forever
            return null;
        });
    }
}
