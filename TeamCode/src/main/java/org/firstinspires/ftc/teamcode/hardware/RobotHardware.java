package org.firstinspires.ftc.teamcode.hardware;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.config.RobotConfig;
import org.firstinspires.ftc.teamcode.subsystems.feeder.SnapServo;

public class RobotHardware {

    public final DcMotorEx frontLeftMotor;
    public final DcMotorEx frontRightMotor;
    public final DcMotorEx rearLeftMotor;
    public final DcMotorEx rearRightMotor;

    public final DcMotorEx turretShooterMotor;

    public final DcMotorEx FeederMotorTop;

    public final DcMotorEx FeederMotorBottom;

    public final CRServo IntakeServo;

    public final Servo AngleAdjuster;
    public final Servo SnapServo;
    public final Servo ShooterBoost;
    public final Servo IntakeArmServo;

    public final CRServo turretAdjusterServo;

    public RobotHardware(
            HardwareMap hardwareMap,
            RobotConfig config
    ) {

        frontLeftMotor = hardwareMap.get(
                DcMotorEx.class,
                config.getString(
                        "Robot.FRONT_LEFT_MOTOR_NAME",
                        "flm"
                )
        );

        frontRightMotor = hardwareMap.get(
                DcMotorEx.class,
                config.getString(
                        "Robot.FRONT_RIGHT_MOTOR_NAME",
                        "frm"
                )
        );

        rearLeftMotor = hardwareMap.get(
                DcMotorEx.class,
                config.getString(
                        "Robot.REAR_LEFT_MOTOR_NAME",
                        "rlm"
                )
        );

        rearRightMotor = hardwareMap.get(
                DcMotorEx.class,
                config.getString(
                        "Robot.REAR_RIGHT_MOTOR_NAME",
                        "rrm"
                )
        );


        turretShooterMotor = hardwareMap.get(
                DcMotorEx.class,
                config.getString(
                        "Robot.TURRET_SHOOTER_MOTOR_NAME",
                        "tsm"
                )
        );

        FeederMotorTop = hardwareMap.get(
                DcMotorEx.class,
                config.getString("robot.FEEDER_MOTOR_TOP_NAME",
                        "fmt"
                )
        );

        FeederMotorBottom = hardwareMap.get(
                DcMotorEx.class,
                config.getString("robot.FEEDER_MOTOR_BOTTOM_NAME",
                        "fmb"
                )
        );

        IntakeServo = hardwareMap.get(
                CRServo.class,
                config.getString("robot.INTAKE_SERVO_NAME",
                        "ism"
                )
        );

        AngleAdjuster = hardwareMap.get(
                Servo.class,
                config.getString("robot.ANGLE_SHOOTER_ADJUSTER_NAME",
                        "asa")
        );

        turretAdjusterServo = hardwareMap.get(
                CRServo.class,
                config.getString("robot.TURRET_ADJUSTER_SERVO_NAME",
                        "tas")
        );

        SnapServo = hardwareMap.get(
                Servo.class,
                config.getString("Robot.SNAP_SERVO_INTAKE_NAME",
                        "snap")
        );

        ShooterBoost = hardwareMap.get(
                Servo.class,
                config.getString("Robot.SHOOTER_BOOST_SERVO_NAME",
                        "boost")
        );

        IntakeArmServo = hardwareMap.get(
                Servo.class,
                config.getString("Robot.INTAKE_ARM_NAME",
                        "arm")
        );



    }
}