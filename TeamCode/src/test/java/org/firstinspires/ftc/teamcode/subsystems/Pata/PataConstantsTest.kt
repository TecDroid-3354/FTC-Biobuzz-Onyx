package org.firstinspires.ftc.teamcode.subsystems.Pata

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Keeps the pata's limits and presets consistent with its mechanism, so that a future edit of one number
 * cannot push the pata into the floor or ask the servo for more travel than it has.
 */
class PataConstantsTest {

    private val limits = PataConstants.PhysicalLimits.PATA_ANGLE_LIMITS

    @Test
    fun highestAllowedAngleStopsBeforeTheFloor() {
        assertTrue(limits.endInclusive.degrees < PataConstants.PhysicalLimits.FLOOR_CONTACT_ANGLE.degrees)
    }

    @Test
    fun raisedPresetIsInsideTheLimits() {
        val raised: Double = PataConstants.Presets.RAISED_ANGLE.degrees

        assertTrue(raised >= limits.start.degrees && raised <= limits.endInclusive.degrees)
    }

    @Test
    fun loweredPresetIsInsideTheLimits() {
        val lowered: Double = PataConstants.Presets.LOWERED_ANGLE.degrees

        assertTrue(lowered >= limits.start.degrees && lowered <= limits.endInclusive.degrees)
    }

    @Test
    fun wholeTravelFitsInsideTheServoRange() {
        assertTrue(limits.endInclusive.degrees <= PataConstants.PhysicalLimits.SERVO_TOTAL_RANGE.degrees)
    }
}
