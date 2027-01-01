package ir.ac.ptm;

import ir.ac.ptm.model.OverdueTaskItem;
import ir.ac.ptm.model.Task;
import ir.ac.ptm.model.TaskList;
import ir.ac.ptm.model.TaskStatus;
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
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OverdueTasksTest {

    private static class MutableClock extends Clock {
        private Instant instant;
        private final ZoneId zone;

        MutableClock(Instant initialInstant) {
            this.instant = initialInstant;
            this.zone = ZoneOffset.UTC;
        }

        void setInstant(Instant instant) {
            this.instant = instant;
        }

        @Override
        public ZoneId getZone() {
            return zone;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instant;
        }
    }

    private MutableClock clock;
    private SessionContext sessionContext;
    private UserService userService;
    private TaskListService taskListService;
    private TaskService taskService;

    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2027-01-01T10:00:00Z"));
        sessionContext = new SessionContext();
        InMemoryUserRepository userRepository = new InMemoryUserRepository();
        InMemoryTaskListRepository taskListRepository = new InMemoryTaskListRepository();
        InMemoryTaskRepository taskRepository = new InMemoryTaskRepository();
        userService = new UserService(userRepository, new Sha256PasswordHasher(), sessionContext);
        taskListService = new TaskListService(taskListRepository, taskRepository, sessionContext);
        taskService = new TaskService(taskRepository, taskListService, sessionContext, clock);
        userService.register("pouria", "password123");
        userService.register("ali", "password123");
    }

    @Test
    void returnsOnlyCurrentUsersUndoneTasksBeforeTodaySortedByDueDateThenId() {
        userService.login("pouria", "password123");
        TaskList workList = taskListService.createList("کار");
        TaskList studyList = taskListService.createList("دانشگاه");

        Task t1 = taskService.addTask(workList.getId(), "کار دوم تاریخ برابر", "متوسط", "2027-01-02");
        Task t2 = taskService.addTask(studyList.getId(), "کار سوم تاریخ برابر", "زیاد", "2027-01-02");
        Task t3 = taskService.addTask(studyList.getId(), "قدیمی‌ترین کار", "کم", "2027-01-01");
        taskService.addTask(workList.getId(), "امروز در آینده", "کم", "2027-01-05");
        taskService.addTask(workList.getId(), "آینده", "کم", "2027-01-10");
        taskService.addTask(workList.getId(), "بدون مهلت", "کم", "");
        Task doneOld = taskService.addTask(workList.getId(), "انجام‌شدهٔ قدیمی", "کم", "2027-01-01");
        taskService.changeTaskStatus(doneOld.getId(), TaskStatus.DONE);
        userService.logout();

        userService.login("ali", "password123");
        TaskList aliList = taskListService.createList("شخصی علی");
        taskService.addTask(aliList.getId(), "کار عقب‌افتادهٔ علی", "زیاد", "2027-01-01");
        userService.logout();

        // جلو بردن ساعت به ۵ روز بعد (2027-01-05)
        clock.setInstant(Instant.parse("2027-01-05T10:00:00Z"));
        userService.login("pouria", "password123");

        List<OverdueTaskItem> overdue = taskService.getOverdueTasks();
        assertEquals(3, overdue.size());

        assertEquals(t3.getId(), overdue.get(0).taskId());
        assertEquals("دانشگاه", overdue.get(0).listName());
        assertEquals(LocalDate.of(2027, 1, 1), overdue.get(0).dueDate());

        assertEquals(t1.getId(), overdue.get(1).taskId());
        assertEquals("کار", overdue.get(1).listName());
        assertEquals(LocalDate.of(2027, 1, 2), overdue.get(1).dueDate());

        assertEquals(t2.getId(), overdue.get(2).taskId());
        assertEquals("دانشگاه", overdue.get(2).listName());
        assertEquals(LocalDate.of(2027, 1, 2), overdue.get(2).dueDate());
    }

    @Test
    void rejectsUnauthenticatedOverdueQuery() {
        assertThrows(UnauthorizedException.class, () -> taskService.getOverdueTasks());
    }

    @Test
    void cliShowsEmptyOverdueNoticeThenShowsOverdueTasksAfterTimeAdvances() {
        userService.login("pouria", "password123");
        TaskList list = taskListService.createList("پروژه");
        taskService.addTask(list.getId(), "تحویل فاز ۱", "زیاد", "2027-01-02");
        userService.logout();

        // در تاریخ 2027-01-01 هنوز عقب‌افتاده نیست
        String inputBefore = "2\npouria\npassword123\n10\n0\n";
        ByteArrayOutputStream outBefore = new ByteArrayOutputStream();
        new ConsoleApp(
                userService,
                taskListService,
                taskService,
                new ByteArrayInputStream(inputBefore.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(outBefore, true, StandardCharsets.UTF_8)
        ).start();
        assertTrue(outBefore.toString(StandardCharsets.UTF_8).contains("هیچ کار عقب‌افتاده‌ای ندارید."));

        // در تاریخ 2027-01-05 عقب‌افتاده می‌شود
        clock.setInstant(Instant.parse("2027-01-05T10:00:00Z"));
        String inputAfter = "2\npouria\npassword123\n10\n0\n";
        ByteArrayOutputStream outAfter = new ByteArrayOutputStream();
        new ConsoleApp(
                userService,
                taskListService,
                taskService,
                new ByteArrayInputStream(inputAfter.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(outAfter, true, StandardCharsets.UTF_8)
        ).start();
        String afterText = outAfter.toString(StandardCharsets.UTF_8);
        assertTrue(afterText.contains("شناسه: 1 | عنوان: تحویل فاز ۱ | فهرست: پروژه | اولویت: زیاد | مهلت: 2027-01-02"));
    }
}
