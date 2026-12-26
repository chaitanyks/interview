package shop;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

// [mailer]
@Component
class Mailer {
    final java.util.List<Object> sent = new java.util.concurrent.CopyOnWriteArrayList<>();

    @TransactionalEventListener                       // only after the commit, never for a rollback
    void on(Checkout.Cancelled event) {
        sent.add(event.id());                         // here, you'd put a message into a queue
    }
}
// [/mailer]
