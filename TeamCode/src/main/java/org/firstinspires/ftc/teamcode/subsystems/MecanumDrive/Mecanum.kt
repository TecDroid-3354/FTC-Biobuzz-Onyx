package org.firstinspires.ftc.teamcode.subsystems.mecanum

import com.bylazar.telemetry.TelemetryManager
import com.pedropathing.follower.Follower
import com.pedropathing.follower.ManualDrive
import com.pedropathing.math.Pose
import com.pedropathing.paths.Path
import com.seattlesolvers.solverslib.command.Command
import com.seattlesolvers.solverslib.command.InstantCommand
import com.seattlesolvers.solverslib.command.RunCommand
import com.seattlesolvers.solverslib.command.StartEndCommand
import com.seattlesolvers.solverslib.command.SubsystemBase
import com.seattlesolvers.solverslib.gamepad.GamepadEx
import com.seattlesolvers.solverslib.geometry.Pose2d
import com.seattlesolvers.solverslib.geometry.Rotation2d
import com.seattlesolvers.solverslib.geometry.Translation2d
import com.seattlesolvers.solverslib.geometry.Vector2d
import com.seattlesolvers.solverslib.kinematics.wpilibkinematics.ChassisSpeeds
import com.seattlesolvers.solverslib.pedroCommand.FollowPathCommand
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D
import org.firstinspires.ftc.teamcode.utils.Alliance
import org.firstinspires.ftc.teamcode.utils.autonomous.FastOtosLocalizer
import org.firstinspires.ftc.teamcode.utils.extensions.toPose2d
import org.firstinspires.ftc.teamcode.utils.units.Angle
import org.firstinspires.ftc.teamcode.utils.units.Distance
import org.firstinspires.ftc.teamcode.utils.units.LinearVelocity
import java.util.Optional
import kotlin.math.atan2

class Mecanum(
    private val follower: Follower,
    private val controller: GamepadEx,
    private val alliance: Alliance,
    /**
     * Gives the turn power that makes the robot face its target (same meaning as the turn stick: positive turns
     * to the right), or null when there is no target in sight. Used while [alignToTargetCMD] runs.
     */
    private val alignTurnPowerSupplier: () -> Double?
): SubsystemBase() {

    /** True while the driver's sticks are in charge of the chassis, see [driveFollowingDriverInput]. */
    private var isDriverControlled: Boolean = false

    /** True while the turn belongs to the alignment instead of the turn stick, see [alignToTargetCMD]. */
    private var isAligningToTarget: Boolean = false

    /**
     * Runs in every loop. The follower only sends powers to the wheels inside its update, so the sticks are read
     * right before it: reading them afterwards (in a command) made every stick movement wait one whole loop.
     */
    override fun periodic() {
        if (isDriverControlled) setDriverInput()

        val updateStartNs: Long = System.nanoTime()
        follower.update()
        lastFollowerUpdateMs = (System.nanoTime() - updateStartNs) / 1e6
    }

    /**
     * How long the last [Follower] update took: reading the OTOS and writing the four wheel motors.
     * Shown in the telemetry to find out where the loop time goes.
     */
    var lastFollowerUpdateMs: Double = 0.0
        private set

    /**
     * Reads the [controller]'s sticks and hands them to the [Follower] as a field oriented drive: pushing the
     * left stick forward always moves the robot away from the driver, no matter where the robot is facing.
     * The axis get multiplied by each [MecanumConstants.Control] multiplier and its respective alliance multiplier.
     */
    private fun setDriverInput() {
        // Flipping forward and sideways together turns the driver's reference by half a turn,
        // which makes the other end of the robot (the intake) the front. Turning is not affected.
        val frontMultiplier: Double = if (MecanumConstants.Control.IS_FRONT_REVERSED) -1.0 else 1.0

        val fieldCentricDrive = ManualDrive.fieldCentric(
            -controller.leftY * MecanumConstants.Control.FORWARD_VELOCITY_MULTIPLIER * alliance.multiplier * frontMultiplier,
            controller.leftX * MecanumConstants.Control.LATERAL_VELOCITY_MULTIPLIER * alliance.multiplier * frontMultiplier,
            getTurnInput() * MecanumConstants.Control.TURN_VELOCITY_MULTIPLIER,
            getDriveHeading()
        )

        follower.manual(fieldCentricDrive)
    }

    /**
     * @return the turn the chassis follows: the turn stick, or the alignment's turn while [alignToTargetCMD]
     * runs. If the target is not in sight the turn stick stays in charge, so the driver can go look for it.
     */
    private fun getTurnInput(): Double {
        if (!isAligningToTarget) return controller.rightX

        return alignTurnPowerSupplier() ?: controller.rightX
    }

    /**
     * @return a [Command] which keeps the robot facing its target for as long as it runs. The driver still moves
     * the robot with the left stick. It does not require the chassis, so the driver's drive keeps running.
     */
    fun alignToTargetCMD(): Command {
        return StartEndCommand({ isAligningToTarget = true }, { isAligningToTarget = false })
    }

    /**
     * @return the heading the field oriented drive uses. Without the OTOS there is no real heading: its reads
     * come back as zeros, which used to turn every stick movement a quarter turn. In that case the heading is
     * fixed to [getDriverForwardHeading], and the chassis drives relative to the robot with the intake as front.
     */
    private fun getDriveHeading(): Double {
        if (!FastOtosLocalizer.isSensorConnected) return getDriverForwardHeading()

        return follower.pose().heading()
    }

    /**
     * @return the heading the robot has when its intake points away from the driver. The two alliances look at
     * the field from opposite sides, so their headings are half a turn apart.
     */
    private fun getDriverForwardHeading(): Double {
        return if (alliance.multiplier < 0.0) Math.PI else 0.0
    }

    /**
     * Displays what the field oriented drive depends on. The heading must go up when the robot turns left and
     * down when it turns right; if it never changes, the OTOS is not being read.
     * @param telemetry the Panels telemetry to write to
     */
    fun log(telemetry: TelemetryManager) {
        telemetry.addLine("Chassis")
        telemetry.addData("Chassis OTOS Connected", FastOtosLocalizer.isSensorConnected)
        telemetry.addData("Chassis Heading deg", Math.toDegrees(follower.pose().heading()))
        telemetry.addData("Chassis X in", follower.pose().x())
        telemetry.addData("Chassis Y in", follower.pose().y())
    }

    /**
     * @return a [Command] which gives the chassis to the driver's sticks for as long as it runs.
     * The sticks themselves are read in [periodic].
     */
    fun driveFollowingDriverInput(): Command {
        return StartEndCommand({ isDriverControlled = true }, { isDriverControlled = false }, this)
    }

    /**
     * Tells the chassis that the direction its front (the intake) is pointing at right now is "away from the
     * driver". Use it with the intake pointing away from the driver whenever the field orientation drifts.
     */
    fun resetFieldOrientation() {
        val pose: Pose = follower.pose()

        follower.setPose(Pose(pose.x(), pose.y(), getDriverForwardHeading()))
    }

    /**
     * @return a [Command] which runs [resetFieldOrientation]
     */
    fun resetFieldOrientationCMD(): Command {
        return InstantCommand({ resetFieldOrientation() })
    }

    /**
     * Gets the Follower's current position.
     * @return a [Pose2D] containing the robot's current position in the standard FTC Coordinates
     */
    fun getPose(): Pose2d {
        return follower.pose().toPose2d()
    }

    /**
     * Gets the [Follower]'s rotation component.
     * @return a [Rotation2d] as the robot's current heading in radians.
     */
    fun getRotation(): Rotation2d {
        return Rotation2d(getPose().heading)
    }

    /**
     * Gets the current [Follower]'s velocity as a [ChassisSpeeds].
     * This represents the velocity of the robot in the field.
     * @return the current in the field's frame
     */
    fun getFieldRelativeVelocity(): ChassisSpeeds {
        return ChassisSpeeds(follower.velocity().vx, follower.velocity().vy, follower.velocity().omega)
    }

    fun followPathCMD(path: Path, holdEnd: Boolean, maxPower: Double): Command {
        return FollowPathCommand(follower, path, holdEnd, maxPower)
            .addRequirements(this)
    }

    /**
     * Sets a new [Pose] to our robot's chassis.
     * @param pose a pose representing the new robot's [Pose].
     */
    fun setPose(pose: Pose) {
        follower.setPose(pose)
    }
}