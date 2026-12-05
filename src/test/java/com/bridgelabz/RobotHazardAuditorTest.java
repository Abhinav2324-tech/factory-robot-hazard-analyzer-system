/*
 * Checks the risk calculation for supported states and the invalid-input boundaries.
 */
package com.bridgelabz;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RobotHazardAuditorTest {

    private final RobotHazardAuditor auditor = new RobotHazardAuditor();

    @Test
    void usesTheWornStateFactor() {
        // Use perfect precision so the score isolates the state contribution.
        assertEquals(13.0, assertDoesNotThrow(() -> auditor.calculateRisk(1, 10, "Worn")), 1e-9);
    }

    @Test
    void combinesPrecisionAndFaultyMachineRisk() {
        // Check the score combines reduced precision with the faulty state factor.
        assertEquals(27.5, assertDoesNotThrow(() -> auditor.calculateRisk(.5, 10, "Faulty")), 1e-9);
    }

    @Test
    void usesTheCriticalFactorAtMaximumDensity() {
        // Check the upper valid density with the critical state factor.
        assertEquals(60.0, assertDoesNotThrow(() -> auditor.calculateRisk(1, 20, "Critical")), 1e-9);
    }

    @Test
    void rejectsAnInvalidPrecision() {
        // Pass a precision below zero and check the reported reason.
        var error = assertThrows(RobotSafetyException.class, () -> auditor.calculateRisk(-.1, 10, "Worn"));
        assertTrue(error.getMessage().contains("Arm precision"));
    }

    @Test
    void rejectsAnInvalidDensity() {
        // Pass zero density and check the reported reason.
        var error = assertThrows(RobotSafetyException.class, () -> auditor.calculateRisk(.8, 0, "Worn"));
        assertTrue(error.getMessage().contains("Worker density"));
    }

    @Test
    void rejectsAnUnrecognizedMachineState() {
        // Supply an unmatched state with valid numeric values.
        assertThrows(RobotSafetyException.class, () -> auditor.calculateRisk(.8, 10, "Unknown"));
    }
}
