
package org.firstinspires.ftc.teamcode.subsystems.shooter;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.Position;

public class HiveTracker {

    private LLResultTypes.FiducialResult bestTag;
    private double distance = Double.NaN;

    public void update(LLResult result, Turret.Alliance alliance) {

        bestTag = null;
        distance = Double.NaN;

        if (result == null || !result.isValid()
                || result.getStaleness() > 150
                || result.getPipelineIndex() != 0) {
            return;
        }

        double smallestTx = Double.MAX_VALUE;

        for (LLResultTypes.FiducialResult tag
                : result.getFiducialResults()) {

            int id = tag.getFiducialId();

            boolean correctAlliance =
                    alliance == Turret.Alliance.RED
                            ? id >= 30 && id <= 37
                            : id >= 38 && id <= 45;

            if (!correctAlliance) continue;

            double tx = Math.abs(tag.getTargetXDegrees());

            if (tx < smallestTx) {
                smallestTx = tx;
                bestTag = tag;
            }
        }

        if (bestTag == null) return;

        Pose3D pose = bestTag.getTargetPoseCameraSpace();

        if (pose == null || pose.getPosition() == null) return;

        Position p = pose.getPosition()
                .toUnit(DistanceUnit.METER);

        double measuredDistance = Math.sqrt(
                p.x * p.x +
                        p.y * p.y +
                        p.z * p.z
        );

        if (Double.isFinite(measuredDistance)
                && measuredDistance > 0) {
            distance = measuredDistance;
        }
    }

    public boolean hasTarget() {
        return bestTag != null
                && Double.isFinite(distance);
    }

    public double getDistance() {
        return distance;
    }

    public double getTx() {
        return bestTag == null
                ? Double.NaN
                : bestTag.getTargetXDegrees();
    }

    public int getTagId() {
        return bestTag == null
                ? -1
                : bestTag.getFiducialId();
    }

    public LLResultTypes.FiducialResult getBestTag() {
        return bestTag;
    }
}
