package repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

public class HibernateRepository<T> implements Repository<T> {
    private final EntityManagerFactory factory;
    private final Class<T> type;
    private final String entityName;

    public HibernateRepository(EntityManagerFactory factory, Class<T> type) {
        this.factory = factory;
        this.type = type;
        this.entityName = factory.getMetamodel().entity(type).getName();
    }

    @Override
    public T add(T entity) {
        return inTransaction(manager -> {
            manager.persist(entity);
            return entity;
        });
    }

    @Override
    public List<T> list() {
        return inTransaction(manager -> manager.createQuery(
                "select e from " + entityName + " e order by e.id", type
        ).getResultList());
    }

    @Override
    public Optional<T> find(int id) {
        return inTransaction(manager -> Optional.ofNullable(manager.find(type, id)));
    }

    @Override
    public void update(int id, Consumer<T> changes) {
        inTransaction(manager -> {
            changes.accept(requireEntity(manager, id));
            return null;
        });
    }

    @Override
    public void delete(int id) {
        inTransaction(manager -> {
            manager.remove(requireEntity(manager, id));
            return null;
        });
    }

    private T requireEntity(EntityManager manager, int id) {
        T entity = manager.find(type, id);
        if (entity == null) {
            throw new IllegalArgumentException("Запись с таким ID не найдена");
        }
        return entity;
    }

    private <R> R inTransaction(Function<EntityManager, R> work) {
        try (EntityManager manager = factory.createEntityManager()) {
            var transaction = manager.getTransaction();
            transaction.begin();
            try {
                R result = work.apply(manager);
                transaction.commit();
                return result;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    try {
                        transaction.rollback();
                    } catch (RuntimeException rollbackFailure) {
                        exception.addSuppressed(rollbackFailure);
                    }
                }
                throw exception;
            }
        } catch (PersistenceException exception) {
            throw new RepositoryException(databaseMessage(exception), exception);
        }
    }

    private String databaseMessage(Throwable exception) {
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sqlException) {
                if ("23503".equals(sqlException.getSQLState())) {
                    return "Операция нарушает связь с другим объектом. Блюдо из заказа нельзя удалить";
                }
                if ("23505".equals(sqlException.getSQLState())) {
                    return "Запись с такими данными уже существует";
                }
            }
        }
        return "Не удалось выполнить операцию с базой данных";
    }
}
