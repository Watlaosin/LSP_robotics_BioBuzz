package org.firstinspires.ftc.teamcode.subsystems.feeder;

import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.hardware.RobotHardware;

public class ShooterBoost {
    // From the middle put negative values on the left side, positive values on the right side
    private static final double LEFT_DEG = -13.0;
    private static final double RIGHT_DEG = 55.0;

    // Calibrate these to the corresponding FTC servo positions
    private static final double MIN_POS = 0.0;
    private static final double MAX_POS = 1.0;

    private ElapsedTime snapTimer = new ElapsedTime();
    private boolean isSnapExtended = false;
    private final double BOOST_START_DELAY = 0.5;
    private final double SNAP_DELAY_SECONDS = 0.1;
    private boolean isSnapLooping = false;
    private boolean lastLeftBumper = false;
    private final Servo shooterBoost;

    public ShooterBoost(RobotHardware hardware) {
        shooterBoost = hardware.ShooterBoost;
    }

    public void setPosition(double degree) {
        // Prevent requesting an angle outside the limits
        degree = Range.clip(degree, LEFT_DEG, RIGHT_DEG);

        // Convert degrees into a fraction from 0 to 1
        double fraction = (degree - LEFT_DEG) / (RIGHT_DEG - LEFT_DEG);

        // Map that fraction to the calibrated servo range
        double position = MIN_POS + fraction * (MAX_POS - MIN_POS);

        shooterBoost.setPosition(position);
    }

    public double getposition() {
        return shooterBoost.getPosition();
    }

    public void setRawPosition(double position) {
        shooterBoost.setPosition(Range.clip(position, 0.0, 1.0));
    }
    public void loopSnapServo() {
        if (snapTimer.seconds() >= SNAP_DELAY_SECONDS) {
            if (isSnapExtended) {
                setRawPosition(0);
                isSnapExtended = false;
            } else {
                setRawPosition(1);
                isSnapExtended = true;
            }
            snapTimer.reset();
        }
    }
}
