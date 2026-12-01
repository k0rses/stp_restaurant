package domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "menu_items")
public class MenuItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "menu_item_id")
    private Integer id;

    @Column(name = "item_name", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "current_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    protected MenuItem() {}

    public MenuItem(String name, BigDecimal price) {
        update(name, price);
    }

    public void update(String name, BigDecimal price) {
        String trimmed = name.strip();
        if (trimmed.isEmpty() || trimmed.length() > 100) {
            throw new IllegalArgumentException("Название должно содержать от 1 до 100 символов");
        }
        if (price.signum() < 0 || price.compareTo(new BigDecimal("99999999.99")) > 0) {
            throw new IllegalArgumentException("Цена должна быть от 0 до 99999999,99");
        }
        try {
            this.price = price.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Укажите цену с точностью до копеек");
        }
        this.name = trimmed;
    }

    public Integer id() { return id; }
    public String name() { return name; }
    public BigDecimal price() { return price; }
}
