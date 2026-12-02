/*
package org.firstinspires.ftc.teamcode.opModes.autonomous

import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.seattlesolvers.solverslib.command.CommandOpMode
import com.seattlesolvers.solverslib.command.WaitCommand
import com.seattlesolvers.solverslib.gamepad.GamepadEx
import org.firstinspires.ftc.teamcode.Chassis
import org.firstinspires.ftc.teamcode.Robot
import org.firstinspires.ftc.teamcode.utils.Alliance

@Autonomous(group = "Auto", name = "Auto - Just park")
open class JustPark2(val alliance: Alliance): CommandOpMode() {


    private lateinit var chassis: Chassis

    //initialize
    override fun initialize() {
        chassis = Chassis(hardwareMap)
    }

    //between init and play
    override fun initialize_loop() {
        chassis.drive(0.0, 0.0, 0.0)
    }

    //pressed play
    override fun run() {
        super.initialize_loop()
        chassis.drive(0.25, 0.0, 0.0)
        WaitCommand(500)
        chassis.drive(0.0, 0.5, 0.0)
        WaitCommand(500)
        chassis.drive(0.0, 0.0, 0.0)
    }

    //When its over
    override fun end() {
        chassis.drive(0.0, 0.0, 0.0)
    }

}

 */