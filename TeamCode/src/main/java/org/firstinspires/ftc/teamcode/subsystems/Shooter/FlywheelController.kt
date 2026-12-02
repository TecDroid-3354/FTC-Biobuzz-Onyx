package org.firstinspires.ftc.teamcode.subsystems.Shooter

import com.seattlesolvers.solverslib.controller.PIDFController
import org.firstinspires.ftc.teamcode.utils.units.AngularVelocity

/**
 * External PID for the [Shooter]'s flywheel: SolversLib's [PIDFController] plus the rules that keep a flywheel safe.
 * "External" means the motors stay in raw power mode and this class decides the power. It works in RPM and its
 * output is motor power. It touches no hardware, so it can be tested without a robot.
 * Call [calculatePower] in every loop.
 * @param kP proportional gain, in power per RPM of error
 * @param kI integral gain, in power per RPM * second of accumulated error
 * @param kD derivative gain, in power per RPM / second of change in the error
 * @param kF feedforward gain, in power per RPM of target
 * @param maxIntegral largest error the integral term is allowed to accumulate, in RPM * seconds
 */
class FlywheelController(kP: Double, kI: Double, kD: Double, kF: Double, maxIntegral: Double) {

    private val pidfController: PIDFController = PIDFController(kP, kI, kD, kF)

    init {
        // The library's default limit is 1.0, far too small when the error is measured in RPM.
        pidfController.integrationControl.setIntegrationBounds(-maxIntegral, maxIntegral)
    }

    /**
     * Replaces the PID's gains. Meant to be called in every loop with the tunable values.
     * @param kP proportional gain, in power per RPM of error
     * @param kI integral gain, in power per RPM * second of accumulated error
     * @param kD derivative gain, in power per RPM / second of change in the error
     * @param kF feedforward gain, in power per RPM of target
     */
    fun setGains(kP: Double, kI: Double, kD: Double, kF: Double) {
        pidfController.setPIDF(kP, kI, kD, kF)
    }

    /**
     * Calculates the motor power needed to take the flywheel to [targetVelocity].
     * A target of zero always returns zero power and clears the PID, so the flywheel coasts down instead of
     * braking or reversing. A plain PID would answer a target of zero with a negative power.
     * @param targetVelocity the desired flywheel velocity
     * @param measuredVelocity the current flywheel velocity read from the encoder
     * @return the power to apply to the flywheel motors, from 0.0 to 1.0
     */
    fun calculatePower(targetVelocity: AngularVelocity, measuredVelocity: AngularVelocity): Double {
        if (targetVelocity.rpm <= 0.0) {
            pidfController.reset()

            return MIN_POWER
        }

        return pidfController
            .calculate(measuredVelocity.rpm, targetVelocity.rpm)
            .coerceIn(MIN_POWER, MAX_POWER)
    }

    private companion object {
        /** The flywheel is never driven backwards nor above full power. */
        const val MIN_POWER: Double = 0.0
        const val MAX_POWER: Double = 1.0
    }
}
