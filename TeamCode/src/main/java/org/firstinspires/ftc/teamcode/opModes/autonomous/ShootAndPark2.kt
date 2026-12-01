/*
package org.firstinspires.ftc.teamcode.opModes.autonomous

import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.seattlesolvers.solverslib.command.CommandOpMode
import com.seattlesolvers.solverslib.command.SequentialCommandGroup
import com.seattlesolvers.solverslib.command.WaitCommand
import com.seattlesolvers.solverslib.gamepad.GamepadEx
import org.firstinspires.ftc.teamcode.Chassis
import org.firstinspires.ftc.teamcode.Robot
import org.firstinspires.ftc.teamcode.subsystems.Feeder.Feeder
import org.firstinspires.ftc.teamcode.subsystems.Indexer.Indexer
import org.firstinspires.ftc.teamcode.subsystems.Shooter.Shooter
import org.firstinspires.ftc.teamcode.utils.Alliance

@Autonomous(group = "Auto", name = "Auto - Shoot and park")
open class ShootAndPark2(val alliance: Alliance): CommandOpMode() {


    private lateinit var shooter: Shooter
    private lateinit var indexer: Indexer
    private lateinit var feeder: Feeder
    private lateinit var chassis: Chassis

    //initialize
    override fun initialize() {
        chassis = Chassis(hardwareMap)
        shooter = Shooter(hardwareMap)
        indexer = Indexer(hardwareMap)
        feeder = Feeder(hardwareMap)
    }

    //between init and play
    override fun initialize_loop() {
        chassis.drive(0.0, 0.0, 0.0)
    }

    //pressed play
    override fun run() {
        SequentialCommandGroup(
            shooter.shootCMD(),
            WaitCommand(3000),
            feeder.feedCMD(),
            indexer.enableIndexerCMD(),
            WaitCommand(7000),
            shooter.stopShooterCMD(),
            feeder.stopFeedingCMD(),
            indexer.disableIndexerCMD(),

            )
        WaitCommand(1000)
        chassis.drive(0.25, 0.0, 0.0)
        WaitCommand(500)
        chassis.drive(0.0, -0.25, 0.0)
        WaitCommand(300)
        chassis.drive(1.0, 0.0, 0.0)
        WaitCommand(500)
        chassis.drive(0.0, -0.1, 0.0)
        WaitCommand(200)
        chassis.drive(0.0, 0.0, 0.0)
    }

    //When its over
    override fun end() {
        chassis.drive(0.0, 0.0, 0.0)
    }

}

 */