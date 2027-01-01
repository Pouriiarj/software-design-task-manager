package ir.ac.ptm;

import ir.ac.ptm.model.Task;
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
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class ChangeTaskStatusTest {

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2027-01-01T10:00:00Z"), ZoneOffset.UTC);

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
        taskService = new TaskService(taskRepository, taskListService, sessionContext, FIXED_CLOCK);
        userService.register("pouria", "password123");
        userService.register("ali", "password123");
    }

    @Test
    void togglesStatusBetweenUndoneAndDoneAndUpdatesListUndoneCount() {
        userService.login("pouria", "password123");
        TaskList list = taskListService.createList("درس‌ها");
        Task task = taskService.addTask(list.getId(), "تمرین", "متوسط", "");

        assertEquals(1, taskListService.getUserLists().get(0).undoneTaskCount());

        taskService.changeTaskStatus(task.getId(), TaskStatus.DONE);
        assertEquals(TaskStatus.DONE, task.getStatus());
        assertEquals(0, taskListService.getUserLists().get(0).undoneTaskCount());

        taskService.changeTaskStatus(task.getId(), TaskStatus.UNDONE);
        assertEquals(TaskStatus.UNDONE, task.getStatus());
        assertEquals(1, taskListService.getUserLists().get(0).undoneTaskCount());
    }

    @Test
    void rejectsSettingSameStatusForBothUndoneAndDone() {
        userService.login("pouria", "password123");
        TaskList list = taskListService.createList("کارها");
        Task task = taskService.addTask(list.getId(), "کار", "کم", "");

        assertThrows(IllegalStateException.class,
                () -> taskService.changeTaskStatus(task.getId(), TaskStatus.UNDONE));
        assertEquals(TaskStatus.UNDONE, task.getStatus());

        taskService.changeTaskStatus(task.getId(), TaskStatus.DONE);
        assertThrows(IllegalStateException.class,
                () -> taskService.changeTaskStatus(task.getId(), TaskStatus.DONE));
        assertEquals(TaskStatus.DONE, task.getStatus());
    }

    @Test
    void listWithOnlyDoneTaskStillCannotBeDeleted() {
        userService.login("pouria", "password123");
        TaskList list = taskListService.createList("پروژه");
        Task task = taskService.addTask(list.getId(), "تحویل", "زیاد", "");
        taskService.changeTaskStatus(task.getId(), TaskStatus.DONE);

        assertEquals(0, taskListService.getUserLists().get(0).undoneTaskCount());
        assertThrows(IllegalStateException.class, () -> taskListService.deleteList(list.getId()));
        assertEquals(1, taskListService.countAllLists());
    }

    @Test
    void rejectsMissingOtherUsersOrUnauthenticatedStatusChange() {
        assertThrows(UnauthorizedException.class,
                () -> taskService.changeTaskStatus(1L, TaskStatus.DONE));

        userService.login("pouria", "password123");
        TaskList list = taskListService.createList("شخصی");
        Task task = taskService.addTask(list.getId(), "کار", "کم", "");
        userService.logout();

        userService.login("ali", "password123");
        assertEquals("مورد یافت نشد", assertThrows(
                NotFoundException.class,
                () -> taskService.changeTaskStatus(999L, TaskStatus.DONE)
        ).getMessage());
        assertEquals("مورد یافت نشد", assertThrows(
                NotFoundException.class,
                () -> taskService.changeTaskStatus(task.getId(), TaskStatus.DONE)
        ).getMessage());
    }

    @Test
    void cliChangesStatusAndUpdatesListUndoneCount() {
        String input = "2\npouria\npassword123\n2\nکارها\n5\n1\nخواندن کتاب\nکم\n\n8\n1\n1\n3\n8\n1\n2\n3\n0\n";
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);

        ConsoleApp app = new ConsoleApp(userService, taskListService, taskService, in, out);
        app.start();

        String output = outBytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("وضعیت کار به «انجام‌شده» تغییر یافت."));
        assertTrue(output.contains("شناسه: 1 | نام: کارها | کارهای انجام‌نشده: 0"));
        assertTrue(output.contains("وضعیت کار به «انجام‌نشده» تغییر یافت."));
        assertTrue(output.contains("شناسه: 1 | نام: کارها | کارهای انجام‌نشده: 1"));
    }
}
