package org.firstinspires.ftc.teamcode.auto.test;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.utility.IMUTest;

@Autonomous(name = "IMU Test (Auto)", group = "Testing")
public class IMUTestAuto extends IMUTest {
    @Override
    public void init() {
        super.init();
        imu.resetYaw();
    }

    @Override
    public void init_loop() {
        loop();
    }
}
