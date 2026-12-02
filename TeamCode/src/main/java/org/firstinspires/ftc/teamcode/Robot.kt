package org.firstinspires.ftc.teamcode

import com.pedropathing.follower.Follower
import com.pedropathing.math.Pose
import com.pedropathing.paths.Path
import com.qualcomm.hardware.sparkfun.SparkFunOTOS
import com.qualcomm.robotcore.hardware.HardwareMap
import com.qualcomm.robotcore.util.ElapsedTime
import com.seattlesolvers.solverslib.command.Command
import com.seattlesolvers.solverslib.command.SequentialCommandGroup
import com.seattlesolvers.solverslib.command.WaitCommand
import com.seattlesolvers.solverslib.command.WaitUntilCommand
import com.seattlesolvers.solverslib.gamepad.GamepadEx
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.autonomous.pedroPathing.Constants
import org.firstinspires.ftc.teamcode.subsystems.Feeder.Feeder
import org.firstinspires.ftc.teamcode.subsystems.Hood.Hood
import org.firstinspires.ftc.teamcode.subsystems.Indexer.Indexer
import org.firstinspires.ftc.teamcode.subsystems.Intake.Intake
import org.firstinspires.ftc.teamcode.subsystems.Pata.Pata
import org.firstinspires.ftc.teamcode.subsystems.Shooter.Shooter
import org.firstinspires.ftc.teamcode.subsystems.Shooter.ShooterConstants
import org.firstinspires.ftc.teamcode.subsystems.Vision.Limelight
import org.firstinspires.ftc.teamcode.subsystems.mecanum.Mecanum
import org.firstinspires.ftc.teamcode.utils.Alliance
import org.firstinspires.ftc.teamcode.utils.TecDroidRobot
import org.firstinspires.ftc.teamcode.utils.autonomous.FastOtosLocalizer
import org.firstinspires.ftc.teamcode.utils.autonomous.PoseStorage
import org.firstinspires.ftc.teamcode.utils.extensions.a
import org.firstinspires.ftc.teamcode.utils.extensions.b
import org.firstinspires.ftc.teamcode.utils.extensions.dpadDown
import org.firstinspires.ftc.teamcode.utils.extensions.dpadLeft
import org.firstinspires.ftc.teamcode.utils.extensions.dpadRight
import org.firstinspires.ftc.teamcode.utils.extensions.dpadUp
import org.firstinspires.ftc.teamcode.utils.extensions.leftBumper
import org.firstinspires.ftc.teamcode.utils.extensions.leftTrigger
import org.firstinspires.ftc.teamcode.utils.extensions.onFalse
import org.firstinspires.ftc.teamcode.utils.extensions.onTrue
import org.firstinspires.ftc.teamcode.utils.extensions.rightBumper
import org.firstinspires.ftc.teamcode.utils.extensions.rightTrigger
import org.firstinspires.ftc.teamcode.utils.extensions.start
import org.firstinspires.ftc.teamcode.utils.extensions.whileTrue
import org.firstinspires.ftc.teamcode.utils.extensions.x
import org.firstinspires.ftc.teamcode.utils.extensions.y

class Robot(
    private val alliance: Alliance,
    private val hardwareMap: HardwareMap,
    private val controller: GamepadEx,
    private val telemetry: Telemetry
): TecDroidRobot(telemetry, hardwareMap) {

    /* Declare your Pedro Pathing's Follower here */
    private lateinit var follower: Follower
    /* Declare your subsystems here */

    private lateinit var indexer : Indexer
    private lateinit var intake: Intake
    private lateinit var shooter: Shooter
    private lateinit var hood: Hood
    private lateinit var feeder: Feeder
    private lateinit var pata: Pata
    private lateinit var limelight: Limelight

    private lateinit var otos : SparkFunOTOS
    private lateinit var drive: Mecanum

    /** true when this OpMode is an autonomous, see [initAuto]. Only an autonomous leaves a pose for the TeleOp. */
    private var isAutonomous: Boolean = false

    /** Measures how long each loop takes, to be displayed in the telemetry. */
    private val loopTimer: ElapsedTime = ElapsedTime()

    /** Limits how often the telemetry is sent, see [printTelemetry]. */
    private val telemetryTimer: ElapsedTime = ElapsedTime()

    /** How long building and sending the telemetry took the last time it was sent. */
    private var lastTelemetryMs: Double = 0.0

    private companion object {
        /** Time between two telemetry updates (4 per second). */
        const val TELEMETRY_PERIOD_MS: Double = 250.0
    }

    init {
        subsystemInitialization()
    }

    /* Initialize your subsystems and follower here */
    override fun subsystemInitialization() {
        // Follower initialization
        follower = Constants.createFollower(hardwareMap)
        // Subsystem initialization
        indexer = Indexer(hardwareMap)
        intake = Intake(hardwareMap)
        shooter = Shooter(hardwareMap)
        hood = Hood(hardwareMap)
        feeder = Feeder(hardwareMap)
        pata = Pata(hardwareMap)

        limelight = Limelight(hardwareMap, alliance)

        drive = Mecanum(follower, controller, alliance) { limelight.getAlignTurnPower() }
        otos = hardwareMap.get(SparkFunOTOS::class.java,"otos")
    }

    /* Runs indefinitely after the init button on the DS is pressed. Stops when play button is pressed */
    override fun initLoop() {}

    /* Initialize your teleop controller commands here */
    override fun initTeleOp() {
        // Chassis default command
        // After an autonomous the robot already knows where it is. Without one, the robot is assumed to be placed
        // with its intake pointing away from the driver, which is what makes the intake the front.
        if (PoseStorage.isAutonomousEndPoseKnown) {
            drive.setPose(PoseStorage.autonomousEndPose)
            PoseStorage.isAutonomousEndPoseKnown = false
        } else {
            drive.resetFieldOrientation()
        }
        drive.defaultCommand = drive.driveFollowingDriverInput()
        // Build Commands:


        // Field orientation reset: point the intake away from the driver and press Start.
        controller.start()
            .onTrue(drive.resetFieldOrientationCMD())

        // AprilTag alignment: while the bumper is held the robot turns by itself to face its alliance's hive.
        // The left stick still moves the robot; if no tag is in sight the right stick keeps turning it.
        controller.rightBumper()
            .whileTrue(drive.alignToTargetCMD())

        //Sequence to move patita
        controller.dpadUp()
            .onTrue(pata.raisePataCMD())
        controller.dpadDown()
            .onTrue(pata.lowerPataCMD())

        // Hood: it keeps moving up or down while the button is held (HoodConstants.Control.MOVE_SPEED_DEG_PER_SEC)
        // and stops where it is when the button is released, always inside its limits.
        controller.dpadRight()
            .whileTrue(hood.raiseHoodCMD())
        controller.dpadLeft()
            .whileTrue(hood.lowerHoodCMD())


        //Sequence for Shoot ( I advice creating a Superstructure instead of what you are doing)
        // whileTrue cancels the sequence if the trigger is released before it finishes. With onTrue, releasing
        // during the spin up wait still turned the feeder on afterwards, and nothing turned it off.
        controller.rightTrigger()
            .whileTrue(SequentialCommandGroup(
                shooter.shootWithManualRpmCMD(),
                indexer.enableIndexerCMD(),
                WaitCommand(ShooterConstants.Control.SPIN_UP_TIME_MS),
                feeder.feedCMD(),

            ))
            // Stops everything the sequence above turns on: feeder, shooter and indexer.
            .onFalse(SequentialCommandGroup(
                feeder.stopFeedingCMD(),
                shooter.stopShooterCMD(),
                indexer.disableIndexerCMD()
            ))


        //Sequence to Intake
        controller.leftTrigger()
            .onTrue(
                SequentialCommandGroup(
                    indexer.enableIndexerCMD(),
                    intake.enableIntakeCMD()
                )
            ).onFalse(
                SequentialCommandGroup(
                    indexer.disableIndexerCMD(),
                    intake.disableIntakeCMD()
                )
            )

        // Outtake: while the bumper is held, intake, indexer and feeder all run backwards to push the pollen out.
        controller.leftBumper()
            .onTrue(
                SequentialCommandGroup(
                    intake.reverseIntakeCMD(),
                    indexer.reverseIndexerCMD(),
                    feeder.removeCMD()
                )
            ).onFalse(
                SequentialCommandGroup(
                    intake.disableIntakeCMD(),
                    indexer.disableIndexerCMD(),
                    feeder.stopFeedingCMD()
                )
            )

        // Indexer servo tests: each one runs while its button is held and stops when it is released.
        controller.a().onTrue(indexer.testRightCMD()).onFalse(indexer.disableIndexerCMD())
        controller.y().onTrue(indexer.testLeftCMD()).onFalse(indexer.disableIndexerCMD())

        controller.b().onTrue(indexer.inverseTestRightCMD()).onFalse(indexer.disableIndexerCMD())
        controller.x().onTrue(indexer.inverseTestLeftCMD()).onFalse(indexer.disableIndexerCMD())


    }

    override fun preLoopTeleOp() {
        /**
         * Runs once before the main loop of the robot [loopTeleOp]
         */ }

    /**
     * Runs periodically, useful for updating variables or configurables.
     */
    override fun loopTeleOp() {}

    /**
     * Runs once when init is pressed during auto.
     * Initialize auto commands and set starting pose.
     */
    override fun initAuto(startingPose: Pose) {
        isAutonomous = true
        drive.setPose(startingPose) }

    /**
     * @return a [Command] which shoots everything the robot is holding and finishes by itself: it spins the
     * flywheel up, feeds for [ShooterConstants.Control.FEED_TIME_MS] and stops everything. Used by the autonomous.
     */
    fun shootCMD(): Command {
        return SequentialCommandGroup(
            shooter.shootWithManualRpmCMD(),
            indexer.enableIndexerCMD(),
            WaitCommand(ShooterConstants.Control.SPIN_UP_TIME_MS),
            feeder.feedCMD(),
            WaitCommand(ShooterConstants.Control.FEED_TIME_MS),
            feeder.stopFeedingCMD(),
            shooter.stopShooterCMD(),
            indexer.disableIndexerCMD()
        )
    }

    /**
     * @return a [Command] which turns the intake and the indexer on, to collect pollen
     */
    fun startIntakingCMD(): Command {
        return SequentialCommandGroup(
            indexer.enableIndexerCMD(),
            intake.enableIntakeCMD()
        )
    }

    /**
     * @return a [Command] which turns the intake and the indexer off
     */
    fun stopIntakingCMD(): Command {
        return SequentialCommandGroup(
            indexer.disableIndexerCMD(),
            intake.disableIntakeCMD()
        )
    }

    /**
     * Runs once on the end of OpModes.
     */
    override fun onEnd() {
        PoseStorage.autonomousEndPose = follower.pose()
        PoseStorage.isAutonomousEndPoseKnown = isAutonomous
    }

    /**
     * Runs inside the main loop of the robot. Print telemetry ONLY.
     */
    override fun printTelemetry() {
        val loopTimeMs: Double = loopTimer.milliseconds()
        loopTimer.reset()

        // Telemetry is only built and sent a few times per second: doing it in every loop makes each loop
        // longer, and a longer loop is a slower response of the chassis to the sticks.
        if (telemetryTimer.milliseconds() < TELEMETRY_PERIOD_MS) return
        telemetryTimer.reset()

        // Where the loop time goes. Scheduler = every subsystem and command; the two below are parts of it.
        pTelemetry.addData("Loop Time ms", loopTimeMs)
        pTelemetry.addData("Loop - Scheduler ms", lastSchedulerMs)
        pTelemetry.addData("Loop - Chassis (OTOS + wheels) ms", drive.lastFollowerUpdateMs)
        pTelemetry.addData("Loop - OTOS read only ms", FastOtosLocalizer.lastReadMs)
        pTelemetry.addData("Loop - Shooter ms", shooter.lastPeriodicMs)
        pTelemetry.addData("Loop - Telemetry ms", lastTelemetryMs)
        val telemetryStartNs: Long = System.nanoTime()

        drive.log(pTelemetry)
        limelight.log(pTelemetry)
        shooter.log(pTelemetry)
        hood.log(pTelemetry)
        pata.log(pTelemetry)

        // Passing the SDK's telemetry shows the same data on the Driver Hub and on Panels.
        pTelemetry.update(telemetry)
        lastTelemetryMs = (System.nanoTime() - telemetryStartNs) / 1e6
    }

    /**
     * @return the Pedro's Follower
     */
    override fun getFollower(): Follower { return follower }

    /* Common method to follow any path */
    override fun followPathCMD(path: Path, holdEnd: Boolean, maxPower: Double): Command {
        return drive.followPathCMD(path, holdEnd, maxPower)
    }
}