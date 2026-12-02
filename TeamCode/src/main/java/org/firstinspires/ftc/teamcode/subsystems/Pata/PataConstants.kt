package org.firstinspires.ftc.teamcode.subsystems.Pata

import org.firstinspires.ftc.teamcode.utils.units.Angle

/**
 * Every id, configuration, limit and preset position of the [Pata].
 *
 * The values in [PhysicalLimits] were measured on the robot's CAD (Onyx.step, exported from Onshape on
 * 01/Dec/2026). If the pata's arms, its servo mount or the wheels change, measure them again.
 *
 * The pata is two 124 mm arms joined by two cross bars, each arm bolted directly to the hub of a SWYFT Torque
 * servo (no gears, one degree of servo is one degree of pata). Pata angles are measured about the servos' axis,
 * starting from the position the pata has in the CAD (stowed, pointing up) and growing as it swings out of the
 * robot and down towards the floor.
 */
object PataConstants {

    /** Names of the servos, exactly as they are written in the Driver Hub's robot configuration. */
    object Identification {
        const val LEFT_PATA_SERVO_ID: String = "leftPataServo"
        const val RIGHT_PATA_SERVO_ID: String = "rightPataServo"
    }

    object Configuration {
        const val IS_LEFT_PATA_SERVO_INVERTED: Boolean = true
        const val IS_RIGHT_PATA_SERVO_INVERTED: Boolean = false
    }

    object PhysicalLimits {
        /**
         * Angle the servo travels between its positions 0.0 and 1.0.
         * TODO Must match the "Total Range" programmed into the SWYFT servo (see P521 and G531). 270 is the default.
         */
        val SERVO_TOTAL_RANGE: Angle = Angle.fromDegrees(270.0)

        /**
         * Angle at which the tip of the arms touches the floor (the servos' axis is 40.8 mm above it).
         * Past this angle the pata pushes on the floor and lifts that end of the robot, up to 83 mm at 168 degrees.
         */
        val FLOOR_CONTACT_ANGLE: Angle = Angle.fromDegrees(94.4)

        /**
         * Smallest and largest angle the pata may be commanded to, where 0 degrees is the servo's position 0.0.
         * It starts at the stowed position and ends just before the floor. Nothing in the robot blocks the pata
         * inside this range: there is no hard stop, so these limits are the only thing holding it.
         */
        val PATA_ANGLE_LIMITS: ClosedRange<Angle> = Angle.fromDegrees(0.0)..Angle.fromDegrees(94.0)
    }

    /** Positions the pata is sent to. They must stay inside [PhysicalLimits.PATA_ANGLE_LIMITS]. */
    object Presets {
        /** Stowed, as drawn in the CAD. */
        val RAISED_ANGLE: Angle = Angle.fromDegrees(0.0)

        /** Arms horizontal. Their tip stays 8 mm above the floor: at this angle the pata does not touch it. */
        val LOWERED_ANGLE: Angle = Angle.fromDegrees(90.0)
    }
}
