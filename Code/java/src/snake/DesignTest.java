package snake;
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

        var D = SnakeGame.Direction.class; ok(D.isEnum());
        var g = new SnakeGame(2, 3, List.of(new SnakeGame.Cell(1, 2), new SnakeGame.Cell(0, 1)));
        var R = SnakeGame.Direction.RIGHT; var DN = SnakeGame.Direction.DOWN; var L = SnakeGame.Direction.LEFT; var U = SnakeGame.Direction.UP;
        ok(g.move(R) == 0 && g.move(DN) == 0 && g.move(R) == 1 && g.move(U) == 1 && g.move(L) == 2 && g.move(U) == -1 && g.move(DN) == -1);
        var c = new SnakeGame(2, 2, List.of(new SnakeGame.Cell(0, 1), new SnakeGame.Cell(1, 1), new SnakeGame.Cell(1, 0)));
        ok(c.move(R) == 1 && c.move(DN) == 2 && c.move(L) == 3);         // the snake fills the board
        for (int i = 0; i < 9; i++) ok(c.move(i % 4 == 0 ? U : i % 4 == 1 ? R : i % 4 == 2 ? DN : L) == 3);     // following your own tail is allowed
        ok(c.move(L) == -1);
    }
}
