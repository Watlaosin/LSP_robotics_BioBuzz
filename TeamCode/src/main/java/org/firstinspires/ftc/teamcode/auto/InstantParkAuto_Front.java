package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

@Autonomous(name="Instant Park Auto - Front")
public class InstantParkAuto_Front extends InstantParkAuto {

    @Override
    protected long getDrivems() {
        return 300;
    }
}
