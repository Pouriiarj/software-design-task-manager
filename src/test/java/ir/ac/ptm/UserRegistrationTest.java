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

class UserRegistrationTest {

    private Sha256PasswordHasher passwordHasher;
    private UserService userService;
    private TaskListService taskListService;
    private TaskService taskService;

    @BeforeEach
    void setUp() {
        SessionContext sessionContext = new SessionContext();
        InMemoryUserRepository userRepository = new InMemoryUserRepository();
        InMemoryTaskListRepository taskListRepository = new InMemoryTaskListRepository();
        InMemoryTaskRepository taskRepository = new InMemoryTaskRepository();
        passwordHasher = new Sha256PasswordHasher();
        userService = new UserService(userRepository, passwordHasher, sessionContext);
        taskListService = new TaskListService(taskListRepository, taskRepository, sessionContext);
        taskService = new TaskService(taskRepository, taskListService, sessionContext, Clock.systemUTC());
    }

    @Test
    void registersUserSuccessfullyAndStoresSha256Hash() {
        User user = userService.register("pouria", "password123");

        assertEquals(1L, user.getId());
        assertEquals("pouria", user.getUsername());
        assertNotEquals("password123", user.getPasswordHash());
        assertEquals(passwordHasher.hash("password123"), user.getPasswordHash());
        assertEquals(64, user.getPasswordHash().length());
        assertEquals(1, userService.countUsers());
    }

    @Test
    void trimsLeadingAndTrailingSpacesFromUsername() {
        User user = userService.register("  ali  ", "secret123");

        assertEquals("ali", user.getUsername());
        assertTrue(userService.findByUsername("ali").isPresent());
    }

    @Test
    void rejectsDuplicateUsernameAfterTrimAndLeavesDataUnchanged() {
        userService.register("ali", "secret123");

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.register("  ali  ", "anotherPass1")
        );

        assertTrue(ex.getMessage().contains("قبلاً ثبت شده"));
        assertEquals(1, userService.countUsers());
    }

    @Test
    void rejectsBlankOrNullUsernameAndLeavesDataUnchanged() {
        assertThrows(IllegalArgumentException.class, () -> userService.register("   ", "secret123"));
        assertThrows(IllegalArgumentException.class, () -> userService.register("", "secret123"));
        assertThrows(IllegalArgumentException.class, () -> userService.register(null, "secret123"));
        assertEquals(0, userService.countUsers());
    }

    @Test
    void rejectsPasswordShorterThanEightCharactersAndLeavesDataUnchanged() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.register("reza", "1234567")
        );

        assertTrue(ex.getMessage().contains("۸ نویسه"));
        assertThrows(IllegalArgumentException.class, () -> userService.register("reza", null));
        assertEquals(0, userService.countUsers());
    }

    @Test
    void cliGuestMenuRegistersUserWithUtf8PersianOutput() {
        String input = "1\n  sara  \npass1234\n1\nsara\npass1234\n0\n";
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);

        ConsoleApp app = new ConsoleApp(userService, taskListService, taskService, in, out);
        app.start();

        String output = outBytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("حالت مهمان"));
        assertTrue(output.contains("ثبت‌نام با موفقیت انجام شد"));
        assertTrue(output.contains("نام کاربری: sara"));
        assertTrue(output.contains("خطا: این نام کاربری قبلاً ثبت شده است."));
        assertEquals(1, userService.countUsers());
    }
}
