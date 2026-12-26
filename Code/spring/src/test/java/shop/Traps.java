package shop;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.springframework.scheduling.annotation.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** Shows what @Transactional does and doesn't do. The tests call these methods. */
@Service
@EnableAsync
public class Traps {
    private final Orders orders;
    private final Other other;

    Traps(Orders orders, Other other) { this.orders = orders; this.other = other; }

    static boolean open() { return TransactionSynchronizationManager.isActualTransactionActive(); }

    @Transactional
    public boolean inside() { return open(); }

    public boolean calledFromTheSameClass() { return inside(); }          // the call never passes the proxy

    @Transactional
    public void changeThenChecked(UUID id) throws Exception {
        orders.findById(id).orElseThrow().cancel();
        throw new Exception("checked");
    }

    @Transactional
    public void changeThenUnchecked(UUID id) {
        orders.findById(id).orElseThrow().cancel();
        throw new IllegalStateException("unchecked");
    }

    @Transactional(rollbackFor = Exception.class)
    public void changeThenCheckedWithRule(UUID id) throws Exception {
        orders.findById(id).orElseThrow().cancel();
        throw new Exception("checked");
    }

    @Transactional
    public int touchEachOrder(String customerId) {                        // N+1
        return orders.findAll().stream().mapToInt(o -> o.getItems().size()).sum();
    }

    @Transactional
    public void outer() { other.inner(); }                                // needs a second connection

    @Transactional
    public void catchesTooLate() {
        try { other.fails(); } catch (IllegalStateException e) { /* the transaction is already lost */ }
    }

    @Transactional(readOnly = true)
    public void changeWhileReadOnly(UUID id) { orders.findById(id).orElseThrow().cancel(); }

    @Transactional
    public boolean asyncHasItsOwn() { return other.later().join(); }

    @Service
    static class Other {
        @Transactional
        public void fails() { throw new IllegalStateException("inner"); }

        @Async
        public CompletableFuture<Boolean> later() { return CompletableFuture.completedFuture(open()); }

        @Transactional(propagation = Propagation.REQUIRES_NEW)
        public void inner() { }
    }
}
