package ir.ac.ptm.ui;

import ir.ac.ptm.model.User;
import ir.ac.ptm.service.UserService;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * رابط خط فرمان (CLI) سامانه با پشتیبانی کامل از UTF-8.
 */
public class ConsoleApp {
    private final UserService userService;
    private final Scanner scanner;
    private final PrintStream out;
    private User currentUser;

    public ConsoleApp(UserService userService, InputStream in, PrintStream out) {
        this.userService = userService;
        this.scanner = new Scanner(in, StandardCharsets.UTF_8);
        this.out = new PrintStream(out, true, StandardCharsets.UTF_8);
    }

    public void start() {
        boolean running = true;
        while (running) {
            if (currentUser == null) {
                running = handleGuestLoop();
            } else {
                running = handleUserLoop();
            }
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    private boolean handleGuestLoop() {
        printGuestMenu();
        if (!scanner.hasNextLine()) {
            return false;
        }
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1" -> handleRegister();
            case "2" -> handleLogin();
            case "0" -> {
                out.println("خروج از برنامه. خدانگهدار!");
                return false;
            }
            default -> out.println("گزینهٔ نامعتبر است. لطفاً دوباره تلاش کنید.");
        }
        return true;
    }

    private boolean handleUserLoop() {
        printUserMenu();
        if (!scanner.hasNextLine()) {
            return false;
        }
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1" -> out.println("کاربر جاری: " + currentUser.getUsername()
                    + " (شناسه: " + currentUser.getId() + ")");
            case "0" -> {
                out.println("خروج از برنامه. خدانگهدار!");
                return false;
            }
            default -> out.println("گزینهٔ نامعتبر است. لطفاً دوباره تلاش کنید.");
        }
        return true;
    }

    private void printGuestMenu() {
        out.println();
        out.println("=== سامانهٔ مدیریت کارهای شخصی (حالت مهمان) ===");
        out.println("1. ثبت‌نام");
        out.println("2. ورود");
        out.println("0. خروج از برنامه");
        out.print("انتخاب شما: ");
    }

    private void printUserMenu() {
        out.println();
        out.println("=== منوی کاربر (" + currentUser.getUsername() + ") ===");
        out.println("1. نمایش اطلاعات کاربر جاری");
        out.println("0. خروج از برنامه");
        out.print("انتخاب شما: ");
    }

    private void handleRegister() {
        out.print("نام کاربری: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String username = scanner.nextLine();

        out.print("رمز عبور (دست‌کم ۸ نویسه): ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String password = scanner.nextLine();

        try {
            User created = userService.register(username, password);
            out.println("ثبت‌نام با موفقیت انجام شد. شناسهٔ کاربری: " + created.getId()
                    + " | نام کاربری: " + created.getUsername());
        } catch (IllegalArgumentException e) {
            out.println("خطا: " + e.getMessage());
        }
    }

    private void handleLogin() {
        out.print("نام کاربری: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String username = scanner.nextLine();

        out.print("رمز عبور: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String password = scanner.nextLine();

        try {
            currentUser = userService.login(username, password);
            out.println("ورود با موفقیت انجام شد. خوش آمدید، " + currentUser.getUsername() + "!");
        } catch (IllegalArgumentException e) {
            out.println("خطا: " + e.getMessage());
        }
    }
}
