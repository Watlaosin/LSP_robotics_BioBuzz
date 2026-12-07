package org.firstinspires.ftc.teamcode.subsystems.shooter;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.hardware.RobotHardware;

import java.util.List;

public class Turret {
    public enum Alliance {
        RED,
        BLUE
    }

    private static final int RED_MIN_ID = 30;
    private static final int RED_MAX_ID = 37;
    private static final int BLUE_MIN_ID = 38;
    private static final int BLUE_MAX_ID = 45;

    public static final double MIN_ANGLE_DEG = -90.0;
    public static final double MAX_ANGLE_DEG = 90.0;
    public static double TURRET_SPEED_DEG_PER_SEC = 180.0;
    public static final double POWER_DEADBAND = 0.06;
    public static final double MAX_DELTA_TIME_SEC = 0.1;
    public static final double MAX_CONTINUOUS_RUN_TIME_SEC = 1.5;
    public static final double RUN_TIMER_POWER_THRESHOLD = 0.15;
    public static final double OVERRIDE_POWER_SCALE = 0.4;
    public static final double NOMINAL_VOLTAGE = 12.5;

    private final CRServo turretAdjusterServo;

    private Alliance targetAlliance = Alliance.RED;
    private double kD;
    private double kP;
    private double goalX = 0.0;
    private double lastError = 0;
    private double angleTolerance = 1.5;
    private final double MAX_POWER = 1.0;
    private double power = 0;
    private final ElapsedTime timer = new ElapsedTime();

    // State fields for software angle limiting & dead reckoning
    private double estimatedAngle = 0.0;
    private long lastUpdateTimeNs = 0;
    private double continuousRunTimeSec = 0.0;
    private int lastRunDirection = 0; // -1, 0, +1
    private int timedOutDirection = 0; // -1, 0, +1
    private double lastAppliedPower = 0.0;

    public Turret(RobotHardware hardware) {
        turretAdjusterServo = hardware.turretAdjusterServo;
    }

    public void setAlliance(Alliance alliance) {
        this.targetAlliance = alliance;
        this.lastError = 0;
    }

    public Alliance getAlliance() {
        return targetAlliance;
    }

    public void toggleAlliance() {
        targetAlliance = (targetAlliance == Alliance.RED) ? Alliance.BLUE : Alliance.RED;
        lastError = 0;
    }

    private boolean isTargetAllianceTag(int id) {
        if (targetAlliance == Alliance.RED) {
            return id >= RED_MIN_ID && id <= RED_MAX_ID;
        } else {
            return id >= BLUE_MIN_ID && id <= BLUE_MAX_ID;
        }
    }

    public void resetTimer() {
        timer.reset();
        lastUpdateTimeNs = System.nanoTime();
    }

    public void resetAngle() {
        estimatedAngle = 0.0;
        continuousRunTimeSec = 0.0;
        lastRunDirection = 0;
        timedOutDirection = 0;
    }

    public void setPower(double power) {
        setPower(power, false);
    }

    public void setPower(double requestedPower, boolean overrideLimits) {
        long now = System.nanoTime();
        double deltaTime = 0.0;
        if (lastUpdateTimeNs > 0) {
            deltaTime = (now - lastUpdateTimeNs) / 1e9;
            deltaTime = Math.min(deltaTime, MAX_DELTA_TIME_SEC);
        }
        lastUpdateTimeNs = now;

        applyAngleLimits(requestedPower, deltaTime, overrideLimits);
    }

    private void applyAngleLimits(double requestedPower, double deltaTime, boolean overrideLimits) {
        double clampedReq = Range.clip(requestedPower, -1.0, 1.0);
        double appliedPower = clampedReq;

        // 1. Deadband filter
        if (Math.abs(appliedPower) < POWER_DEADBAND) {
            appliedPower = 0.0;
        }

        if (overrideLimits) {
            // 2. Manual override path
            appliedPower = appliedPower * OVERRIDE_POWER_SCALE;
            timedOutDirection = 0;
            continuousRunTimeSec = 0.0;
        } else {
            // 3. Passive soft-stop at ±90°
            if (estimatedAngle <= MIN_ANGLE_DEG && appliedPower < 0) {
                appliedPower = 0.0;
            } else if (estimatedAngle >= MAX_ANGLE_DEG && appliedPower > 0) {
                appliedPower = 0.0;
            }

            // 4. Directional run-time safety timeout
            int currentDir = (appliedPower > 0) ? 1 : ((appliedPower < 0) ? -1 : 0);

            if (currentDir == 0 || currentDir != lastRunDirection) {
                continuousRunTimeSec = 0.0;
            }

            if (currentDir != 0 && currentDir == -timedOutDirection) {
                timedOutDirection = 0;
            }

            if (Math.abs(appliedPower) >= RUN_TIMER_POWER_THRESHOLD) {
                continuousRunTimeSec += deltaTime;
            }

            if (continuousRunTimeSec >= MAX_CONTINUOUS_RUN_TIME_SEC && currentDir != 0) {
                timedOutDirection = currentDir;
            }

            if (currentDir != 0 && currentDir == timedOutDirection) {
                appliedPower = 0.0;
            }

            lastRunDirection = currentDir;
        }

        // 5. Post-clamp integration and hard angle clamping
        if (deltaTime > 0) {
            estimatedAngle += appliedPower * TURRET_SPEED_DEG_PER_SEC * deltaTime;
        }

        if (!overrideLimits) {
            estimatedAngle = Range.clip(estimatedAngle, MIN_ANGLE_DEG, MAX_ANGLE_DEG);
        }

        turretAdjusterServo.setPower(appliedPower);
        lastAppliedPower = appliedPower;
    }

    public void stop() {
        setPower(0.0, false);
    }

    public void setKP(double newKP) {
        kP = newKP;
    }

    public double getKP() {
        return kP;
    }

    public void setKD(double newKD) {
        kD = newKD;
    }

    public double getKD() {
        return kD;
    }

    public void update(LLResult result) {
        double deltatime = timer.seconds();
        timer.reset();

        if (result == null || !result.isValid()) {
            setPower(0.0, false);
            lastError = 0;
            return;
        }

        // Find the valid AprilTag for the active alliance closest to the crosshair
        LLResultTypes.FiducialResult bestTag = null;
        double smallestAbsTx = Double.MAX_VALUE;

        List<LLResultTypes.FiducialResult> fiducials = result.getFiducialResults();
        if (fiducials != null) {
            for (LLResultTypes.FiducialResult tag : fiducials) {
                int id = tag.getFiducialId();
                if (isTargetAllianceTag(id)) {
                    double absTx = Math.abs(tag.getTargetXDegrees());
                    if (absTx < smallestAbsTx) {
                        smallestAbsTx = absTx;
                        bestTag = tag;
                    }
                }
            }
        }

        // Stop if no AprilTag for the selected alliance is visible
        if (bestTag == null) {
            setPower(0.0, false);
            lastError = 0;
            return;
        }

        double error = goalX - bestTag.getTargetXDegrees();
        double pTerm = error * kP;

        double dTerm = 0;
        if (deltatime > 0) {
            dTerm = ((error - lastError) / deltatime) * kD;
        }

        double trackingPower;
        if (Math.abs(error) < angleTolerance) {
            trackingPower = 0;
        } else {
            trackingPower = Range.clip(pTerm + dTerm, -MAX_POWER, MAX_POWER);
        }

        power = trackingPower;
        setPower(trackingPower, false);
        lastError = error;
    }

    // Telemetry and state getters
    public double getEstimatedAngle() {
        return estimatedAngle;
    }

    public double getLastAppliedPower() {
        return lastAppliedPower;
    }

    public boolean isAtMinLimit() {
        return estimatedAngle <= MIN_ANGLE_DEG;
    }

    public boolean isAtMaxLimit() {
        return estimatedAngle >= MAX_ANGLE_DEG;
    }

    public boolean isTimedOut() {
        return timedOutDirection != 0;
    }

    public int getTimedOutDirection() {
        return timedOutDirection;
    }

    public double getContinuousRunTimeSec() {
        return continuousRunTimeSec;
    }
}