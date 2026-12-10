
package org.firstinspires.ftc.teamcode.subsystems.shooter;

import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.hardware.RobotHardware;

public class Angle_adjuster {

    private static final double LEFT_DEG = 139;
    private static final double RIGHT_DEG = -136;

    private static final double MIN_POS = 0.0;
    private static final double MAX_POS = 1.0;

    private final Servo angleAdjuster;

    public Angle_adjuster(RobotHardware hardware) {
        angleAdjuster = hardware.AngleAdjuster;
    }

    public double clipAngle(double degree) {
        return Range.clip(
                degree,
                Math.min(LEFT_DEG, RIGHT_DEG),
                Math.max(LEFT_DEG, RIGHT_DEG)
        );
    }

    public void setPosition(double degree) {
        degree = clipAngle(degree);

        double fraction =
                (degree - LEFT_DEG) / (RIGHT_DEG - LEFT_DEG);

        double position =
                MIN_POS + fraction * (MAX_POS - MIN_POS);

        angleAdjuster.setPosition(position);
    }

    public double getposition() {
        return angleAdjuster.getPosition();
    }

    public double getAngle() {
        double fraction =
                (angleAdjuster.getPosition() - MIN_POS)
                        / (MAX_POS - MIN_POS);

        return LEFT_DEG + fraction * (RIGHT_DEG - LEFT_DEG);
    }


    public void setRawPosition(double position) {
        angleAdjuster.setPosition(
                Range.clip(position, 0.0, 1.0)
        );
    }

}
