package service;

import domain.MenuItem;
import domain.RestaurantOrder;
import repository.Repository;
import java.math.BigDecimal;
import java.util.List;

public class RestaurantService {
    private final Repository<MenuItem> menu;
    private final Repository<RestaurantOrder> orders;

    public RestaurantService(Repository<MenuItem> menu, Repository<RestaurantOrder> orders) {
        this.menu = menu;
        this.orders = orders;
    }

    public MenuItem addDish(String name, BigDecimal price) { return menu.add(new MenuItem(name, price)); }
    public List<MenuItem> menu() { return menu.list(); }
    public void updateDish(int id, String name, BigDecimal price) { menu.update(id, dish -> dish.update(name, price)); }
    public void deleteDish(int id) { menu.delete(id); }

    public RestaurantOrder openOrder(int table) { return orders.add(new RestaurantOrder(table)); }
    public List<RestaurantOrder> orders() { return orders.list(); }
    public RestaurantOrder order(int id) {
        return orders.find(id).orElseThrow(() -> new IllegalArgumentException("Заказ не найден"));
    }
    public void moveOrder(int id, int table) { orders.update(id, order -> order.moveToTable(table)); }
    public void deleteOrder(int id) { orders.delete(id); }

    public void addOrderItem(int orderId, int dishId, int quantity) {
        MenuItem dish = menu.find(dishId)
                .orElseThrow(() -> new IllegalArgumentException("Блюдо не найдено"));
        orders.update(orderId, order -> order.addItem(dish, quantity));
    }

    public void changeQuantity(int orderId, int itemId, int quantity) {
        orders.update(orderId, order -> order.changeQuantity(itemId, quantity));
    }

    public void removeOrderItem(int orderId, int itemId) {
        orders.update(orderId, order -> order.removeItem(itemId));
    }
}