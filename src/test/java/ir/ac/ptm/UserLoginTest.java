package ir.ac.ptm;

import ir.ac.ptm.model.User;
import ir.ac.ptm.repository.memory.InMemoryTaskListRepository;
import ir.ac.ptm.repository.memory.InMemoryTaskRepository;
import ir.ac.ptm.repository.memory.InMemoryUserRepository;
import ir.ac.ptm.service.SessionContext;
import ir.ac.ptm.service.Sha256PasswordHasher;
import ir.ac.ptm.service.TaskListService;
import ir.ac.ptm.service.TaskService;
import ir.ac.ptm.service.UserService;
import ir.ac.ptm.ui.ConsoleApp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;

import static org.junit.jupiter.api.Assertions.*;

class UserLoginTest {

    private UserService userService;
    private TaskListService taskListService;
    private TaskService taskService;

    @BeforeEach
    void setUp() {
        SessionContext sessionContext = new SessionContext();
        InMemoryUserRepository userRepository = new InMemoryUserRepository();
        InMemoryTaskListRepository taskListRepository = new InMemoryTaskListRepository();
        InMemoryTaskRepository taskRepository = new InMemoryTaskRepository();
        userService = new UserService(userRepository, new Sha256PasswordHasher(), sessionContext);
        taskListService = new TaskListService(taskListRepository, taskRepository, sessionContext);
        taskService = new TaskService(taskRepository, taskListService, sessionContext, Clock.systemUTC());
        userService.register("pouria", "password123");
    }

    @Test
    void logsInSuccessfullyWithTrimmedUsernameAndCorrectPassword() {
        User loggedIn = userService.login("  pouria  ", "password123");

        assertEquals(1L, loggedIn.getId());
        assertEquals("pouria", loggedIn.getUsername());
    }

    @Test
    void rejectsUnknownUsername() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.login("unknown", "password123")
        );

        assertTrue(ex.getMessage().contains("نادرست است"));
    }

    @Test
    void rejectsWrongPassword() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.login("pouria", "wrongPass")
        );

        assertTrue(ex.getMessage().contains("نادرست است"));
    }

    @Test
    void rejectsBlankOrNullCredentials() {
        assertThrows(IllegalArgumentException.class, () -> userService.login("   ", "password123"));
        assertThrows(IllegalArgumentException.class, () -> userService.login(null, "password123"));
        assertThrows(IllegalArgumentException.class, () -> userService.login("pouria", ""));
        assertThrows(IllegalArgumentException.class, () -> userService.login("pouria", null));
    }

    @Test
    void cliFailedLoginStaysGuestAndSuccessfulLoginEntersUserMenu() {
        String input = "2\npouria\nwrongpass\n2\n  pouria  \npassword123\n1\n0\n";
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);

        ConsoleApp app = new ConsoleApp(userService, taskListService, taskService, in, out);
        app.start();

        String output = outBytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("خطا: نام کاربری یا رمز عبور نادرست است."));
        assertTrue(output.contains("ورود با موفقیت انجام شد. خوش آمدید، pouria!"));
        assertTrue(output.contains("=== منوی کاربر (pouria) ==="));
        assertTrue(output.contains("کاربر جاری: pouria (شناسه: 1)"));
        assertNotNull(app.getCurrentUser());
    }
}
