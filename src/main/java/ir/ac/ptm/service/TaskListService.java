package ir.ac.ptm.service;

import ir.ac.ptm.model.TaskList;
import ir.ac.ptm.model.TaskListSummary;
import ir.ac.ptm.model.User;
import ir.ac.ptm.repository.TaskListRepository;
import ir.ac.ptm.repository.TaskRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * سرویس مدیریت فهرست‌های کار در معماری لایه‌ای با تزریق وابستگی از طریق سازنده.
 */
public class TaskListService {
    private final TaskListRepository taskListRepository;
    private final TaskRepository taskRepository;
    private final SessionContext sessionContext;

    public TaskListService(
            TaskListRepository taskListRepository,
            TaskRepository taskRepository,
            SessionContext sessionContext
    ) {
        this.taskListRepository = Objects.requireNonNull(taskListRepository, "taskListRepository");
        this.taskRepository = Objects.requireNonNull(taskRepository, "taskRepository");
        this.sessionContext = Objects.requireNonNull(sessionContext, "sessionContext");
    }

    public TaskList createList(String rawName) {
        User currentUser = sessionContext.requireAuthenticatedUser();
        if (rawName == null) {
            throw new IllegalArgumentException("نام فهرست باید بین ۱ تا ۴۰ نویسه باشد.");
        }
        String name = rawName.trim();
        if (name.isEmpty() || name.length() > 40) {
            throw new IllegalArgumentException("نام فهرست باید بین ۱ تا ۴۰ نویسه باشد.");
        }

        if (taskListRepository.existsByOwnerIdAndName(currentUser.getId(), name)) {
            throw new IllegalArgumentException("فهرستی با این نام از قبل برای شما وجود دارد.");
        }

        TaskList list = new TaskList(taskListRepository.nextId(), currentUser.getId(), name);
        return taskListRepository.save(list);
    }

    public List<TaskListSummary> getUserLists() {
        User currentUser = sessionContext.requireAuthenticatedUser();
        return taskListRepository.findByOwnerId(currentUser.getId()).stream()
                .map(list -> new TaskListSummary(
                        list.getId(),
                        list.getName(),
                        taskRepository.countUndoneByListId(list.getId())
                ))
                .toList();
    }

    public void deleteList(long listId) {
        TaskList list = requireOwnedList(listId);
        if (taskRepository.existsByListId(list.getId())) {
            throw new IllegalStateException("فقط فهرست کاملاً خالی قابل حذف است؛ این فهرست هنوز دارای کار است.");
        }
        taskListRepository.deleteById(list.getId());
    }

    public TaskList requireOwnedList(long listId) {
        User currentUser = sessionContext.requireAuthenticatedUser();
        TaskList list = taskListRepository.findById(listId)
                .orElseThrow(NotFoundException::new);
        if (list.getOwnerId() != currentUser.getId()) {
            throw new NotFoundException();
        }
        return list;
    }

    public Map<Long, TaskList> getOwnedListsMap() {
        User currentUser = sessionContext.requireAuthenticatedUser();
        Map<Long, TaskList> owned = new LinkedHashMap<>();
        for (TaskList list : taskListRepository.findByOwnerId(currentUser.getId())) {
            owned.put(list.getId(), list);
        }
        return owned;
    }

    public int countAllLists() {
        return taskListRepository.count();
    }
}
