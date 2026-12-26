package demo;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AppTest {
    @Test
    void rendersEscapedVersion() throws Exception {
        String page = App.renderPage("<42>");

        assertTrue(page.contains("&lt;42&gt;"));
        assertFalse(page.contains("{{"));
    }
}
