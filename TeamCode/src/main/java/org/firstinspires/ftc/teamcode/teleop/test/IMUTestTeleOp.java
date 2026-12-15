package org.firstinspires.ftc.teamcode.teleop.test;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.utility.IMUTest;

@TeleOp(name = "IMU Test (TeleOp)", group = "Testing")
public class IMUTestTeleOp extends IMUTest {
    @Override
    public void init() {
        super.init();
        loop();
    }
}
