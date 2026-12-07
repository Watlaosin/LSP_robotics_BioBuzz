package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.subsystems.shooter.Turret;

@TeleOp(
        name = "TeleOp - RED",
        group = "Competition Ready"
)
public class MainTeleOpRed extends MainTeleOp {

    @Override
    protected Turret.Alliance getAlliance() {
        return Turret.Alliance.RED;
    }
}