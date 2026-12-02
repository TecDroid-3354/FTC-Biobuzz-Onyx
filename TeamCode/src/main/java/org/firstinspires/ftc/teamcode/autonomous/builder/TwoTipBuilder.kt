package org.firstinspires.ftc.teamcode.autonomous.builder

import com.pedropathing.math.Pose
import com.seattlesolvers.solverslib.command.Command
import com.seattlesolvers.solverslib.command.SequentialCommandGroup
import com.seattlesolvers.solverslib.command.WaitCommand
import org.firstinspires.ftc.teamcode.autonomous.AutonomousConstants
import org.firstinspires.ftc.teamcode.autonomous.paths.TwoTipPaths
import org.firstinspires.ftc.teamcode.utils.Alliance

/**
 * "Two Tip" autonomous: shoots the preloads from the wall in front of the hive (first tip), collects the 4
 * pollens of the alliance's line and shoots them from the other side of the hive (second tip).
 * @param alliance the alliance the routine runs for
 */
open class TwoTipBuilder(alliance: Alliance): AutonomousRoutine(alliance) {

    private val paths: TwoTipPaths = TwoTipPaths(alliance)

    override fun getStartPose(): Pose {
        return paths.start
    }

    override fun buildAutonomousCommand(): Command {
        return SequentialCommandGroup(
            // First tip: the preloads, from where the robot starts.
            robot.shootCMD(),

            // Around the hive to the line of pollen.
            robot.followPathCMD(paths.toBesideHive(), false, AutonomousConstants.Control.TRAVEL_MAX_POWER),
            robot.followPathCMD(paths.toPollenLine(), true, AutonomousConstants.Control.TRAVEL_MAX_POWER),

            // Over the 4 pollens, slowly, with the intake running.
            robot.startIntakingCMD(),
            robot.followPathCMD(paths.alongPollenLine(), true, AutonomousConstants.Control.POLLEN_LINE_MAX_POWER),
            robot.stopIntakingCMD(),

            // Second tip: from the other side of the hive.
            robot.followPathCMD(paths.toSecondShot(), true, AutonomousConstants.Control.TRAVEL_MAX_POWER),
            WaitCommand(AutonomousConstants.Control.SETTLE_TIME_MS),
            robot.shootCMD()
        )
    }
}
