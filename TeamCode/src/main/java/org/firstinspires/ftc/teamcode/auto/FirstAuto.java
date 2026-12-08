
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

    // add intake arm

    // Poses
    private final PoseFactory p = PoseFactory.degrees();

    private final Pose startPose =
            p.of(58.168, 1.516, 90);

    private final Pose preFlowerPose1 =
            p.of(30.28, 48.21, 180);

    private final Pose flowerpose1 =
            p.of(25.28,48.21,180);



    //flower logic help me please

    private Pose currentPreFlower = preFlowerPose1;
    private Pose preFlower = flowerpose1;

    private void initialization() {
        shooter.setRPM(2850);

        waitMs(1000);
    }


    // Start mechanisms
    private void shootingMechanism() {

        intake.intake();
        feeder.setRPM_Both(312);

        waitMs(3000);

        intake.stop();
        feeder.stop();
    }


    // Stop mechanisms
    private void stopMechanism() {

        intake.stop();
        feeder.stop();
    }

    private void flowerMechanism() {
        //intake arm set flower angle here
        intake.intake();
        feeder.setRPM_Bottom(312);
        follower.follow(
                line(preFlowerPose1,flowerpose1)
        );
    }


    // Autonomous sequence

    private Command autoRoutine() {

        return sequential(

                instant(this::initialization),

                // Start mechanisms
                instant(this::shootingMechanism),

                // Stop mechanisms
                instant(this::stopMechanism),

                // Start Pedro path directly
                instant(() -> follower.follow(
                        line(startPose, preFlowerPose1)
                                .constant(preFlowerPose1)
                )),
                waitUntil(() -> !follower.isBusy()),

                instant(this::flowerMechanism)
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
        //intakeArm = new.....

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
        stopMechanism();
    }
}
