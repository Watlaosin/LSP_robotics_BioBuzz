
package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;

// Ivy
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;

import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.*;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

// Pedro Pathing
import org.firstinspires.ftc.teamcode.pedro.Constants;
import static com.pedropathing.api.Paths.line;

// Your project
import org.firstinspires.ftc.teamcode.config.RobotConfig;
import org.firstinspires.ftc.teamcode.hardware.RobotHardware;
import org.firstinspires.ftc.teamcode.subsystems.intake.Intake;
import org.firstinspires.ftc.teamcode.subsystems.feeder.Feeder;
import org.firstinspires.ftc.teamcode.subsystems.shooter.Shooter;

@Autonomous(name = "First Auto Ivy")
public class FirstAuto extends OpMode {

    private Follower follower;
    private RobotHardware robot;

    // Subsystems
    private Shooter shooter;
    private Feeder feeder;
    private Intake intake;

    // Poses
    private final PoseFactory p = PoseFactory.degrees();

    private final Pose startPose =
            p.of(58.168, 1.516, 90);

    private final Pose endPose =
            p.of(30.28, 48.21, 180);


    // Start mechanisms
    private void startMechanisms() {

        intake.intake();

        shooter.setRPM(2700);
        feeder.setRPM_Both(312);
    }


    // Stop mechanisms
    private void stopMechanisms() {

        intake.setPower(0.0);

        feeder.stop();
        shooter.stop();
        // TODO: Stop feeder
    }


    // Autonomous sequence

    private Command autoRoutine() {

        return sequential(

                // Start mechanisms
                instant(this::startMechanisms),

                // Wait 5 seconds
                waitMs(5000),

                // Stop mechanisms
                instant(this::stopMechanisms),

                // Start Pedro path directly
                instant(() -> follower.follow(
                        line(startPose, endPose)
                                .linear(startPose, endPose)
                ))
        );
    }



    @Override
    public void init() {

        Scheduler.reset();

        RobotConfig config =
                new RobotConfig(hardwareMap.appContext);

        robot = new RobotHardware(hardwareMap, config);

        shooter = new Shooter(robot);
        feeder = new Feeder(robot);
        intake = new Intake(robot);

        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);

        intake.setPower(0.0);

        telemetry.addData("Status", "Ready");
        telemetry.update();
    }


    @Override
    public void start() {

        Scheduler.schedule(autoRoutine());
    }


    @Override
    public void loop() {

        // Update Pedro
        follower.update();

        // Update Ivy
        Scheduler.execute();

        // TODO: Update shooter control here if required

        telemetry.addData("X", "%.2f", follower.pose().x());
        telemetry.addData("Y", "%.2f", follower.pose().y());
        telemetry.addData(
                "Heading", "%.2f",
                Math.toDegrees(follower.pose().heading())
        );

        telemetry.update();
    }


    @Override
    public void stop() {

        Scheduler.reset();
        stopMechanisms();
    }
}
