/*package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.limelightvision.LLResult;

import org.firstinspires.ftc.teamcode.config.RobotConfig;
import org.firstinspires.ftc.teamcode.hardware.RobotHardware;
import org.firstinspires.ftc.teamcode.subsystems.shooter.Turret;

@TeleOp(name = "Turret PD Test", group = "Testing")
public class TurretOpmodeTest extends OpMode {

    private RobotHardware robot;
    private Turret turret;
    private Limelight3A limelight;

    private boolean tuningKP = true;

    private final double[] stepSizes = {
            0.00001,
            0.00010,
            0.00100,
            0.01000,
            0.10000
    };

    private int stepIndex = 0;

    private boolean lastLeft;
    private boolean lastRight;
    private boolean lastX;
    private boolean lastY;

    @Override
    public void init() {

        // Robot hardware
        RobotConfig config =
                new RobotConfig(hardwareMap.appContext);

        robot = new RobotHardware(hardwareMap, config);

        // Turret subsystem
        turret = new Turret(robot);
        turret.stop();

        // Limelight
        limelight = hardwareMap.get(
                Limelight3A.class, "limelight"
        );

        limelight.setPollRateHz(50);
        limelight.pipelineSwitch(0);

        telemetry.addLine("Initialized");
        telemetry.update();
    }

    @Override
    public void start() {

        limelight.start();
        turret.resetTimer();
    }

    @Override
    public void loop() {

        updateTuning();

        LLResult result = limelight.getLatestResult();

        boolean valid =
                result != null && result.isValid();

        if (valid) {
            turret.update(result);// <-- replace with your Turret update/power method
        } else {
            turret.stop(); // keeps turret from spinning wildly when target is lost
        }

        // Vision telemetry
        telemetry.addData("Target Valid", valid);

        if (valid) {
            telemetry.addData("TX", "%.5f", result.getTx());
            telemetry.addData("TY", "%.5f", result.getTy());
        }

        // PD telemetry
        telemetry.addLine("------ PD TUNING ------");

        telemetry.addData(
                "Selected", tuningKP ? "kP" : "kD"
        );

        telemetry.addData("kP", "%.5f", turret.getKP());
        telemetry.addData("kD", "%.5f", turret.getKD());

        telemetry.addData(
                "Step Size", "%.5f", stepSizes[stepIndex]
        );

        telemetry.update();
    }

    private void updateTuning() {

        // Select gain
        if (gamepad1.a) {
            tuningKP = true;
        }

        if (gamepad1.b) {
            tuningKP = false;
        }

        // Change step size
        if (gamepad1.x && !lastX) {
            stepIndex = Math.max(0, stepIndex - 1);
        }

        if (gamepad1.y && !lastY) {
            stepIndex = Math.min(
                    stepSizes.length - 1,
                    stepIndex + 1
            );
        }

        double step = stepSizes[stepIndex];

        // Increase selected gain
        if (gamepad1.dpad_right && !lastRight) {

            if (tuningKP) {
                turret.setKP(turret.getKP() + step);
            } else {
                turret.setKD(turret.getKD() + step);
            }
        }

        // Decrease selected gain
        if (gamepad1.dpad_left && !lastLeft) {

            if (tuningKP) {
                turret.setKP(turret.getKP() - step);
            } else {
                turret.setKD(turret.getKD() - step);
            }
        }

        // Save button states
        lastLeft = gamepad1.dpad_left;
        lastRight = gamepad1.dpad_right;
        lastX = gamepad1.x;
        lastY = gamepad1.y;
    }

    @Override
    public void stop() {

        turret.stop();
        limelight.stop();
    }
}*/