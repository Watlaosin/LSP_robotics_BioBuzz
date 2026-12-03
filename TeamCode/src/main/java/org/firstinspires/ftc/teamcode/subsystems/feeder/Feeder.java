package org.firstinspires.ftc.teamcode.subsystems.feeder;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.hardware.RobotHardware;

public class Feeder {

    private static final double TICKS_PER_REV = 537.7;

    private final DcMotorEx FeederMotor;

    public Feeder(RobotHardware hardware) {

        FeederMotor = hardware.FeederMotor;

        FeederMotor.setDirection(
                DcMotorSimple.Direction.REVERSE
        );

        FeederMotor.setZeroPowerBehavior(
                DcMotor.ZeroPowerBehavior.BRAKE
        );

        FeederMotor.setMode(
                DcMotor.RunMode.RUN_USING_ENCODER
        );
    }

    public void setRPM(double rpm) {
        double ticksPerSecond = rpm*TICKS_PER_REV/60;
        FeederMotor.setVelocity(ticksPerSecond);
    }

    public double getRPM() {
        double tickPerSecond = FeederMotor.getVelocity();
        return Math.abs(tickPerSecond*60/TICKS_PER_REV);
    }

    public void stop() {
        FeederMotor.setPower(0.0);
    }
}