package ir.ac.ptm.service;

import ir.ac.ptm.model.OverdueTaskItem;
import ir.ac.ptm.model.Priority;
import ir.ac.ptm.model.Task;
import ir.ac.ptm.model.TaskList;
import ir.ac.ptm.model.TaskStatus;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * سرویس مدیریت کارها با ذخیره‌سازی درون‌حافظه‌ای مستقیم (نسخهٔ اولیهٔ مرحلهٔ ۲).
 */
public class TaskService {
    private final Map<Long, Task> tasksById = new LinkedHashMap<>();
    private final SessionContext sessionContext;
    private final TaskListService taskListService;
    private final Clock clock;
    private long nextTaskId = 1L;

    public TaskService(SessionContext sessionContext, TaskListService taskListService) {
        this(sessionContext, taskListService, Clock.systemDefaultZone());
    }

    public TaskService(SessionContext sessionContext, TaskListService taskListService, Clock clock) {
        this.sessionContext = sessionContext;
        this.taskListService = taskListService;
        this.clock = clock;
        this.taskListService.bindTaskStats(this::countUndoneTasksInList, this::hasAnyTasksInList);
    }

    public Task addTask(long listId, String rawTitle, String rawPriority, String rawDueDate) {
        sessionContext.requireAuthenticatedUser();
        taskListService.requireOwnedList(listId);

        String title = validateTitle(rawTitle);
        Priority priority = Priority.fromInput(rawPriority);
        LocalDate dueDate = parseAndValidateDueDate(rawDueDate);

        Task task = new Task(nextTaskId++, listId, title, priority, dueDate);
        tasksById.put(task.getId(), task);
        return task;
    }

    public List<Task> getTasksInList(long listId) {
        sessionContext.requireAuthenticatedUser();
        taskListService.requireOwnedList(listId);
        return tasksById.values().stream()
                .filter(task -> task.getListId() == listId)
                .toList();
    }

    public Task editTask(long taskId, String rawNewTitle, String rawNewPriority, String rawNewDueDate) {
        Task task = requireOwnedTask(taskId);
        if (!task.isUndone()) {
            throw new IllegalStateException("فقط کار انجام‌نشده قابل ویرایش است.");
        }

        // اعتبارسنجی اتمیک تمام مقادیر جدید پیش از اعمال هرگونه تغییر
        String newTitle = validateTitle(rawNewTitle);
        Priority newPriority = Priority.fromInput(rawNewPriority);
        String normalizedDueInput = (rawNewDueDate != null && "-".equals(rawNewDueDate.trim())) ? "" : rawNewDueDate;
        LocalDate newDueDate = parseAndValidateDueDate(normalizedDueInput);

        task.editDetails(newTitle, newPriority, newDueDate);
        return task;
    }

    public Task changeTaskStatus(long taskId, TaskStatus targetStatus) {
        Task task = requireOwnedTask(taskId);
        if (targetStatus == null) {
            throw new IllegalArgumentException("وضعیت مقصد نامعتبر است.");
        }
        if (task.getStatus() == targetStatus) {
            throw new IllegalStateException("کار هم‌اکنون در وضعیت «" + targetStatus.getPersianLabel() + "» است.");
        }
        task.changeStatus(targetStatus);
        return task;
    }

    public boolean deleteTask(long taskId, boolean confirmed) {
        Task task = requireOwnedTask(taskId);
        if (!confirmed) {
            return false;
        }
        tasksById.remove(task.getId());
        return true;
    }

    public List<OverdueTaskItem> getOverdueTasks() {
        sessionContext.requireAuthenticatedUser();
        LocalDate today = LocalDate.now(clock);
        Map<Long, TaskList> ownedLists = taskListService.getOwnedListsMap();

        return tasksById.values().stream()
                .filter(task -> ownedLists.containsKey(task.getListId()) && task.isOverdue(today))
                .map(task -> new OverdueTaskItem(
                        task.getId(),
                        task.getTitle(),
                        ownedLists.get(task.getListId()).getName(),
                        task.getPriority(),
                        task.getDueDate()
                ))
                .sorted(Comparator.comparing(OverdueTaskItem::dueDate)
                        .thenComparingLong(OverdueTaskItem::taskId))
                .toList();
    }

    public Task requireOwnedTask(long taskId) {
        sessionContext.requireAuthenticatedUser();
        Task task = tasksById.get(taskId);
        if (task == null) {
            throw new NotFoundException();
        }
        taskListService.requireOwnedList(task.getListId());
        return task;
    }

    public int countUndoneTasksInList(long listId) {
        return (int) tasksById.values().stream()
                .filter(task -> task.getListId() == listId && task.getStatus() == TaskStatus.UNDONE)
                .count();
    }

    public boolean hasAnyTasksInList(long listId) {
        return tasksById.values().stream()
                .anyMatch(task -> task.getListId() == listId);
    }

    public int countAllTasks() {
        return tasksById.size();
    }

    private String validateTitle(String rawTitle) {
        if (rawTitle == null) {
            throw new IllegalArgumentException("عنوان کار باید بین ۱ تا ۸۰ نویسه باشد.");
        }
        String trimmed = rawTitle.trim();
        if (trimmed.isEmpty() || trimmed.length() > 80) {
            throw new IllegalArgumentException("عنوان کار باید بین ۱ تا ۸۰ نویسه باشد.");
        }
        return trimmed;
    }

    private LocalDate parseAndValidateDueDate(String rawDueDate) {
        if (rawDueDate == null || rawDueDate.trim().isEmpty()) {
            return null;
        }
        LocalDate parsed;
        try {
            parsed = LocalDate.parse(rawDueDate.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("فرمت تاریخ مهلت نامعتبر است. فرمت صحیح: YYYY-MM-DD");
        }
        LocalDate today = LocalDate.now(clock);
        if (parsed.isBefore(today)) {
            throw new IllegalArgumentException("تاریخ مهلت نمی‌تواند قبل از امروز باشد.");
        }
        return parsed;
    }
}
