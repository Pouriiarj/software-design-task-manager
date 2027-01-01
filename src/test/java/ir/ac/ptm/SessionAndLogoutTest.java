package ir.ac.ptm;

import ir.ac.ptm.model.User;
import ir.ac.ptm.service.NotFoundException;
import ir.ac.ptm.service.SessionContext;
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

class SessionAndLogoutTest {

    private SessionContext sessionContext;
    private UserService userService;

    @BeforeEach
    void setUp() {
        sessionContext = new SessionContext();
        userService = new UserService(sessionContext);
        userService.register("pouria", "password123");
    }

    @Test
    void logoutClearsCurrentSession() {
        userService.login("pouria", "password123");
        assertTrue(sessionContext.isAuthenticated());

        userService.logout();

        assertFalse(sessionContext.isAuthenticated());
        assertTrue(sessionContext.getCurrentUser().isEmpty());
    }

    @Test
    void protectedOperationRequiresReLoginAfterLogout() {
        userService.login("pouria", "password123");
        userService.logout();

        assertThrows(UnauthorizedException.class, () -> sessionContext.requireAuthenticatedUser());
        assertThrows(UnauthorizedException.class, () -> userService.logout());

        User reLoggedIn = userService.login("pouria", "password123");
        assertEquals("pouria", sessionContext.requireAuthenticatedUser().getUsername());
        assertEquals(reLoggedIn.getId(), sessionContext.requireAuthenticatedUser().getId());
    }

    @Test
    void notFoundExceptionHasExactRequiredMessage() {
        NotFoundException ex = new NotFoundException();
        assertEquals("مورد یافت نشد", ex.getMessage());
    }

    @Test
    void cliLoginLogoutReturnsToGuestMenuAndAllowsReLogin() {
        String input = "2\npouria\npassword123\n10\n2\npouria\npassword123\n1\n0\n";
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);

        ConsoleApp app = new ConsoleApp(userService, in, out);
        app.start();

        String output = outBytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("از حساب کاربری خود خارج شدید."));
        assertTrue(output.contains("=== سامانهٔ مدیریت کارهای شخصی (حالت مهمان) ==="));
        assertTrue(output.contains("ورود با موفقیت انجام شد. خوش آمدید، pouria!"));
        assertTrue(output.contains("کاربر جاری: pouria (شناسه: 1)"));
    }
}
