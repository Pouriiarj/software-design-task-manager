package ir.ac.ptm.service;

/**
 * استراتژی هش و بررسی رمز عبور برای رعایت اصول OCP و DIP.
 */
public interface PasswordHasher {
    String hash(String rawPassword);

    boolean matches(String rawPassword, String storedHash);
}
