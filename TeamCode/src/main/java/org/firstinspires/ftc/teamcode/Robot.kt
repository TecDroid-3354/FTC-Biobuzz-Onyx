package org.firstinspires.ftc.teamcode

import com.pedropathing.follower.Follower
import com.pedropathing.math.Pose
import com.pedropathing.paths.Path
import com.qualcomm.hardware.sparkfun.SparkFunOTOS
import com.qualcomm.robotcore.hardware.HardwareMap
import com.seattlesolvers.solverslib.command.Command
import com.seattlesolvers.solverslib.command.InstantCommand
import com.seattlesolvers.solverslib.command.SequentialCommandGroup
import com.seattlesolvers.solverslib.command.WaitCommand
import com.seattlesolvers.solverslib.gamepad.GamepadEx
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.subsystems.Feeder.Feeder
import org.firstinspires.ftc.teamcode.subsystems.Indexer.Indexer
import org.firstinspires.ftc.teamcode.subsystems.Intake.Intake
//import org.firstinspires.ftc.teamcode.subsystems.Pata.Pata
import org.firstinspires.ftc.teamcode.subsystems.Shooter.Shooter
import org.firstinspires.ftc.teamcode.utils.Alliance
import org.firstinspires.ftc.teamcode.utils.TecDroidRobot
import org.firstinspires.ftc.teamcode.utils.autonomous.PoseStorage
import org.firstinspires.ftc.teamcode.utils.extensions.dpadDown
import org.firstinspires.ftc.teamcode.utils.extensions.dpadLeft
import org.firstinspires.ftc.teamcode.utils.extensions.dpadRight
import org.firstinspires.ftc.teamcode.utils.extensions.dpadUp
import org.firstinspires.ftc.teamcode.utils.extensions.leftBumper
import org.firstinspires.ftc.teamcode.utils.extensions.onFalse
import org.firstinspires.ftc.teamcode.utils.extensions.onTrue
import org.firstinspires.ftc.teamcode.utils.extensions.rightBumper
import org.firstinspires.ftc.teamcode.utils.extensions.rightTrigger
import org.firstinspires.ftc.teamcode.utils.extensions.x
import org.firstinspires.ftc.teamcode.utils.extensions.y

class Robot(
    private val alliance: Alliance,
    private val hardwareMap: HardwareMap,
    private val controller: GamepadEx,
    private val telemetry: Telemetry
) : TecDroidRobot(telemetry, hardwareMap) {

    private lateinit var follower: Follower

    private lateinit var indexer: Indexer
    private lateinit var intake: Intake
    private lateinit var shooter: Shooter
    private lateinit var feeder: Feeder
    //private lateinit var pata: Pata
    private lateinit var chassis: Chassis

    //private lateinit var otos: SparkFunOTOS

    init {
        subsystemInitialization()
    }

    override fun subsystemInitialization() {

        indexer = Indexer(hardwareMap)
        intake = Intake(hardwareMap)
        shooter = Shooter(hardwareMap)
        feeder = Feeder(hardwareMap)
        //pata = Pata(hardwareMap)
        chassis = Chassis(hardwareMap)

        //otos = hardwareMap.get(
        //    SparkFunOTOS::class.java, "otos"
        //)
    }

    override fun initLoop() {}

    override fun initTeleOp() {

        /*controller.dpadUp()
            .onTrue(pata.risePataCMD())

        controller.dpadDown()
            .onTrue(pata.lowerPataCMD())
*/
        controller.y()
            .onTrue(
                shooter.shootCMD()
            )
            .onFalse(
                shooter.stopShooterCMD()
            )

        controller.x()
            .onTrue(SequentialCommandGroup(
                feeder.feedCMD(),
                indexer.enableIndexerCMD()
            ))
            .onFalse(SequentialCommandGroup(
                feeder.stopFeedingCMD(),
                indexer.disableIndexerCMD()
            ))

        controller.rightBumper()
            .onTrue(SequentialCommandGroup(
                indexer.enableIndexerCMD(),
                intake.enableIntakeCMD()
            ))
            .onFalse(SequentialCommandGroup(
                indexer.disableIndexerCMD(),
                intake.disableIntakeCMD()
            ))

        controller.leftBumper()
            .onTrue(SequentialCommandGroup(
                feeder.removeCMD(),
                indexer.reverseIndexerCMD(),
                intake.reverseIntakeCMD()
            ))
            .onFalse(SequentialCommandGroup(
                feeder.stopFeedingCMD(),
                indexer.disableIndexerCMD(),
                intake.disableIntakeCMD()
            ))

        controller.dpadRight()
            .onTrue(
            shooter.shootWithManualRpmCmd()
        )
            .onFalse(
                shooter.stopShooterCMD()
            )

        controller.dpadLeft()
            .onTrue(SequentialCommandGroup(
                feeder.feedCMD(),
                indexer.enableIndexerCMD()
        ))
            .onFalse(SequentialCommandGroup(
                feeder.stopFeedingCMD(),
                indexer.disableIndexerCMD()
            ))

    }

    override fun preLoopTeleOp() {}

    override fun loopTeleOp() {

        chassis.drive(
            controller.getLeftY(),
            controller.getLeftX(),
            controller.getRightX()
        )
    }

    override fun initAuto(startingPose: Pose) {}

    override fun onEnd() {
        chassis.drive(0.0, 0.0, 0.0)

        if (::follower.isInitialized) {
            PoseStorage.autonomousEndPose = follower.pose()
        }
    }

    override fun printTelemetry() {
/*
        pTelemetry.addData("otos x", otos.position.x)
        pTelemetry.addData("otos y", otos.position.y)
        pTelemetry.addData("otos heading", otos.position.h)
*/
        pTelemetry.addData("Winner Team", "TD-Onyx 32427")
        pTelemetry.addLine("Lets go, team!!")
        pTelemetry.addData("Shooter velocity", shooter.getShooterVelocity())
        telemetry.addLine("Lets go, Onyx!")
        telemetry.addData("Shooter RPM: ", shooter.getShooterVelocity())

        pTelemetry.update()
        telemetry.update()
    }

    override fun getFollower(): Follower {
        return follower
    }

    override fun followPathCMD(
        path: Path,
        holdEnd: Boolean,
        maxPower: Double
    ): Command {
        return InstantCommand()
    }
}