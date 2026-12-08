
package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.pedropathing.algorithm.Foresight;
import com.pedropathing.follower.Follower;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {

    // Mecanum drivetrain configuration
    public static MecanumConfig drivetrainConfig =
            new MecanumConfig(c -> {

                c.frontLeftName.set("flm");
                c.frontRightName.set("frm");
                c.backLeftName.set("rlm");
                c.backRightName.set("rrm");

                c.frontLeftDirection.set(
                        DcMotorSimple.Direction.REVERSE
                );
                c.frontRightDirection.set(
                        DcMotorSimple.Direction.FORWARD
                );
                c.backLeftDirection.set(
                        DcMotorSimple.Direction.REVERSE
                );
                c.backRightDirection.set(
                        DcMotorSimple.Direction.FORWARD
                );
            });

    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(-4.167637261818713);
        c.yPodOffset.set(0.7826856928547538);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);

    });

    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.3449723336721746);
                Controller secondaryTranslationalForward = Controller.proportional(0.12745805946134559);
                Controller primaryTranslationalLateral = Controller.proportional(0.42489090823485187);
                Controller secondaryTranslationalLateral = Controller.proportional(0.15698583729861312);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.01344323653569003));
                c.brake.set(Controller.proportionalFeedforward(0.011426751055336524));

                c.headingFeedback.set(Controller.proportional(4.044363926883164));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.05755584631475042, 0.0037078495948498487));

                c.linearBrakeCoefficients.set(Matrix.diag(0.11514672007743534, 0.06410998039118378));
                c.quadraticBrakeCoefficients.set(Matrix.diag(7.776964376833227E-4, 0.0017994214991275588));

                c.maxAchievableForwardVelocity.set(75.62582695687368);
                c.maxAchievableStrafeVelocity.set(62.84041318780826);
                c.naturalForwardDeceleration.set(30.3309464934831);
                c.naturalStrafeDeceleration.set(62.067190476802814);
            }
    );


    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }


}
