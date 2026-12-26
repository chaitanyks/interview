package shop;

import static org.assertj.core.api.Assertions.*;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.Supplier;
import java.util.stream.*;
import org.junit.jupiter.api.*;
import shop.Streams.Person;

class PlainTests {
    static <T> Supplier<T> after(int ms, T value) { return () -> { try { Thread.sleep(ms); } catch (InterruptedException e) { throw new CompletionException(e); } return value; }; }

    @Test void streams() {
        var people = List.of(new Person("Asha", "Tech", 500), new Person("Bo", "Tech", 700), new Person("Cy", "Sales", 700), new Person("Di", "Sales", 300));
        assertThat(Streams.averagePerDept(people)).isEqualTo(Map.of("Tech", 600.0, "Sales", 500.0)); assertThat(Streams.bestPaid(people).get("Tech").orElseThrow().name()).isEqualTo("Bo");
        assertThat(Streams.secondHighest(people)).hasValue(500); assertThat(Streams.secondHighest(people.subList(1, 3))).isEmpty(); assertThat(Streams.secondHighest(List.of())).isEmpty();
        assertThat(Streams.firstWithoutARepeat("swiss")).contains('w'); assertThat(Streams.firstWithoutARepeat("aabb")).isEmpty(); assertThat(Streams.firstWithoutARepeat("")).isEmpty();
        assertThat(Streams.anagrams(List.of("eat", "tea", "tan", "ate", "nat", "bat"))).containsExactlyInAnyOrder(List.of("eat", "tea", "ate"), List.of("tan", "nat"), List.of("bat"));
        assertThat(Streams.mostCommon(List.of("b", "a", "b", "c", "a", "d"), 3)).containsExactly("a", "b", "c"); assertThat(Streams.evenAndOdd(5)).isEqualTo(Map.of(true, List.of(2, 4), false, List.of(1, 3, 5)));
        var twice = List.of(new Person("Asha", "x", 1), new Person("Asha", "y", 2)); assertThat(Streams.salaries(twice)).isEqualTo(Map.of("Asha", 3L)); assertThatThrownBy(() -> twice.stream().collect(Collectors.toMap(Person::name, Person::salary))).isInstanceOf(IllegalStateException.class);
    }
    @Test void page() {
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            long at = System.nanoTime(); var v = Page.load(after(150, "Asha"), after(150, List.of("o1")), after(100, List.of("t")), pool); assertThat((System.nanoTime() - at) / 1_000_000).isBetween(140L, 290L); assertThat(v).isEqualTo(new Page.View("Asha", List.of("o1"), List.of("t")));
            assertThat(Page.load(after(1, "A"), after(1, List.of()), after(900, List.of("t")), pool).tips()).isEmpty(); assertThat(Page.load(after(1, "A"), after(1, List.of()), () -> { throw new IllegalStateException(); }, pool).tips()).isEmpty();
            assertThatThrownBy(() -> Page.load(() -> { throw new IllegalStateException("db"); }, after(1, List.of()), after(1, List.of()), pool)).hasRootCauseMessage("db"); assertThatThrownBy(() -> Page.load(after(5000, "A"), after(1, List.of()), after(1, List.of()), pool)).hasRootCauseInstanceOf(TimeoutException.class);
        }
    }
    static class Mutable { int x; Mutable(int x) { this.x = x; } @Override public int hashCode() { return x; } @Override public boolean equals(Object o) { return o instanceof Mutable m && m.x == x; } }
    @Test void claimsInTheText() {
        var set = new HashSet<Mutable>(); var m = new Mutable(1); set.add(m); m.x = 2; assertThat(set.contains(m)).as("a changed key is lost").isFalse(); assertThat(set).hasSize(1);
        Integer a = 127, b = 127, c = 128, d = 128; assertThat(a == b).isTrue(); assertThat(c == d).isFalse();
        String x = "a", y = "a", z = new String("a"); assertThat(x == y).isTrue(); assertThat(x == z).isFalse(); assertThat(x == z.intern()).isTrue();
        assertThat(finallyWins()).isEqualTo(2);
        var list = new ArrayList<>(List.of(1, 2, 3)); list.remove(1); assertThat(list).containsExactly(1, 3); list.remove(Integer.valueOf(1)); assertThat(list).containsExactly(3);
        var view = Arrays.asList(1, 2); assertThatThrownBy(() -> view.add(3)).isInstanceOf(UnsupportedOperationException.class); view.set(0, 9); assertThat(view).containsExactly(9, 2);
        assertThat(Math.abs(Integer.MIN_VALUE)).isNegative(); assertThat(new java.math.BigDecimal("1.0")).isNotEqualTo(new java.math.BigDecimal("1.00")); assertThat(new java.math.BigDecimal("1.0").compareTo(new java.math.BigDecimal("1.00"))).isZero();
        var s = Stream.of(1, 2); s.count(); assertThatThrownBy(s::count).isInstanceOf(IllegalStateException.class); var seen = new ArrayList<Integer>(); Stream.of(1, 2).peek(seen::add); assertThat(seen).as("nothing runs without an end").isEmpty();
        var map = new ConcurrentHashMap<String, Integer>(); assertThatThrownBy(() -> map.put("a", null)).isInstanceOf(NullPointerException.class); IntStream.range(0, 1000).parallel().forEach(i -> map.merge("n", 1, Integer::sum)); assertThat(map.get("n")).isEqualTo(1000);
        var local = new ThreadLocal<String>(); try (var pool = Executors.newFixedThreadPool(1)) { pool.submit(() -> local.set("user 1")); assertThat(CompletableFuture.supplyAsync(local::get, pool).join()).as("the next task sees it").isEqualTo("user 1"); }
        for (int n : new int[] {1, 12, 13, 24}) assertThat(capacity(n)).isEqualTo(n <= 12 ? 16 : 32);
    }
    @SuppressWarnings("finally") static int finallyWins() { try { return 1; } finally { return 2; } }
    static int capacity(int n) { int cap = 16; while (n > cap * 0.75) cap *= 2; return cap; }
}
