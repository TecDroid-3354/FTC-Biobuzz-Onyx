/*
package org.firstinspires.ftc.teamcode.subsystems.Pata

import com.qualcomm.robotcore.hardware.HardwareMap
import com.seattlesolvers.solverslib.command.Command
import com.seattlesolvers.solverslib.command.InstantCommand
import com.seattlesolvers.solverslib.hardware.servos.ServoEx
import org.firstinspires.ftc.teamcode.utils.units.Angle

class Pata(hardwareMap: HardwareMap) {

    private var leftPataServo = ServoEx(hardwareMap, PataConstants.identification.leftPataServoId)
    private var rightPataServo = ServoEx(hardwareMap, PataConstants.identification.rightPataServoId)

    init {
        leftPataServo.setInverted(PataConstants.configuration.isLeftPataServoInverted)
        rightPataServo.setInverted(PataConstants.configuration.isRightPataServoInverted)
    }

    fun lowerPata () {
        leftPataServo.set(Angle.fromDegrees(45.0).degrees)
        rightPataServo.set(Angle.fromDegrees(45.0).degrees)
    }

    fun risePata () {
        leftPataServo.set(0.0)
        rightPataServo.set(0.0)
    }

    fun lowerPataCMD (): Command {
        return InstantCommand({lowerPata()})
    }

    fun risePataCMD (): Command {
        return InstantCommand({risePata()})
    }

}

 */