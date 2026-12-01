package repository;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public interface Repository<T> {
    T add(T entity);
    List<T> list();
    Optional<T> find(int id);
    void update(int id, Consumer<T> changes);
    void delete(int id);
}
