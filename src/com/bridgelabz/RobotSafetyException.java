/*
 * Carries the reason that a robot hazard assessment could not proceed with
 * the supplied inputs.
 */
package com.bridgelabz;
// Custom exception for invalid robot safety inputs
public class RobotSafetyException extends Exception{

    public RobotSafetyException(String message){
        // Store the values needed by the robot safety exception.
        super(message);
    }
}
