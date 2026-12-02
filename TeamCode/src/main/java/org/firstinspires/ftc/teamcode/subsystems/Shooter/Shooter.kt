package org.firstinspires.ftc.teamcode.subsystems.Shooter

import com.bylazar.telemetry.TelemetryManager
import com.qualcomm.robotcore.hardware.HardwareMap
import com.seattlesolvers.solverslib.command.Command
import com.seattlesolvers.solverslib.command.InstantCommand
import com.seattlesolvers.solverslib.command.SubsystemBase
import com.seattlesolvers.solverslib.hardware.motors.MotorEx
import org.firstinspires.ftc.teamcode.utils.units.AngularVelocity
import kotlin.math.abs

/**
 * The flywheel that shoots the pollen. Two motors on the same shaft, controlled as one.
 * The commands only change [shooterTargetVelocity]; in [periodic] the external PID ([FlywheelController]) turns
 * that target into a power, which is sent to the motors with MotorEx.set.
 */
class Shooter(hardwareMap: HardwareMap): SubsystemBase() {

    private val leadShooterMotor: MotorEx =
        MotorEx(hardwareMap, ShooterConstants.Identification.LEAD_SHOOTER_MOTOR_ID)

    private val followerShooterMotor: MotorEx =
        MotorEx(hardwareMap, ShooterConstants.Identification.FOLLOWER_SHOOTER_MOTOR_ID)

    /** The external PID. The motors do no velocity control of their own. */
    private val flywheelController: FlywheelController = FlywheelController(
        ShooterConstants.Tunables.FLYWHEEL_KP,
        ShooterConstants.Tunables.FLYWHEEL_KI,
        ShooterConstants.Tunables.FLYWHEEL_KD,
        ShooterConstants.Tunables.FLYWHEEL_KF,
        ShooterConstants.Control.MAX_INTEGRAL
    )

    /** A target of zero means the flywheel is stopped. */
    private var shooterTargetVelocity: AngularVelocity = AngularVelocity(0.0)

    /** Last power sent to the motors, kept only to be displayed. */
    private var shooterAppliedPower: Double = 0.0

    init {
        configureShooterMotor(leadShooterMotor, ShooterConstants.Configuration.IS_LEAD_SHOOTER_MOTOR_INVERTED)
        configureShooterMotor(followerShooterMotor, ShooterConstants.Configuration.IS_FOLLOWER_SHOOTER_MOTOR_INVERTED)
    }

    /**
     * Runs in every loop. The PID must be recalculated here every time: calculating it only once leaves the
     * motors with a fixed power, which is what used to spin the flywheel backwards after shooting.
     */
    override fun periodic() {
        val periodicStartNs: Long = System.nanoTime()

        updateFlywheelControllerGains()

        val power: Double = flywheelController.calculatePower(shooterTargetVelocity, getShooterVelocity())

        setShooterPower(power)

        lastPeriodicMs = (System.nanoTime() - periodicStartNs) / 1e6
    }

    /** How long the last [periodic] took. Shown in the telemetry to find out where the loop time goes. */
    var lastPeriodicMs: Double = 0.0
        private set

    /**
     * Applies the [ShooterConstants.Configuration] to one of the flywheel's motors.
     * @param motor the motor to configure
     * @param isInverted whether that motor is inverted
     */
    private fun configureShooterMotor(motor: MotorEx, isInverted: Boolean) {
        motor.setRunMode(ShooterConstants.Configuration.RUN_MODE)
        motor.setInverted(isInverted)
        motor.setZeroPowerBehavior(ShooterConstants.Configuration.ZERO_POWER_BEHAVIOR)
        motor.setCachingTolerance(ShooterConstants.Configuration.POWER_CACHING_TOLERANCE)
    }

    /**
     * Sends the same power to both motors through MotorEx.set.
     * @param power the power to apply, from 0.0 to 1.0
     */
    private fun setShooterPower(power: Double) {
        shooterAppliedPower = power

        leadShooterMotor.set(power)
        followerShooterMotor.set(power)
    }

    /** Sets [ShooterConstants.Tunables.MANUAL_RPM] as the flywheel's target. */
    private fun shootWithManualRPM() {
        shooterTargetVelocity = AngularVelocity.fromRpm(ShooterConstants.Tunables.MANUAL_RPM)
    }

    /** Stops the flywheel: zero target and zero power right away, so it coasts down. */
    private fun stopShooter() {
        shooterTargetVelocity = AngularVelocity(0.0)

        setShooterPower(0.0)
    }

    /**
     * @return a [Command] which spins the flywheel up to [ShooterConstants.Tunables.MANUAL_RPM]
     */
    fun shootWithManualRpmCMD(): Command {
        return InstantCommand({ shootWithManualRPM() }, this)
    }

    /**
     * @return a [Command] which stops the flywheel
     */
    fun stopShooterCMD(): Command {
        return InstantCommand({ stopShooter() }, this)
    }

    /**
     * Converts a motor's encoder reading (ticks per second) into its velocity.
     * @param motor the motor to read
     * @return the velocity of that motor
     */
    private fun getMotorVelocity(motor: MotorEx): AngularVelocity {
        return AngularVelocity.fromRps(motor.velocity / ShooterConstants.Mechanical.MOTOR_TICKS_PER_REVOLUTION)
    }

    /**
     * @return the flywheel's current velocity, read from the lead motor's encoder
     */
    fun getShooterVelocity(): AngularVelocity {
        return getMotorVelocity(leadShooterMotor)
    }

    /**
     * @return the velocity the flywheel is trying to reach
     */
    fun getShooterTargetVelocity(): AngularVelocity {
        return shooterTargetVelocity
    }

    /**
     * @return whether the flywheel is within [ShooterConstants.Control.AT_TARGET_TOLERANCE] of its target.
     * Always false while the flywheel is stopped.
     */
    fun isShooterAtTargetSpeed(): Boolean {
        if (shooterTargetVelocity.rpm <= 0.0) return false

        return abs(shooterTargetVelocity.rpm - getShooterVelocity().rpm) < ShooterConstants.Control.AT_TARGET_TOLERANCE.rpm
    }

    /**
     * Displays the flywheel's state. Both motors should show a similar, positive velocity while shooting:
     * a follower reading with the opposite sign means its direction is wrong in [ShooterConstants.Configuration].
     * @param telemetry the Panels telemetry to write to
     */
    fun log(telemetry: TelemetryManager) {
        telemetry.addLine("Shooter")
        telemetry.addData("Shooter Target Velocity RPM", shooterTargetVelocity.rpm)
        telemetry.addData("Shooter Lead Velocity RPM", getShooterVelocity().rpm)
        telemetry.addData("Shooter Follower Velocity RPM", getMotorVelocity(followerShooterMotor).rpm)
        telemetry.addData("Shooter Applied Power", shooterAppliedPower)
        telemetry.addData("Shooter At Target", isShooterAtTargetSpeed())
    }

    /** Passes the [ShooterConstants.Tunables] gains to the PID, so that changes made in Panels apply right away. */
    private fun updateFlywheelControllerGains() {
        flywheelController.setGains(
            ShooterConstants.Tunables.FLYWHEEL_KP,
            ShooterConstants.Tunables.FLYWHEEL_KI,
            ShooterConstants.Tunables.FLYWHEEL_KD,
            ShooterConstants.Tunables.FLYWHEEL_KF
        )
    }
}
