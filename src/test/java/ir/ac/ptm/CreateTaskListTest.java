package ir.ac.ptm;

import ir.ac.ptm.model.TaskList;
import ir.ac.ptm.repository.memory.InMemoryTaskListRepository;
import ir.ac.ptm.repository.memory.InMemoryTaskRepository;
import ir.ac.ptm.repository.memory.InMemoryUserRepository;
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

class CreateTaskListTest {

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
        userService.register("ali", "password123");
    }

    @Test
    void createsListWithTrimmedNameAndAcceptsLengthBoundariesOneAndForty() {
        userService.login("pouria", "password123");

        TaskList oneChar = taskListService.createList("  ک  ");
        String fortyChars = "ا".repeat(40);
        TaskList maxChar = taskListService.createList(fortyChars);

        assertEquals(1L, oneChar.getId());
        assertEquals("ک", oneChar.getName());
        assertEquals(40, maxChar.getName().length());
        assertEquals(2, taskListService.countAllLists());
    }

    @Test
    void rejectsInvalidListNameLengthsAndLeavesDataUnchanged() {
        userService.login("pouria", "password123");

        assertThrows(IllegalArgumentException.class, () -> taskListService.createList(null));
        assertThrows(IllegalArgumentException.class, () -> taskListService.createList(""));
        assertThrows(IllegalArgumentException.class, () -> taskListService.createList("   "));
        assertThrows(IllegalArgumentException.class, () -> taskListService.createList("a".repeat(41)));
        assertEquals(0, taskListService.countAllLists());
    }

    @Test
    void rejectsDuplicateListNameForSameUserAfterTrim() {
        userService.login("pouria", "password123");
        taskListService.createList("کارهای روزانه");

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> taskListService.createList("  کارهای روزانه  ")
        );

        assertTrue(ex.getMessage().contains("از قبل"));
        assertEquals(1, taskListService.countAllLists());
    }

    @Test
    void allowsSameListNameForDifferentUsers() {
        userService.login("pouria", "password123");
        TaskList pouriaList = taskListService.createList("خرید");
        userService.logout();

        userService.login("ali", "password123");
        TaskList aliList = taskListService.createList("خرید");

        assertNotEquals(pouriaList.getId(), aliList.getId());
        assertEquals("خرید", aliList.getName());
        assertEquals(2, taskListService.countAllLists());
    }

    @Test
    void rejectsCreateListWhenUnauthenticated() {
        assertThrows(UnauthorizedException.class, () -> taskListService.createList("کارهای من"));
        assertEquals(0, taskListService.countAllLists());
    }

    @Test
    void cliCreatesListAndRejectsDuplicateForSameUser() {
        String input = "2\npouria\npassword123\n2\n  درس‌ها  \n2\nدرس‌ها\n0\n";
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);

        ConsoleApp app = new ConsoleApp(userService, taskListService, taskService, in, out);
        app.start();

        String output = outBytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("فهرست با موفقیت ایجاد شد. شناسه: 1 | نام: درس‌ها"));
        assertTrue(output.contains("خطا: فهرستی با این نام از قبل برای شما وجود دارد."));
        assertEquals(1, taskListService.countAllLists());
    }
}
