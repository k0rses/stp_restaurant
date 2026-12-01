package cli;

import domain.MenuItem;
import domain.RestaurantOrder;
import repository.RepositoryException;
import service.RestaurantService;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class RestaurantCli {
    private final RestaurantService service;
    private final Scanner input;
    private final PrintStream out;
    private final DateTimeFormatter dateTime = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
            .withZone(ZoneId.systemDefault());

    public RestaurantCli(RestaurantService service, Scanner input, PrintStream out) {
        this.service = service;
        this.input = input;
        this.out = out;
    }

    public void run() {
        out.println("Меню и заказы ресторана, для списка команд введите help");
        while (input.hasNextLine()) {
            String line = input.nextLine().strip();
            String[] args = line.split("\\s+", line.startsWith("dish-add") ? 3 : 4);
            try {
                switch (args[0]) {
                    case "menu" -> service.menu().forEach(this::showDish);
                    case "dish-add" -> showDish(service.addDish(arg(args, 2), price(args, 1)));
                    case "dish-edit" -> {
                        service.updateDish(number(args, 1), arg(args, 3), price(args, 2));
                        out.println("Блюдо обновлено");
                    }
                    case "dish-delete" -> {
                        service.deleteDish(number(args, 1));
                        out.println("Блюдо удалено");
                    }
                    case "orders" -> service.orders().forEach(this::showOrderSummary);
                    case "order-add" -> showOrderSummary(service.openOrder(number(args, 1)));
                    case "order-show" -> showOrder(service.order(number(args, 1)));
                    case "order-move" -> {
                        service.moveOrder(number(args, 1), number(args, 2));
                        out.println("Номер стола обновлён");
                    }
                    case "order-delete" -> {
                        service.deleteOrder(number(args, 1));
                        out.println("Заказ удалён");
                    }
                    case "item-add" -> {
                        service.addOrderItem(number(args, 1), number(args, 2), number(args, 3));
                        out.println("Позиция добавлена");
                    }
                    case "item-edit" -> {
                        service.changeQuantity(number(args, 1), number(args, 2), number(args, 3));
                        out.println("Количество обновлено");
                    }
                    case "item-delete" -> {
                        service.removeOrderItem(number(args, 1), number(args, 2));
                        out.println("Позиция удалена");
                    }
                    case "help" -> showHelp();
                    case "exit" -> { return; }
                    case "" -> { }
                    default -> out.println("Неизвестная команда введите help");
                }
            } catch (IllegalArgumentException | RepositoryException exception) {
                exception.printStackTrace(System.err);
                out.println("Ошибка " + exception.getMessage());
            }
        }
    }

    private void showDish(MenuItem dish) {
        out.printf("#%d  %s  %s руб.%n", dish.id(), dish.name(), dish.price().toPlainString());
    }

    private void showOrderSummary(RestaurantOrder order) {
        out.printf("Заказ #%d  стол %d  %s  %s руб.%n",
                order.id(), order.tableNumber(), dateTime.format(order.orderedAt()), order.total().toPlainString());
    }

    private void showOrder(RestaurantOrder order) {
        showOrderSummary(order);
        if (order.items().isEmpty()) {
            out.println("В заказе пока нет блюд");
        }
        order.items().forEach(item -> out.printf("  Позиция #%d  %s  %d  %s руб.%n",
                item.id(), item.name(), item.quantity(), item.subtotal().toPlainString()));
    }

    private void showHelp() {
        out.print("""
            Блюда
              menu
              dish-add <цена> <название>
              dish-edit <блюдо> <цена> <название>
              dish-delete <блюдо>

            Заказы
              orders
              order-add <стол>
              order-show <заказ>
              order-move <заказ> <стол>
              order-delete <заказ>
              item-add <заказ> <блюдо> <количество>
              item-edit <заказ> <позиция> <количество>
              item-delete <заказ> <позиция>

            help | exit
            """);
    }

    private String arg(String[] args, int index) {
        if (index >= args.length) {
            throw new IllegalArgumentException("Не хватает аргументов, введите help");
        }
        return args[index];
    }

    private int number(String[] args, int index) {
        try {
            int value = Integer.parseInt(arg(args, index));
            if (value > 0) {
                return value;
            }
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Ожидается целое положительное число");
        }
        throw new IllegalArgumentException("Ожидается целое положительное число");
    }

    private BigDecimal price(String[] args, int index) {
        try {
            return new BigDecimal(arg(args, index).replace(',', '.'));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Укажите цену числом");
        }
    }
}
