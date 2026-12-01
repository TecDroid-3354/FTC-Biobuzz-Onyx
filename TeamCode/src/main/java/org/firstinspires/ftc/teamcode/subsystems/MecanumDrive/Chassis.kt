package org.firstinspires.ftc.teamcode
import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorSimple
import com.qualcomm.robotcore.hardware.HardwareMap
import kotlin.math.abs

class Chassis(hardwareMap: HardwareMap) {

    private val fl = hardwareMap.get(DcMotor::class.java, "frontLeft")
    private val fr = hardwareMap.get(DcMotor::class.java, "frontRight")
    private val bl = hardwareMap.get(DcMotor::class.java, "backLeft")
    private val br = hardwareMap.get(DcMotor::class.java, "backRight")

    init {
        fl.direction = DcMotorSimple.Direction.REVERSE
        bl.direction = DcMotorSimple.Direction.REVERSE
    }

    fun drive(y: Double, x: Double, rx: Double) {

        val max = maxOf(abs(y) + abs(x) + abs(rx), 1.0)

        fl.power = (y + x + rx) / max
        fr.power = (y - x - rx) / max
        bl.power = (y - x + rx) / max
        br.power = (y + x - rx) / max
    }
}