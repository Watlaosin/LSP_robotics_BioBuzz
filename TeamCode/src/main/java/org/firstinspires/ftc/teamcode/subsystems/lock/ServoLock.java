package org.firstinspires.ftc.teamcode.subsystems.lock;

import static java.lang.Math.max;
import static java.lang.Math.min;

import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.hardware.RobotHardware;

public class ServoLock {
    private Servo servo1;
    private Servo servo2;

    private static double[] minMaxServo1 = {};
    private static double[] minMaxServo2 = {};

    private static double increment = 0.2;

    private static double clampServo1(double value) {
        return min(max(value, minMaxServo1[1]), minMaxServo1[0]);
    }

    private static double clampServo2(double value) {
        return min(max(value, minMaxServo2[1]), minMaxServo2[0]);
    }


    public ServoLock(RobotHardware rb) {
         servo1 = rb.LockServo1;
         servo2 = rb.LockServo2;
     }

     public void up() {
         double pos1 = servo1.getPosition();
         double pos2 = servo2.getPosition();
         servo1.setPosition(pos1+increment);
         servo2.setPosition(pos2+increment);
     }

    public void down() {
        double[] pos = new double[2];
        pos[0] = servo1.getPosition();
        pos[1] = servo2.getPosition();
        servo1.setPosition(pos[0]-increment);
        servo2.setPosition(pos[1]-increment);
    }
}
