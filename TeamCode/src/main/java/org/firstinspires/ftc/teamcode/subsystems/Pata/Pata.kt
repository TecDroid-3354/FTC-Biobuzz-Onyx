package org.firstinspires.ftc.teamcode.subsystems.Pata

import com.bylazar.telemetry.TelemetryManager
import com.qualcomm.robotcore.hardware.HardwareMap
import com.seattlesolvers.solverslib.command.Command
import com.seattlesolvers.solverslib.command.InstantCommand
import com.seattlesolvers.solverslib.command.SubsystemBase
import com.seattlesolvers.solverslib.hardware.servos.ServoEx
import org.firstinspires.ftc.teamcode.utils.units.Angle

/**
 * The pata (leg) of the robot. It is moved by angle, always inside [PataConstants.PhysicalLimits.PATA_ANGLE_LIMITS].
 */
class Pata(hardwareMap: HardwareMap): SubsystemBase() {

    /*
    * TODO(Conectar bien la patita derecha, la quite por que estaba mal conectada y no permitia hacer pruebas.)
    *  When it is back, create it here with PataConstants.Identification.RIGHT_PATA_SERVO_ID, invert it with
    *  PataConstants.Configuration.IS_RIGHT_PATA_SERVO_INVERTED and set it inside setPataAngle.
    * */
    private val leftPataServo: ServoEx = ServoEx(hardwareMap, PataConstants.Identification.LEFT_PATA_SERVO_ID)

    private var pataTargetAngle: Angle = PataConstants.Presets.RAISED_ANGLE

    init {
        leftPataServo.setInverted(PataConstants.Configuration.IS_LEFT_PATA_SERVO_INVERTED)

        // The pata is sent to its raised position on init, so it has a known position before the first command.
        raisePata()
    }

    /**
     * Moves the pata to [angle]. Angles outside [PataConstants.PhysicalLimits.PATA_ANGLE_LIMITS] are held at the limit.
     * @param angle the desired pata angle
     */
    private fun setPataAngle(angle: Angle) {
        pataTargetAngle = angle

        leftPataServo.set(
            PataKinematics.calculateServoPosition(
                angle,
                PataConstants.PhysicalLimits.PATA_ANGLE_LIMITS,
                PataConstants.PhysicalLimits.SERVO_TOTAL_RANGE
            )
        )
    }

    /** Moves the pata to [PataConstants.Presets.LOWERED_ANGLE]. */
    fun lowerPata() {
        setPataAngle(PataConstants.Presets.LOWERED_ANGLE)
    }

    /** Moves the pata to [PataConstants.Presets.RAISED_ANGLE]. */
    fun raisePata() {
        setPataAngle(PataConstants.Presets.RAISED_ANGLE)
    }

    /**
     * @return a [Command] which lowers the pata
     */
    fun lowerPataCMD(): Command {
        return InstantCommand({ lowerPata() }, this)
    }

    /**
     * @return a [Command] which raises the pata
     */
    fun raisePataCMD(): Command {
        return InstantCommand({ raisePata() }, this)
    }

    /**
     * @return the last angle the pata was commanded to. The servo has no feedback, so this is not a measurement.
     */
    fun getPataTargetAngle(): Angle {
        return pataTargetAngle
    }

    /**
     * Displays the pata's state.
     * @param telemetry the Panels telemetry to write to
     */
    fun log(telemetry: TelemetryManager) {
        telemetry.addLine("Pata")
        telemetry.addData("Pata Target Angle Degrees", pataTargetAngle.degrees)
        telemetry.addData("Pata Servo Position", leftPataServo.rawPosition)
    }
}
