package ir.ac.ptm;

import ir.ac.ptm.model.TaskListSummary;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ViewTaskListsTest {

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
    void returnsOnlyCurrentUsersListsWithZeroUndoneTasksForEmptyLists() {
        userService.login("pouria", "password123");
        taskListService.createList("درس‌ها");
        taskListService.createList("خرید");
        userService.logout();

        userService.login("ali", "password123");
        taskListService.createList("ورزش");

        List<TaskListSummary> aliLists = taskListService.getUserLists();
        assertEquals(1, aliLists.size());
        assertEquals(3L, aliLists.get(0).id());
        assertEquals("ورزش", aliLists.get(0).name());
        assertEquals(0, aliLists.get(0).undoneTaskCount());
    }

    @Test
    void returnsEmptyListWhenUserHasNoLists() {
        userService.login("pouria", "password123");

        List<TaskListSummary> lists = taskListService.getUserLists();
        assertTrue(lists.isEmpty());
    }

    @Test
    void rejectsViewListsWhenUnauthenticatedOrAfterLogout() {
        assertThrows(UnauthorizedException.class, () -> taskListService.getUserLists());

        userService.login("pouria", "password123");
        userService.logout();
        assertThrows(UnauthorizedException.class, () -> taskListService.getUserLists());
    }

    @Test
    void cliShowsEmptyMessageThenShowsCreatedListWithZeroCount() {
        String input = "2\npouria\npassword123\n3\n2\nپروژه\n3\n0\n";
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);

        ConsoleApp app = new ConsoleApp(userService, taskListService, in, out);
        app.start();

        String output = outBytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("شما هنوز هیچ فهرستی ندارید."));
        assertTrue(output.contains("شناسه: 1 | نام: پروژه | کارهای انجام‌نشده: 0"));
    }
}
