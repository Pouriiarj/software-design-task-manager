package ir.ac.ptm.service;

/**
 * استثنای دامنه برای نبودن شناسه یا عدم مالکیت آن توسط کاربر جاری.
 */
public class NotFoundException extends RuntimeException {
    public static final String EXACT_MESSAGE = "مورد یافت نشد";

    public NotFoundException() {
        super(EXACT_MESSAGE);
    }
}
