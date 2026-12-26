package shop;

import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// [service]
@Service
public class Checkout {
    public record Placed(UUID id, boolean isNew) {}
    public record Cancelled(UUID id) {}

    private final Orders orders;
    private final Prices prices;
    private final ApplicationEventPublisher events;

    Checkout(Orders orders, Prices prices, ApplicationEventPublisher events) {
        this.orders = orders;
        this.prices = prices;
        this.events = events;
    }

    /** No transaction here, on purpose: it calls another service, and that may take seconds. */
    public Placed place(NewOrder request, String key) {
        var items = request.items().stream()
            .map(i -> new Item(i.product(), i.pieces(), prices.of(i.product()))).toList();
        try {
            var order = orders.saveAndFlush(new Order(request.customerId(), key, items));
            return new Placed(order.getId(), true);
        } catch (DataIntegrityViolationException e) {       // the unique index says no: a repeat
            return orders.findByCustomerIdAndRequestKey(request.customerId(), key)
                .map(first -> new Placed(first.getId(), false)).orElseThrow(() -> e);
        }
    }

    @Transactional
    public boolean cancel(UUID id) {
        var order = orders.findById(id).orElseThrow(NotFound::new);
        if (!order.cancel()) return false;
        events.publishEvent(new Cancelled(id));
        return true;                                    // no save(): Hibernate sees the change
    }
}
// [/service]
