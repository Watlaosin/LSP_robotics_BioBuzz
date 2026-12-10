package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.config.RobotConfig;
import org.firstinspires.ftc.teamcode.hardware.RobotHardware;
import org.firstinspires.ftc.teamcode.subsystems.drive.DriveInputProcessor;
import org.firstinspires.ftc.teamcode.subsystems.drive.MecanumDrive;
import org.firstinspires.ftc.teamcode.subsystems.feeder.Feeder;
import org.firstinspires.ftc.teamcode.subsystems.feeder.ShooterBoost;
import org.firstinspires.ftc.teamcode.subsystems.feeder.SnapServo;
import org.firstinspires.ftc.teamcode.subsystems.intake.Intake;
import org.firstinspires.ftc.teamcode.subsystems.shooter.Angle_adjuster;
import org.firstinspires.ftc.teamcode.subsystems.shooter.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.shooter.Turret;
import org.firstinspires.ftc.teamcode.subsystems.shooter.HiveTracker;
import org.firstinspires.ftc.teamcode.subsystems.shooter.ShotCalculator;
import org.firstinspires.ftc.teamcode.subsystems.intake.IntakeArm;

import java.util.Locale;

public abstract class MainTeleOp extends OpMode {

    protected abstract Turret.Alliance getAlliance();

    private RobotHardware robot;
    private MecanumDrive drive;

    private Shooter shooter;
    private Feeder feeder;

    private Intake intake;
    private Angle_adjuster angle_adjuster;
    private SnapServo snapServo;
    private ShooterBoost shooterBoost;
    private HiveTracker hiveTracker;
    private IntakeArm intakeArm;
    private double intakeArmAngle = 0.0;
    private double currentPos = 0;
    private boolean isSnapLooping = false;
    private boolean lastLeftBumper = false;
    private boolean lastRightBumper = false;
    private boolean lastDpadUp = false;
    private boolean lastDpadDown = false;
    private boolean lastDpadLeft = false;
    private boolean lastDpadRight = false;
    private double targetFeederRPM = 300.0;
    private double targetShooterRPM = 2700.0;
    private boolean lastY = false;
    private boolean lastA = false;
    private boolean isIntakeToggled = false;
    private boolean lastX = false;
    private boolean isXToggled = false;
    private boolean isSingleSnapActive = false;
    private ElapsedTime snapSingleTimer = new ElapsedTime();
    private ShotCalculator shotCalculator;

    // Gamepad 2 controls
    private boolean isTurretManualMode = true; //manual when start
    private boolean lastGamepad2RightBumper = false;
    private boolean isAngleAdjusterActive = false;
    private boolean lastGamepad2LeftBumper = false;
    private boolean isAutoShooterRPMMode = true;
    private boolean lastGamepad2B = false;
    private double angleAdjusterPos = 0.0;
    private ElapsedTime waitTimer = new ElapsedTime();
    private ElapsedTime presstimer = new ElapsedTime();

    private ElapsedTime tunetime1 = new ElapsedTime();
    private ElapsedTime tunetime2 = new ElapsedTime();

    private ElapsedTime timer = new ElapsedTime();
    private static final double ANGLE_STEP = 10.0;

    private boolean lastGamepad2DpadUp = false;
    private boolean lastGamepad2DpadDown = false;


    //Arm's stuff
    private Limelight3A limelight;
    private Turret turret;

    @Override
    public void init() {

        RobotConfig config =
                new RobotConfig(
                        hardwareMap.appContext
                );

        robot =
                new RobotHardware(
                        hardwareMap,
                        config
                );

        DriveInputProcessor inputProcessor =
                new DriveInputProcessor(config);

        drive =
                new MecanumDrive(
                        robot,
                        inputProcessor
                );

        shooter = new Shooter(robot);
        feeder = new Feeder(robot);
        intake = new Intake(robot);
        angle_adjuster = new Angle_adjuster(robot);
        snapServo = new SnapServo(robot);
        shooterBoost = new ShooterBoost(robot);
        hiveTracker = new HiveTracker();
        shotCalculator = new ShotCalculator();
        intakeArm = new IntakeArm(robot);
        intakeArmAngle = 0.0;

        //turret stuff
        turret = new Turret(robot);
        turret.setAlliance(getAlliance());
        turret.stop();
        turret.setKP(0.02110);
        turret.setKD(0.00004);
        timer.reset();

        currentPos = angle_adjuster.getAngle();
        limelight = hardwareMap.get(
                Limelight3A.class, "limelight"
        );
        limelight.setPollRateHz(100);
        limelight.pipelineSwitch(0);
        limelight.start();

        telemetry.addData(
                "Status",
                "Initialized (" + getAlliance() + ")"
        );

        telemetry.update();
    }

    @Override
    public void start() {
        turret.resetTimer();

        if (Turret.hasAutoRun) {
            turret.setEstimatedAngle(Turret.autoEndAngleDeg);
        } else {
            turret.resetAngle();
        }

        currentPos = 20.0;
        angle_adjuster.setPosition(currentPos);
        intakeArmAngle = 220;
        intakeArm.setPosition(intakeArmAngle);
    }

    @Override
    public void loop() {
        LLResult result = limelight.getLatestResult();

        hiveTracker.update(result, getAlliance());
        ShotCalculator.Settings settings = null;

        double calculatedRPM = Double.NaN;

        if (hiveTracker.hasTarget()) {
            calculatedRPM = shotCalculator.calculateRPM(
                    hiveTracker.getDistance()
            );
        }
        boolean validRPM = Double.isFinite(calculatedRPM);

        telemetry.addData("HIVE Valid",
                hiveTracker.hasTarget());

        //telemetry.addData("HIVE Tag",
                //hiveTracker.getTagId());

        telemetry.addData("HIVE Distance (m)",
                "%.3f", hiveTracker.getDistance());

        //telemetry.addData("HIVE TX",
                //"%.2f", hiveTracker.getTx());

        if (settings != null) {


            telemetry.addData("HIVE Distance (m)",
                    "%.3f", hiveTracker.getDistance());

            telemetry.addData("Calculated RPM",
                    "%.1f", calculatedRPM);

            telemetry.addData("Actual RPM",
                    "%.1f", shooter.getRPM());

            telemetry.addData("Calculation Valid",
                    Double.isFinite(calculatedRPM));


        }
        drive.drive(gamepad1);

        if (gamepad1.y && presstimer.milliseconds() >= 500) {
            lastY = !lastY;
            presstimer.reset();
        }


        // Toggle A button: Bottom Feeder ONLY (targetFeederRPM)
        if (gamepad1.a && !lastA) {
            isIntakeToggled = !isIntakeToggled;
        }
        lastA = gamepad1.a;

        // Adjust Speeds/Arm with D-Pad Left / Right (Left Trigger held: Shooter ±100 RPM; Normal: Hold D-Pad Left = -60°, Release = 220°)
        boolean isShooterAdjustMode = gamepad1.left_trigger > 0.5;

        if (isShooterAdjustMode) {
            if (gamepad1.dpad_left && !lastDpadLeft) {
                targetShooterRPM -= 100.0;
            }
            if (gamepad1.dpad_right && !lastDpadRight) {
                targetShooterRPM += 100.0;
            }
        } else {
            if (gamepad1.dpad_left) {
                intakeArmAngle = -60.0;
            } else {
                intakeArmAngle = 220.0;
            }
        }
        lastDpadLeft = gamepad1.dpad_left;
        lastDpadRight = gamepad1.dpad_right;

        // Apply updated Intake Arm position via angle
        intakeArm.setPosition(intakeArmAngle);

        // --- SHOOTER CONTROL ---
        if (lastY) {
            if (isAutoShooterRPMMode && Double.isFinite(calculatedRPM)) {
                shooter.setMotorRPM(calculatedRPM);
            } else {
                shooter.setMotorRPM(targetShooterRPM);
            }
        } else {
            shooter.stop();
        }

        // Toggle X button: Only spin Intake CRServo
        if (gamepad1.x && !lastX) {
            isXToggled = !isXToggled;
        }
        lastX = gamepad1.x;

        // --- FEEDER (TOP & BOTTOM) & INTAKE CONTROL ---
        if (gamepad1.b) {
            feeder.setRPM_Top(targetFeederRPM);
        } else {
            feeder.setRPM_Top(0);
        }

        if (gamepad1.dpad_down) {
            intake.outtake();
            feeder.setRPM_Bottom(-targetFeederRPM);
            feeder.setRPM_Top(-targetFeederRPM);

        } else if (gamepad1.dpad_up) {
            intake.outtake();
            feeder.setRPM_Bottom(-targetFeederRPM);

            if (isIntakeToggled || (isSnapLooping && waitTimer.seconds() >= 0.2)) {
                feeder.setRPM_Bottom(targetFeederRPM);
            } else {
                feeder.setRPM_Bottom(0);
            }

        } else {
            if (isIntakeToggled || (isSnapLooping && waitTimer.seconds() >= 0.2)) {
                feeder.setRPM_Bottom(targetFeederRPM);
            } else {
                feeder.setRPM_Bottom(0);
            }

            if (isXToggled || (isSnapLooping && waitTimer.seconds() >= 0.2)) {
                intake.intake();
            } else {
                intake.stop();
            }
        }

        //adjust shooterBoost cycles (1 - 5) with dpad up/down, press rb to run
        /*if (gamepad1.dpad_up && !lastDpadUp) {
            shooterBoost.increaseCycles();
        }
        lastDpadUp = gamepad1.dpad_up;

        if (gamepad1.dpad_down && !lastDpadDown) {
            shooterBoost.decreaseCycles();
        }
        lastDpadDown = gamepad1.dpad_down;

        if (gamepad1.right_bumper && !lastRightBumper) {
            if (shooterBoost.isLooping()) {
                shooterBoost.stopBoostLoop();
            } else {
                shooterBoost.startBoostLoop();
            }
        }
        lastRightBumper = gamepad1.right_bumper;

        shooterBoost.loopBoostServo(); */

        if (gamepad1.right_bumper && tunetime1.milliseconds() > 200) {
            currentPos += ANGLE_STEP;
            currentPos = angle_adjuster.clipAngle(currentPos);
            tunetime1.reset();
        }

        if (gamepad1.right_trigger > 0.2 && tunetime2.milliseconds() > 200) {
            currentPos -= ANGLE_STEP;
            currentPos = angle_adjuster.clipAngle(currentPos);
            tunetime2.reset();
        }

        // --- GAMEPAD 2: TURRET CONTROL ---
        // Toggle Turret Mode (Auto Limelight vs Manual Joystick) with Gamepad 2 Right Bumper
        if (gamepad2.right_bumper && !lastGamepad2RightBumper) {
            isTurretManualMode = !isTurretManualMode;
        }
        lastGamepad2RightBumper = gamepad2.right_bumper;

        // Re-zero turret angle with Gamepad 2 X
        if (gamepad2.x) {
            turret.resetAngle();
        }

        boolean overrideLimits = gamepad2.left_trigger > 0.5;

        if (isTurretManualMode) {
            double manualTurretPower = -gamepad2.right_stick_x; // Inverted so stick Right = turn Right
            if (Math.abs(manualTurretPower) > 0.05) {
                turret.setPower(manualTurretPower, overrideLimits);
            } else {
                turret.stop();
            }
        } else {
            // Auto Limelight Mode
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

        // --- GAMEPAD 2: ANGLE ADJUSTER CONTROL ---
        // Toggle Angle Adjuster Active Mode with Gamepad 2 Left Bumper
        if (gamepad2.left_bumper && !lastGamepad2LeftBumper) {
            isAngleAdjusterActive = !isAngleAdjusterActive;
        }
        lastGamepad2LeftBumper = gamepad2.left_bumper;

        if (isAngleAdjusterActive) {
            double stickY = -gamepad2.left_stick_y; // Negative when UP, Positive when DOWN
            if (Math.abs(stickY) > 0.05) {
                currentPos += stickY * 1.0;
                currentPos = angle_adjuster.clipAngle(currentPos);
            }
        }

        // Unified command to angle adjuster servo
        angle_adjuster.setPosition(currentPos);

        // --- GAMEPAD 2: SHOOTER RPM MODE TOGGLE ---
        // Toggle Shooter RPM Mode (Auto AprilTag HIVE vs Manual targetShooterRPM) with Gamepad 2 B
        if (gamepad2.b && !lastGamepad2B) {
            isAutoShooterRPMMode = !isAutoShooterRPMMode;
        }
        lastGamepad2B = gamepad2.b;

        String softStopStatus = "OK";
        if (turret.isAtMinLimit()) {
            softStopStatus = "STOPPED_MIN (-90°)";
        } else if (turret.isAtMaxLimit()) {
            softStopStatus = "STOPPED_MAX (+90°)";
        }

        //telemetry.addData("Alliance", getAlliance());
        telemetry.addData("Angle Adjuster", "%.2f°", currentPos);

        telemetry.addData("Angle Servo Position",
                "%.4f", angle_adjuster.getposition());

        telemetry.addData("Angle Increment", "%.1f°", ANGLE_STEP);
        telemetry.addData("Shooter RPM Mode", isAutoShooterRPMMode ? "AUTO (AprilTag HIVE)" : "MANUAL (" + String.format(Locale.US, "%.0f", targetShooterRPM) + " RPM)");
        telemetry.addData("Shooter RPM", "%.0f", shooter.getRPM());
        telemetry.addData("Shooter Target RPM", "%.0f", targetShooterRPM);
        telemetry.addData("Intake Arm Angle", "%.1f°", intakeArmAngle);
        telemetry.addData("D-Pad Adjust Mode", isShooterAdjustMode ? "SHOOTER (±100 RPM)" : "INTAKE ARM (±10°)");
        telemetry.addData("Turret Mode", isTurretManualMode ? "MANUAL (Right Stick X)" : "AUTO_LIMELIGHT");
        telemetry.addData("Turret Angle", "%.1f°", turret.getEstimatedAngle());
        telemetry.addData("Turret Applied Power", "%.2f", turret.getLastAppliedPower());
        //telemetry.addData("Soft Stop Status", softStopStatus);
        telemetry.addData("asa angle", "%.2f", currentPos);
        //telemetry.addData("Timeout Direction", turret.isTimedOut() ? turret.getTimedOutDirection() : 0);
        //telemetry.addData("Manual Override Active", overrideLimits);
        //telemetry.addData("Angle Adjuster Status", isAngleAdjusterActive ? String.format(Locale.US, "ACTIVE (%.2f)", angleAdjusterPos) : "DEFAULT (0.00)");
        //telemetry.addData("Servo Position : ", "%.2f", angle_adjuster.getposition());
        //telemetry.addData("Shoter Status : ", lastY);
        //telemetry.addData("Boost Cycles : ", shooterBoost.getBoostCycles());
        //telemetry.addData("Boost Active : ", shooterBoost.isLooping());

        telemetry.update();
    }

    @Override
    public void stop() {
        turret.stop();
        limelight.stop();
    }
}