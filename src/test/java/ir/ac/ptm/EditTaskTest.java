package ir.ac.ptm;

import ir.ac.ptm.model.Priority;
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
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class EditTaskTest {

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
    void editsUndoneTaskDetailsAndAllowsClearingDueDate() {
        userService.login("pouria", "password123");
        TaskList list = taskListService.createList("پروژه");
        Task task = taskService.addTask(list.getId(), "عنوان اولیه", "کم", "2027-01-05");

        Task updated = taskService.editTask(task.getId(), "  عنوان جدید  ", "زیاد", "2027-01-10");
        assertEquals("عنوان جدید", updated.getTitle());
        assertEquals(Priority.HIGH, updated.getPriority());
        assertEquals(LocalDate.of(2027, 1, 10), updated.getDueDate());

        Task clearedDue = taskService.editTask(task.getId(), "عنوان نهایی", "متوسط", "-");
        assertNull(clearedDue.getDueDate());
        assertEquals(Priority.MEDIUM, clearedDue.getPriority());
    }

    @Test
    void editIsAtomicAndLeavesAllFieldsUnchangedWhenAnyFieldIsInvalid() {
        userService.login("pouria", "password123");
        TaskList list = taskListService.createList("کارها");
        Task task = taskService.addTask(list.getId(), "عنوان اصلی", "کم", "2027-01-05");

        // عنوان و اولویت معتبر، اما مهلت گذشته
        assertThrows(IllegalArgumentException.class,
                () -> taskService.editTask(task.getId(), "عنوان تغییریافته", "زیاد", "2026-12-31"));
        assertEquals("عنوان اصلی", task.getTitle());
        assertEquals(Priority.LOW, task.getPriority());
        assertEquals(LocalDate.of(2027, 1, 5), task.getDueDate());

        // عنوان نامعتبر، اما اولویت و مهلت معتبر
        assertThrows(IllegalArgumentException.class,
                () -> taskService.editTask(task.getId(), "   ", "زیاد", "2027-01-15"));
        assertEquals("عنوان اصلی", task.getTitle());
        assertEquals(Priority.LOW, task.getPriority());
        assertEquals(LocalDate.of(2027, 1, 5), task.getDueDate());
    }

    @Test
    void rejectsEditingDoneTaskAndLeavesItUnchanged() {
        userService.login("pouria", "password123");
        TaskList list = taskListService.createList("کارها");
        Task task = taskService.addTask(list.getId(), "کار انجام‌شده", "متوسط", "2027-01-05");
        task.changeStatus(TaskStatus.DONE);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> taskService.editTask(task.getId(), "تغییر", "زیاد", "")
        );

        assertTrue(ex.getMessage().contains("انجام‌نشده"));
        assertEquals("کار انجام‌شده", task.getTitle());
        assertEquals(Priority.MEDIUM, task.getPriority());
    }

    @Test
    void rejectsMissingOrOtherUsersTaskWithExactNotFoundMessage() {
        userService.login("pouria", "password123");
        TaskList pouriaList = taskListService.createList("شخصی");
        Task pouriaTask = taskService.addTask(pouriaList.getId(), "کار پوریا", "کم", "");
        userService.logout();

        userService.login("ali", "password123");
        assertEquals("مورد یافت نشد", assertThrows(
                NotFoundException.class,
                () -> taskService.editTask(999L, "جدید", "کم", "")
        ).getMessage());
        assertEquals("مورد یافت نشد", assertThrows(
                NotFoundException.class,
                () -> taskService.editTask(pouriaTask.getId(), "جدید", "کم", "")
        ).getMessage());
    }

    @Test
    void rejectsEditWhenUnauthenticated() {
        assertThrows(UnauthorizedException.class,
                () -> taskService.editTask(1L, "جدید", "کم", ""));
    }

    @Test
    void cliEditsTaskAndClearsDueDate() {
        String input = "2\npouria\npassword123\n2\nکارها\n5\n1\nپیش‌نویس\nکم\n2027-01-05\n7\n1\nنسخه نهایی\nزیاد\n-\n6\n1\n0\n";
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);

        ConsoleApp app = new ConsoleApp(userService, taskListService, taskService, in, out);
        app.start();

        String output = outBytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("کار با موفقیت ویرایش شد. شناسه: 1 | عنوان: نسخه نهایی"));
        assertTrue(output.contains("شناسه: 1 | عنوان: نسخه نهایی | اولویت: زیاد | مهلت: بدون مهلت | وضعیت: انجام‌نشده"));
    }
}
