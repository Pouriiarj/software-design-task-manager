package ir.ac.ptm.model;

import java.time.LocalDate;

/**
 * نمایندهٔ یک کار در فهرست کارها.
 */
public class Task {
    private final long id;
    private final long listId;
    private String title;
    private Priority priority;
    private LocalDate dueDate;
    private TaskStatus status;

    public Task(long id, long listId, String title, Priority priority, LocalDate dueDate) {
        this.id = id;
        this.listId = listId;
        this.title = title;
        this.priority = priority;
        this.dueDate = dueDate;
        this.status = TaskStatus.UNDONE;
    }

    public long getId() {
        return id;
    }

    public long getListId() {
        return listId;
    }

    public String getTitle() {
        return title;
    }

    public Priority getPriority() {
        return priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public boolean isUndone() {
        return status == TaskStatus.UNDONE;
    }

    public boolean isOverdue(LocalDate today) {
        return isUndone() && dueDate != null && dueDate.isBefore(today);
    }

    public void editDetails(String newTitle, Priority newPriority, LocalDate newDueDate) {
        if (!isUndone()) {
            throw new IllegalStateException("فقط کار انجام‌نشده قابل ویرایش است.");
        }
        this.title = newTitle;
        this.priority = newPriority;
        this.dueDate = newDueDate;
    }

    public void changeStatus(TaskStatus targetStatus) {
        if (targetStatus == null || targetStatus == this.status) {
            throw new IllegalArgumentException("وضعیت جدید باید متفاوت از وضعیت فعلی باشد.");
        }
        this.status = targetStatus;
    }
}
