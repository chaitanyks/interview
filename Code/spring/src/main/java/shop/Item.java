package shop;

import jakarta.persistence.*;

@Entity
public class Item {
    @Id @GeneratedValue(strategy = GenerationType.SEQUENCE) private Long id;
    private String product;
    private int pieces;
    private long cents;                                     // the price on that day

    protected Item() {}

    public Item(String product, int pieces, long cents) {
        this.product = product;
        this.pieces = pieces;
        this.cents = cents;
    }

    public long total() { return pieces * cents; }
}
