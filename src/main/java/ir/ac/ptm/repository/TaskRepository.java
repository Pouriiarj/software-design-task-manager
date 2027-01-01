package ir.ac.ptm.repository;

import ir.ac.ptm.model.Task;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * قرارداد مخزن کارها (Design by Contract).
 */
public interface TaskRepository {

    /**
     * ذخیره یا به‌روزرسانی کار در مخزن.
     *
     * @param task موجودیت کار (پیش‌شرط: {@code task != null})
     * @return کار ذخیره‌شده (پس‌شرط: با {@code findById(task.getId())} قابل بازیابی است)
     * @throws IllegalArgumentException اگر {@code task == null} باشد
     * @throws DataAccessException      در صورت بروز خطا در دسترسی به مخزن داده
     */
    Task save(Task task);

    /**
     * جست‌وجوی کار بر اساس شناسه.
     * تمایز شفاف: نبودن کار {@code Optional.empty()} برمی‌گرداند و خطای دسترسی {@code DataAccessException} پرتاب می‌کند.
     *
     * @param taskId شناسهٔ کار
     * @return {@code Optional} شامل کار یا {@code Optional.empty()} در صورت نبودن
     * @throws DataAccessException در صورت بروز خطا در دسترسی به مخزن داده
     */
    Optional<Task> findById(long taskId);

    /**
     * بازیابی کارهای متعلق به یک فهرست.
     * تمایز شفاف: در صورت خالی بودن فهرست، لیست خالی برمی‌گرداند.
     *
     * @param listId شناسهٔ فهرست
     * @return لیست کارهای فهرست (هرگز {@code null} نیست)
     * @throws DataAccessException در صورت بروز خطا در دسترسی به مخزن داده
     */
    List<Task> findByListId(long listId);

    /**
     * بازیابی تمام کارهای متعلق به مجموعه‌ای از شناسه‌های فهرست.
     *
     * @param listIds مجموعه شناسه‌های فهرست (پیش‌شرط: {@code listIds != null})
     * @return لیست کارهای متعلق به آن فهرست‌ها (هرگز {@code null} نیست)
     * @throws IllegalArgumentException اگر {@code listIds == null} باشد
     * @throws DataAccessException      در صورت بروز خطا در دسترسی به مخزن داده
     */
    List<Task> findByListIds(Collection<Long> listIds);

    /**
     * شمارش کارهای انجام‌نشدهٔ یک فهرست.
     *
     * @param listId شناسهٔ فهرست
     * @return تعداد غیرمنفی کارهای انجام‌نشده
     * @throws DataAccessException در صورت بروز خطا در دسترسی به مخزن داده
     */
    int countUndoneByListId(long listId);

    /**
     * بررسی وجود دست‌کم یک کار (در هر وضعیتی) در فهرست.
     *
     * @param listId شناسهٔ فهرست
     * @return {@code true} در صورت وجود حتی یک کار
     * @throws DataAccessException در صورت بروز خطا در دسترسی به مخزن داده
     */
    boolean existsByListId(long listId);

    /**
     * حذف کار بر اساس شناسه.
     *
     * @param taskId شناسهٔ کار (پس‌شرط: در صورت وجود از مخزن حذف می‌شود)
     * @throws DataAccessException در صورت بروز خطا در دسترسی به مخزن داده
     */
    void deleteById(long taskId);

    /**
     * تولید شناسهٔ یکتای بعدی برای کار جدید.
     *
     * @return شناسهٔ مثبت و یکتا
     * @throws DataAccessException در صورت بروز خطا در دسترسی به مخزن داده
     */
    long nextId();

    /**
     * تعداد کل کارهای موجود در مخزن.
     *
     * @return تعداد غیرمنفی کارها
     * @throws DataAccessException در صورت بروز خطا در دسترسی به مخزن داده
     */
    int count();
}
