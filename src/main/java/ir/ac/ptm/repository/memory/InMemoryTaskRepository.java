package ir.ac.ptm.repository.memory;

import ir.ac.ptm.model.Task;
import ir.ac.ptm.model.TaskStatus;
import ir.ac.ptm.repository.TaskRepository;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * پیاده‌سازی درون‌حافظه‌ای مخزن کارها.
 */
public class InMemoryTaskRepository implements TaskRepository {
    private final Map<Long, Task> tasksById = new LinkedHashMap<>();
    private long sequence = 1L;

    @Override
    public Task save(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("کار نمی‌تواند تهی باشد.");
        }
        tasksById.put(task.getId(), task);
        return task;
    }

    @Override
    public Optional<Task> findById(long taskId) {
        return Optional.ofNullable(tasksById.get(taskId));
    }

    @Override
    public List<Task> findByListId(long listId) {
        return tasksById.values().stream()
                .filter(task -> task.getListId() == listId)
                .toList();
    }

    @Override
    public List<Task> findByListIds(Collection<Long> listIds) {
        if (listIds == null) {
            throw new IllegalArgumentException("مجموعهٔ شناسه‌های فهرست نمی‌تواند تهی باشد.");
        }
        return tasksById.values().stream()
                .filter(task -> listIds.contains(task.getListId()))
                .toList();
    }

    @Override
    public int countUndoneByListId(long listId) {
        return (int) tasksById.values().stream()
                .filter(task -> task.getListId() == listId && task.getStatus() == TaskStatus.UNDONE)
                .count();
    }

    @Override
    public boolean existsByListId(long listId) {
        return tasksById.values().stream()
                .anyMatch(task -> task.getListId() == listId);
    }

    @Override
    public void deleteById(long taskId) {
        tasksById.remove(taskId);
    }

    @Override
    public long nextId() {
        return sequence++;
    }

    @Override
    public int count() {
        return tasksById.size();
    }
}
