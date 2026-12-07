package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.limelightvision.LLResult;

import org.firstinspires.ftc.teamcode.config.RobotConfig;
import org.firstinspires.ftc.teamcode.hardware.RobotHardware;
import org.firstinspires.ftc.teamcode.subsystems.shooter.Turret;

@TeleOp(name = "Turret PD & Angle Limit Test", group = "Testing")
public class TurretOpmodeTest extends OpMode {

    private RobotHardware robot;
    private Turret turret;
    private Limelight3A limelight;

    private enum TuneTarget {
        KP,
        KD,
        SPEED
    }

    private TuneTarget currentTuneTarget = TuneTarget.KP;

    private final double[] stepSizes = {
            0.00001,
            0.00010,
            0.00100,
            0.01000,
            0.10000,
            1.00000,
            10.00000
    };

    private int stepIndex = 2; // Default to 0.00100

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

        // Gamepad controls for manual override and re-zeroing
        if (gamepad2.x || gamepad1.back) {
            turret.resetAngle();
        }

        boolean overrideLimits = gamepad2.left_bumper || gamepad1.left_bumper;

        double manualPower = -gamepad2.right_stick_x;
        if (Math.abs(manualPower) > 0.05) {
            turret.setPower(manualPower, overrideLimits);
        } else {
            LLResult result = limelight.getLatestResult();
            boolean valid = result != null && result.isValid();

            if (valid) {
                turret.update(result);
            } else {
                turret.stop();
            }

            telemetry.addData("Target Valid", valid);
            if (valid) {
                telemetry.addData("TX", "%.5f", result.getTx());
                telemetry.addData("TY", "%.5f", result.getTy());
            }
        }

        // PD & Angle Limit Telemetry
        telemetry.addLine("------ PD & ANGLE LIMIT TUNING ------");

        telemetry.addData("Selected Gain/Param", currentTuneTarget.name());
        telemetry.addData("kP", "%.5f", turret.getKP());
        telemetry.addData("kD", "%.5f", turret.getKD());
        telemetry.addData("Speed (deg/s)", "%.1f", Turret.TURRET_SPEED_DEG_PER_SEC);
        telemetry.addData("Step Size", "%.5f", stepSizes[stepIndex]);

        telemetry.addLine("------ TURRET STATE ------");
        telemetry.addData("Estimated Angle", "%.1f°", turret.getEstimatedAngle());
        telemetry.addData("Last Applied Power", "%.2f", turret.getLastAppliedPower());
        telemetry.addData("Soft Stop Min (-90°)", turret.isAtMinLimit());
        telemetry.addData("Soft Stop Max (+90°)", turret.isAtMaxLimit());
        telemetry.addData("Continuous Run Time (s)", "%.2f", turret.getContinuousRunTimeSec());
        telemetry.addData("Timed Out Direction", turret.getTimedOutDirection());
        telemetry.addData("Manual Override Active", overrideLimits);

        telemetry.update();
    }

    private void updateTuning() {

        // Select parameter to tune
        if (gamepad1.a) {
            currentTuneTarget = TuneTarget.KP;
        }

        if (gamepad1.b) {
            currentTuneTarget = TuneTarget.KD;
        }

        if (gamepad1.dpad_up) {
            currentTuneTarget = TuneTarget.SPEED;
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

            if (currentTuneTarget == TuneTarget.KP) {
                turret.setKP(turret.getKP() + step);
            } else if (currentTuneTarget == TuneTarget.KD) {
                turret.setKD(turret.getKD() + step);
            } else if (currentTuneTarget == TuneTarget.SPEED) {
                Turret.TURRET_SPEED_DEG_PER_SEC += step;
            }
        }

        // Decrease selected gain
        if (gamepad1.dpad_left && !lastLeft) {

            if (currentTuneTarget == TuneTarget.KP) {
                turret.setKP(turret.getKP() - step);
            } else if (currentTuneTarget == TuneTarget.KD) {
                turret.setKD(turret.getKD() - step);
            } else if (currentTuneTarget == TuneTarget.SPEED) {
                Turret.TURRET_SPEED_DEG_PER_SEC = Math.max(0, Turret.TURRET_SPEED_DEG_PER_SEC - step);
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
}