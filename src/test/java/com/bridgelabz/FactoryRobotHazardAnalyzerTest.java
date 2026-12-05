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
    void promptsForArmPrecision() {
        // Run the console entry point and check the expected output for this case.
        assertTrue(invoke("0.8\n10\nWorn\n").output().contains("Enter the arm precision:"));
    }

    @Test
    void promptsForMachineryState() {
        // Run the console entry point and check the expected output for this case.
        assertTrue(invoke("0.8\n10\nWorn\n").output().contains("Enter the machinery state:"));
    }

    @Test
    void echoesThePrecision() {
        // Run the console entry point and check the expected output for this case.
        assertTrue(invoke("0.8\n10\nWorn\n").output().contains("Arm Precision: 0.8"));
    }

    @Test
    void echoesTheDensity() {
        // Run the console entry point and check the expected output for this case.
        assertTrue(invoke("0.8\n10\nWorn\n").output().contains("Worker Density: 10"));
    }

    @Test
    void echoesTheState() {
        // Run the console entry point and check the expected output for this case.
        assertTrue(invoke("0.8\n10\nWorn\n").output().contains("Machinery State: Worn"));
    }
}
