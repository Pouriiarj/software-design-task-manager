package ir.ac.ptm;

import ir.ac.ptm.model.TaskList;
import ir.ac.ptm.service.NotFoundException;
import ir.ac.ptm.service.SessionContext;
import ir.ac.ptm.service.TaskListService;
import ir.ac.ptm.service.UnauthorizedException;
import ir.ac.ptm.service.UserService;
import ir.ac.ptm.ui.ConsoleApp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class DeleteTaskListTest {

    private SessionContext sessionContext;
    private UserService userService;
    private TaskListService taskListService;

    @BeforeEach
    void setUp() {
        sessionContext = new SessionContext();
        userService = new UserService(sessionContext);
        taskListService = new TaskListService(sessionContext);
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
        TaskListService nonEmptyHookService = new TaskListService(sessionContext) {
            @Override
            protected boolean hasAnyTasks(long listId) {
                return true;
            }
        };

        userService.login("pouria", "password123");
        TaskList list = nonEmptyHookService.createList("دارای کار انجام‌شده");

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> nonEmptyHookService.deleteList(list.getId())
        );

        assertTrue(ex.getMessage().contains("خالی"));
        assertEquals(1, nonEmptyHookService.countAllLists());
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

        ConsoleApp app = new ConsoleApp(userService, taskListService, in, out);
        app.start();

        String output = outBytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("فهرست با موفقیت حذف شد."));
        assertTrue(output.contains("خطا: مورد یافت نشد"));
        assertEquals(0, taskListService.countAllLists());
    }
}
