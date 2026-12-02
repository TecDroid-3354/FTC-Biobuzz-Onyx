package org.firstinspires.ftc.teamcode.autonomous

/**
 * Values shared by every autonomous routine.
 */
object AutonomousConstants {

    object Control {
        /** Largest power used to travel between two points. Raise it once the paths are followed well. */
        const val TRAVEL_MAX_POWER: Double = 0.7

        /** Largest power used while driving over the pollen, slow so the intake has time to collect them. */
        const val POLLEN_LINE_MAX_POWER: Double = 0.35

        /** Time given to the robot to stop moving before it shoots. */
        const val SETTLE_TIME_MS: Long = 500L
    }
}
