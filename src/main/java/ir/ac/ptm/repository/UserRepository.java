package ir.ac.ptm.repository;

import ir.ac.ptm.model.User;

import java.util.Optional;

/**
 * قرارداد مخزن کاربران (Design by Contract).
 */
public interface UserRepository {

    /**
     * ذخیرهٔ کاربر در مخزن.
     *
     * @param user موجودیت کاربر (پیش‌شرط: {@code user != null} و دارای شناسه و نام کاربری معتبر)
     * @return کاربر ذخیره‌شده (پس‌شرط: در مخزن ثبت شده و با نام کاربری قابل بازیابی است)
     * @throws IllegalArgumentException اگر {@code user == null} باشد
     * @throws DataAccessException      در صورت بروز خطا در دسترسی به مخزن داده
     */
    User save(User user);

    /**
     * جست‌وجوی کاربر بر اساس نام کاربری دقیق.
     * تمایز شفاف: نبودن کاربر {@code Optional.empty()} برمی‌گرداند و خطای دسترسی {@code DataAccessException} پرتاب می‌کند.
     *
     * @param username نام کاربری (پیش‌شرط: {@code username != null})
     * @return {@code Optional} شامل کاربر در صورت وجود، و در غیر این صورت {@code Optional.empty()}
     * @throws IllegalArgumentException اگر {@code username == null} باشد
     * @throws DataAccessException      در صورت بروز خطا در دسترسی به مخزن داده
     */
    Optional<User> findByUsername(String username);

    /**
     * بررسی وجود کاربر با نام کاربری مشخص.
     *
     * @param username نام کاربری (پیش‌شرط: {@code username != null})
     * @return {@code true} در صورت وجود، و {@code false} در غیر این صورت
     * @throws IllegalArgumentException اگر {@code username == null} باشد
     * @throws DataAccessException      در صورت بروز خطا در دسترسی به مخزن داده
     */
    boolean existsByUsername(String username);

    /**
     * تولید شناسهٔ یکتای بعدی برای کاربر جدید.
     *
     * @return شناسهٔ مثبت و یکتا
     * @throws DataAccessException در صورت بروز خطا در دسترسی به مخزن داده
     */
    long nextId();

    /**
     * تعداد کل کاربران ثبت‌شده در مخزن.
     *
     * @return تعداد غیرمنفی کاربران
     * @throws DataAccessException در صورت بروز خطا در دسترسی به مخزن داده
     */
    int count();
}
