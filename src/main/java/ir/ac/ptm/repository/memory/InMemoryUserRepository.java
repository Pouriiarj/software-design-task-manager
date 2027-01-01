package ir.ac.ptm.repository.memory;

import ir.ac.ptm.model.User;
import ir.ac.ptm.repository.UserRepository;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * پیاده‌سازی درون‌حافظه‌ای مخزن کاربران.
 */
public class InMemoryUserRepository implements UserRepository {
    private final Map<String, User> usersByUsername = new LinkedHashMap<>();
    private long sequence = 1L;

    @Override
    public User save(User user) {
        if (user == null) {
            throw new IllegalArgumentException("کاربر نمی‌تواند تهی باشد.");
        }
        usersByUsername.put(user.getUsername(), user);
        return user;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        if (username == null) {
            throw new IllegalArgumentException("نام کاربری نمی‌تواند تهی باشد.");
        }
        return Optional.ofNullable(usersByUsername.get(username));
    }

    @Override
    public boolean existsByUsername(String username) {
        if (username == null) {
            throw new IllegalArgumentException("نام کاربری نمی‌تواند تهی باشد.");
        }
        return usersByUsername.containsKey(username);
    }

    @Override
    public long nextId() {
        return sequence++;
    }

    @Override
    public int count() {
        return usersByUsername.size();
    }
}
