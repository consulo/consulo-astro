package org.jetbrains.astro;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Test data of the light tests: {@code src/test/resources}; an expected result that doesn't exist yet is written there
 * (and the test fails once).
 */
public final class AstroTestUtil {
    private AstroTestUtil() {
    }

    public static String load(String path) throws IOException {
        try (InputStream stream = AstroTestUtil.class.getResourceAsStream("/" + path)) {
            if (stream == null) {
                throw new IOException("No test data: " + path);
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    public static void assertSameAsFile(String path, String actual) throws IOException {
        String expected;
        try (InputStream stream = AstroTestUtil.class.getResourceAsStream("/" + path)) {
            expected = stream == null ? null : new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
        if (expected == null) {
            Path file = Path.of("src/test/resources", path);
            Files.createDirectories(file.getParent());
            Files.writeString(file, actual);
            fail("Expected result written to " + file.toAbsolutePath());
            return;
        }
        assertEquals(expected.trim(), actual.trim());
    }
}
