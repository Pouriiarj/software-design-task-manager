package ir.ac.ptm.bootstrap;

import ir.ac.ptm.repository.TaskListRepository;
import ir.ac.ptm.repository.TaskRepository;
import ir.ac.ptm.repository.UserRepository;
import ir.ac.ptm.repository.memory.InMemoryTaskListRepository;
import ir.ac.ptm.repository.memory.InMemoryTaskRepository;
import ir.ac.ptm.repository.memory.InMemoryUserRepository;
import ir.ac.ptm.service.PasswordHasher;
import ir.ac.ptm.service.SessionContext;
import ir.ac.ptm.service.Sha256PasswordHasher;
import ir.ac.ptm.service.TaskListService;
import ir.ac.ptm.service.TaskService;
import ir.ac.ptm.service.UserService;
import ir.ac.ptm.ui.ConsoleApp;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;

/**
 * Composition Root برنامه: ایجاد پیاده‌سازی‌های مخزن و تزریق وابستگی‌ها به لایهٔ سرویس و CLI.
 */
public final class AppBootstrap {
    private AppBootstrap() {
    }

    public static void run() {
        UserRepository userRepository = new InMemoryUserRepository();
        TaskListRepository taskListRepository = new InMemoryTaskListRepository();
        TaskRepository taskRepository = new InMemoryTaskRepository();

        PasswordHasher passwordHasher = new Sha256PasswordHasher();
        SessionContext sessionContext = new SessionContext();
        Clock clock = Clock.systemDefaultZone();

        UserService userService = new UserService(userRepository, passwordHasher, sessionContext);
        TaskListService taskListService = new TaskListService(taskListRepository, taskRepository, sessionContext);
        TaskService taskService = new TaskService(taskRepository, taskListService, sessionContext, clock);

        PrintStream utf8Out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        ConsoleApp app = new ConsoleApp(userService, taskListService, taskService, System.in, utf8Out);
        app.start();
    }
}
