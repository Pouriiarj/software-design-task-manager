package ir.ac.ptm.service;

import ir.ac.ptm.model.User;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * سرویس مدیریت کاربران با ذخیره‌سازی درون‌حافظه‌ای مستقیم (نسخهٔ اولیهٔ مرحلهٔ ۲).
 */
public class UserService {
    private final Map<String, User> usersByUsername = new LinkedHashMap<>();
    private final SessionContext sessionContext;
    private long nextUserId = 1L;

    public UserService() {
        this(new SessionContext());
    }

    public UserService(SessionContext sessionContext) {
        this.sessionContext = sessionContext;
    }

    public User register(String rawUsername, String rawPassword) {
        if (rawUsername == null || rawUsername.trim().isEmpty()) {
            throw new IllegalArgumentException("نام کاربری الزامی است.");
        }
        String username = rawUsername.trim();

        if (rawPassword == null || rawPassword.length() < 8) {
            throw new IllegalArgumentException("رمز عبور باید دست‌کم ۸ نویسه داشته باشد.");
        }

        if (usersByUsername.containsKey(username)) {
            throw new IllegalArgumentException("این نام کاربری قبلاً ثبت شده است.");
        }

        String passwordHash = PasswordHashUtil.sha256(rawPassword);
        User user = new User(nextUserId++, username, passwordHash);
        usersByUsername.put(username, user);
        return user;
    }

    public User login(String rawUsername, String rawPassword) {
        if (rawUsername == null || rawUsername.trim().isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("نام کاربری و رمز عبور الزامی هستند.");
        }
        String username = rawUsername.trim();
        User user = usersByUsername.get(username);
        if (user == null) {
            throw new IllegalArgumentException("نام کاربری یا رمز عبور نادرست است.");
        }
        String candidateHash = PasswordHashUtil.sha256(rawPassword);
        if (!user.getPasswordHash().equals(candidateHash)) {
            throw new IllegalArgumentException("نام کاربری یا رمز عبور نادرست است.");
        }
        sessionContext.login(user);
        return user;
    }

    public void logout() {
        sessionContext.requireAuthenticatedUser();
        sessionContext.logout();
    }

    public SessionContext getSessionContext() {
        return sessionContext;
    }

    public Optional<User> findByUsername(String rawUsername) {
        if (rawUsername == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(usersByUsername.get(rawUsername.trim()));
    }

    public int countUsers() {
        return usersByUsername.size();
    }
}
