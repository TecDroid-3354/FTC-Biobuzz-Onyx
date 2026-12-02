package org.firstinspires.ftc.teamcode.subsystems.Pata

import org.firstinspires.ftc.teamcode.utils.units.Angle

/**
 * Converts [Pata] angles into servo positions.
 * It only does math, so it can be tested without a robot.
 */
object PataKinematics {

    /** A servo position always goes from 0.0 to 1.0. */
    private const val MIN_SERVO_POSITION: Double = 0.0
    private const val MAX_SERVO_POSITION: Double = 1.0

    /**
     * Calculates the servo position that corresponds to [pataAngle].
     * The angle is first held inside [pataAngleLimits], so the servo is never asked to go past the mechanism's travel.
     * @param pataAngle the desired pata angle, where 0 degrees is the servo's position 0.0
     * @param pataAngleLimits the smallest and largest angle the pata is allowed to reach
     * @param servoTotalRange the angle the servo travels between its positions 0.0 and 1.0
     * @return the servo position, from 0.0 to 1.0
     */
    fun calculateServoPosition(
        pataAngle: Angle,
        pataAngleLimits: ClosedRange<Angle>,
        servoTotalRange: Angle
    ): Double {
        // Limited as Doubles on purpose: with -Xjvm-expose-boxed the unit classes cannot be compared through
        // generic Comparable APIs (coerceIn(range), `in`, sorted...) without an AbstractMethodError at runtime.
        val limitedAngleDegrees: Double = pataAngle.degrees.coerceIn(
            pataAngleLimits.start.degrees,
            pataAngleLimits.endInclusive.degrees
        )

        return (limitedAngleDegrees / servoTotalRange.degrees).coerceIn(MIN_SERVO_POSITION, MAX_SERVO_POSITION)
    }
}
