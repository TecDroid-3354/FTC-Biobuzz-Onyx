package org.firstinspires.ftc.teamcode.subsystems.Pata

import org.firstinspires.ftc.teamcode.utils.units.Angle
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Behaviour of the pata angle to servo position conversion, checked without a robot.
 * The limits and servo range used here are local to the tests so that changing the real ones never breaks them.
 */
class PataKinematicsTest {

    private val pataAngleLimits: ClosedRange<Angle> = Angle.fromDegrees(0.0)..Angle.fromDegrees(90.0)

    private val servoTotalRange: Angle = Angle.fromDegrees(270.0)

    private val tolerance: Double = 1e-9

    private fun calculateServoPosition(pataAngleDegrees: Double): Double {
        return PataKinematics.calculateServoPosition(
            Angle.fromDegrees(pataAngleDegrees),
            pataAngleLimits,
            servoTotalRange
        )
    }

    @Test
    fun raisedAngleMapsToTheStartOfTheServoTravel() {
        assertEquals(0.0, calculateServoPosition(0.0), tolerance)
    }

    /** The bug seen on the robot: asking for 90 degrees sent the servo to its end stop (position 1.0). */
    @Test
    fun loweredAngleOf90DegreesMapsToOneThirdOfA270DegreeServo() {
        assertEquals(1.0 / 3.0, calculateServoPosition(90.0), tolerance)
    }

    @Test
    fun angleInsideTheLimitsMapsProportionally() {
        assertEquals(1.0 / 6.0, calculateServoPosition(45.0), tolerance)
    }

    @Test
    fun anglePastTheLoweredLimitIsHeldAtTheLimit() {
        assertEquals(1.0 / 3.0, calculateServoPosition(200.0), tolerance)
    }

    @Test
    fun angleBelowTheRaisedLimitIsHeldAtTheLimit() {
        assertEquals(0.0, calculateServoPosition(-30.0), tolerance)
    }
}
