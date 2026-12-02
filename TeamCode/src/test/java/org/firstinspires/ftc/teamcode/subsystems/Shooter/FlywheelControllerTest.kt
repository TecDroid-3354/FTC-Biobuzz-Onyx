package org.firstinspires.ftc.teamcode.subsystems.Shooter

import org.firstinspires.ftc.teamcode.utils.units.AngularVelocity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Behaviour of the flywheel's external PID, checked without a robot.
 * The gains used here are local to the tests so that tuning the real ones never breaks them.
 */
class FlywheelControllerTest {

    /** 0.05 of extra power per 100 RPM of error. */
    private val kP: Double = 0.0005

    /** Full power at 6000 RPM. */
    private val kF: Double = 1.0 / 6000.0

    private val maxIntegral: Double = 2000.0

    private val tolerance: Double = 1e-9

    /** P and F only: without I and D the output does not depend on time, so it can be checked exactly. */
    private val controller: FlywheelController = FlywheelController(kP, 0.0, 0.0, kF, maxIntegral)

    private fun calculatePower(targetRpm: Double, measuredRpm: Double): Double {
        return controller.calculatePower(
            AngularVelocity.fromRpm(targetRpm),
            AngularVelocity.fromRpm(measuredRpm)
        )
    }

    /** The bug seen on the robot: after shooting the flywheel was driven backwards. */
    @Test
    fun powerIsZeroWhenTargetIsZeroAndFlywheelIsStillSpinning() {
        assertEquals(0.0, calculatePower(targetRpm = 0.0, measuredRpm = 4500.0), tolerance)
    }

    @Test
    fun powerIsNeverNegativeWhenFlywheelIsFasterThanTarget() {
        assertEquals(0.0, calculatePower(targetRpm = 2000.0, measuredRpm = 6000.0), tolerance)
    }

    @Test
    fun powerEqualsFeedforwardWhenFlywheelIsAtTarget() {
        assertEquals(0.75, calculatePower(targetRpm = 4500.0, measuredRpm = 4500.0), tolerance)
    }

    @Test
    fun powerGrowsWithTheErrorBelowTarget() {
        assertEquals(0.80, calculatePower(targetRpm = 4500.0, measuredRpm = 4400.0), tolerance)
    }

    @Test
    fun powerIsCappedAtFullPowerWhileSpinningUp() {
        assertEquals(1.0, calculatePower(targetRpm = 4500.0, measuredRpm = 0.0), tolerance)
    }

    @Test
    fun gainsCanBeChangedWhileRunning() {
        // Feedforward changed so that full power is at 9000 RPM instead of 6000 RPM.
        controller.setGains(kP, 0.0, 0.0, 1.0 / 9000.0)

        assertEquals(0.5, calculatePower(targetRpm = 4500.0, measuredRpm = 4500.0), tolerance)
    }

    /** Error accumulated by the integral in one shot must not leak into the next one. */
    @Test
    fun integralIsClearedWhenTheFlywheelIsStopped() {
        val controllerWithIntegral = FlywheelController(kP, 0.001, 0.0, kF, maxIntegral)
        val target: AngularVelocity = AngularVelocity.fromRpm(4500.0)
        val belowTarget: AngularVelocity = AngularVelocity.fromRpm(4400.0)

        // Two calculations with error and some time in between, so the integral has something to accumulate.
        val firstPower: Double = controllerWithIntegral.calculatePower(target, belowTarget)
        Thread.sleep(30)
        val secondPower: Double = controllerWithIntegral.calculatePower(target, belowTarget)
        assertTrue("the integral should have increased the power", secondPower > firstPower)

        // Stopping and starting again exactly at the target: only the feedforward should be left.
        controllerWithIntegral.calculatePower(AngularVelocity.fromRpm(0.0), belowTarget)
        Thread.sleep(30)

        assertEquals(0.75, controllerWithIntegral.calculatePower(target, target), tolerance)
    }
}
