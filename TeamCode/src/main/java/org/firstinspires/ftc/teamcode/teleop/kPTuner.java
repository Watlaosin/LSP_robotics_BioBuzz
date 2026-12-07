package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.config.RobotConfig;
import org.firstinspires.ftc.teamcode.hardware.RobotHardware;
import org.firstinspires.ftc.teamcode.subsystems.drive.DriveInputProcessor;
import org.firstinspires.ftc.teamcode.subsystems.drive.MecanumDrive;
import org.firstinspires.ftc.teamcode.subsystems.shooter.Shooter;

@TeleOp(name = "kPTuner", group = "Testing")
public class kPTuner extends OpMode {
    private RobotHardware robot;
    private Shooter shooter;
    double[] increments = {0.000001, 0.00001, 0.0001, 0.001, 0.01};
    int incrementIdx = 4; //it starts at 0.001 na
    public double kV = 0.000154;
    public double kS = 0.0862;
    public double kP = 0.001050;
    public double goalRPM = 2500;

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

        MecanumDrive drive = new MecanumDrive(
                robot,
                inputProcessor
        );
        shooter = new Shooter(robot);


    }

    @Override
    public void loop() {
        if (gamepad1.dpadRightWasPressed() && incrementIdx < 4) {
            incrementIdx++;
        }
        if (gamepad1.dpadLeftWasPressed() && incrementIdx > 0) {
            incrementIdx--;
        }

        if (gamepad1.a) {
            goalRPM = 2500;
        }
        if (gamepad1.b) {
            goalRPM = 3000;
        }

        double currentStep = increments[incrementIdx];
        if (gamepad1.dpadUpWasPressed()) { kP += currentStep; }
        if (gamepad1.dpadDownWasPressed()) { kP -= currentStep; }

        double feedForward = (kV * goalRPM) + kS;
        double error = goalRPM - shooter.getRPM();
        double feedBack = error * kP;

        shooter.setMotorPower(feedForward + feedBack);

        telemetry.addData("Step", "%.6f", currentStep);
        telemetry.addData("kP", "%.6f", kP);
        telemetry.addData("Error", error);
        telemetry.addData("Shooter RPM", "%.0f", shooter.getRPM());
        telemetry.addData("Ticks per Sec", shooter.getTicksPerSeconds());
    }
}
