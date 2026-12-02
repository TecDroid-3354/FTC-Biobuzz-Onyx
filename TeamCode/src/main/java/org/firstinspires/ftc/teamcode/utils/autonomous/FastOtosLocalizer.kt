package org.firstinspires.ftc.teamcode.utils.autonomous

import com.pedropathing.localization.Localizer
import com.pedropathing.localization.MotionState
import com.pedropathing.math.Pose
import com.pedropathing.math.Velocity
import com.pedropathing.revhub.localizers.OTOSConfig
import com.qualcomm.hardware.sparkfun.SparkFunOTOS
import com.qualcomm.robotcore.hardware.HardwareMap
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit

/**
 * Same job as Pedro Pathing's OTOSLocalizer, with one difference: position and velocity are read from the
 * SparkFun OTOS in a single I2C transaction instead of two. Every I2C transaction stops the loop while it
 * waits for the sensor, so one read instead of two halves the time the chassis spends on localization.
 * It also measures how long that read takes, see [lastReadMs].
 * @param hardwareMap the OpMode's hardware map
 * @param config the same configuration Pedro's own OTOS localizer uses
 */
class FastOtosLocalizer(hardwareMap: HardwareMap, config: OTOSConfig): Localizer {

    private val otos: SparkFunOTOS = hardwareMap.get(SparkFunOTOS::class.java, config.name.get())

    // Reused in every read so the loop does not create new objects.
    private val position: SparkFunOTOS.Pose2D = SparkFunOTOS.Pose2D()
    private val velocity: SparkFunOTOS.Pose2D = SparkFunOTOS.Pose2D()
    private val acceleration: SparkFunOTOS.Pose2D = SparkFunOTOS.Pose2D()

    private var motionState: MotionState = MotionState.ofVelocity(Pose(0.0, 0.0, 0.0), Velocity.zero())

    init {
        // Asked once, here: asking in every loop would cost another I2C transaction per loop.
        isSensorConnected = otos.isConnected()

        otos.setLinearUnit(config.linearUnit.get())
        otos.setAngularUnit(AngleUnit.RADIANS)

        otos.setOffset(
            SparkFunOTOS.Pose2D(
                config.offset.get().x(),
                config.offset.get().y(),
                config.offset.get().heading() + HEADING_OFFSET
            )
        )
        otos.setLinearScalar(config.linearScalar.get())
        otos.setAngularScalar(config.angularScalar.get())

        // The robot must be still while the IMU calibrates.
        otos.calibrateImu()
        otos.resetTracking()

        update()
    }

    /**
     * Sets where the robot is.
     * @param pose the robot's pose in Pedro Pathing's coordinates
     */
    override fun setPose(pose: Pose) {
        otos.setPosition(SparkFunOTOS.Pose2D(pose.x(), pose.y(), pose.heading() + HEADING_OFFSET))

        motionState = motionState.withPose(pose)
    }

    /** Reads position and velocity from the sensor, in one I2C transaction. Call it once per loop. */
    override fun update() {
        val readStartNs: Long = System.nanoTime()
        otos.getPosVelAcc(position, velocity, acceleration)
        lastReadMs = (System.nanoTime() - readStartNs) / 1e6

        motionState = MotionState.ofVelocity(
            Pose(position.x, position.y, position.h - HEADING_OFFSET),
            Velocity(velocity.x, velocity.y, velocity.h)
        )
    }

    /**
     * @return the robot's last read pose and velocity
     */
    override fun state(): MotionState {
        return motionState
    }

    /** Makes the sensor forget everything it has tracked. */
    override fun reset() {
        otos.resetTracking()
    }

    companion object {
        /** Pedro Pathing's heading is a quarter turn away from the OTOS' heading. */
        private const val HEADING_OFFSET: Double = Math.PI / 2

        /** How long the last read of the sensor took. Shown in the telemetry to find out where the loop time goes. */
        @JvmStatic
        var lastReadMs: Double = 0.0
            private set

        /**
         * Whether the sensor answered when the OpMode was initialized. A sensor that does not answer makes every
         * read return zeros, which looks like a robot that never moves and never turns: the heading stays fixed.
         */
        @JvmStatic
        var isSensorConnected: Boolean = false
            private set
    }
}
