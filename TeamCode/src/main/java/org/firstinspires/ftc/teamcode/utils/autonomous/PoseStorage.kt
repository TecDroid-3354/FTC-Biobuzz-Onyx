package org.firstinspires.ftc.teamcode.utils.autonomous

import com.pedropathing.math.Pose

object PoseStorage {
    var autonomousEndPose = Pose(0.0, 0.0, 0.0)

    /**
     * true only between the end of an autonomous and the start of the TeleOp that follows it. Without an
     * autonomous there is no pose to trust, and the TeleOp takes its orientation from how the robot is placed.
     */
    var isAutonomousEndPoseKnown: Boolean = false
}