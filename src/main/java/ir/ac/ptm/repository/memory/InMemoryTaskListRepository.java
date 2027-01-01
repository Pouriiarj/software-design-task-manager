package ir.ac.ptm.repository.memory;

import ir.ac.ptm.model.TaskList;
import ir.ac.ptm.repository.TaskListRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * پیاده‌سازی درون‌حافظه‌ای مخزن فهرست‌های کار.
 */
public class InMemoryTaskListRepository implements TaskListRepository {
    private final Map<Long, TaskList> taskListsById = new LinkedHashMap<>();
    private long sequence = 1L;

    @Override
    public TaskList save(TaskList taskList) {
        if (taskList == null) {
            throw new IllegalArgumentException("فهرست کار نمی‌تواند تهی باشد.");
        }
        taskListsById.put(taskList.getId(), taskList);
        return taskList;
    }

    @Override
    public Optional<TaskList> findById(long listId) {
        return Optional.ofNullable(taskListsById.get(listId));
    }

    @Override
    public List<TaskList> findByOwnerId(long ownerId) {
        return taskListsById.values().stream()
                .filter(list -> list.getOwnerId() == ownerId)
                .toList();
    }

    @Override
    public boolean existsByOwnerIdAndName(long ownerId, String name) {
        if (name == null) {
            throw new IllegalArgumentException("نام فهرست نمی‌تواند تهی باشد.");
        }
        return taskListsById.values().stream()
                .anyMatch(list -> list.getOwnerId() == ownerId && list.getName().equals(name));
    }

    @Override
    public void deleteById(long listId) {
        taskListsById.remove(listId);
    }

    @Override
    public long nextId() {
        return sequence++;
    }

    @Override
    public int count() {
        return taskListsById.size();
    }
}
