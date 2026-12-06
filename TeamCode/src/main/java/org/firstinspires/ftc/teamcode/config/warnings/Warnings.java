package org.firstinspires.ftc.teamcode.config.warnings;

import lombok.experimental.UtilityClass;

@UtilityClass
public class Warnings {
    public final Warning IMU = new Warning();
    public final WarningSet MOTOR_RPM = new WarningSet(11, .75f);
}
