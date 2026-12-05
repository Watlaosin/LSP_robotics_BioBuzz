package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.config.RobotConfig;
import org.firstinspires.ftc.teamcode.hardware.RobotHardware;
import org.firstinspires.ftc.teamcode.subsystems.shooter.Shooter;

@TeleOp(name = "Shooter PF Tuner", group = "Testing")
public class ShooterOpmodeTuner extends OpMode {

    private RobotHardware robot;
    private Shooter shooter;

    // RPM references
    private double highRPM = 2500.0;
    private double lowRPM = 1800.0;
    private double targetRPM = highRPM;

    // Proposed coefficients
    private double P = 0.0;
    private double F = 0.0;

    private boolean tuningP = true;

    // Step sizes
    private final double[] stepSizes = {
            0.00001,
            0.00010,
            0.00100,
            0.01000,
            0.10000,
            1.00000
    };

    private int stepIndex = 3;

    // Previous button states
    private boolean lastLeft;
    private boolean lastRight;
    private boolean lastX;
    private boolean lastY;

    @Override
    public void init() {

        RobotConfig config =
                new RobotConfig(hardwareMap.appContext);

        robot = new RobotHardware(hardwareMap, config);

        shooter = new Shooter(robot);
        shooter.stop();

        telemetry.addLine("Initialized");
        telemetry.update();
    }

    @Override
    public void loop() {

        updateTuning();

        // Select RPM reference
        if (gamepad1.left_bumper) {
            targetRPM = lowRPM;
        }

        if (gamepad1.right_bumper) {
            targetRPM = highRPM;
        }


        shooter.setPF(P, F);
        shooter.setRPM(targetRPM);

        double currentRPM = shooter.getRPM();

        // -------- RPM Telemetry --------

        telemetry.addLine("------ VELOCITY ------");

        telemetry.addData("RPM Reference", "%.2f", targetRPM);
        telemetry.addData("Actual RPM", "%.2f", currentRPM);

        // -------- PF Telemetry --------

        telemetry.addLine("------ PF TUNING ------");

        telemetry.addData(
                "Selected Gain",
                tuningP ? "P" : "F"
        );

        telemetry.addData("P", "%.5f", P);
        telemetry.addData("F", "%.5f", F);

        telemetry.addData(
                "Step Size",
                "%.5f",
                stepSizes[stepIndex]
        );

        telemetry.addLine("Motor output disabled");

        telemetry.update();
    }

    private void updateTuning() {

        // Select gain
        if (gamepad1.a) {
            tuningP = true;
        }

        if (gamepad1.b) {
            tuningP = false;
        }

        // Decrease step size
        if (gamepad1.x && !lastX) {
            stepIndex = Math.max(0, stepIndex - 1);
        }

        // Increase step size
        if (gamepad1.y && !lastY) {
            stepIndex = Math.min(
                    stepSizes.length - 1,
                    stepIndex + 1
            );
        }

        double step = stepSizes[stepIndex];

        // Increase selected gain
        if (gamepad1.dpad_right && !lastRight) {
            if (tuningP) {
                P += step;
            } else {
                F += step;
            }
        }

        // Decrease selected gain
        if (gamepad1.dpad_left && !lastLeft) {
            if (tuningP) {
                P = Math.max(0, P - step);
            } else {
                F = Math.max(0, F - step);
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
        shooter.stop();
    }
}