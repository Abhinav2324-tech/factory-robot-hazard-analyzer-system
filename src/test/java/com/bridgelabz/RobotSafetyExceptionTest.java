/*
 * Checks that the checked exception retains the message given by the hazard validator.
 */
package com.bridgelabz;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RobotSafetyExceptionTest {

    @Test
    void keepsThePrecisionMessage() {
        // Check the message used for a rejected precision.
        assertEquals("Invalid precision", new RobotSafetyException("Invalid precision").getMessage());
    }

    @Test
    void preservesAnEmptyMessage() {
        // Confirm that an empty message remains a valid exception message.
        assertEquals("", new RobotSafetyException("").getMessage());
    }

    @Test
    void passesAnAbsentMessageToTheBaseClass() {
        // Check the inherited null-message behavior.
        assertNull(new RobotSafetyException(null).getMessage());
    }

    @Test
    void doesNotRewriteTheDiagnosticText() {
        // Keep punctuation and spaces in a supplied message.
        assertEquals("  State: unknown! ", new RobotSafetyException("  State: unknown! ").getMessage());
    }

    @Test
    void canBeHandledAsACheckedException() {
        // Throw the custom exception and catch it through the Exception contract.
        var failure = new RobotSafetyException("Invalid density");
        assertSame(failure, assertThrows(Exception.class, () -> { throw failure; }));
    }
}
