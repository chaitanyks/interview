package shop;

import java.util.*;
import org.springframework.data.jpa.repository.*;

// [repository]
public interface Orders extends JpaRepository<Order, UUID> {
    Optional<Order> findByCustomerIdAndRequestKey(String customerId, String requestKey);

    @Query("""
        select new shop.OrderView(o.id, o.status, sum(i.cents * i.pieces))
        from Order o join o.items i where o.id = :id group by o.id, o.status""")
    Optional<OrderView> view(UUID id);                      // one query, and only what's needed

    @Query("select o from Order o join fetch o.items where o.customerId = :customerId")
    List<Order> withItems(String customerId);          // the orders and their items in one query
}
// [/repository]
