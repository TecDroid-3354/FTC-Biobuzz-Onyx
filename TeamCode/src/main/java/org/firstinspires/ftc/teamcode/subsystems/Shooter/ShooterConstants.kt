package org.firstinspires.ftc.teamcode.subsystems.Shooter

import com.bylazar.configurables.annotations.Configurable
import com.seattlesolvers.solverslib.hardware.motors.Motor
import org.firstinspires.ftc.teamcode.utils.units.AngularVelocity

/**
 * Every id, configuration and tunable value of the [Shooter].
 */
object ShooterConstants {

    /** Names of the motors, exactly as they are written in the Driver Hub's robot configuration. */
    object Identification {
        const val LEAD_SHOOTER_MOTOR_ID: String = "shooterMotor1"
        const val FOLLOWER_SHOOTER_MOTOR_ID: String = "shooterMotor2"
    }

    object Mechanical {
        /** Encoder counts per revolution of a bare goBILDA Yellow Jacket motor (the 6000 RPM one has no gearbox). */
        const val MOTOR_TICKS_PER_REVOLUTION: Double = 28.0
    }

    object Configuration {
        // TODO Validate both directions on the robot. The motors face each other on the same shaft:
        //  if one of these is wrong they will fight each other instead of spinning the flywheel.
        const val IS_LEAD_SHOOTER_MOTOR_INVERTED: Boolean = false
        const val IS_FOLLOWER_SHOOTER_MOTOR_INVERTED: Boolean = true

        /**
         * RawPower: the motors only receive a power through MotorEx.set and do no control of their own.
         * The velocity PID is external, it lives in [FlywheelController].
         */
        val RUN_MODE: Motor.RunMode = Motor.RunMode.RawPower

        /** FLOAT lets the flywheel coast down when it is stopped instead of braking it. */
        val ZERO_POWER_BEHAVIOR: Motor.ZeroPowerBehavior = Motor.ZeroPowerBehavior.FLOAT

        /** Smallest change in power that is written to a motor. Avoids a hardware write in every single loop. */
        const val POWER_CACHING_TOLERANCE: Double = 0.01
    }

    object Control {
        /** Time given to the flywheel to spin up before the feeder starts feeding. */
        const val SPIN_UP_TIME_MS: Long = 2500L

        /** Time the feeder runs in the autonomous to shoot everything the robot is holding. */
        const val FEED_TIME_MS: Long = 2000L

        /** Largest error at which the flywheel is considered to be at its target (G525: 40 - 80 RPM). */
        val AT_TARGET_TOLERANCE: AngularVelocity = AngularVelocity.fromRpm(80.0)

        /**
         * Largest error the integral term is allowed to accumulate, in RPM * seconds.
         * It only matters when [Tunables.FLYWHEEL_KI] is not zero.
         */
        const val MAX_INTEGRAL: Double = 2000.0
    }

    /**
     * Gains of the flywheel's external PID, which can be changed live from the Panels dashboard.
     * They are read in every loop. The PID works in RPM and its output is motor power.
     */
    @Configurable
    object Tunables {
        /** Proportional gain, in power per RPM of error. Starting point: 0.05 of power per 100 RPM of error. */
        @JvmField
        var FLYWHEEL_KP: Double = 0.0005

        /** Integral gain, in power per RPM * second of accumulated error. G525: keep it at zero. */
        @JvmField
        var FLYWHEEL_KI: Double = 0.0

        /** Derivative gain, in power per RPM / second of change in the error. */
        @JvmField
        var FLYWHEEL_KD: Double = 0.0

        /** Feedforward gain, in power per RPM of target. Starting point: full power at the motor's 6000 RPM free speed. */
        @JvmField
        var FLYWHEEL_KF: Double = 1.0 / 6000.0

        /** Flywheel velocity used by [Shooter.shootWithManualRpmCMD], in RPM. */
        @JvmField
        var MANUAL_RPM: Double = 4000.0
    }
}
