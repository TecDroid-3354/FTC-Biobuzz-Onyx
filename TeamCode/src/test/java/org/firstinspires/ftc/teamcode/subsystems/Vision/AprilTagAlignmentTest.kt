package org.firstinspires.ftc.teamcode.subsystems.Vision

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Behaviour of the AprilTag alignment, checked without a robot or a camera.
 * The gains used here are local to the tests so that tuning the real ones never breaks them.
 */
class AprilTagAlignmentTest {

    private val redTagIds: Set<Int> = setOf(30, 31, 32, 33)

    /** 0.02 of turn power per degree of offset. */
    private val kP: Double = 0.02

    private val minPower: Double = 0.05

    private val maxPower: Double = 0.5

    private val toleranceDegrees: Double = 1.0

    private val tolerance: Double = 1e-9

    private fun calculateTurnPower(offsetDegrees: Double): Double {
        return AprilTagAlignment.calculateTurnPower(offsetDegrees, kP, minPower, maxPower, toleranceDegrees)
    }

    @Test
    fun thereIsNoTargetWhenNoTagIsSeen() {
        assertNull(AprilTagAlignment.calculateTargetOffsetDegrees(emptyList(), redTagIds))
    }

    /** The robot must never aim at the other alliance's hive. */
    @Test
    fun tagsOfTheOtherAllianceAreIgnored() {
        val sightings: List<TagSighting> = listOf(TagSighting(40, 5.0), TagSighting(41, 7.0))

        assertNull(AprilTagAlignment.calculateTargetOffsetDegrees(sightings, redTagIds))
    }

    @Test
    fun targetIsTheMiddleOfTheAllianceTagsThatAreSeen() {
        val sightings: List<TagSighting> = listOf(
            TagSighting(30, 2.0),
            TagSighting(31, 6.0),
            TagSighting(40, -20.0)
        )

        assertEquals(4.0, AprilTagAlignment.calculateTargetOffsetDegrees(sightings, redTagIds)!!, tolerance)
    }

    @Test
    fun robotDoesNotTurnWhenItIsAlreadyAligned() {
        assertEquals(0.0, calculateTurnPower(0.5), tolerance)
        assertEquals(0.0, calculateTurnPower(-0.5), tolerance)
    }

    /** A target to the right of the camera needs a turn to the right, which is a positive turn power. */
    @Test
    fun robotTurnsTowardsTheTarget() {
        assertEquals(0.25, calculateTurnPower(10.0), tolerance)
        assertEquals(-0.25, calculateTurnPower(-10.0), tolerance)
    }

    @Test
    fun turnPowerIsCapped() {
        assertEquals(0.5, calculateTurnPower(60.0), tolerance)
        assertEquals(-0.5, calculateTurnPower(-60.0), tolerance)
    }
}
