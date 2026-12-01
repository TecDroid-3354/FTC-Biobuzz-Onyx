/*package org.firstinspires.ftc.teamcode.subsystems.Hood

import com.qualcomm.robotcore.hardware.HardwareMap
import com.seattlesolvers.solverslib.command.Command
import com.seattlesolvers.solverslib.command.InstantCommand
import com.seattlesolvers.solverslib.hardware.servos.ServoEx
import org.firstinspires.ftc.teamcode.utils.units.Angle


class Hood(hardwareMap: HardwareMap) {

    private val leftHoodServo: ServoEx

    // private val rightHoodServo: ServoEx
    var distance = 10.0

    init {
        leftHoodServo = ServoEx(hardwareMap, HoodConstants.Identification.leftHoodServoId)
        //rightHoodServo = ServoEx(hardwareMap, HoodConstants.Identification.rightHoodServoId)

        leftHoodServo.setInverted(HoodConstants.Configuration.isLeftHoodServoInverted)
        //rightHoodServo.setInverted(HoodConstants.Configuration.isRightHoodServoInverted)

    }
//    fun moveHoodToPosition(distance: Double){
//        leftHoodServo.set()
//        rightHoodServo.set()
//    }



    fun getHoodsAngle (): Angle {
        return Angle.fromDegrees(leftHoodServo.get())
    }

//    fun setManualPosition () {
//        leftHoodServo.set(HoodConstants.Tunables.manualPosition)
//        //rightHoodServo.set(HoodConstants.Tunables.manualPosition)
//    }


//    fun moveHoodToPositionCMD(distance: Double): Command {
//        return InstantCommand({moveHoodToPosition(distance)})
//    }
    fun moveHoodDownPosition() {
        leftHoodServo.set(10.0)
    }

    fun moveHoodDownPositionCMD(): Command{
        return InstantCommand({moveHoodDownPosition()})
    }

//    fun setManualPositionCMD(): Command {
//        return InstantCommand({setManualPosition()})
//    }
}
*/