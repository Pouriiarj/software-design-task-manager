package ir.ac.ptm;

import ir.ac.ptm.model.TaskList;
import ir.ac.ptm.model.TaskStatus;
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

class DeleteTaskListTest {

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
    void deletesEmptyOwnedListSuccessfully() {
        userService.login("pouria", "password123");
        TaskList list = taskListService.createList("موقت");

        taskListService.deleteList(list.getId());

        assertEquals(0, taskListService.countAllLists());
        assertTrue(taskListService.getUserLists().isEmpty());
    }

    @Test
    void rejectsMissingListIdWithExactNotFoundMessage() {
        userService.login("pouria", "password123");

        NotFoundException ex = assertThrows(
                NotFoundException.class,
                () -> taskListService.deleteList(999L)
        );

        assertEquals("مورد یافت نشد", ex.getMessage());
    }

    @Test
    void rejectsDeletingAnotherUsersListWithExactNotFoundMessage() {
        userService.login("pouria", "password123");
        TaskList pouriaList = taskListService.createList("شخصی");
        userService.logout();

        userService.login("ali", "password123");
        NotFoundException ex = assertThrows(
                NotFoundException.class,
                () -> taskListService.deleteList(pouriaList.getId())
        );

        assertEquals("مورد یافت نشد", ex.getMessage());
        assertEquals(1, taskListService.countAllLists());
    }

    @Test
    void rejectsDeletingNonEmptyListEvenWithOnlyCompletedTask() {
        userService.login("pouria", "password123");
        TaskList list = taskListService.createList("دارای کار انجام‌شده");
        var task = taskService.addTask(list.getId(), "کار انجام‌شده", "کم", "");
        taskService.changeTaskStatus(task.getId(), TaskStatus.DONE);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> taskListService.deleteList(list.getId())
        );

        assertTrue(ex.getMessage().contains("خالی"));
        assertEquals(1, taskListService.countAllLists());
    }

    @Test
    void rejectsDeleteListWhenUnauthenticatedOrAfterLogout() {
        assertThrows(UnauthorizedException.class, () -> taskListService.deleteList(1L));

        userService.login("pouria", "password123");
        TaskList list = taskListService.createList("فهرست");
        userService.logout();

        assertThrows(UnauthorizedException.class, () -> taskListService.deleteList(list.getId()));
        assertEquals(1, taskListService.countAllLists());
    }

    @Test
    void cliDeletesListAndReportsNotFoundOnSecondAttempt() {
        String input = "2\npouria\npassword123\n2\nتست\n4\n1\n4\n1\n0\n";
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);

        ConsoleApp app = new ConsoleApp(userService, taskListService, taskService, in, out);
        app.start();

        String output = outBytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("فهرست با موفقیت حذف شد."));
        assertTrue(output.contains("خطا: مورد یافت نشد"));
        assertEquals(0, taskListService.countAllLists());
    }
}
