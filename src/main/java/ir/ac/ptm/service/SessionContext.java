package ir.ac.ptm.service;

import ir.ac.ptm.model.User;

import java.util.Optional;

/**
 * مدیریت نشست کاربر جاری در حافظه برای کنترل دسترسی داستان‌های ۴ تا ۱۲.
 */
public class SessionContext {
    private User currentUser;

    public void login(User user) {
        if (user == null) {
            throw new IllegalArgumentException("کاربر نامعتبر است.");
        }
        this.currentUser = user;
    }

    public void logout() {
        this.currentUser = null;
    }

    public boolean isAuthenticated() {
        return currentUser != null;
    }

    public Optional<User> getCurrentUser() {
        return Optional.ofNullable(currentUser);
    }

    public User requireAuthenticatedUser() {
        if (currentUser == null) {
            throw new UnauthorizedException();
        }
        return currentUser;
    }
}
