package ir.ac.ptm.model;

import java.time.LocalDate;

/**
 * آیتم خروجی برای نمایش کارهای عقب‌افتاده همراه با نام فهرست.
 */
public record OverdueTaskItem(
        long taskId,
        String title,
        String listName,
        Priority priority,
        LocalDate dueDate
) {
}
