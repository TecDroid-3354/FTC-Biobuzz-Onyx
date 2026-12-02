package org.firstinspires.ftc.teamcode.autonomous.paths

import com.pedropathing.api.PoseFactory
import com.pedropathing.api.Paths
import com.pedropathing.math.Pose
import com.pedropathing.paths.Path
import org.firstinspires.ftc.teamcode.utils.Alliance
import org.firstinspires.ftc.teamcode.utils.autonomous.AlliancePoseFactory

/**
 * Paths of the "Preload + Park" autonomous. Written for RED; BLUE gets the same paths turned to its side.
 *
 * The heading is where the SHOOTER points: the shooter is the front for Pedro Pathing and the intake is the back.
 *
 * Route: start against the wall on the other side of the hive -> park.
 */
class PreloadParkPaths(alliance: Alliance) {

    private val poseFactory: PoseFactory = AlliancePoseFactory.create(alliance)

    /** Against the wall on the other side of the hive, shooter pointing at the hive. The preloads are shot from here. */
    val start: Pose = poseFactory.of(56.0, 9.0, 90.0)

    /** The alliance's parking zone. */
    private val park: Pose = poseFactory.of(16.0, 100.0, 0.0)
    private val parkControl: Pose = poseFactory.of(16.0, 20.0, 0.0)

    /** Goes around the hive's frame to the parking zone. */
    fun toPark(): Path = Paths.curve(start, parkControl, park).linear(start, park)
}
