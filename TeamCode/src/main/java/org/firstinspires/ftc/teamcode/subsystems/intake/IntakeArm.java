package org.firstinspires.ftc.teamcode.subsystems.intake;

import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.hardware.RobotHardware;

public class IntakeArm {

    // From the middle put negative values on the left side, positive values on the right side
    private static final double LEFT_DEG = -250;
    private static final double RIGHT_DEG = 250;

    // Calibrate these to the corresponding FTC servo positions
    private static final double MIN_POS = 0.0;
    private static final double MAX_POS = 1.0;

    private final Servo Intake_Arm;

    public IntakeArm(RobotHardware hardware) { Intake_Arm = hardware.IntakeArmServo; }

    public void setPosition(double degree) {
        // Prevent requesting an angle outside the limits
        degree = Range.clip(degree, LEFT_DEG, RIGHT_DEG);

        // Convert degrees into a fraction from 0 to 1
        double fraction = (degree - LEFT_DEG) / (RIGHT_DEG - LEFT_DEG);

        // Map that fraction to the calibrated servo range
        double position = MIN_POS + fraction * (MAX_POS - MIN_POS);

        Intake_Arm.setPosition(position);
    }

    public double getposition() { return Intake_Arm.getPosition(); }

    public void setRawPosition(double position) {
        Intake_Arm.setPosition(Range.clip(position, 0.0, 1.0));
    }
}