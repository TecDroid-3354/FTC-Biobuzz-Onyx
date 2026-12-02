package org.firstinspires.ftc.teamcode.autonomous.paths

import com.pedropathing.api.PoseFactory
import com.pedropathing.api.Paths
import com.pedropathing.math.Pose
import com.pedropathing.paths.Path
import org.firstinspires.ftc.teamcode.utils.Alliance
import org.firstinspires.ftc.teamcode.utils.autonomous.AlliancePoseFactory

/**
 * Paths of the "Two Tip" autonomous. Written for RED; BLUE gets the same paths turned to its side.
 *
 * The heading is where the SHOOTER points: the shooter is the front for Pedro Pathing and the intake is the back.
 * That is why the robot collects the pollen with a heading of 180 while it moves towards +x.
 *
 * Route: start against the wall in front of the hive -> around the hive -> the alliance's line of pollen ->
 * against the opposite wall, facing the hive again.
 */
class TwoTipPaths(alliance: Alliance) {

    private val poseFactory: PoseFactory = AlliancePoseFactory.create(alliance)

    /** Against the wall in front of the hive, shooter pointing at the hive. The preloads are shot from here. */
    val start: Pose = poseFactory.of(62.0, 133.0, -90.0)

    /** Beside the hive's frame, far enough from it to go around. */
    private val besideHive: Pose = poseFactory.of(24.0, 75.0, 180.0)
    private val besideHiveControl: Pose = poseFactory.of(24.0, 128.0, 0.0)

    /** Where the line of pollen begins, intake pointing along the line. */
    private val pollenLineStart: Pose = poseFactory.of(15.0, 9.0, 180.0)

    /** Where the line of pollen ends, after the 4 pollens. */
    private val pollenLineEnd: Pose = poseFactory.of(58.0, 9.0, 180.0)

    /** Against the opposite wall, shooter pointing at the other side of the hive. The second tip is shot from here. */
    private val secondShot: Pose = poseFactory.of(62.0, 9.0, 90.0)

    /** Leaves the starting wall and goes around the hive while turning the intake towards the pollen. */
    fun toBesideHive(): Path = Paths.curve(start, besideHiveControl, besideHive).linear(start, besideHive)

    /** Goes down to the beginning of the line of pollen. */
    fun toPollenLine(): Path = Paths.line(besideHive, pollenLineStart).constant(pollenLineStart)

    /** Drives over the 4 pollens with the intake leading. Follow it slowly. */
    fun alongPollenLine(): Path = Paths.line(pollenLineStart, pollenLineEnd).constant(pollenLineEnd)

    /** Turns the shooter towards the hive from the other side. */
    fun toSecondShot(): Path = Paths.line(pollenLineEnd, secondShot).linear(pollenLineEnd, secondShot)
}
