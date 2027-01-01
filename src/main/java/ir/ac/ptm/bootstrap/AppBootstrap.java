package ir.ac.ptm.bootstrap;

import ir.ac.ptm.service.SessionContext;
import ir.ac.ptm.service.TaskListService;
import ir.ac.ptm.service.TaskService;
import ir.ac.ptm.service.UserService;
import ir.ac.ptm.ui.ConsoleApp;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;

/**
 * نقطهٔ راه‌اندازی اولیهٔ برنامه.
 */
public final class AppBootstrap {
    private AppBootstrap() {
    }

    public static void run() {
        SessionContext sessionContext = new SessionContext();
        UserService userService = new UserService(sessionContext);
        TaskListService taskListService = new TaskListService(sessionContext);
        TaskService taskService = new TaskService(sessionContext, taskListService, Clock.systemDefaultZone());
        PrintStream utf8Out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        ConsoleApp app = new ConsoleApp(userService, taskListService, taskService, System.in, utf8Out);
        app.start();
    }
}
