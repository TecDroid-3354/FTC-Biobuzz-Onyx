package org.firstinspires.ftc.teamcode.opModes.autonomous;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.teamcode.subsystems.Feeder.Feeder;
import org.firstinspires.ftc.teamcode.subsystems.Indexer.Indexer;
import org.firstinspires.ftc.teamcode.subsystems.Shooter.Shooter;

@Autonomous(name = "Shooting auto")
public class JustShoot extends LinearOpMode {

    private Shooter shooter;
    private Feeder feeder;
    private Indexer indexer;

    @Override
    public void runOpMode() {
        // =====================================================
        // 1. HARDWARE MAP
        // =====================================================

        shooter = hardwareMap.get(Shooter.class, "shooter");
        feeder = hardwareMap.get(Feeder.class, "feeder");
        indexer = hardwareMap.get(Indexer.class, "indexer");

        // =====================================================
        // 2. DIRECCIONES
        // =====================================================



        // =====================================================
        // 3. ZERO BEHEAVIOR
        // =====================================================



        // =====================================================
        // 4. ESPERAMOS START
        // =====================================================

        waitForStart();


        // =====================================================
        // 5. LOOP PRINCIPAL
        // =====================================================

        while (opModeIsActive()) {

            shooter.shootCMD();

            sleep(4000);

            feeder.feedCMD();
            indexer.enableIndexerCMD();

            sleep(7000);

            shooter.stopShooterCMD();
            feeder.stopFeedingCMD();
            indexer.disableIndexerCMD();

            sleep(30000);
        }
    }
}