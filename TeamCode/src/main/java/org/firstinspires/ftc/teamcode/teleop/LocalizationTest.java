
package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(name = "Localization Test")
public class LocalizationTest extends OpMode {

    private Follower follower;

    private final PoseFactory p = PoseFactory.degrees();

    // Custom starting position
    private final Pose startPose = p.of(54, 9, 90);

    @Override
    public void init() {

        follower = Constants.create(hardwareMap);

        // Set starting position
        follower.setPose(startPose);

        telemetry.addData("Status", "Ready");
        telemetry.update();
    }

    @Override
    public void loop() {

        // Update localization
        follower.update();

        // Display position
        telemetry.addData("X", "%.2f", follower.pose().x());
        telemetry.addData("Y", "%.2f", follower.pose().y());

        telemetry.addData(
                "Heading", "%.2f",
                Math.toDegrees(follower.pose().heading())
        );

        telemetry.update();
    }
}
