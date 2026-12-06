package org.firstinspires.ftc.teamcode.utility;

//#if flavor != competition
import com.bylazar.telemetry.PanelsTelemetry;
import org.firstinspires.ftc.teamcode.config.DualTelemetry;
//#endif

import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.config.HardwareGetter;

import lombok.val;

@Utility(name = "IMU Test", description = "Bare-bones test of the IMU")
public class IMUTest extends OpMode {
    protected IMU imu;

    @Override
    public void init() {
//#if flavor != competition
        telemetry = new DualTelemetry(telemetry, PanelsTelemetry.INSTANCE.getFtcTelemetry());
//#endif

        for (LynxModule hub : hardwareMap.getAll(LynxModule.class))
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.AUTO);

        val hardwareGetter = new HardwareGetter(hardwareMap, telemetry);
        imu = hardwareGetter.getIMU();
    }

    @Override
    public void loop() {
        telemetry.addData("Yaw", imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES));
    }
}
