package ir.ac.ptm.service;

import ir.ac.ptm.model.TaskList;
import ir.ac.ptm.model.TaskListSummary;
import ir.ac.ptm.model.User;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.LongPredicate;
import java.util.function.LongToIntFunction;

/**
 * سرویس مدیریت فهرست‌های کار با ذخیره‌سازی درون‌حافظه‌ای مستقیم (نسخهٔ اولیهٔ مرحلهٔ ۲).
 */
public class TaskListService {
    private final Map<Long, TaskList> taskListsById = new LinkedHashMap<>();
    private final SessionContext sessionContext;
    private long nextListId = 1L;
    private LongToIntFunction undoneTasksCounter = listId -> 0;
    private LongPredicate anyTasksPredicate = listId -> false;

    public TaskListService(SessionContext sessionContext) {
        this.sessionContext = sessionContext;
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

        boolean duplicateForUser = taskListsById.values().stream()
                .anyMatch(list -> list.getOwnerId() == currentUser.getId() && list.getName().equals(name));
        if (duplicateForUser) {
            throw new IllegalArgumentException("فهرستی با این نام از قبل برای شما وجود دارد.");
        }

        TaskList list = new TaskList(nextListId++, currentUser.getId(), name);
        taskListsById.put(list.getId(), list);
        return list;
    }

    public List<TaskListSummary> getUserLists() {
        User currentUser = sessionContext.requireAuthenticatedUser();
        return taskListsById.values().stream()
                .filter(list -> list.getOwnerId() == currentUser.getId())
                .map(list -> new TaskListSummary(list.getId(), list.getName(), countUndoneTasks(list.getId())))
                .toList();
    }

    public void deleteList(long listId) {
        TaskList list = requireOwnedList(listId);
        if (hasAnyTasks(list.getId())) {
            throw new IllegalStateException("فقط فهرست کاملاً خالی قابل حذف است؛ این فهرست هنوز دارای کار است.");
        }
        taskListsById.remove(list.getId());
    }

    public TaskList requireOwnedList(long listId) {
        User currentUser = sessionContext.requireAuthenticatedUser();
        TaskList list = taskListsById.get(listId);
        if (list == null || list.getOwnerId() != currentUser.getId()) {
            throw new NotFoundException();
        }
        return list;
    }

    public Map<Long, TaskList> getOwnedListsMap() {
        User currentUser = sessionContext.requireAuthenticatedUser();
        Map<Long, TaskList> owned = new LinkedHashMap<>();
        for (TaskList list : taskListsById.values()) {
            if (list.getOwnerId() == currentUser.getId()) {
                owned.put(list.getId(), list);
            }
        }
        return owned;
    }

    public void bindTaskStats(LongToIntFunction undoneTasksCounter, LongPredicate anyTasksPredicate) {
        this.undoneTasksCounter = undoneTasksCounter;
        this.anyTasksPredicate = anyTasksPredicate;
    }

    protected int countUndoneTasks(long listId) {
        return undoneTasksCounter.applyAsInt(listId);
    }

    protected boolean hasAnyTasks(long listId) {
        return anyTasksPredicate.test(listId);
    }

    public int countAllLists() {
        return taskListsById.size();
    }
}
