package threads;
import java.time.*; import java.util.*; import java.util.concurrent.*; import java.util.concurrent.atomic.*; import java.util.function.*; import java.util.stream.*;
public class DesignTest {
    static void ok(boolean b) { run.Main.count++; if (!b) throw new AssertionError(); }
    static void fails(Class<? extends Exception> kind, Runnable r) { try { r.run(); } catch (Exception e) { ok(kind.isInstance(e)); return; } ok(false); }
    static void together(int n, IntConsumer work) throws Exception {
        var gate = new CyclicBarrier(n); var errors = new ConcurrentLinkedQueue<Throwable>(); var all = new ArrayList<Thread>();
        for (int i = 0; i < n; i++) { int id = i; var t = new Thread(() -> { try { gate.await(); work.accept(id); } catch (Throwable e) { errors.add(e); } }); all.add(t); t.start(); }
        for (var t : all) t.join();
        if (!errors.isEmpty()) throw new AssertionError(errors.peek());
    }
    public static void test() throws Exception {

        for (int round = 0; round < 60; round++) {                       // queue: nothing lost, nothing twice, never too full
            var q = new BoundedQueue<Integer>(3); var got = new ConcurrentLinkedQueue<Integer>();
            together(8, id -> { try { for (int i = 0; i < 300; i++) if (id < 4) q.put(id * 1000 + i); else got.add(q.take()); } catch (InterruptedException e) { throw new RuntimeException(e); } });
            ok(got.size() == 1200 && new HashSet<>(got).size() == 1200);
        }
        var full = new BoundedQueue<Integer>(1); full.put(1); var stuck = new Thread(() -> { try { full.put(2); ok(false); } catch (InterruptedException e) { ok(true); } });
        stuck.start(); Thread.sleep(20); stuck.interrupt(); stuck.join(); ok(full.take() == 1);
        for (int round = 0; round < 60; round++) {                       // pool
            var pool = new SmallPool(4, 5); var results = new ArrayList<Future<Integer>>(); var ran = new AtomicInteger();
            for (int i = 0; i < 100; i++) { int n = i; results.add(pool.submit(() -> { ran.incrementAndGet(); if (n == 50) throw new IllegalStateException("bad"); return n * n; })); }
            pool.shutDown(); pool.shutDown(); ok(ran.get() == 100);
            for (int i = 0; i < 100; i++) { try { ok(results.get(i).get() == i * i); } catch (ExecutionException e) { ok(i == 50 && e.getCause().getMessage().equals("bad")); } }
            try { pool.submit(() -> 1); ok(false); } catch (RejectedExecutionException e) { ok(true); }
        }
        for (int round = 0; round < 40; round++) {                       // submit and shutDown at the same moment: accepted work always finishes
            var pool = new SmallPool(2, 2); var accepted = new ConcurrentLinkedQueue<Future<Integer>>();
            together(5, id -> { try { if (id == 4) pool.shutDown(); else for (int i = 0; i < 50; i++) accepted.add(pool.submit(() -> 7)); } catch (RejectedExecutionException e) { } catch (InterruptedException e) { throw new RuntimeException(e); } });
            for (var f : accepted) ok(f.get(5, TimeUnit.SECONDS) == 7);
        }
        for (int round = 0; round < 60; round++) {                       // a cancelled task must not end its worker
            var pool = new SmallPool(1, 4); var started = new CountDownLatch(1); boolean deaf = round % 2 == 0;
            var slow = pool.submit(() -> { started.countDown(); if (deaf) { long end = System.nanoTime() + 1_000_000; while (System.nanoTime() < end) Thread.onSpinWait(); } else Thread.sleep(10_000); return 1; });
            started.await(); slow.cancel(true); ok(pool.submit(() -> 7).get(5, TimeUnit.SECONDS) == 7); pool.shutDown();
        }
        for (int round = 0; round < 300; round++) {                      // stop at once, while others still submit
            var pool = new StoppablePool(3, 2); var ran = new AtomicInteger(); var accepted = new AtomicInteger(); var left = new ConcurrentLinkedQueue<Runnable>(); boolean both = round % 3 == 0;
            together(6, id -> { try {
                if (id == 5) { if (both) Thread.sleep(0, 50_000); left.addAll(pool.stopNow()); }
                else if (id == 4) { if (both) pool.shutDown(); }
                else for (int i = 0; i < 40; i++) { pool.submit(() -> { ran.incrementAndGet(); Thread.sleep(0, 20_000); return 1; }); accepted.incrementAndGet(); }
            } catch (RejectedExecutionException e) { } catch (InterruptedException e) { throw new RuntimeException(e); } });
            for (int i = 0; i < 2000 && !pool.isStopped(); i++) Thread.sleep(1);
            ok(pool.isStopped()); ok(ran.get() + left.size() == accepted.get());                             // every accepted task ran or came back
            try { pool.submit(() -> 1); ok(false); } catch (RejectedExecutionException e) { ok(true); }
        }
        { var pool = new StoppablePool(1, 9); var started = new CountDownLatch(1); var hurt = new AtomicBoolean(); pool.submit(() -> { started.countDown(); try { Thread.sleep(10_000); } catch (InterruptedException e) { hurt.set(true); } return 1; }); started.await(); for (int i = 0; i < 5; i++) pool.submit(() -> 2); ok(pool.stopNow().size() == 5); for (int i = 0; i < 2000 && !pool.isStopped(); i++) Thread.sleep(1); ok(hurt.get() && pool.stopNow().isEmpty()); }
        var dice = new Random(8);
        for (int threads : new int[]{1, 4}) for (int round = 0; round < 150; round++) {      // jobs that need other jobs
            int n = dice.nextInt(9); var needs = new LinkedHashMap<String, List<String>>(); var work = new HashMap<String, Runnable>(); var ended = ConcurrentHashMap.<String>newKeySet(); var starts = new AtomicInteger();
            for (int i = 0; i < n; i++) { int me = i; needs.put("j" + i, IntStream.range(0, i).filter(k -> dice.nextInt(3) == 0).mapToObj(k -> "j" + k).toList()); work.put("j" + i, () -> { starts.incrementAndGet(); if (!ended.containsAll(needs.get("j" + me))) throw new AssertionError("too early"); ended.add("j" + me); }); }
            var pool = new SmallPool(threads, 2); JobGraph.run(needs, work, pool); ok(ended.size() == n && starts.get() == n);
            if (n > 2) { work.put("j1", () -> { throw new IllegalStateException("bad"); }); var later = new HashMap<>(needs); later.put("j2", List.of("j1")); var touched = new AtomicBoolean(); work.put("j2", () -> touched.set(true)); try { JobGraph.run(later, work, pool); ok(false); } catch (IllegalStateException e) { ok(e.getMessage().equals("j1 failed") && !touched.get()); } }
            pool.shutDown();
        }
        { var pool = new SmallPool(2, 2); try { JobGraph.run(Map.of("a", List.of("b"), "b", List.of("a")), Map.of(), pool); ok(false); } catch (IllegalStateException e) { ok(e.getMessage().contains("wait for each other")); } pool.shutDown(); }
        { var from = java.nio.file.Files.createTempFile("big", ".bin"); var to = java.nio.file.Files.createTempFile("copy", ".bin"); var bytes = new byte[3_000_123]; new Random(1).nextBytes(bytes); java.nio.file.Files.write(from, bytes); var next = new AtomicLong();      // one large file, several threads
          try (var in = java.nio.channels.FileChannel.open(from, java.nio.file.StandardOpenOption.READ); var out = java.nio.channels.FileChannel.open(to, java.nio.file.StandardOpenOption.WRITE)) {
              together(4, id -> { try { var room = java.nio.ByteBuffer.allocate(64_000); while (true) { long at = next.getAndIncrement() * 64_000; if (at >= bytes.length) return; room.clear(); while (room.hasRemaining() && in.read(room, at + room.position()) > 0) { } room.flip(); while (room.hasRemaining()) out.write(room, at + room.position()); } } catch (java.io.IOException e) { throw new RuntimeException(e); } });
          } ok(Arrays.equals(bytes, java.nio.file.Files.readAllBytes(to))); java.nio.file.Files.delete(from); java.nio.file.Files.delete(to); }
        for (int round = 0; round < 40; round++) {                       // read-write lock
            var gate = new ReadWriteGate(); int[] value = new int[2]; var inside = new AtomicInteger(); var most = new AtomicInteger();
            together(8, id -> { try { for (int i = 0; i < 300; i++) {
                if (id < 2) { gate.lockWrite(); try { ok2(inside.get() == 0); value[0]++; value[1]++; } finally { gate.unlockWrite(); } }
                else { gate.lockRead(); try { most.accumulateAndGet(inside.incrementAndGet(), Math::max); ok2(value[0] == value[1]); inside.decrementAndGet(); } finally { gate.unlockRead(); } }
            } } catch (InterruptedException e) { throw new RuntimeException(e); } });
            ok(value[0] == 600); if (round == 39) ok(most.get() >= 1);
        }
        var gate = new ReadWriteGate(); gate.lockRead(); var writer = new Thread(() -> { try { gate.lockWrite(); } catch (InterruptedException e) { } }); writer.start();
        while (writer.getState() != Thread.State.WAITING) Thread.onSpinWait();
        var reader = new Thread(() -> { try { gate.lockRead(); gate.unlockRead(); } catch (InterruptedException e) { } }); reader.start();
        while (reader.getState() != Thread.State.WAITING) Thread.onSpinWait();
        writer.interrupt(); reader.join(3000); ok(!reader.isAlive());    // a writer that gives up lets the readers in
        var r = new Random(4);
        for (int threads : new int[]{1, 8}) for (int round = 0; round < 60; round++) {      // crawler: also with a single thread
            int n = 60; var links = new HashMap<String, List<String>>(); var loads = new ConcurrentHashMap<String, Integer>();
            for (int i = 0; i < n; i++) links.put("p" + i, r.ints(r.nextInt(4), 0, n).mapToObj(j -> "p" + j).toList());
            var want = new HashSet<String>(List.of("p0")); var todo = new ArrayDeque<String>(want);
            while (!todo.isEmpty()) for (String x : todo.peek().equals("p7") ? take(todo) : links.get(todo.poll())) if (want.add(x)) todo.add(x);
            var pool = Executors.newFixedThreadPool(threads);
            var seen = new Crawler(p -> { loads.merge(p, 1, Integer::sum); if (p.equals("p7")) throw new IllegalStateException(); return links.get(p); }, pool).crawl("p0");
            pool.shutdown(); ok(seen.equals(want) && loads.keySet().equals(want) && loads.values().stream().allMatch(c -> c == 1));
        }
        var wallets = IntStream.range(0, 5).mapToObj(i -> new Wallet(i, 1000)).toList();
        together(8, id -> { var rr = new Random(id); for (int i = 0; i < 20_000; i++) Wallet.move(wallets.get(rr.nextInt(5)), wallets.get(rr.nextInt(5)), rr.nextInt(50)); });
        ok(wallets.stream().mapToLong(Wallet::cents).sum() == 5000 && wallets.stream().allMatch(w -> w.cents() >= 0));
        ok(!Wallet.move(wallets.get(0), wallets.get(0), 1) && !Wallet.move(wallets.get(0), wallets.get(1), 1_000_000));
    }
    static List<String> take(Deque<String> q) { q.poll(); return List.of(); }
    static void ok2(boolean b) { if (!b) throw new AssertionError();
    }
}
