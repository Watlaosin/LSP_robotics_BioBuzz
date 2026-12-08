
package org.firstinspires.ftc.teamcode.subsystems.shooter;

public class ShotCalculator {

    public static class Settings {

        public final double rpm;
        public final double servoPosition;

        public Settings(double rpm, double servoPosition) {
            this.rpm = rpm;
            this.servoPosition = servoPosition;
        }
    }

    // Columns:
    // Distance (m), RPM, Servo position
    //
    // Populate with mentor-approved robot calibration data,
    // sorted from nearest to farthest.

    private static final double[][] TABLE = {
            // Calibration data goes here.
    };

    public Settings calculate(double distance) {

        if (!Double.isFinite(distance) || TABLE.length < 2) {
            return null;
        }

        if (distance < TABLE[0][0]
                || distance > TABLE[TABLE.length - 1][0]) {
            return null;
        }

        for (int i = 0; i < TABLE.length - 1; i++) {

            double[] a = TABLE[i];
            double[] b = TABLE[i + 1];

            if (distance >= a[0] && distance <= b[0]) {

                double fraction =
                        (distance - a[0]) / (b[0] - a[0]);

                double rpm =
                        a[1] + fraction * (b[1] - a[1]);

                double servo =
                        a[2] + fraction * (b[2] - a[2]);

                if (!Double.isFinite(rpm)
                        || !Double.isFinite(servo)
                        || rpm <= 0
                        || servo < 0 || servo > 1) {
                    return null;
                }

                return new Settings(rpm, servo);
            }
        }

        return null;
    }


    public double calculateRPM(double distance) {

        // Reject invalid distance measurements
        if (!Double.isFinite(distance)) {
            return Double.NaN;
        }

        // Only accept distances within the tested range
        if (distance < 1.147 || distance > 1.489) {
            return Double.NaN;
        }

        // Linear equation
        return 438.5965 * distance + 2196.9298;
    }

}
