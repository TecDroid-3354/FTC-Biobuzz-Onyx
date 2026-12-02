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

@Autonomous(group = "Auto", name = "Auto - Just park")
class JustPark: AutonomousBuilder(alliance = Alliance.RED) {
    private lateinit var chassis: Chassis


    override fun initialize() {
        super.reset()

        chassis = Chassis(hardwareMap)
    }

    override fun initialize_loop() {
        super.initialize_loop()
        chassis.drive(0.25, 0.0, 0.0)
        WaitCommand(500)
        chassis.drive(0.0, 0.5, 0.0)
        WaitCommand(500)
        chassis.drive(0.0, 0.0, 0.0)
    }

}

*/