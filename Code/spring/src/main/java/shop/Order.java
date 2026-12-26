package shop;

import jakarta.persistence.*;
import java.util.*;
import org.hibernate.annotations.UuidGenerator;

// [order]
@Entity
@Table(name = "orders",
       uniqueConstraints = @UniqueConstraint(columnNames = {"customerId", "requestKey"}))
public class Order {
    public enum Status { NEW, PAID, SENT, CANCELLED }

    @Id @UuidGenerator(style = UuidGenerator.Style.VERSION_7) private UUID id;   // sorted by time
    @Version private Integer version;                   // two changes at once: the second one fails
    private String customerId;
    private String requestKey;                              // against repeats
    @Enumerated(EnumType.STRING) private Status status = Status.NEW;     // as text, not a number
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true) @JoinColumn(name = "order_id")
    private List<Item> items = new ArrayList<>();           // lazy: loaded only when you touch it

    protected Order() {}                                    // Hibernate needs this one

    public Order(String customerId, String requestKey, List<Item> items) {
        this.customerId = customerId;
        this.requestKey = requestKey;
        this.items.addAll(items);
    }

    public boolean cancel() {
        if (status == Status.SENT) return false;
        status = Status.CANCELLED;
        return true;
    }

    public UUID getId() { return id; }
    public Status getStatus() { return status; }
    public List<Item> getItems() { return List.copyOf(items); }
}
// [/order]
