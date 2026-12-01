package org.firstinspires.ftc.teamcode.opModes.teleoperated
//import org.firstinspires.ftc.teamcode.subsystems.Hood.Hood
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.hardware.HardwareMap
import com.seattlesolvers.solverslib.gamepad.GamepadEx
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.Robot
import org.firstinspires.ftc.teamcode.TeleOpMode
import org.firstinspires.ftc.teamcode.subsystems.Shooter.Shooter
import org.firstinspires.ftc.teamcode.utils.Alliance
import org.firstinspires.ftc.teamcode.utils.extensions.dpadLeft
import org.firstinspires.ftc.teamcode.utils.extensions.dpadRight
import org.firstinspires.ftc.teamcode.utils.extensions.onFalse
import org.firstinspires.ftc.teamcode.utils.extensions.onTrue

@TeleOp(group = "TeleOp", name = "TeleOp - Red")
class TestTeleOp(hardwareMap: HardwareMap): TeleOpMode(Alliance.RED) {

    private lateinit var shooter: Shooter
//    private lateinit var hood: Hood

    override fun initialize() {
        super.reset()
        controller = GamepadEx(gamepad1)
        robot = Robot(alliance, hardwareMap, controller, telemetry)

//        hood = Hood(hardwareMap)
        shooter = Shooter(hardwareMap)

        robot.initTeleOp()
    }


    override fun initialize_loop() {
        robot.initLoop()
    }

    override fun end() {
        robot.onEnd()
    }

}