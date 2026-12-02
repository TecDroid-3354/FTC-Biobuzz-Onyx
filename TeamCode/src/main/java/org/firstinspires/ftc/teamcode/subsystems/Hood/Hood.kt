package org.firstinspires.ftc.teamcode.subsystems.Hood

import com.bylazar.telemetry.TelemetryManager
import com.qualcomm.robotcore.hardware.HardwareMap
import com.seattlesolvers.solverslib.command.Command
import com.qualcomm.robotcore.util.ElapsedTime
import com.seattlesolvers.solverslib.command.RunCommand
import com.seattlesolvers.solverslib.command.SubsystemBase
import com.seattlesolvers.solverslib.hardware.servos.ServoEx
import org.firstinspires.ftc.teamcode.utils.units.Angle

/**
 * The hood of the shooter. Two servos, one on each side, move it through a pinion and a sector gear.
 * It is moved by angle, always inside [HoodConstants.PhysicalLimits.HOOD_ANGLE_LIMITS].
 */
class Hood(hardwareMap: HardwareMap): SubsystemBase() {

    private val leftHoodServo: ServoEx = ServoEx(hardwareMap, HoodConstants.Identification.LEFT_HOOD_SERVO_ID)

    private val rightHoodServo: ServoEx = ServoEx(hardwareMap, HoodConstants.Identification.RIGHT_HOOD_SERVO_ID)

    private var hoodTargetAngle: Angle = HoodConstants.PhysicalLimits.MIN_ANGLE

    /** Measures the time between two calls of [moveHood]. */
    private val moveTimer: ElapsedTime = ElapsedTime()

    init {
        leftHoodServo.setInverted(HoodConstants.Configuration.IS_LEFT_HOOD_SERVO_INVERTED)
        rightHoodServo.setInverted(HoodConstants.Configuration.IS_RIGHT_HOOD_SERVO_INVERTED)

        // The hood is sent all the way down on init, so it has a known position before the first command.
        setHoodAngle(HoodConstants.PhysicalLimits.MIN_ANGLE)
    }

    /**
     * Moves the hood to [angle]. Angles outside [HoodConstants.PhysicalLimits.HOOD_ANGLE_LIMITS] are held at the
     * limit, and it is the limited angle that is remembered as the target.
     * @param angle the desired hood angle
     */
    private fun setHoodAngle(angle: Angle) {
        hoodTargetAngle = HoodKinematics.limitAngle(angle, HoodConstants.PhysicalLimits.HOOD_ANGLE_LIMITS)

        val servoPosition: Double = HoodKinematics.calculateServoPosition(
            hoodTargetAngle,
            HoodConstants.PhysicalLimits.HOOD_ANGLE_LIMITS,
            HoodConstants.Mechanical.GEAR_RATIO,
            HoodConstants.PhysicalLimits.SERVO_TOTAL_RANGE
        )

        leftHoodServo.set(servoPosition)
        rightHoodServo.set(servoPosition)
    }

    /**
     * Moves the hood a little, as much as [HoodConstants.Control.MOVE_SPEED_DEG_PER_SEC] allows for the time
     * that passed since the last call. Meant to be called in every loop while a button is held.
     * @param direction 1.0 to go up, -1.0 to go down
     */
    private fun moveHood(direction: Double) {
        val loopSeconds: Double = moveTimer.seconds().coerceAtMost(HoodConstants.Control.MAX_MOVE_LOOP_SECONDS)
        moveTimer.reset()

        val stepDegrees: Double = direction * HoodConstants.Control.MOVE_SPEED_DEG_PER_SEC * loopSeconds

        setHoodAngle(Angle.fromDegrees(hoodTargetAngle.degrees + stepDegrees))
    }

    /**
     * @return a [Command] which keeps moving the hood up for as long as it runs
     */
    fun raiseHoodCMD(): Command {
        return RunCommand({ moveHood(1.0) }, this)
    }

    /**
     * @return a [Command] which keeps moving the hood down for as long as it runs
     */
    fun lowerHoodCMD(): Command {
        return RunCommand({ moveHood(-1.0) }, this)
    }

    /**
     * @return the last angle the hood was commanded to. The servos have no feedback, so this is not a measurement.
     */
    fun getHoodTargetAngle(): Angle {
        return hoodTargetAngle
    }

    /**
     * Displays the hood's state.
     * @param telemetry the Panels telemetry to write to
     */
    fun log(telemetry: TelemetryManager) {
        telemetry.addLine("Hood")
        telemetry.addData("Hood Target Angle Degrees", hoodTargetAngle.degrees)
        telemetry.addData("Hood Left Servo Position", leftHoodServo.rawPosition)
        telemetry.addData("Hood Right Servo Position", rightHoodServo.rawPosition)
    }
}
