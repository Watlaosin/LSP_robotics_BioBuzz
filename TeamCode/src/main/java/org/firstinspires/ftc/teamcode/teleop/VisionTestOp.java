package org.firstinspires.ftc.teamcode.teleop;


import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.config.RobotConfig;
import org.firstinspires.ftc.teamcode.hardware.RobotHardware;



@TeleOp(
        name="VisionTestOp",
        group="Testing OpMode"
)
public class VisionTestOp extends OpMode {
    RobotHardware robot;
    private Limelight3A limelight;


    @Override
    public void init() {
        RobotConfig config = new RobotConfig(hardwareMap.appContext);
        robot = new RobotHardware(hardwareMap, config);

        limelight = robot.Limelight;
        limelight.setPollRateHz(100);
        limelight.start();
    }

    @Override
    public void loop() {
        LLResult result = limelight.getLatestResult();
        if (result != null && result.isValid()) {
            double Tx = result.getTx();
            double Ty = result.getTy();
            double Ta = result.getTa();

            telemetry.addData("Target X", Tx);
            telemetry.addData("Target Y", Ty);
            telemetry.addData("Target Area", Ta);
        } else {
            telemetry.addLine("No Targets Detected");
        }
    }

    @Override
    public void stop() {
        limelight.stop();
        super.stop();
    }
}
