package ir.ac.ptm.service;

/**
 * استثنای عدم احراز هویت برای عملیات نیازمند ورود به حساب کاربری.
 */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException() {
        super("ابتدا باید وارد حساب کاربری خود شوید.");
    }

    public UnauthorizedException(String message) {
        super(message);
    }
}
