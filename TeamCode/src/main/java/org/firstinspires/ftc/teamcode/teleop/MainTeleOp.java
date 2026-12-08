package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.config.RobotConfig;
import org.firstinspires.ftc.teamcode.hardware.RobotHardware;
import org.firstinspires.ftc.teamcode.subsystems.drive.DriveInputProcessor;
import org.firstinspires.ftc.teamcode.subsystems.drive.MecanumDrive;
import org.firstinspires.ftc.teamcode.subsystems.feeder.Feeder;
import org.firstinspires.ftc.teamcode.subsystems.intake.Intake;
import org.firstinspires.ftc.teamcode.subsystems.shooter.Angle_adjuster;
import org.firstinspires.ftc.teamcode.subsystems.shooter.Shooter;
//import org.firstinspires.ftc.teamcode.subsystems.shooter.Turret;

@TeleOp(
        name = "TeleOp",
        group = "Iterative OpMode"
)
public class MainTeleOp extends OpMode {

    private RobotHardware robot;
    private MecanumDrive drive;

    private Shooter shooter;
    private Feeder feeder;

    private Intake intake;
    private Angle_adjuster angle_adjuster;

    private ElapsedTime timer;
    private boolean armup = false;

    //Arm's stuff
    /*private Limelight3A limelight;
    private Turret turret;*/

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
        timer = new ElapsedTime();

        //turret stuff

        /*turret = new Turret(robot);
        turret.stop();
        turret.setKP(0.02110);
        turret.setKD(0.00004);
        timer.reset();

        limelight = hardwareMap.get(
                Limelight3A.class, "limelight"
        );

        limelight.setPollRateHz(50);
        limelight.pipelineSwitch(0);*/

        // remove if Copter team //

        telemetry.addData(
                "Status",
                "Initialized"
        );

        telemetry.update();
    }

    @Override
    public void loop() {

        drive.drive(gamepad1);

        if (gamepad1.a) {
            feeder.setRPM_Top(312);
        }
        else {
            feeder.stopTop();
        }
        if (gamepad1.b){
            feeder.setRPM_Bottom(312);
            }
        else {
            feeder.stopBottom();
        }
        if (gamepad1.y){
            shooter.setRPM(2500);
        }
        else {
            shooter.stop();
        }
        if (gamepad1.x && timer.milliseconds() > 500){
            armup = !armup;
            timer.reset();
        }

        if (armup){
            angle_adjuster.setPosition(-60);
        }
        if (!armup){
            angle_adjuster.setPosition(135);
        }


        /*
        if (gamepad1.y){
            angle_adjuster.setPosition(135);
        }
        if (gamepad1.x){
            angle_adjuster.setPosition(-60);
        }*/

        // turret stuff

        /*LLResult result = limelight.getLatestResult();

        boolean valid =
                result != null && result.isValid();

        if (valid) {
            turret.update(result);
        } else {
            turret.stop(); // maybe remove???
        }

        telemetry.addData("Target Valid", valid);

        if (valid) {
            telemetry.addData("TX", "%.5f", result.getTx());
            telemetry.addData("TY", "%.5f", result.getTy());
        }*/

        //

        telemetry.addData("Shooter RPM","%.0f",shooter.getRPM());

        telemetry.addData("Servo Position : ","%.2f",angle_adjuster.getposition());

        telemetry.update();
    }

    /*@Override
    public void stop() {

        turret.stop();
        limelight.stop();
    }*/
}