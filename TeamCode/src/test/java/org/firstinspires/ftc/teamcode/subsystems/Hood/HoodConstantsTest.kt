package org.firstinspires.ftc.teamcode.subsystems.Hood

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Keeps the hood's limits consistent with its mechanism, so that a future edit of one number
 * cannot take the pinion off the sector's teeth or ask the servo for more travel than it has.
 */
class HoodConstantsTest {

    @Test
    fun gearRatioIsSectorTeethOverPinionTeeth() {
        assertEquals(190.0 / 30.0, HoodConstants.Mechanical.GEAR_RATIO, 1e-9)
    }

    @Test
    fun lowestAngleIsNotBelowTheHardStop() {
        assertTrue(
            HoodConstants.PhysicalLimits.MIN_ANGLE.degrees >= HoodConstants.PhysicalLimits.HARD_STOP_ANGLE.degrees
        )
    }

    @Test
    fun highestAngleLeavesAtLeastOneToothBeforeTheEndOfTheSector() {
        val toothPitchDegrees: Double = 360.0 / HoodConstants.Mechanical.SECTOR_TEETH

        assertTrue(
            HoodConstants.PhysicalLimits.MAX_ANGLE.degrees <=
                HoodConstants.PhysicalLimits.END_OF_TEETH_ANGLE.degrees - toothPitchDegrees
        )
    }

    @Test
    fun fullHoodTravelFitsInsideTheServoRange() {
        val hoodTravelDegrees: Double =
            HoodConstants.PhysicalLimits.MAX_ANGLE.degrees - HoodConstants.PhysicalLimits.MIN_ANGLE.degrees

        assertTrue(
            hoodTravelDegrees * HoodConstants.Mechanical.GEAR_RATIO <=
                HoodConstants.PhysicalLimits.SERVO_TOTAL_RANGE.degrees
        )
    }
}
