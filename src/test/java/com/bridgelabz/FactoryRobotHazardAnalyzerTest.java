/*
 * Checks the console input, output, and hazard result available in this use case.
 */
package com.bridgelabz;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.Test;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.*;

class FactoryRobotHazardAnalyzerTest {

    private record Invocation(String output, String errors) {}

    private static Invocation invoke(String input, String... arguments) {
        // Capture the console streams and restore them even when the program throws.
        var oldInput = System.in;
        var oldOutput = System.out;
        var oldError = System.err;
        var output = new ByteArrayOutputStream();
        var errors = new ByteArrayOutputStream();
        try (var capturedOutput = new PrintStream(output, true, UTF_8);
             var capturedError = new PrintStream(errors, true, UTF_8)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(UTF_8)));
            System.setOut(capturedOutput);
            System.setErr(capturedError);
            FactoryRobotHazardAnalyzer.main(arguments);
            return new Invocation(output.toString(UTF_8), errors.toString(UTF_8));
        } finally {
            System.setIn(oldInput);
            System.setOut(oldOutput);
            System.setErr(oldError);
        }
    }

    @Test
    void printsTheProjectBanner() {
        // Run the entry point and verify its exact standard output.
        assertEquals("Factory Robot Hazard Analyzer" + System.lineSeparator(), invoke("").output());
    }

    @Test
    void doesNotUseArgumentsAsOutput() {
        // Supply unrelated arguments and verify the banner is still selected.
        assertEquals("Factory Robot Hazard Analyzer" + System.lineSeparator(), invoke("", "unused", "value").output());
    }

    @Test
    void doesNotIncludeInputText() {
        // Provide input text and verify the startup message remains independent of it.
        assertFalse(invoke("ignored input\n").output().contains("ignored input"));
    }

    @Test
    void leavesStandardErrorEmpty() {
        // Capture stderr independently to check that startup reports no errors.
        assertEquals("", invoke("").errors());
    }

    @Test
    void writesOnlyOneLine() {
        // Check that the startup example emits exactly one line.
        assertEquals(1L, invoke("").output().lines().count());
    }
}
