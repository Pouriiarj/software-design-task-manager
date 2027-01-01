package ir.ac.ptm;

import ir.ac.ptm.model.Priority;
import ir.ac.ptm.model.Task;
import ir.ac.ptm.model.TaskList;
import ir.ac.ptm.model.TaskListSummary;
import ir.ac.ptm.model.TaskStatus;
import ir.ac.ptm.repository.memory.InMemoryTaskListRepository;
import ir.ac.ptm.repository.memory.InMemoryTaskRepository;
import ir.ac.ptm.repository.memory.InMemoryUserRepository;
import ir.ac.ptm.service.NotFoundException;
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
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AddTaskTest {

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
    void addsTasksWithTodayFutureAndNullDueDateAndAllowsDuplicateTitles() {
        userService.login("pouria", "password123");
        TaskList list = taskListService.createList("دانشگاه");

        Task todayTask = taskService.addTask(list.getId(), "  ک  ", "کم", "2027-01-01");
        Task futureTask = taskService.addTask(list.getId(), "ا".repeat(80), "زیاد", "2027-01-10");
        Task noDueTask = taskService.addTask(list.getId(), "ک", "متوسط", "");

        assertEquals(1L, todayTask.getId());
        assertEquals("ک", todayTask.getTitle());
        assertEquals(Priority.LOW, todayTask.getPriority());
        assertEquals(LocalDate.of(2027, 1, 1), todayTask.getDueDate());
        assertEquals(TaskStatus.UNDONE, todayTask.getStatus());

        assertEquals(80, futureTask.getTitle().length());
        assertEquals(Priority.HIGH, futureTask.getPriority());
        assertNull(noDueTask.getDueDate());
        assertEquals(Priority.MEDIUM, noDueTask.getPriority());
        assertEquals(3, taskService.countAllTasks());
    }

    @Test
    void rejectsInvalidTitlePriorityOrDueDateAndLeavesDataUnchanged() {
        userService.login("pouria", "password123");
        TaskList list = taskListService.createList("کارها");

        assertThrows(IllegalArgumentException.class, () -> taskService.addTask(list.getId(), null, "کم", ""));
        assertThrows(IllegalArgumentException.class, () -> taskService.addTask(list.getId(), "   ", "کم", ""));
        assertThrows(IllegalArgumentException.class, () -> taskService.addTask(list.getId(), "ا".repeat(81), "کم", ""));
        assertThrows(IllegalArgumentException.class, () -> taskService.addTask(list.getId(), "کار", "فوری", ""));
        assertThrows(IllegalArgumentException.class, () -> taskService.addTask(list.getId(), "کار", "کم", "2027/01/02"));
        assertThrows(IllegalArgumentException.class, () -> taskService.addTask(list.getId(), "کار", "کم", "2026-12-31"));

        assertEquals(0, taskService.countAllTasks());
    }

    @Test
    void rejectsAddingTaskToMissingOrOtherUsersListWithExactNotFoundMessage() {
        userService.login("pouria", "password123");
        TaskList pouriaList = taskListService.createList("شخصی");
        userService.logout();

        userService.login("ali", "password123");

        NotFoundException missingEx = assertThrows(
                NotFoundException.class,
                () -> taskService.addTask(999L, "کار", "کم", "")
        );
        NotFoundException otherEx = assertThrows(
                NotFoundException.class,
                () -> taskService.addTask(pouriaList.getId(), "کار", "کم", "")
        );

        assertEquals("مورد یافت نشد", missingEx.getMessage());
        assertEquals("مورد یافت نشد", otherEx.getMessage());
        assertEquals(0, taskService.countAllTasks());
    }

    @Test
    void addingTaskUpdatesListUndoneCountAndBlocksListDeletion() {
        userService.login("pouria", "password123");
        TaskList list = taskListService.createList("پروژه");

        taskService.addTask(list.getId(), "پیاده‌سازی", "زیاد", "2027-01-05");

        List<TaskListSummary> summaries = taskListService.getUserLists();
        assertEquals(1, summaries.size());
        assertEquals(1, summaries.get(0).undoneTaskCount());

        assertThrows(IllegalStateException.class, () -> taskListService.deleteList(list.getId()));
        assertEquals(1, taskListService.countAllLists());
    }

    @Test
    void cliAddsTaskAndReflectsUndoneCountInListsView() {
        String input = "2\npouria\npassword123\n2\nدرس\n5\n1\nمطالعه فصل ۳\nمتوسط\n\n3\n0\n";
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);

        ConsoleApp app = new ConsoleApp(userService, taskListService, taskService, in, out);
        app.start();

        String output = outBytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("کار با موفقیت افزوده شد. شناسه: 1 | عنوان: مطالعه فصل ۳ | وضعیت: انجام‌نشده"));
        assertTrue(output.contains("شناسه: 1 | نام: درس | کارهای انجام‌نشده: 1"));
    }
}
