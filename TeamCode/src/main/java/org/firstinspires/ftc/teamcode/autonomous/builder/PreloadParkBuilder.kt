package org.firstinspires.ftc.teamcode.autonomous.builder

import com.pedropathing.math.Pose
import com.seattlesolvers.solverslib.command.Command
import com.seattlesolvers.solverslib.command.SequentialCommandGroup
import org.firstinspires.ftc.teamcode.autonomous.AutonomousConstants
import org.firstinspires.ftc.teamcode.autonomous.paths.PreloadParkPaths
import org.firstinspires.ftc.teamcode.utils.Alliance

/**
 * "Preload + Park" autonomous: shoots the preloads from the wall on the other side of the hive and parks.
 * @param alliance the alliance the routine runs for
 */
open class PreloadParkBuilder(alliance: Alliance): AutonomousRoutine(alliance) {

    private val paths: PreloadParkPaths = PreloadParkPaths(alliance)

    override fun getStartPose(): Pose {
        return paths.start
    }

    override fun buildAutonomousCommand(): Command {
        return SequentialCommandGroup(
            // The preloads, from where the robot starts.
            robot.shootCMD(),

            robot.followPathCMD(paths.toPark(), true, AutonomousConstants.Control.TRAVEL_MAX_POWER)
        )
    }
}
