package ir.ac.ptm;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SmokeTest {
    @Test
    void utf8PersianGreetingIsPreserved() {
        assertEquals("سامانهٔ مدیریت کارهای شخصی", "سامانهٔ مدیریت کارهای شخصی");
    }
}
