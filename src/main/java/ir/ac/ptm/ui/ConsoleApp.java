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

    public ConsoleApp(UserService userService, InputStream in, PrintStream out) {
        this.userService = userService;
        this.scanner = new Scanner(in, StandardCharsets.UTF_8);
        this.out = new PrintStream(out, true, StandardCharsets.UTF_8);
    }

    public void start() {
        boolean running = true;
        while (running) {
            printGuestMenu();
            if (!scanner.hasNextLine()) {
                break;
            }
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> handleRegister();
                case "0" -> {
                    out.println("خروج از برنامه. خدانگهدار!");
                    running = false;
                }
                default -> out.println("گزینهٔ نامعتبر است. لطفاً دوباره تلاش کنید.");
            }
        }
    }

    private void printGuestMenu() {
        out.println();
        out.println("=== سامانهٔ مدیریت کارهای شخصی (حالت مهمان) ===");
        out.println("1. ثبت‌نام");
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
}
