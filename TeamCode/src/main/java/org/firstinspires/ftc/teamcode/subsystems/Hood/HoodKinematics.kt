package org.firstinspires.ftc.teamcode.subsystems.Hood

import org.firstinspires.ftc.teamcode.utils.units.Angle

/**
 * Converts [Hood] angles into servo positions.
 * It only does math, so it can be tested without a robot.
 */
object HoodKinematics {

    /** A servo position always goes from 0.0 to 1.0. */
    private const val MIN_SERVO_POSITION: Double = 0.0
    private const val MAX_SERVO_POSITION: Double = 1.0

    /**
     * Holds [hoodAngle] inside [hoodAngleLimits].
     * @param hoodAngle the desired hood angle
     * @param hoodAngleLimits the lowest and highest angle the hood is allowed to reach
     * @return the same angle, or the nearest limit if it was outside of them
     */
    fun limitAngle(hoodAngle: Angle, hoodAngleLimits: ClosedRange<Angle>): Angle {
        // Limited as Doubles on purpose: with -Xjvm-expose-boxed the unit classes cannot be compared through
        // generic Comparable APIs (coerceIn(range), `in`, sorted...) without an AbstractMethodError at runtime.
        return Angle.fromDegrees(
            hoodAngle.degrees.coerceIn(hoodAngleLimits.start.degrees, hoodAngleLimits.endInclusive.degrees)
        )
    }

    /**
     * Calculates the servo position that corresponds to [hoodAngle].
     * The angle is first held inside [hoodAngleLimits], so the pinion is never driven off the sector's teeth.
     * The lowest limit is the servo's position 0.0.
     * @param hoodAngle the desired hood angle
     * @param hoodAngleLimits the lowest and highest angle the hood is allowed to reach
     * @param gearRatio degrees the servo turns for each degree the hood moves
     * @param servoTotalRange the angle the servo travels between its positions 0.0 and 1.0
     * @return the servo position, from 0.0 to 1.0
     */
    fun calculateServoPosition(
        hoodAngle: Angle,
        hoodAngleLimits: ClosedRange<Angle>,
        gearRatio: Double,
        servoTotalRange: Angle
    ): Double {
        val limitedAngle: Angle = limitAngle(hoodAngle, hoodAngleLimits)
        val servoAngleDegrees: Double = (limitedAngle.degrees - hoodAngleLimits.start.degrees) * gearRatio

        return (servoAngleDegrees / servoTotalRange.degrees).coerceIn(MIN_SERVO_POSITION, MAX_SERVO_POSITION)
    }
}
