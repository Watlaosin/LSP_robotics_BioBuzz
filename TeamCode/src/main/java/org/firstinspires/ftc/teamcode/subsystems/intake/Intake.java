package org.firstinspires.ftc.teamcode.subsystems.intake;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.hardware.RobotHardware;

public class Intake {
    private final DcMotorEx Intake_motor;

    public Intake(RobotHardware hardware) {
        Intake_motor = hardware.Intake_motor;
    }

    public void setPower(double power){
        Intake_motor.setPower(Range.clip(power, -1.0, 1.0));
    }

    public void intake(){
        setPower(1.0);
    }

    public void stop(){
        setPower(0.0);
    }

}
