package org.firstinspires.ftc.teamcode.auto;

import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.robotcore.external.Const;
import org.firstinspires.ftc.teamcode.config.RobotConfig;
import org.firstinspires.ftc.teamcode.hardware.RobotHardware;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.feeder.Feeder;
import org.firstinspires.ftc.teamcode.subsystems.intake.Intake;
import org.firstinspires.ftc.teamcode.subsystems.intake.IntakeArm;
import org.firstinspires.ftc.teamcode.subsystems.shooter.Shooter;

@Autonomous(name="Front Blue")
public class FrontBlue extends OpMode {
    private Follower follower;
    private RobotHardware robot;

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

    // Poses
    private final PoseFactory p = PoseFactory.degrees();
    // needs confirmation
    private final Pose startPose = p.of(84.7, 132.6, 270);
    private final Pose parkPrepPose = p.of(118.13, 94.42, 270);
    private final Pose parkPose = p.of(130.19, 44.77, 270);

    @Override
    public void init() {
        Scheduler.reset();

        RobotConfig config = new RobotConfig(hardwareMap.appContext);
        robot = new RobotHardware(hardwareMap, config);
        shooter = new Shooter(robot);
        feeder = new Feeder(robot);
        intake = new Intake(robot);
        intakeArm = new IntakeArm(robot);

        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);

        feeder.stop();
        intake.stop();
        shooter.stop();

        telemetry.addData("Status", "Ready");
        telemetry.update();
    }

    private Command initialisation() {
        return sequential(
            instant(() -> shooter.setRPM(SHOOTER_RPM)),
            waitMs(1000)
        );
    }

    private Command autoRoutine() {
        return sequential(
            initialisation(),
            instant(() -> {
                intake.intake();
                feeder.setRPM_Both(FEEDER_RPM);
            }),

            waitMs(4000),

            instant(() -> follower.follow(
                line(startPose, parkPrepPose)
                        .constant(parkPrepPose)
            )),

            waitUntil(() -> !follower.isBusy()),

            instant(() -> follower.follow(
                line(parkPrepPose, parkPose)
                        .constant(parkPose)
            )),

            waitUntil(() -> !follower.isBusy()),

            instant(() -> {
                shooter.stop();
                intake.stop();
                feeder.stop();
            })
        );
    }

    @Override
    public void start() {
        Scheduler.schedule(autoRoutine());
    }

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

    @Override
    public void stop() {

        Scheduler.reset();

        intake.stop();
        feeder.stop();
        shooter.stop();

        follower.stop();
    }
}
