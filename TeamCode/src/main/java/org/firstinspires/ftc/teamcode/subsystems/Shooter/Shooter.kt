package org.firstinspires.ftc.teamcode.subsystems.Shooter

import com.qualcomm.robotcore.hardware.HardwareMap
import com.seattlesolvers.solverslib.command.Command
import com.seattlesolvers.solverslib.command.InstantCommand
import com.seattlesolvers.solverslib.command.RunCommand
import com.seattlesolvers.solverslib.hardware.motors.MotorEx
import com.seattlesolvers.solverslib.util.InterpLUT
import com.seattlesolvers.solverslib.util.get
import org.firstinspires.ftc.teamcode.utils.units.Angle
import org.firstinspires.ftc.teamcode.utils.units.AngularVelocity
import org.firstinspires.ftc.teamcode.utils.units.Distance

class Shooter (hardwareMap: HardwareMap) {

    private val shooterMotor1: MotorEx
    private val shooterMotor2: MotorEx



    init {
        shooterMotor1 = MotorEx(hardwareMap, ShooterConstants.identification.shooterMotor1Id)
        shooterMotor2 = MotorEx(hardwareMap, ShooterConstants.identification.shooterMotor2Id)

        shooterMotor1.setInverted(ShooterConstants.configuration.isShooterMotor1Inverted)
        shooterMotor1.setRunMode(ShooterConstants.configuration.shooterMotor1Mode)
        shooterMotor1.setZeroPowerBehavior(ShooterConstants.configuration.shooterMotor1ZeroBeheavior)

        shooterMotor2.setInverted(ShooterConstants.configuration.isShooterMotor2Inverted)
        shooterMotor2.setRunMode(ShooterConstants.configuration.shooterMotor2Mode)
        shooterMotor2.setZeroPowerBehavior(ShooterConstants.configuration.shooterMotor2ZeroBeheavior)


    }

    fun shoot () {
        shooterMotor1.setVelocity(AngularVelocity.fromRpm(800.0).rpm)
        shooterMotor2.setVelocity(AngularVelocity.fromRpm(800.0).rpm)
    }


    fun stopShooter() {
        shooterMotor1.set(0.0)
        shooterMotor2.set(0.0)
    }

    fun shootWithManualRpm () {
        shooterMotor1.setVelocity(AngularVelocity.fromRpm(ShooterConstants.Tunables.manualRPM).rpm)
        shooterMotor2.setVelocity(AngularVelocity.fromRpm(ShooterConstants.Tunables.manualRPM).rpm)
    }

    fun getShooterMotor1Velocity(): AngularVelocity {
        return AngularVelocity.fromRps(shooterMotor1.velocity/28)//Change formula to solve gear ratio
    }

    fun getShooterMotor2Velocity(): AngularVelocity {
        return AngularVelocity.fromRps(shooterMotor2.velocity/28)//Change formula to solve gear ratio
    }

    fun getShooterVelocity(): AngularVelocity {
        return AngularVelocity.fromRpm(((getShooterMotor1Velocity().rps*60)+(getShooterMotor2Velocity().rps*60))/2)
    }

    fun stopShooterCMD(): Command {
        return InstantCommand({stopShooter()})
    }

    fun shootCMD(): Command {
        return InstantCommand({shoot()})
    }

    fun shootWithManualRpmCmd (): Command {
        return InstantCommand({shootWithManualRpm()})
    }

}