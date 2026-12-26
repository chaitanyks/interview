package shop;

import java.util.List;
import java.util.concurrent.*;
import java.util.function.Supplier;

/** Three calls at once, with a time limit and an answer without the unimportant part. */
public class Page {
    public record View(String customer, List<String> orders, List<String> tips) {}

    // [future]
    static View load(Supplier<String> customer, Supplier<List<String>> orders,
                     Supplier<List<String>> tips, Executor pool) {
        var a = CompletableFuture.supplyAsync(customer, pool);
        var b = CompletableFuture.supplyAsync(orders, pool);
        var c = CompletableFuture.supplyAsync(tips, pool)
            .completeOnTimeout(List.of(), 300, TimeUnit.MILLISECONDS)      // too slow: without tips
            .exceptionally(e -> List.of());                                // broken: without tips
        return CompletableFuture.allOf(a, b, c).orTimeout(2, TimeUnit.SECONDS)
            .thenApply(x -> new View(a.join(), b.join(), c.join())).join();
    }
    // [/future]
}
