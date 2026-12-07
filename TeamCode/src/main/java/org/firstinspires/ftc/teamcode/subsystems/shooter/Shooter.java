package org.firstinspires.ftc.teamcode.subsystems.shooter;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.hardware.RobotHardware;

public class Shooter {

    private double P = 0;
    private double F = 0;
    private double kS = 0.0862, kV = 0.000154, kP = 0.001050;

    public PIDFCoefficients pidfCoefficients = new PIDFCoefficients(P, 0, 0, F);
    private static final double TICKS_PER_REV = 28.0;

    private final DcMotorEx turretShooterMotor;

    public Shooter(RobotHardware hardware) {
        turretShooterMotor = hardware.turretShooterMotor;

        turretShooterMotor.setDirection(
                DcMotorSimple.Direction.REVERSE
        );

        turretShooterMotor.setZeroPowerBehavior(
                DcMotor.ZeroPowerBehavior.FLOAT

        );

        turretShooterMotor.setMode(
                DcMotor.RunMode.RUN_WITHOUT_ENCODER
        );
    }

    public void setRPM(double rpm) {
        double ticksPerSecond = rpm * TICKS_PER_REV / 60;
        turretShooterMotor.setVelocity(ticksPerSecond);
    }

    public double getRPM() {
        double tickPerSecond = turretShooterMotor.getVelocity();
        return Math.abs(tickPerSecond * 60 / TICKS_PER_REV);
    }

    public void setPF(double newP, double newF) {
        this.P = newP;
        this.F = newF;
        this.pidfCoefficients = new PIDFCoefficients(P, 0, 0, F);
        turretShooterMotor.setPIDFCoefficients(
                DcMotor.RunMode.RUN_USING_ENCODER,
                pidfCoefficients
        );
    }

    public void setMotorPower(double power) {
        turretShooterMotor.setPower(power);
    }
    public void setMotorRPM(double targetRPM) {
        double error = targetRPM - getRPM();
        double ff = (kV * targetRPM) + kS;
        double fb = error * kP;
        double power = ff + fb;

        setMotorPower(power);
    }

    public double getTicksPerSeconds() {
        return turretShooterMotor.getVelocity();
    }

    public void stop() {
        turretShooterMotor.setPower(0.0);
    }
}