package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.config.RobotConfig;
import org.firstinspires.ftc.teamcode.hardware.RobotHardware;
import org.firstinspires.ftc.teamcode.subsystems.drive.DriveInputProcessor;
import org.firstinspires.ftc.teamcode.subsystems.drive.MecanumDrive;
import org.firstinspires.ftc.teamcode.subsystems.shooter.Shooter;

@TeleOp(name = "kSTuner", group = "Testing")
public class kSTuner extends OpMode {

    private RobotHardware robot;
    private Shooter shooter;
    double[] increments = {0.00001, 0.00001, 0.0001, 0.001, 0.01};
    int incrementIdx = 4; //it starts at 0.001 na
    public double kS = 0.0862;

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

        double currentStep = increments[incrementIdx];
        if (gamepad1.dpadUpWasPressed()) { kS+= currentStep; }
        if (gamepad1.dpadDownWasPressed()) { kS -= currentStep; }

        shooter.setMotorPower(kS);

        telemetry.addData("Step", "%.6f", currentStep);
        telemetry.addData("kS", "%.6f", kS);
        telemetry.addData("Shooter RPM", "%.0f", shooter.getRPM());
        telemetry.addData("Ticks per Sec", shooter.getTicksPerSeconds());
    }
    
}
