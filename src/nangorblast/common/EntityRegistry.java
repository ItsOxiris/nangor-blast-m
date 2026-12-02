package nangorblast.common;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class EntityRegistry<T> {
    private final CopyOnWriteArrayList<T> items = new CopyOnWriteArrayList<>();

    public void add(T entity) {
        if (entity != null) {
            items.add(entity);
        }
    }

    public void removeIf(Predicate<T> condition) {
        items.removeIf(condition);
    }

    public void forEach(Consumer<T> action) {
        items.forEach(action);
    }

    public List<T> getAll() {
        return List.copyOf(items);
    }

    public void clear() {
        items.clear();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}
