package org.firstinspires.ftc.teamcode.subsystems.Vision

import com.bylazar.telemetry.TelemetryManager
import com.qualcomm.hardware.limelightvision.LLResult
import com.qualcomm.hardware.limelightvision.Limelight3A
import com.qualcomm.robotcore.hardware.HardwareMap
import com.seattlesolvers.solverslib.command.SubsystemBase
import org.firstinspires.ftc.teamcode.utils.Alliance
import kotlin.math.abs

/**
 * The Limelight 3A, used to find the AprilTags of our alliance's hive and tell the chassis how to turn to face
 * them. The math is in [AprilTagAlignment]; this class only reads the camera.
 * Reading the camera does not slow the loop down: the SDK asks the camera in the background and
 * [periodic] only takes the last answer.
 * @param hardwareMap the OpMode's hardware map
 * @param alliance decides which tags are the target
 */
class Limelight(hardwareMap: HardwareMap, alliance: Alliance): SubsystemBase() {

    /** null when there is no camera with that name in the robot configuration: the robot still runs without it. */
    private val limelight: Limelight3A? =
        hardwareMap.tryGet(Limelight3A::class.java, LimelightConstants.Identification.LIMELIGHT_ID)

    private val targetTagIds: Set<Int> = when (alliance) {
        Alliance.RED, Alliance.INVERTED_RED     -> LimelightConstants.Tags.RED_HIVE_TAG_IDS
        Alliance.BLUE, Alliance.INVERTED_BLUE   -> LimelightConstants.Tags.BLUE_HIVE_TAG_IDS
    }

    /** Where the target is in the last picture, in degrees (positive: to the right). null: no target in sight. */
    private var targetOffsetDegrees: Double? = null

    /** How many tags, of any alliance, the camera saw in the last picture. Kept only to be displayed. */
    private var seenTagCount: Int = 0

    init {
        limelight?.setPollRateHz(LimelightConstants.Configuration.POLL_RATE_HZ)
        limelight?.pipelineSwitch(LimelightConstants.Configuration.APRIL_TAG_PIPELINE)
        limelight?.start()
    }

    /** Runs in every loop: takes the camera's last result and finds the target in it. */
    override fun periodic() {
        val sightings: List<TagSighting> = readTagSightings()

        seenTagCount = sightings.size
        targetOffsetDegrees = AprilTagAlignment.calculateTargetOffsetDegrees(sightings, targetTagIds)
    }

    /**
     * @return every tag in the camera's last result, or an empty list when there is no camera, the result
     * is not valid or it is too old
     */
    private fun readTagSightings(): List<TagSighting> {
        val result: LLResult = limelight?.latestResult ?: return emptyList()

        if (!result.isValid) return emptyList()
        if (result.staleness > LimelightConstants.Configuration.STALENESS_THRESHOLD_MS) return emptyList()

        return result.fiducialResults.map { fiducial ->
            TagSighting(fiducial.fiducialId, fiducial.targetXDegrees)
        }
    }

    /**
     * @return whether the camera sees at least one tag of our alliance's hive
     */
    fun isTargetVisible(): Boolean {
        return targetOffsetDegrees != null
    }

    /**
     * @return whether the robot is facing the target. Always false when the target is not in sight.
     */
    fun isAlignedWithTarget(): Boolean {
        val offsetDegrees: Double = targetOffsetDegrees ?: return false

        return abs(offsetDegrees) <= LimelightConstants.Tunables.ALIGN_TOLERANCE_DEGREES
    }

    /**
     * @return the turn power that makes the robot face the target, with the same meaning as the turn stick
     * (positive turns the robot to the right), or null when the target is not in sight
     */
    fun getAlignTurnPower(): Double? {
        val offsetDegrees: Double = targetOffsetDegrees ?: return null

        val turnPower: Double = AprilTagAlignment.calculateTurnPower(
            offsetDegrees,
            LimelightConstants.Tunables.ALIGN_KP,
            LimelightConstants.Tunables.ALIGN_MIN_POWER,
            LimelightConstants.Tunables.ALIGN_MAX_POWER,
            LimelightConstants.Tunables.ALIGN_TOLERANCE_DEGREES
        )

        return if (LimelightConstants.Configuration.IS_ALIGN_TURN_INVERTED) -turnPower else turnPower
    }

    /**
     * Displays what the camera sees. "Limelight Found" false means the robot configuration has no device
     * named [LimelightConstants.Identification.LIMELIGHT_ID].
     * @param telemetry the Panels telemetry to write to
     */
    fun log(telemetry: TelemetryManager) {
        telemetry.addLine("Limelight")
        telemetry.addData("Limelight Found", limelight != null)
        telemetry.addData("Limelight Tags Seen", seenTagCount)
        telemetry.addData("Limelight Target Visible", isTargetVisible())
        telemetry.addData("Limelight Target Offset deg", targetOffsetDegrees ?: 0.0)
        telemetry.addData("Limelight Aligned", isAlignedWithTarget())
    }
}
