package ir.ac.ptm.model;

/**
 * خلاصهٔ یک فهرست کار برای نمایش به کاربر (شناسه، نام و تعداد کارهای انجام‌نشده).
 */
public record TaskListSummary(long id, String name, int undoneTaskCount) {
}
