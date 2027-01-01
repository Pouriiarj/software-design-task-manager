package ir.ac.ptm;

import ir.ac.ptm.model.User;
import ir.ac.ptm.repository.memory.InMemoryTaskListRepository;
import ir.ac.ptm.repository.memory.InMemoryTaskRepository;
import ir.ac.ptm.repository.memory.InMemoryUserRepository;
import ir.ac.ptm.service.NotFoundException;
import ir.ac.ptm.service.SessionContext;
import ir.ac.ptm.service.Sha256PasswordHasher;
import ir.ac.ptm.service.TaskListService;
import ir.ac.ptm.service.TaskService;
import ir.ac.ptm.service.UnauthorizedException;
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

class SessionAndLogoutTest {

    private SessionContext sessionContext;
    private UserService userService;
    private TaskListService taskListService;
    private TaskService taskService;

    @BeforeEach
    void setUp() {
        sessionContext = new SessionContext();
        InMemoryUserRepository userRepository = new InMemoryUserRepository();
        InMemoryTaskListRepository taskListRepository = new InMemoryTaskListRepository();
        InMemoryTaskRepository taskRepository = new InMemoryTaskRepository();
        userService = new UserService(userRepository, new Sha256PasswordHasher(), sessionContext);
        taskListService = new TaskListService(taskListRepository, taskRepository, sessionContext);
        taskService = new TaskService(taskRepository, taskListService, sessionContext, Clock.systemUTC());
        userService.register("pouria", "password123");
    }

    @Test
    void logoutClearsCurrentSession() {
        userService.login("pouria", "password123");
        assertTrue(sessionContext.isAuthenticated());

        userService.logout();

        assertFalse(sessionContext.isAuthenticated());
        assertTrue(sessionContext.getCurrentUser().isEmpty());
    }

    @Test
    void protectedOperationRequiresReLoginAfterLogout() {
        userService.login("pouria", "password123");
        userService.logout();

        assertThrows(UnauthorizedException.class, () -> sessionContext.requireAuthenticatedUser());
        assertThrows(UnauthorizedException.class, () -> userService.logout());

        User reLoggedIn = userService.login("pouria", "password123");
        assertEquals("pouria", sessionContext.requireAuthenticatedUser().getUsername());
        assertEquals(reLoggedIn.getId(), sessionContext.requireAuthenticatedUser().getId());
    }

    @Test
    void notFoundExceptionHasExactRequiredMessage() {
        NotFoundException ex = new NotFoundException();
        assertEquals("مورد یافت نشد", ex.getMessage());
    }

    @Test
    void cliLoginLogoutReturnsToGuestMenuAndAllowsReLogin() {
        String input = "2\npouria\npassword123\n11\n2\npouria\npassword123\n1\n0\n";
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);

        ConsoleApp app = new ConsoleApp(userService, taskListService, taskService, in, out);
        app.start();

        String output = outBytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("از حساب کاربری خود خارج شدید."));
        assertTrue(output.contains("=== سامانهٔ مدیریت کارهای شخصی (حالت مهمان) ==="));
        assertTrue(output.contains("ورود با موفقیت انجام شد. خوش آمدید، pouria!"));
        assertTrue(output.contains("کاربر جاری: pouria (شناسه: 1)"));
    }
}
