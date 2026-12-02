package org.firstinspires.ftc.teamcode.subsystems.Hood

import org.firstinspires.ftc.teamcode.utils.units.Angle
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Behaviour of the hood angle to servo position conversion, checked without a robot.
 * The limits, gear ratio and servo range used here are local to the tests so that changing the real ones
 * never breaks them.
 */
class HoodKinematicsTest {

    private val hoodAngleLimits: ClosedRange<Angle> = Angle.fromDegrees(0.0)..Angle.fromDegrees(20.0)

    /** The servo turns 6 degrees for each degree of hood. */
    private val gearRatio: Double = 6.0

    private val servoTotalRange: Angle = Angle.fromDegrees(240.0)

    private val tolerance: Double = 1e-9

    private fun calculateServoPosition(hoodAngleDegrees: Double): Double {
        return HoodKinematics.calculateServoPosition(
            Angle.fromDegrees(hoodAngleDegrees),
            hoodAngleLimits,
            gearRatio,
            servoTotalRange
        )
    }

    private fun limitAngleDegrees(hoodAngleDegrees: Double): Double {
        return HoodKinematics.limitAngle(Angle.fromDegrees(hoodAngleDegrees), hoodAngleLimits).degrees
    }

    @Test
    fun lowestAngleMapsToTheStartOfTheServoTravel() {
        assertEquals(0.0, calculateServoPosition(0.0), tolerance)
    }

    @Test
    fun hoodAngleIsMultipliedByTheGearRatio() {
        // 10 degrees of hood are 60 degrees of servo, a quarter of a 240 degree servo.
        assertEquals(0.25, calculateServoPosition(10.0), tolerance)
    }

    @Test
    fun highestAngleMapsToTheMatchingServoPosition() {
        assertEquals(0.5, calculateServoPosition(20.0), tolerance)
    }

    /** Past the highest angle the pinion would leave the sector's teeth. */
    @Test
    fun anglePastTheHighestLimitIsHeldAtTheLimit() {
        assertEquals(0.5, calculateServoPosition(35.0), tolerance)
    }

    @Test
    fun angleBelowTheLowestLimitIsHeldAtTheLimit() {
        assertEquals(0.0, calculateServoPosition(-5.0), tolerance)
    }

    @Test
    fun limitAngleKeepsAnglesThatAreInsideTheLimits() {
        assertEquals(12.5, limitAngleDegrees(12.5), tolerance)
    }

    /** Stepping up again and again must not store a target beyond the limit. */
    @Test
    fun limitAngleHoldsAnglesAtTheHighestLimit() {
        assertEquals(20.0, limitAngleDegrees(22.5), tolerance)
    }

    @Test
    fun limitAngleHoldsAnglesAtTheLowestLimit() {
        assertEquals(0.0, limitAngleDegrees(-2.5), tolerance)
    }
}
