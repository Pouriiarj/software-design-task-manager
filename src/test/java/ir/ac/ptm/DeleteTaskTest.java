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

class DeleteTaskTest {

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
    void deletesUndoneTaskAfterConfirmationAndUpdatesListCount() {
        userService.login("pouria", "password123");
        TaskList list = taskListService.createList("کارها");
        Task task = taskService.addTask(list.getId(), "تمرین", "متوسط", "");

        assertTrue(taskService.deleteTask(task.getId(), true));
        assertEquals(0, taskService.countAllTasks());
        assertEquals(0, taskListService.getUserLists().get(0).undoneTaskCount());
    }

    @Test
    void deletesDoneTaskAfterConfirmationAndAllowsDeletingEmptiedList() {
        userService.login("pouria", "password123");
        TaskList list = taskListService.createList("پروژه");
        Task task = taskService.addTask(list.getId(), "تحویل", "زیاد", "");
        taskService.changeTaskStatus(task.getId(), TaskStatus.DONE);

        assertTrue(taskService.deleteTask(task.getId(), true));
        assertEquals(0, taskService.countAllTasks());

        taskListService.deleteList(list.getId());
        assertEquals(0, taskListService.countAllLists());
    }

    @Test
    void keepsTaskIntactWhenUserCancelsConfirmation() {
        userService.login("pouria", "password123");
        TaskList list = taskListService.createList("کارها");
        Task task = taskService.addTask(list.getId(), "مهم", "زیاد", "");

        assertFalse(taskService.deleteTask(task.getId(), false));
        assertEquals(1, taskService.countAllTasks());
        assertEquals(1, taskService.getTasksInList(list.getId()).size());
    }

    @Test
    void rejectsMissingOtherUsersOrUnauthenticatedTaskDeletion() {
        assertThrows(UnauthorizedException.class, () -> taskService.deleteTask(1L, true));

        userService.login("pouria", "password123");
        TaskList list = taskListService.createList("شخصی");
        Task task = taskService.addTask(list.getId(), "کار", "کم", "");
        userService.logout();

        userService.login("ali", "password123");
        assertEquals("مورد یافت نشد", assertThrows(
                NotFoundException.class,
                () -> taskService.deleteTask(999L, true)
        ).getMessage());
        assertEquals("مورد یافت نشد", assertThrows(
                NotFoundException.class,
                () -> taskService.deleteTask(task.getId(), true)
        ).getMessage());
        assertEquals(1, taskService.countAllTasks());
    }

    @Test
    void cliChecksOwnershipBeforePromptingAndHandlesCancelAndConfirm() {
        String input = "2\npouria\npassword123\n2\nکارها\n5\n1\nیادداشت\nکم\n\n9\n999\n9\n1\nخیر\n9\n1\nبله\n0\n";
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);

        ConsoleApp app = new ConsoleApp(userService, taskListService, taskService, in, out);
        app.start();

        String output = outBytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("خطا: مورد یافت نشد"));
        assertTrue(output.contains("حذف کار لغو شد؛ کار در فهرست باقی ماند."));
        assertTrue(output.contains("کار با موفقیت حذف شد."));
        assertEquals(0, taskService.countAllTasks());
    }
}
