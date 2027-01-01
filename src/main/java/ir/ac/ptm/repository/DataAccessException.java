package ir.ac.ptm.repository;

/**
 * استثنای لایهٔ دسترسی به داده برای تفکیک خطای زیرساختی ذخیره‌سازی از نتیجهٔ خالی.
 */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
