
package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;

import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.*;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.config.RobotConfig;
import org.firstinspires.ftc.teamcode.hardware.RobotHardware;

import org.firstinspires.ftc.teamcode.subsystems.intake.Intake;
import org.firstinspires.ftc.teamcode.subsystems.intake.IntakeArm;
import org.firstinspires.ftc.teamcode.subsystems.feeder.Feeder;
import org.firstinspires.ftc.teamcode.subsystems.shooter.Shooter;

@Autonomous(name = "FrontRed")
public class FrontRed extends OpMode {

    private Follower follower;
    private RobotHardware robot;

    // Subsystems
    private Shooter shooter;
    private Feeder feeder;
    private Intake intake;
    private IntakeArm intakeArm;

    // Mechanism settings
    private static final double SHOOTER_RPM = 2850;
    private static final double FEEDER_RPM = 312;

    // PLACEHOLDERS: Confirm valid IntakeArm units!
    private static final double ARM_DOWN = -50;
    private static final double ARM_UP = 190;

    // PoseFactory
    private final PoseFactory p = PoseFactory.degrees();

    private final Pose startPose =
            p.of(56, 8, 90);

    private final Pose preFlowerPose1 =
            p.of(30.28, 48.21, 180);

    private final Pose flowerPose1 =
            p.of(25.28, 48.21, 180);

    private final Pose shooting2 =
            p.of(60, 130, 270);

    private final Pose backoffPreFlower2 =
            p.of(60, 120, 90);

    private final Pose preFlowerPose2 =
            p.of(47, 118, 90);

    private final Pose flowerPose2 =
            p.of(47, 123, 270);

    private final Pose endPose =
            p.of(10, 116, 270);

    //Pose for 1 tip

    private final Pose point1 =
            p.of(24,35,90);

    private final Pose point2 =
            p.of(24,119,90);

    private final Pose point3 =
            p.of(10,119,90);


    // ====================================
    // PEDRO PATH COMMAND
    // ====================================

    private Command drive(Path path) {
        return sequential(

                // Start path
                instant(() -> follower.follow(path)),

                // Wait until movement finishes
                waitUntil(() -> !follower.isBusy())
        );
    }


    // ====================================
    // SHOOTER INITIALIZATION
    // ====================================

    private Command initialization() {
        return sequential(

                // Spin up shooter
                instant(() -> shooter.setRPM(SHOOTER_RPM)),

                // Wait 1 second
                waitMs(1000)
        );
    }


    // ====================================
    // SHOOTING COMMAND
    // ====================================

    private Command shootingMechanism() {
        return sequential(

                // Start feeding
                instant(() -> {
                    intake.intake();
                    feeder.setRPM_Both(FEEDER_RPM);
                }),

                // Feed for 3 seconds
                waitMs(3000),

                // Stop feeding
                instant(this::stopMechanism)
        );
    }


    // ====================================
    // STOP FEEDING
    // ====================================

    private void stopMechanism() {
        intake.stop();
        feeder.stop();
    }


    // ====================================
    // FLOWER MECHANISM 1
    // ====================================

    private Command flowerMechanism1() {
        return sequential(

                // Start collection
                instant(() -> {
                    intake.intake();
                    intakeArm.setPosition(ARM_DOWN);
                    feeder.setRPM_Bottom(FEEDER_RPM);
                }),

                // Move into flower
                drive(
                        line(preFlowerPose1, flowerPose1)
                                .constant(flowerPose1)
                ),

                // Collect for 4 seconds
                waitMs(4000),

                // Lift intake arm
                instant(() ->
                        intakeArm.setPosition(ARM_UP)
                ),

                // Return to pre-flower position
                drive(
                        line(flowerPose1, preFlowerPose1)
                                .constant(preFlowerPose1)
                ),

                // Stop collecting
                instant(this::stopMechanism)
        );
    }


    // ====================================
    // FLOWER MECHANISM 2
    // ====================================

    private Command flowerMechanism2() {
        return sequential(

                // Start collection
                instant(() -> {
                    intake.intake();
                    intakeArm.setPosition(ARM_DOWN);
                    feeder.setRPM_Bottom(FEEDER_RPM);
                }),

                // Move into second flower
                drive(
                        line(preFlowerPose2, flowerPose2)
                                .constant(flowerPose2)
                ),

                // Collect for 4 seconds
                waitMs(4000),

                // Lift intake arm
                instant(() ->
                        intakeArm.setPosition(ARM_UP)
                ),

                // Return
                drive(
                        line(flowerPose2, preFlowerPose2)
                                .constant(preFlowerPose2)
                ),

                // Stop collecting
                instant(this::stopMechanism)
        );
    }


    // ====================================
    // AUTONOMOUS ROUTINE
    // ====================================

    private Command autoRoutine() {
        return sequential(

                initialization(),

                shootingMechanism(),

                /*drive(
                        line(startPose, preFlowerPose1)
                                .constant(preFlowerPose1)
                ),

                flowerMechanism1(),

                drive(
                        line(preFlowerPose1, shooting2)
                                .constant(shooting2)
                ),

                shootingMechanism(),

                drive(
                        line(shooting2, backoffPreFlower2)
                                .constant(backoffPreFlower2)
                ),

                drive(
                        line(backoffPreFlower2, preFlowerPose2)
                                .constant(preFlowerPose2)
                ),

                flowerMechanism2(),

                drive(
                        line(preFlowerPose2, endPose)
                                .constant(endPose)
                ),*/

                drive(
                        line(startPose, point1)
                                .constant(point1)
                ),

                drive(
                        line(point1, point2)
                                .constant(point2)
                ),

                drive(
                        line(point2, point3)
                                .constant(point3)
                ),

                instant(() -> shooter.stop())*/

                drive(
                        line(startPose, endPose)
                                .constant(endPose)
                )
        );
    }


    // ====================================
    // INIT
    // ====================================

    @Override
    public void init() {

        Scheduler.reset();

        RobotConfig config =
                new RobotConfig(hardwareMap.appContext);

        robot = new RobotHardware(hardwareMap, config);

        shooter = new Shooter(robot);
        feeder = new Feeder(robot);
        intake = new Intake(robot);
        intakeArm = new IntakeArm(robot);

        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);

        stopMechanism();
        shooter.stop();

        telemetry.addData("Status", "Ready");
        telemetry.update();
    }


    // ====================================
    // START
    // ====================================

    @Override
    public void start() {
        Scheduler.schedule(autoRoutine());
    }


    // ====================================
    // LOOP
    // ====================================

    @Override
    public void loop() {

        follower.update();
        Scheduler.execute();

        // Update shooter control here if your
        // Shooter subsystem requires it.

        telemetry.addData("X", "%.2f",
                follower.pose().x());

        telemetry.addData("Y", "%.2f",
                follower.pose().y());

        telemetry.addData("Heading", "%.2f",
                Math.toDegrees(
                        follower.pose().heading()
                ));

        telemetry.addData("Busy",
                follower.isBusy());

        telemetry.update();
    }


    // ====================================
    // STOP
    // ====================================

    @Override
    public void stop() {

        Scheduler.reset();

        stopMechanism();
        shooter.stop();

        follower.stop();
    }
}
