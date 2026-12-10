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

import org.firstinspires.ftc.teamcode.config.RobotConfig;
import org.firstinspires.ftc.teamcode.hardware.RobotHardware;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.feeder.Feeder;
import org.firstinspires.ftc.teamcode.subsystems.intake.Intake;
import org.firstinspires.ftc.teamcode.subsystems.intake.IntakeArm;
import org.firstinspires.ftc.teamcode.subsystems.shooter.Shooter;

@Autonomous(name="Blue Helper Auto")
public class BlueHelperAuto extends OpMode {
    private Follower follower;
    private RobotHardware robot;

    private Shooter shooter;
    private Intake intake;
    private IntakeArm intakeArm;
    private Feeder feeder;

    // Mechanism settings
    private static final double SHOOTER_RPM = 2850;
    private static final double FEEDER_RPM = 312;

    // PLACEHOLDERS: Confirm valid IntakeArm units!
    private static final double ARM_DOWN = -50;
    private static final double ARM_UP = 190;

    private final PoseFactory p = PoseFactory.degrees();
    // need confirmation
    private final Pose startPose = p.of(80.2, 8.7, 90);
    private final Pose parkPrepPose = p.of(85.21, 23.79, 90);
    private final Pose parkPose = p.of(131.86, 23.79, 90);

    @Override
    public void init() {
        RobotConfig config = new RobotConfig(hardwareMap.appContext);
        robot = new RobotHardware(hardwareMap, config);

        shooter = new Shooter(robot);
        intake = new Intake(robot);
        intakeArm = new IntakeArm(robot);
        feeder = new Feeder(robot);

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
                instant(() -> {
                    robot.frontLeftMotor.setPower(1);
                    robot.frontRightMotor.setPower(1);
                    robot.rearLeftMotor.setPower(1);
                    robot.rearRightMotor.setPower(1);
                }),
                waitMs(1000),
                instant(()->{
                    robot.frontLeftMotor.setPower(0);
                    robot.frontRightMotor.setPower(0);
                    robot.rearLeftMotor.setPower(0);
                    robot.rearRightMotor.setPower(0);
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
        shooter.stop();

        follower.stop();
    }
}
