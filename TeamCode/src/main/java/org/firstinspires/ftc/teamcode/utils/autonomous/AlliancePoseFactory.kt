package org.firstinspires.ftc.teamcode.utils.autonomous

import com.pedropathing.api.PoseFactory
import org.firstinspires.ftc.teamcode.utils.Alliance

/**
 * Creates the [PoseFactory] the autonomous paths are written with.
 * Every path is written once, for the RED alliance, in Pedro Pathing's coordinates (inches, degrees).
 * For the BLUE alliance the same poses are turned half a turn around the middle of the field, which is where
 * the blue side of this field is.
 */
object AlliancePoseFactory {

    /** Middle of the field, in inches, in both axis. The same value the team's paths already mirror around. */
    const val FIELD_CENTER_INCHES: Double = 70.75

    /**
     * @param alliance the alliance the paths are for
     * @return a factory which gives the poses as written for RED, and turned to the blue side for BLUE
     */
    fun create(alliance: Alliance): PoseFactory {
        return when (alliance) {
            Alliance.RED, Alliance.INVERTED_RED     -> PoseFactory.degrees()
            Alliance.BLUE, Alliance.INVERTED_BLUE   ->
                PoseFactory.degrees().mirrorX(FIELD_CENTER_INCHES).mirrorY(FIELD_CENTER_INCHES)
        }
    }
}
