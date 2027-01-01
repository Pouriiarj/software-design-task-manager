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
}
