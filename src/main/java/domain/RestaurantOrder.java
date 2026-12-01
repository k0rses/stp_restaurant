package domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class RestaurantOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private Integer id;

    @Column(name = "table_number", nullable = false)
    private int tableNumber;

    @Column(name = "ordered_at", nullable = false, updatable = false)
    private Instant orderedAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("id")
    private List<OrderItem> items = new ArrayList<>();

    protected RestaurantOrder() {}

    public RestaurantOrder(int tableNumber) {
        moveToTable(tableNumber);
        orderedAt = Instant.now();
    }

    public void moveToTable(int tableNumber) {
        if (tableNumber <= 0 || tableNumber > 10) {
            throw new IllegalArgumentException("Номер стола должен быть больше нуля и не более 10");
        }
        this.tableNumber = tableNumber;
    }

    public void addItem(MenuItem menuItem, int quantity) {
        if (items.stream().anyMatch(item -> item.contains(menuItem))) {
            throw new IllegalArgumentException("Блюдо уже есть в заказе. Измените количество позиции");
        }
        items.add(new OrderItem(this, menuItem, quantity));
    }

    public void changeQuantity(int itemId, int quantity) {
        findItem(itemId).changeQuantity(quantity);
    }

    public void removeItem(int itemId) {
        items.remove(findItem(itemId));
    }

    private OrderItem findItem(int itemId) {
        return items.stream()
                .filter(item -> Integer.valueOf(itemId).equals(item.id()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("В заказе нет такой позиции"));
    }

    public BigDecimal total() {
        return items.stream().map(OrderItem::subtotal).reduce(new BigDecimal("0.00"), BigDecimal::add);
    }

    public Integer id() { return id; }
    public int tableNumber() { return tableNumber; }
    public Instant orderedAt() { return orderedAt; }
    public List<OrderItem> items() { return List.copyOf(items); }
}
