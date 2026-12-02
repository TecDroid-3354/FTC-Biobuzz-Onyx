package org.firstinspires.ftc.teamcode.opModes.autonomous;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;

@Autonomous(name = "Movement auto")
public class JustMove extends LinearOpMode {
    // DRIVE TRAIN
    private DcMotor leftBack;
    private DcMotor leftFront;
    private DcMotor rightBack;
    private DcMotor rightFront;

    @Override
    public void runOpMode() {
        // =====================================================
        // 1. HARDWARE MAP
        // =====================================================

        leftBack = hardwareMap.get(DcMotor.class, "backLeft");
        leftFront = hardwareMap.get(DcMotor.class, "frontLeft");
        rightBack = hardwareMap.get(DcMotor.class, "backRight");
        rightFront = hardwareMap.get(DcMotor.class, "frontRight");


        // =====================================================
        // 2. DIRECCIONES
        // =====================================================

        leftFront.setDirection(DcMotor.Direction.FORWARD);
        leftBack.setDirection(DcMotor.Direction.FORWARD);

        rightFront.setDirection(DcMotor.Direction.REVERSE);
        rightBack.setDirection(DcMotor.Direction.REVERSE);


        // =====================================================
        // 3. FRENO
        // =====================================================

        leftFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        rightFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);



        // =====================================================
        // 4. ESPERAMOS START
        // =====================================================

        waitForStart();


        // =====================================================
        // 5. LOOP PRINCIPAL
        // =====================================================

        while (opModeIsActive()) {

            leftBack.setPower(0.45);
            leftFront.setPower(0.45);
            rightBack.setPower(0.45);
            rightFront.setPower(0.45);

            sleep(4000);

            leftBack.setPower(-0.20);
            leftFront.setPower(0.20);
            rightBack.setPower(0.20);
            rightFront.setPower(-0.20);

            sleep(1000);

            leftBack.setPower(0.0);
            leftFront.setPower(0.0);
            rightBack.setPower(0.0);
            rightFront.setPower(0.0);

            sleep(30000);
        }
    }
}