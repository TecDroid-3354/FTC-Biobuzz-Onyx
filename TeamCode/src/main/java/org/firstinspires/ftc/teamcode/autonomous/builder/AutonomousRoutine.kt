package org.firstinspires.ftc.teamcode.autonomous.builder

import com.pedropathing.math.Pose
import com.seattlesolvers.solverslib.command.Command
import com.seattlesolvers.solverslib.command.CommandOpMode
import com.seattlesolvers.solverslib.gamepad.GamepadEx
import org.firstinspires.ftc.teamcode.Robot
import org.firstinspires.ftc.teamcode.utils.Alliance

/**
 * Everything the autonomous routines have in common: they create the [Robot], place it on its starting pose
 * and run one single command when play is pressed. Each routine only says where it starts and what it does.
 * @param alliance the alliance the routine runs for
 */
abstract class AutonomousRoutine(protected val alliance: Alliance): CommandOpMode() {

    protected lateinit var robot: Robot

    private lateinit var autonomousCommand: Command

    /**
     * @return where the robot is placed on the field before the match
     */
    protected abstract fun getStartPose(): Pose

    /**
     * @return the one command that is the whole routine. It is built after the [robot] exists.
     */
    protected abstract fun buildAutonomousCommand(): Command

    /** Runs once when init is pressed. */
    override fun initialize() {
        super.reset()
        robot = Robot(alliance, hardwareMap, GamepadEx(gamepad1), telemetry)
        robot.initAuto(getStartPose())

        autonomousCommand = buildAutonomousCommand()
    }

    /** Runs over and over between init and play. */
    override fun initialize_loop() {
        robot.initLoop()
    }

    /** Runs once when play is pressed. */
    override fun preRun() {
        autonomousCommand.schedule()
    }

    /** Runs over and over after play is pressed. */
    override fun run() {
        robot.run()
    }

    /** Runs once when the OpMode ends. Leaves the robot's pose for the TeleOp. */
    override fun end() {
        robot.onEnd()
    }
}
