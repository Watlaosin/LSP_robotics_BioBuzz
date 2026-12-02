package org.firstinspires.ftc.teamcode.subsystems.apriltag;

import androidx.annotation.Nullable;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes.FiducialResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.teamcode.hardware.RobotHardware;

import java.util.Collections;
import java.util.List;

public class Limelight {
    private final Limelight3A limelight;

    /**
     * [0] tx
     * [1] ty
     * [2] ta
     */
    private final double[] targetInfo = new double[3];
    private boolean targetFound;

    private List<FiducialResult> apriltagDetections;

    public Limelight(RobotHardware robot) {
        limelight = robot.Limelight;
        limelight.setPollRateHz(30);
        limelight.start();
    }

    public double getTx() { return targetInfo[0]; }
    public double getTy() { return targetInfo[1]; }
    public double getTa() { return targetInfo[2]; }

    public boolean found() { return targetFound; }

    public List<FiducialResult> getApriltagDetections() {
        return apriltagDetections;
    }

    public static final class AprilTagDataClass {
        public final int id;
        public final double x;
        public final double y;
        public final Pose3D robotPoseTargetSpace;
        public final Pose3D cameraPoseTargetSpace;
        public final Pose3D robotPoseFieldSpace;

        public AprilTagDataClass(FiducialResult res) {
            id = res.getFiducialId();
            x = res.getTargetXDegrees();
            y = res.getTargetYDegrees();
            robotPoseTargetSpace = res.getRobotPoseTargetSpace();
            cameraPoseTargetSpace = res.getCameraPoseTargetSpace();
            robotPoseFieldSpace = res.getRobotPoseFieldSpace();
        }
    }

    @Nullable
    public AprilTagDataClass getDetectionFromId(int id) {
        for (FiducialResult tag : apriltagDetections) {
            if (tag.getFiducialId() == id) return new AprilTagDataClass(tag);
        }
        return null;
    }

    public void refresh() {
        LLResult result = limelight.getLatestResult();
        if (result != null && result.isValid()) {
            targetInfo[0] = result.getTx();
            targetInfo[1] = result.getTy();
            targetInfo[2] = result.getTa();
            apriltagDetections = result.getFiducialResults();
            targetFound = true;
        } else {
            targetFound = false;
        }
    }
}
