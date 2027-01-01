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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ViewListTasksTest {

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
    void returnsAllTasksInOwnedListWithFields() {
        userService.login("pouria", "password123");
        TaskList list = taskListService.createList("دانشگاه");
        taskService.addTask(list.getId(), "تمرین ۱", "زیاد", "2027-01-05");
        taskService.addTask(list.getId(), "مطالعه", "کم", "");

        List<Task> tasks = taskService.getTasksInList(list.getId());
        assertEquals(2, tasks.size());

        assertEquals(1L, tasks.get(0).getId());
        assertEquals("تمرین ۱", tasks.get(0).getTitle());
        assertEquals(Priority.HIGH, tasks.get(0).getPriority());
        assertEquals(LocalDate.of(2027, 1, 5), tasks.get(0).getDueDate());
        assertEquals(TaskStatus.UNDONE, tasks.get(0).getStatus());

        assertEquals(2L, tasks.get(1).getId());
        assertNull(tasks.get(1).getDueDate());
    }

    @Test
    void returnsEmptyListForEmptyOwnedList() {
        userService.login("pouria", "password123");
        TaskList list = taskListService.createList("خالی");

        assertTrue(taskService.getTasksInList(list.getId()).isEmpty());
    }

    @Test
    void rejectsMissingOrOtherUsersListWithExactNotFoundMessage() {
        userService.login("pouria", "password123");
        TaskList pouriaList = taskListService.createList("شخصی");
        userService.logout();

        userService.login("ali", "password123");
        assertEquals("مورد یافت نشد", assertThrows(
                NotFoundException.class,
                () -> taskService.getTasksInList(999L)
        ).getMessage());
        assertEquals("مورد یافت نشد", assertThrows(
                NotFoundException.class,
                () -> taskService.getTasksInList(pouriaList.getId())
        ).getMessage());
    }

    @Test
    void rejectsUnauthenticatedAccess() {
        assertThrows(UnauthorizedException.class, () -> taskService.getTasksInList(1L));

        userService.login("pouria", "password123");
        TaskList list = taskListService.createList("فهرست");
        userService.logout();

        assertThrows(UnauthorizedException.class, () -> taskService.getTasksInList(list.getId()));
    }

    @Test
    void cliDisplaysEmptyMessageThenDisplaysTasksWithExactNoDueDateLabel() {
        String input = "2\npouria\npassword123\n2\nکارها\n6\n1\n5\n1\nخرید نان\nکم\n\n5\n1\nتحویل پروژه\nزیاد\n2027-01-03\n6\n1\n0\n";
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);

        ConsoleApp app = new ConsoleApp(userService, taskListService, taskService, in, out);
        app.start();

        String output = outBytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("این فهرست هنوز هیچ کاری ندارد."));
        assertTrue(output.contains("شناسه: 1 | عنوان: خرید نان | اولویت: کم | مهلت: بدون مهلت | وضعیت: انجام‌نشده"));
        assertTrue(output.contains("شناسه: 2 | عنوان: تحویل پروژه | اولویت: زیاد | مهلت: 2027-01-03 | وضعیت: انجام‌نشده"));
    }
}
