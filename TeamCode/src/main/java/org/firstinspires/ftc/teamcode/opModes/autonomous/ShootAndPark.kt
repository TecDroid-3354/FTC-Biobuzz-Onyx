/*
package org.firstinspires.ftc.teamcode.opModes.autonomous

import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.seattlesolvers.solverslib.command.SequentialCommandGroup
import com.seattlesolvers.solverslib.command.WaitCommand
import org.firstinspires.ftc.teamcode.Chassis
import org.firstinspires.ftc.teamcode.autonomous.builder.AutonomousBuilder
import org.firstinspires.ftc.teamcode.subsystems.Feeder.Feeder
import org.firstinspires.ftc.teamcode.subsystems.Indexer.Indexer
import org.firstinspires.ftc.teamcode.subsystems.Shooter.Shooter
import org.firstinspires.ftc.teamcode.utils.Alliance

@Autonomous(group = "Auto", name = "Auto - Shoot and park")
class ShootAndPark: AutonomousBuilder(alliance = Alliance.BLUE) {

    private lateinit var shooter: Shooter
    private lateinit var indexer: Indexer
    private lateinit var feeder: Feeder
    private lateinit var chassis: Chassis


    override fun initialize() {
        super.reset()

        shooter = Shooter (hardwareMap)
        indexer = Indexer (hardwareMap)
        feeder = Feeder (hardwareMap)
        chassis = Chassis(hardwareMap)
    }

    override fun initialize_loop() {
        super.initialize_loop()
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

}

 */