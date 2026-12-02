package org.firstinspires.ftc.teamcode.autonomous.paths

import com.pedropathing.math.Pose
import org.firstinspires.ftc.teamcode.utils.Alliance
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.cos
import kotlin.math.sin

/**
 * Checks, without a robot, that the autonomous routines start where they should for each alliance.
 */
class AutonomousPathsTest {

    private val tolerance: Double = 1e-6

    /** Compares the headings by their direction, so that 270 degrees and -90 degrees count as the same. */
    private fun assertPose(x: Double, y: Double, headingDegrees: Double, pose: Pose) {
        assertEquals(x, pose.x(), tolerance)
        assertEquals(y, pose.y(), tolerance)
        assertEquals(cos(Math.toRadians(headingDegrees)), cos(pose.heading()), tolerance)
        assertEquals(sin(Math.toRadians(headingDegrees)), sin(pose.heading()), tolerance)
    }

    @Test
    fun redTwoTipStartsAgainstTheWallInFrontOfTheHive() {
        assertPose(62.0, 133.0, -90.0, TwoTipPaths(Alliance.RED).start)
    }

    /** Blue is red turned half a turn around the middle of the field (70.75, 70.75). */
    @Test
    fun blueTwoTipStartIsTheRedOneTurnedToTheBlueSide() {
        assertPose(79.5, 8.5, 90.0, TwoTipPaths(Alliance.BLUE).start)
    }

    @Test
    fun redPreloadParkStartsAgainstTheOppositeWall() {
        assertPose(56.0, 9.0, 90.0, PreloadParkPaths(Alliance.RED).start)
    }

    @Test
    fun bluePreloadParkStartIsTheRedOneTurnedToTheBlueSide() {
        assertPose(85.5, 132.5, -90.0, PreloadParkPaths(Alliance.BLUE).start)
    }

    /** Building every path must not fail for either alliance. */
    @Test
    fun everyPathCanBeBuiltForBothAlliances() {
        for (alliance in listOf(Alliance.RED, Alliance.BLUE)) {
            val twoTipPaths = TwoTipPaths(alliance)
            twoTipPaths.toBesideHive()
            twoTipPaths.toPollenLine()
            twoTipPaths.alongPollenLine()
            twoTipPaths.toSecondShot()

            PreloadParkPaths(alliance).toPark()
        }
    }
}
