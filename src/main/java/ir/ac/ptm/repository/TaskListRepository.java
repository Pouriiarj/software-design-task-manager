package ir.ac.ptm.repository;

import ir.ac.ptm.model.TaskList;

import java.util.List;
import java.util.Optional;

/**
 * قرارداد مخزن فهرست‌های کار (Design by Contract).
 */
public interface TaskListRepository {

    /**
     * ذخیرهٔ فهرست کار در مخزن.
     *
     * @param taskList فهرست کار (پیش‌شرط: {@code taskList != null})
     * @return فهرست ذخیره‌شده (پس‌شرط: با {@code findById(taskList.getId())} قابل بازیابی است)
     * @throws IllegalArgumentException اگر {@code taskList == null} باشد
     * @throws DataAccessException      در صورت بروز خطا در دسترسی به مخزن داده
     */
    TaskList save(TaskList taskList);

    /**
     * جست‌وجوی فهرست بر اساس شناسه.
     * تمایز شفاف: نبودن فهرست {@code Optional.empty()} برمی‌گرداند و خطای دسترسی {@code DataAccessException} پرتاب می‌کند.
     *
     * @param listId شناسهٔ فهرست
     * @return {@code Optional} شامل فهرست یا {@code Optional.empty()} در صورت نبودن
     * @throws DataAccessException در صورت بروز خطا در دسترسی به مخزن داده
     */
    Optional<TaskList> findById(long listId);

    /**
     * بازیابی تمام فهرست‌های متعلق به یک کاربر.
     * تمایز شفاف: در صورت نبودن فهرست، لیست خالی برگردانده می‌شود و خطای دسترسی {@code DataAccessException} پرتاب می‌کند.
     *
     * @param ownerId شناسهٔ مالک
     * @return لیست غیرتهی/تهی فهرست‌های کاربر (هرگز {@code null} نیست)
     * @throws DataAccessException در صورت بروز خطا در دسترسی به مخزن داده
     */
    List<TaskList> findByOwnerId(long ownerId);

    /**
     * بررسی تکراری بودن نام فهرست در سطح یک کاربر.
     *
     * @param ownerId شناسهٔ مالک
     * @param name    نام فهرست (پیش‌شرط: {@code name != null})
     * @return {@code true} در صورت وجود فهرستی با این نام برای همان کاربر
     * @throws IllegalArgumentException اگر {@code name == null} باشد
     * @throws DataAccessException      در صورت بروز خطا در دسترسی به مخزن داده
     */
    boolean existsByOwnerIdAndName(long ownerId, String name);

    /**
     * حذف فهرست بر اساس شناسه.
     *
     * @param listId شناسهٔ فهرست (پس‌شرط: در صورت وجود از مخزن حذف می‌شود)
     * @throws DataAccessException در صورت بروز خطا در دسترسی به مخزن داده
     */
    void deleteById(long listId);

    /**
     * تولید شناسهٔ یکتای بعدی برای فهرست جدید.
     *
     * @return شناسهٔ مثبت و یکتا
     * @throws DataAccessException در صورت بروز خطا در دسترسی به مخزن داده
     */
    long nextId();

    /**
     * تعداد کل فهرست‌های موجود در مخزن.
     *
     * @return تعداد غیرمنفی فهرست‌ها
     * @throws DataAccessException در صورت بروز خطا در دسترسی به مخزن داده
     */
    int count();
}
