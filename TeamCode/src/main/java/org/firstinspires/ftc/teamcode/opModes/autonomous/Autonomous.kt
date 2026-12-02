package org.firstinspires.ftc.teamcode.opModes.autonomous

import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import org.firstinspires.ftc.teamcode.autonomous.builder.PreloadParkBuilder
import org.firstinspires.ftc.teamcode.autonomous.builder.TwoTipBuilder
import org.firstinspires.ftc.teamcode.utils.Alliance

@Autonomous(group = "Autonomous", name = "Two Tip - Red", preselectTeleOp = "TeleOp - Red")
class TwoTipAutonomousRed: TwoTipBuilder(Alliance.RED)

@Autonomous(group = "Autonomous", name = "Two Tip - Blue", preselectTeleOp = "TeleOp - Blue")
class TwoTipAutonomousBlue: TwoTipBuilder(Alliance.BLUE)

@Autonomous(group = "Autonomous", name = "Preload + Park - Red", preselectTeleOp = "TeleOp - Red")
class PreloadParkAutonomousRed: PreloadParkBuilder(Alliance.RED)

@Autonomous(group = "Autonomous", name = "Preload + Park - Blue", preselectTeleOp = "TeleOp - Blue")
class PreloadParkAutonomousBlue: PreloadParkBuilder(Alliance.BLUE)
