/* LLD guide, section 8.2: this code has mistakes on purpose. Find them before you read the answer. */
package review;

import java.time.LocalDate;
import java.util.*;

// Stand-ins, so that the example compiles.
@interface Service {}
@interface Autowired {}
class Order { long id; String customerEmail; double total; List<Long> itemIds = new ArrayList<>(); }
class Item { double price; int count; }
class Coupon { int uses, maxUses, percent; LocalDate lastDay; }
interface OrderRepository { Optional<Order> findById(long id); void save(Order o); }
interface ItemRepository { Optional<Item> findById(long id); }
interface CouponRepository { Coupon findByCode(String code); void save(Coupon c); }
interface Log { void info(String text, Object... values); }

@Service
class CouponService {
    @Autowired CouponRepository coupons;
    @Autowired OrderRepository orders;
    @Autowired ItemRepository items;
    private final Log log = Logs.of("coupons");

    double apply(String userId, long orderId, String code) {
        Order order = orders.findById(orderId).orElseThrow();
        Coupon coupon = coupons.findByCode(code);
        if (coupon.uses < coupon.maxUses && LocalDate.now().isBefore(coupon.lastDay)) {
            double total = 0;
            for (long itemId : order.itemIds) {
                Item item = items.findById(itemId).orElseThrow();
                total += item.price * item.count;
            }
            order.total = total - total * coupon.percent / 100;
            coupon.uses++;
            coupons.save(coupon);
            orders.save(order);
            log.info("coupon {} used by {}", code, order.customerEmail);
        }
        return order.total;
    }
}

class Logs { static Log of(String name) { return (t, v) -> {}; } }
