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
    void calculatesTheWornResult() {
        // Run the console entry point and check the expected output for this case.
        assertTrue(invoke("0.8\n10\nWorn\n").output().contains("Hazard Risk Score is: 16.0"));
    }

    @Test
    void calculatesTheFaultyResult() {
        // Run the console entry point and check the expected output for this case.
        assertTrue(invoke("0.8\n10\nFaulty\n").output().contains("Hazard Risk Score is: 23.0"));
    }

    @Test
    void calculatesTheCriticalResult() {
        // Run the console entry point and check the expected output for this case.
        assertTrue(invoke("0.8\n10\nCritical\n").output().contains("Hazard Risk Score is: 33.0"));
    }

    @Test
    void acceptsMinimumDensity() {
        // Run the console entry point and check the expected output for this case.
        assertTrue(invoke("1.0\n1\nFaulty\n").output().contains("Hazard Risk Score is: 2.0"));
    }

    @Test
    void acceptsMaximumDensity() {
        // Run the console entry point and check the expected output for this case.
        assertTrue(invoke("1.0\n20\nCritical\n").output().contains("Hazard Risk Score is: 60.0"));
    }

    @Test
    void rejectsPrecisionAboveOne() {
        // Run the console entry point and check the expected output for this case.
        assertTrue(invoke("1.1\n10\nWorn\n").output().contains("Arm precision must be 0.0-1.0"));
    }

    @Test
    void rejectsDensityAboveTwenty() {
        // Run the console entry point and check the expected output for this case.
        assertTrue(invoke("0.8\n21\nWorn\n").output().contains("Worker density must be 1-20"));
    }

    @Test
    void rejectsUnrecognizedState() {
        // Run the console entry point and check the expected output for this case.
        assertTrue(invoke("0.8\n10\nUnknown\n").output().contains("Unsupported"));
    }
}
