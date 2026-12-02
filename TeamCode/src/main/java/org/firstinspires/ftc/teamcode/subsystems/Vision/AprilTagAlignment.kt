package org.firstinspires.ftc.teamcode.subsystems.Vision

import kotlin.math.abs
import kotlin.math.sign

/**
 * One AprilTag as the camera sees it.
 * @param id the tag's number
 * @param horizontalOffsetDegrees how far the tag is from the middle of the image. Positive: to the right.
 */
data class TagSighting(val id: Int, val horizontalOffsetDegrees: Double)

/**
 * The math of aligning the robot with AprilTags. It has no hardware in it, so it is tested without a robot.
 */
object AprilTagAlignment {

    /**
     * Finds where the target is: the middle of every tag of our alliance that the camera sees.
     * @param sightings every tag the camera sees right now
     * @param targetTagIds the tags the robot is allowed to aim at
     * @return how far the target is from the middle of the image, in degrees (positive: to the right),
     * or null when none of the target tags is seen
     */
    fun calculateTargetOffsetDegrees(sightings: List<TagSighting>, targetTagIds: Set<Int>): Double? {
        val targetSightings: List<TagSighting> = sightings.filter { sighting -> sighting.id in targetTagIds }

        if (targetSightings.isEmpty()) return null

        return targetSightings.sumOf { sighting -> sighting.horizontalOffsetDegrees } / targetSightings.size
    }

    /**
     * Turns the target's offset into a turn power: a proportional controller with a minimum power, so that the
     * chassis does not get stuck by friction when the offset is small.
     * @param offsetDegrees how far the target is from the middle of the image. Positive: to the right
     * @param kP turn power per degree of offset
     * @param minPower power added to every correction, enough to make the chassis start turning
     * @param maxPower largest turn power allowed
     * @param toleranceDegrees offset below which the robot is considered aligned and does not turn
     * @return the turn power, with the same meaning as the turn stick: positive turns the robot to the right
     */
    fun calculateTurnPower(
        offsetDegrees: Double,
        kP: Double,
        minPower: Double,
        maxPower: Double,
        toleranceDegrees: Double
    ): Double {
        if (abs(offsetDegrees) <= toleranceDegrees) return 0.0

        val power: Double = (minPower + kP * abs(offsetDegrees)).coerceAtMost(maxPower)

        return power * sign(offsetDegrees)
    }
}
