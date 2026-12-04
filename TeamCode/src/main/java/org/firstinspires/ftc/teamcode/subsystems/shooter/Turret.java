/*package org.firstinspires.ftc.teamcode.subsystems.shooter;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.hardware.RobotHardware;

public class Turret {
    private final CRServo turretAdjusterServo;

    private double kD;
    private double kP;
    private double goalX = 0.0;
    private double lastError = 0;
    private double angleTolerance = 0.5;
    private final double MAX_POWER = 1.0;
    private double power = 0;
    private final ElapsedTime timer = new ElapsedTime();

    public Turret(RobotHardware hardware) {
        turretAdjusterServo = hardware.turretAdjusterServo;
    }

    public void setPower(double power){
        turretAdjusterServo.setPower(Range.clip(power, -1.0, 1.0));
    }

    public void stop(){
        setPower(0.0);
    }

    public void setKP(double newKP){
        kP = newKP;
    }

    public double getKP(){
        return kP;
    }

    public void setKD(double newKD){
        kD = newKD;
    }

    public double getKD(){
        return kD;
    }

    public void resetTimer(){
        timer.reset();
    }

    public void update(LLResult result){
        double deltatime = timer.seconds();
        timer.reset();

        if (result == null || !result.isValid()){
            turretAdjusterServo.setPower(0);
            lastError = 0;
            return;
        }

        double error = goalX - result.getTx();
        double pTerm = error*kP;

        double dTerm = 0;
        if (deltatime > 0){
            dTerm = ((error-lastError) /deltatime) *kD;
        }

        if (Math.abs(error) < angleTolerance) {
            power = 0;
        }
        else {
            power = Range.clip(pTerm + dTerm, -MAX_POWER,MAX_POWER);
        }

        //safety check to prevent wire boom boom here

        turretAdjusterServo.setPower(power);
        lastError = error;
    }
}*/
