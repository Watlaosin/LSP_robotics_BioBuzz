package org.firstinspires.ftc.teamcode.teleop;

import android.annotation.SuppressLint;
import android.util.Size;

import com.qualcomm.hardware.limelightvision.LLStatus;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subsystems.objectdetection.ObjectVisionProcessor;
import org.firstinspires.ftc.vision.VisionPortal;

import java.util.List;

@TeleOp(
        name="VisionTestOp",
        group="Testing OpMode"
)
public class VisionTestOp extends OpMode {
    private VisionPortal portal;
    private ObjectVisionProcessor proc;
    private Limelight3A limelight;

    @Override
    public void init() {
        limelight = hardwareMap.get(Limelight3A.class, "webcam");
        proc = new ObjectVisionProcessor();
        portal = new VisionPortal.Builder()
                        .setCamera(limelight)


        telemetry.addLine("Camera Ready");
        telemetry.update();
    }

    @SuppressLint("DefaultLocale")
    @Override
    public void loop() {
        List<ObjectVisionProcessor.Detection> detections = proc.getLastDetection();

        telemetry.addData("Detected", detections.size());


        telemetry.addLine("Detections:");
        int index = 1;
        for (ObjectVisionProcessor.Detection detection : detections) {
            telemetry.addLine(String.format("%d", index));
            telemetry.addLine(String.format("Type: %s", detection.objectType.name()));
            telemetry.addLine(String.format("Distance: %.2f, %.2f deg", detection.distanceMM, detection.angleDegrees));
            telemetry.addLine(String.format("Center Position: (%.2f, %.2f)", detection.centerX, detection.centerY));

            index++;
        }

        telemetry.update();
    }
}
