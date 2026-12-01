import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import cli.RestaurantCli;
import domain.MenuItem;
import domain.OrderItem;
import domain.RestaurantOrder;
import repository.HibernateRepository;
import service.RestaurantService;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        SessionFactory factory;
        try {
            factory = configure().buildSessionFactory();
        } catch (RuntimeException exception) {
            System.err.println("Не удалось запустить приложение. Проверьте настройки PostgreSQL");
            System.err.println(exception.getMessage());
            return;
        }
        try (factory; Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            var service = new RestaurantService(
                    new HibernateRepository<>(factory, MenuItem.class),
                    new HibernateRepository<>(factory, RestaurantOrder.class)
            );
            new RestaurantCli(service, scanner, System.out).run();
        }
    }

    private static Configuration configure() {
        return new Configuration()
                .setProperty("hibernate.connection.url", env("DB_URL"))
                .setProperty("hibernate.connection.username", env("DB_USER"))
                .setProperty("hibernate.connection.password", System.getenv().getOrDefault("DB_PASSWORD", ""))
                .setProperty("hibernate.connection.driver_class", "org.postgresql.Driver")
                .setProperty("hibernate.hbm2ddl.auto", "validate")
                .setProperty("hibernate.connection.pool_size", "2")
                .addAnnotatedClass(MenuItem.class)
                .addAnnotatedClass(RestaurantOrder.class)
                .addAnnotatedClass(OrderItem.class);
    }

    private static String env(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Задайте переменную окружения " + name);
        }
        return value;
    }
}
