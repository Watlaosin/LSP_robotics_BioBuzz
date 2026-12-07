package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.subsystems.shooter.Turret;

@TeleOp(
        name = "TeleOp - BLUE",
        group = "Competition Ready"
)
public class MainTeleOpBlue extends MainTeleOp {

    @Override
    protected Turret.Alliance getAlliance() {
        return Turret.Alliance.BLUE;
    }
}