package org.firstinspires.ftc.teamcode.subsystems.feeder;

import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.hardware.RobotHardware;

public class ShooterBoost {
    private static final double LEFT_DEG = -30.0;
    private static final double RIGHT_DEG = 59.0;

    private static final double MIN_POS = 0.0;
    private static final double MAX_POS = 1.0;

    // Timing and cycle limits
    private static final double BOOST_INTERVAL_SECONDS = 0.2;
    private static final int MIN_CYCLES = 1;
    private static final int MAX_CYCLES = 100;

    private final Servo shooterBoost;
    private final ElapsedTime boostTimer = new ElapsedTime();

    private int targetCycles = 90; // Adjustable between 1 and 100
    private int completedCycles = 0;
    private boolean isBoostExtended = false;
    private boolean isBoostLooping = false;

    public ShooterBoost(RobotHardware hardware) {
        shooterBoost = hardware.ShooterBoost;
        setPosition(0);
    }

    public void setPosition(double degree) {
        degree = Range.clip(degree, LEFT_DEG, RIGHT_DEG);
        double fraction = (degree - LEFT_DEG) / (RIGHT_DEG - LEFT_DEG);
        double position = MIN_POS + fraction * (MAX_POS - MIN_POS);
        shooterBoost.setPosition(position);
    }

    public double getPosition() {
        return shooterBoost.getPosition();
    }

    public void setRawPosition(double position) {
        shooterBoost.setPosition(Range.clip(position, 0.0, 1.0));
    }

    // Set cycle count directly (clamped 1 - 5)
    public void setBoostCycles(int cycles) {
        targetCycles = Range.clip(cycles, MIN_CYCLES, MAX_CYCLES);
    }

    public void increaseCycles() {
        setBoostCycles(targetCycles + 1);
    }

    public void decreaseCycles() {
        setBoostCycles(targetCycles - 1);
    }

    public int getBoostCycles() {
        return targetCycles;
    }

    public boolean isLooping() {
        return isBoostLooping;
    }

    // Starts the push/pull sequence
    public void startBoostLoop() {
        completedCycles = 0;
        isBoostLooping = true;
        isBoostExtended = true;
        setRawPosition(1.0); // Immediate first push
        boostTimer.reset();
    }

    // Manually stops the loop and retracts the servo
    public void stopBoostLoop() {
        isBoostLooping = false;
        isBoostExtended = false;
        setRawPosition(0.0);
    }

    // Call this every cycle in your TeleOp loop()
    public void loopBoostServo() {
        if (!isBoostLooping) {
            return;
        }

        if (boostTimer.seconds() >= BOOST_INTERVAL_SECONDS) {
            if (isBoostExtended) {
                // Pull back and count 1 completed cycle
                setRawPosition(0.0);
                isBoostExtended = false;
                completedCycles++;
                boostTimer.reset();

                // Stop if we've finished the target number of cycles
                if (completedCycles >= targetCycles) {
                    isBoostLooping = false;
                    setPosition(0);
                }
            } else {
                // Push out for the next cycle
                setRawPosition(1.0);
                isBoostExtended = true;
                boostTimer.reset();
            }
        }
    }
}