package org.firstinspires.ftc.teamcode.subsystems.mecanum

object MecanumConstants {

    object Control {
        const val FORWARD_VELOCITY_MULTIPLIER           : Double = 1.0
        const val LATERAL_VELOCITY_MULTIPLIER           : Double = 1.0
        const val TURN_VELOCITY_MULTIPLIER              : Double = 1.0

        /** With brake mode the chassis stops as soon as the sticks are released instead of coasting. */
        const val IS_BRAKE_MODE                         : Boolean   = true

        /**
         * true: the front of the robot is the opposite side of what Pedro Pathing calls forward (the intake side),
         * so the driver's forward and sideways commands are flipped. Set it to false if the front ends up
         * being the wrong side.
         */
        const val IS_FRONT_REVERSED                     : Boolean   = true

        /**
         * Pedro Pathing's "powerThreshold": the smallest change in a wheel's power that is written to its motor.
         * It is NOT a maximum power. Keep it small (0.01 is the library's default): with a big value the wheels
         * keep their old power until the change is huge, and the chassis responds late or not at all.
         */
        const val MOTOR_POWER_WRITE_THRESHOLD           : Double    = 0.01
    }
}