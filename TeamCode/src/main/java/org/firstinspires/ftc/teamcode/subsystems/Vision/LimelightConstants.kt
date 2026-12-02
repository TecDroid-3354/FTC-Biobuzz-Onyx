package org.firstinspires.ftc.teamcode.subsystems.Vision

import com.bylazar.configurables.annotations.Configurable

/**
 * Every id, configuration and tunable value of the [Limelight].
 */
object LimelightConstants {

    /** Name of the camera, exactly as it is written in the Driver Hub's robot configuration. */
    object Identification {
        const val LIMELIGHT_ID: String = "limelight"
    }

    object Configuration {
        /** How many times per second the camera is asked for a new result. */
        const val POLL_RATE_HZ: Int = 50

        /** Number of the AprilTag pipeline in the Limelight's web interface. */
        const val APRIL_TAG_PIPELINE: Int = 0

        /** A result older than this is not used: the robot has moved since the picture was taken. */
        const val STALENESS_THRESHOLD_MS: Long = 150L

        /**
         * true: the turn of the alignment is flipped. Set it to true if the robot turns away from the tags
         * instead of towards them (for example with the camera mounted upside down).
         */
        const val IS_ALIGN_TURN_INVERTED: Boolean = true
    }

    /** AprilTags on each alliance's hive (BIOBUZZ field). The robot only aligns with its own alliance's tags. */
    object Tags {
        val RED_HIVE_TAG_IDS: Set<Int> = setOf(30, 31, 32, 33, 34, 35, 36, 37)
        val BLUE_HIVE_TAG_IDS: Set<Int> = setOf(38, 39, 40, 41, 42, 43, 44, 45)
    }

    /**
     * Values of the alignment which can be changed live from the Panels dashboard. They are read in every loop.
     */
    @Configurable
    object Tunables {
        /** Proportional gain, in turn power per degree of offset. Raise it if the robot aligns too slowly. */
        @JvmField
        var ALIGN_KP: Double = 0.02

        /** Power added to every correction so the chassis starts turning. Lower it if the robot shakes when aligned. */
        @JvmField
        var ALIGN_MIN_POWER: Double = 0.06

        /** Largest turn power the alignment is allowed to use. */
        @JvmField
        var ALIGN_MAX_POWER: Double = 0.5

        /** Offset, in degrees, below which the robot is considered aligned and stops turning. */
        @JvmField
        var ALIGN_TOLERANCE_DEGREES: Double = 1.0
    }
}
