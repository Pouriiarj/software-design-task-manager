package ir.ac.ptm.service;

import ir.ac.ptm.model.User;
import ir.ac.ptm.repository.UserRepository;

import java.util.Objects;
import java.util.Optional;

/**
 * سرویس مدیریت حساب کاربری در معماری لایه‌ای با تزریق وابستگی از طریق سازنده.
 */
public class UserService {
    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final SessionContext sessionContext;

    public UserService(
            UserRepository userRepository,
            PasswordHasher passwordHasher,
            SessionContext sessionContext
    ) {
        this.userRepository = Objects.requireNonNull(userRepository, "userRepository");
        this.passwordHasher = Objects.requireNonNull(passwordHasher, "passwordHasher");
        this.sessionContext = Objects.requireNonNull(sessionContext, "sessionContext");
    }

    public User register(String rawUsername, String rawPassword) {
        if (rawUsername == null || rawUsername.trim().isEmpty()) {
            throw new IllegalArgumentException("نام کاربری الزامی است.");
        }
        String username = rawUsername.trim();

        if (rawPassword == null || rawPassword.length() < 8) {
            throw new IllegalArgumentException("رمز عبور باید دست‌کم ۸ نویسه داشته باشد.");
        }

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("این نام کاربری قبلاً ثبت شده است.");
        }

        String passwordHash = passwordHasher.hash(rawPassword);
        User user = new User(userRepository.nextId(), username, passwordHash);
        return userRepository.save(user);
    }

    public User login(String rawUsername, String rawPassword) {
        if (rawUsername == null || rawUsername.trim().isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("نام کاربری و رمز عبور الزامی هستند.");
        }
        String username = rawUsername.trim();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("نام کاربری یا رمز عبور نادرست است."));

        if (!passwordHasher.matches(rawPassword, user.getPasswordHash())) {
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
        return userRepository.findByUsername(rawUsername.trim());
    }

    public int countUsers() {
        return userRepository.count();
    }
}
