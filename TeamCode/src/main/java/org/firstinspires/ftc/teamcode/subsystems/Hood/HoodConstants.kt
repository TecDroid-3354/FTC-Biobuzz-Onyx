package org.firstinspires.ftc.teamcode.subsystems.Hood

import org.firstinspires.ftc.teamcode.utils.units.Angle

/**
 * Every id, configuration and limit of the hood.
 *
 * The values in [Mechanical] and [PhysicalLimits] were measured on the robot's CAD (Onyx.step, exported from
 * Onshape on 01/Dec/2026). If the hood, its sector gear or the side plates change, measure them again.
 *
 * Hood angles are measured about the hood's pivot, starting from the position the hood has in the CAD
 * (all the way down) and growing as its toothed end rises.
 */
object HoodConstants {

    /** Names of the servos, exactly as they are written in the Driver Hub's robot configuration. */
    object Identification {
        const val LEFT_HOOD_SERVO_ID: String = "leftHoodServo"
        const val RIGHT_HOOD_SERVO_ID: String = "rightHoodServo"
    }

    object Mechanical {
        /** Each SWYFT Torque servo has a 30 tooth pinion directly on its hub... */
        const val PINION_TEETH: Double = 30.0

        /** ...which meshes with a 190 tooth sector gear fixed to the hood (centre distance 139.7 mm). */
        const val SECTOR_TEETH: Double = 190.0

        /** Degrees the servo turns for each degree the hood moves (6.33). */
        const val GEAR_RATIO: Double = SECTOR_TEETH / PINION_TEETH

        /** The sector is not a full gear: it only has teeth along this arc. */
        val SECTOR_TOOTHED_ARC: Angle = Angle.fromDegrees(30.0)
    }

    object PhysicalLimits {
        /**
         * Where the hood physically stops going down: its two 3/8" shafts ride in a curved slot of the chassis'
         * side plates, and the lower shaft reaches the closed end of that slot 0.5 degrees below the CAD position.
         */
        val HARD_STOP_ANGLE: Angle = Angle.fromDegrees(-0.5)

        /**
         * Where the pinion runs out of teeth going up. Nothing else stops the hood on this side (the slot is open
         * at the top), so past this angle the pinion leaves the sector and the hood is free.
         */
        val END_OF_TEETH_ANGLE: Angle = Angle.fromDegrees(25.5)

        /** Lowest angle the hood may be commanded to: the CAD position, just clear of the hard stop. */
        val MIN_ANGLE: Angle = Angle.fromDegrees(0.0)

        /** Highest angle the hood may be commanded to: one tooth (1.9 degrees) before the end of the teeth. */
        val MAX_ANGLE: Angle = Angle.fromDegrees(23.5)

        val HOOD_ANGLE_LIMITS: ClosedRange<Angle> = MIN_ANGLE..MAX_ANGLE

        /**
         * Angle the servo travels between its positions 0.0 and 1.0. The hood's whole travel needs 149 degrees of it.
         * TODO Must match the "Total Range" programmed into the SWYFT servo (see P521 and G531). 270 is the default.
         */
        val SERVO_TOTAL_RANGE: Angle = Angle.fromDegrees(270.0)
    }

    object Control {
        /** How fast the hood moves while its button is held on the controller, in degrees per second. */
        const val MOVE_SPEED_DEG_PER_SEC: Double = 20.0

        /** Longest time a single loop is allowed to count for, so a very slow loop cannot make the hood jump. */
        const val MAX_MOVE_LOOP_SECONDS: Double = 0.25
    }

    object Configuration {
        /**
         * The two servos face each other, so one of them has to be inverted.
         * TODO Validate on the robot with the pinions off the sector: both servos must push the hood the same way,
         *  and both must be at their position 0.0 when the hood is all the way down.
         */
        const val IS_LEFT_HOOD_SERVO_INVERTED: Boolean = false
        const val IS_RIGHT_HOOD_SERVO_INVERTED: Boolean = true
    }

    object Tunables {
        /** Hood angle used for manual tests, in degrees. It must stay inside [PhysicalLimits.HOOD_ANGLE_LIMITS]. */
        @JvmField
        var MANUAL_ANGLE_DEGREES: Double = 20.0
    }
}
