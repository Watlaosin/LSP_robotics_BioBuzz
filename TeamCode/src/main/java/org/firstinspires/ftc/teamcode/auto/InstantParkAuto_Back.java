package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

@Autonomous(name="Instant Park Auto - Back")
public class InstantParkAuto_Back extends InstantParkAuto {

    @Override
    protected long getDrivems() {
        return 1000;
    }
}
