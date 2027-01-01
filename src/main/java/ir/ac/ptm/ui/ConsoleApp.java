package ir.ac.ptm.ui;

import ir.ac.ptm.model.OverdueTaskItem;
import ir.ac.ptm.model.Task;
import ir.ac.ptm.model.TaskList;
import ir.ac.ptm.model.TaskListSummary;
import ir.ac.ptm.model.TaskStatus;
import ir.ac.ptm.model.User;
import ir.ac.ptm.service.NotFoundException;
import ir.ac.ptm.service.SessionContext;
import ir.ac.ptm.service.TaskListService;
import ir.ac.ptm.service.TaskService;
import ir.ac.ptm.service.UnauthorizedException;
import ir.ac.ptm.service.UserService;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

/**
 * رابط خط فرمان (CLI) سامانه با پشتیبانی کامل از UTF-8.
 */
public class ConsoleApp {
    private final UserService userService;
    private final TaskListService taskListService;
    private final TaskService taskService;
    private final SessionContext sessionContext;
    private final Scanner scanner;
    private final PrintStream out;

    public ConsoleApp(UserService userService, InputStream in, PrintStream out) {
        this(userService, new TaskListService(userService.getSessionContext()), in, out);
    }

    public ConsoleApp(UserService userService, TaskListService taskListService, InputStream in, PrintStream out) {
        this(userService, taskListService, new TaskService(userService.getSessionContext(), taskListService), in, out);
    }

    public ConsoleApp(
            UserService userService,
            TaskListService taskListService,
            TaskService taskService,
            InputStream in,
            PrintStream out
    ) {
        this.userService = userService;
        this.taskListService = taskListService;
        this.taskService = taskService;
        this.sessionContext = userService.getSessionContext();
        this.scanner = new Scanner(in, StandardCharsets.UTF_8);
        this.out = new PrintStream(out, true, StandardCharsets.UTF_8);
    }

    public void start() {
        boolean running = true;
        while (running) {
            if (!sessionContext.isAuthenticated()) {
                running = handleGuestLoop();
            } else {
                running = handleUserLoop();
            }
        }
    }

    public User getCurrentUser() {
        return sessionContext.getCurrentUser().orElse(null);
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
        User currentUser = sessionContext.requireAuthenticatedUser();
        switch (choice) {
            case "1" -> out.println("کاربر جاری: " + currentUser.getUsername()
                    + " (شناسه: " + currentUser.getId() + ")");
            case "2" -> handleCreateList();
            case "3" -> handleViewLists();
            case "4" -> handleDeleteList();
            case "5" -> handleAddTask();
            case "6" -> handleViewListTasks();
            case "7" -> handleEditTask();
            case "8" -> handleChangeTaskStatus();
            case "9" -> handleDeleteTask();
            case "10" -> handleViewOverdueTasks();
            case "11" -> handleLogout();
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
        User currentUser = sessionContext.requireAuthenticatedUser();
        out.println();
        out.println("=== منوی کاربر (" + currentUser.getUsername() + ") ===");
        out.println("1. نمایش اطلاعات کاربر جاری");
        out.println("2. ایجاد فهرست جدید");
        out.println("3. مشاهدهٔ فهرست‌ها");
        out.println("4. حذف فهرست");
        out.println("5. افزودن کار جدید");
        out.println("6. مشاهدهٔ کارهای یک فهرست");
        out.println("7. ویرایش کار");
        out.println("8. تغییر وضعیت کار");
        out.println("9. حذف کار");
        out.println("10. مشاهدهٔ کارهای عقب‌افتاده");
        out.println("11. خروج از حساب کاربری");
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
            User loggedIn = userService.login(username, password);
            out.println("ورود با موفقیت انجام شد. خوش آمدید، " + loggedIn.getUsername() + "!");
        } catch (IllegalArgumentException e) {
            out.println("خطا: " + e.getMessage());
        }
    }

    private void handleCreateList() {
        out.print("نام فهرست (۱ تا ۴۰ نویسه): ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String listName = scanner.nextLine();

        try {
            TaskList created = taskListService.createList(listName);
            out.println("فهرست با موفقیت ایجاد شد. شناسه: " + created.getId()
                    + " | نام: " + created.getName());
        } catch (IllegalArgumentException | UnauthorizedException e) {
            out.println("خطا: " + e.getMessage());
        }
    }

    private void handleViewLists() {
        try {
            List<TaskListSummary> lists = taskListService.getUserLists();
            if (lists.isEmpty()) {
                out.println("شما هنوز هیچ فهرستی ندارید.");
                return;
            }
            out.println("=== فهرست‌های شما ===");
            for (TaskListSummary summary : lists) {
                out.println("شناسه: " + summary.id()
                        + " | نام: " + summary.name()
                        + " | کارهای انجام‌نشده: " + summary.undoneTaskCount());
            }
        } catch (UnauthorizedException e) {
            out.println("خطا: " + e.getMessage());
        }
    }

    private void handleDeleteList() {
        out.print("شناسهٔ فهرست برای حذف: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String rawId = scanner.nextLine().trim();
        long listId;
        try {
            listId = Long.parseLong(rawId);
        } catch (NumberFormatException e) {
            out.println("خطا: شناسه باید یک عدد معتبر باشد.");
            return;
        }

        try {
            taskListService.deleteList(listId);
            out.println("فهرست با موفقیت حذف شد.");
        } catch (NotFoundException | IllegalStateException | UnauthorizedException e) {
            out.println("خطا: " + e.getMessage());
        }
    }

    private void handleAddTask() {
        out.print("شناسهٔ فهرست: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String rawListId = scanner.nextLine().trim();
        long listId;
        try {
            listId = Long.parseLong(rawListId);
        } catch (NumberFormatException e) {
            out.println("خطا: شناسه باید یک عدد معتبر باشد.");
            return;
        }

        out.print("عنوان کار (۱ تا ۸۰ نویسه): ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String title = scanner.nextLine();

        out.print("اولویت (کم / متوسط / زیاد): ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String priority = scanner.nextLine();

        out.print("مهلت (YYYY-MM-DD یا خالی برای بدون مهلت): ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String dueDate = scanner.nextLine();

        try {
            Task created = taskService.addTask(listId, title, priority, dueDate);
            out.println("کار با موفقیت افزوده شد. شناسه: " + created.getId()
                    + " | عنوان: " + created.getTitle()
                    + " | وضعیت: " + created.getStatus().getPersianLabel());
        } catch (IllegalArgumentException | NotFoundException | UnauthorizedException e) {
            out.println("خطا: " + e.getMessage());
        }
    }

    private void handleViewListTasks() {
        out.print("شناسهٔ فهرست: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String rawListId = scanner.nextLine().trim();
        long listId;
        try {
            listId = Long.parseLong(rawListId);
        } catch (NumberFormatException e) {
            out.println("خطا: شناسه باید یک عدد معتبر باشد.");
            return;
        }

        try {
            List<Task> tasks = taskService.getTasksInList(listId);
            if (tasks.isEmpty()) {
                out.println("این فهرست هنوز هیچ کاری ندارد.");
                return;
            }
            out.println("=== کارهای فهرست ===");
            for (Task task : tasks) {
                String dueText = task.getDueDate() == null ? "بدون مهلت" : task.getDueDate().toString();
                out.println("شناسه: " + task.getId()
                        + " | عنوان: " + task.getTitle()
                        + " | اولویت: " + task.getPriority().getPersianLabel()
                        + " | مهلت: " + dueText
                        + " | وضعیت: " + task.getStatus().getPersianLabel());
            }
        } catch (NotFoundException | UnauthorizedException e) {
            out.println("خطا: " + e.getMessage());
        }
    }

    private void handleEditTask() {
        out.print("شناسهٔ کار برای ویرایش: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String rawTaskId = scanner.nextLine().trim();
        long taskId;
        try {
            taskId = Long.parseLong(rawTaskId);
        } catch (NumberFormatException e) {
            out.println("خطا: شناسه باید یک عدد معتبر باشد.");
            return;
        }

        out.print("عنوان جدید (۱ تا ۸۰ نویسه): ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String newTitle = scanner.nextLine();

        out.print("اولویت جدید (کم / متوسط / زیاد): ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String newPriority = scanner.nextLine();

        out.print("مهلت جدید (YYYY-MM-DD یا خالی / - برای حذف مهلت): ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String newDueDate = scanner.nextLine();

        try {
            Task updated = taskService.editTask(taskId, newTitle, newPriority, newDueDate);
            out.println("کار با موفقیت ویرایش شد. شناسه: " + updated.getId()
                    + " | عنوان: " + updated.getTitle());
        } catch (IllegalArgumentException | IllegalStateException | NotFoundException | UnauthorizedException e) {
            out.println("خطا: " + e.getMessage());
        }
    }

    private void handleChangeTaskStatus() {
        out.print("شناسهٔ کار برای تغییر وضعیت: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String rawTaskId = scanner.nextLine().trim();
        long taskId;
        try {
            taskId = Long.parseLong(rawTaskId);
        } catch (NumberFormatException e) {
            out.println("خطا: شناسه باید یک عدد معتبر باشد.");
            return;
        }

        out.print("وضعیت جدید (1. انجام‌شده | 2. انجام‌نشده): ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String statusChoice = scanner.nextLine().trim();
        TaskStatus targetStatus = switch (statusChoice) {
            case "1" -> TaskStatus.DONE;
            case "2" -> TaskStatus.UNDONE;
            default -> null;
        };
        if (targetStatus == null) {
            out.println("خطا: گزینهٔ وضعیت نامعتبر است.");
            return;
        }

        try {
            Task updated = taskService.changeTaskStatus(taskId, targetStatus);
            out.println("وضعیت کار به «" + updated.getStatus().getPersianLabel() + "» تغییر یافت.");
        } catch (IllegalArgumentException | IllegalStateException | NotFoundException | UnauthorizedException e) {
            out.println("خطا: " + e.getMessage());
        }
    }

    private void handleDeleteTask() {
        out.print("شناسهٔ کار برای حذف: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String rawTaskId = scanner.nextLine().trim();
        long taskId;
        try {
            taskId = Long.parseLong(rawTaskId);
        } catch (NumberFormatException e) {
            out.println("خطا: شناسه باید یک عدد معتبر باشد.");
            return;
        }

        try {
            Task target = taskService.requireOwnedTask(taskId);
            out.print("آیا از حذف کار «" + target.getTitle() + "» مطمئن هستید؟ (بله/خیر یا y/n): ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String answer = scanner.nextLine().trim();
            boolean confirmed = "بله".equals(answer)
                    || "y".equalsIgnoreCase(answer)
                    || "yes".equalsIgnoreCase(answer);

            if (taskService.deleteTask(taskId, confirmed)) {
                out.println("کار با موفقیت حذف شد.");
            } else {
                out.println("حذف کار لغو شد؛ کار در فهرست باقی ماند.");
            }
        } catch (NotFoundException | UnauthorizedException e) {
            out.println("خطا: " + e.getMessage());
        }
    }

    private void handleViewOverdueTasks() {
        try {
            List<OverdueTaskItem> items = taskService.getOverdueTasks();
            if (items.isEmpty()) {
                out.println("هیچ کار عقب‌افتاده‌ای ندارید.");
                return;
            }
            out.println("=== کارهای عقب‌افتاده ===");
            for (OverdueTaskItem item : items) {
                out.println("شناسه: " + item.taskId()
                        + " | عنوان: " + item.title()
                        + " | فهرست: " + item.listName()
                        + " | اولویت: " + item.priority().getPersianLabel()
                        + " | مهلت: " + item.dueDate());
            }
        } catch (UnauthorizedException e) {
            out.println("خطا: " + e.getMessage());
        }
    }

    private void handleLogout() {
        try {
            userService.logout();
            out.println("از حساب کاربری خود خارج شدید.");
        } catch (UnauthorizedException e) {
            out.println("خطا: " + e.getMessage());
        }
    }
}
