package org.firstinspires.ftc.teamcode.auto.test;

//#if flavor != competition
import com.bylazar.telemetry.PanelsTelemetry;
import org.firstinspires.ftc.teamcode.config.DualTelemetry;
//#endif

import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.config.HardwareGetter;
import org.firstinspires.ftc.teamcode.teleop.DriveWithCamera;

import lombok.val;

@Autonomous(name = "Spin Test", group = "Testing")
public class SpinTest extends OpMode {
    private IMU imu;
    private double targetYaw;

    @Override
    public void init() {
//#if flavor != competition
        telemetry = new DualTelemetry(telemetry, PanelsTelemetry.INSTANCE.getFtcTelemetry());
//#endif

        for (LynxModule hub : hardwareMap.getAll(LynxModule.class))
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.AUTO);

        val hardwareGetter = new HardwareGetter(this);
        imu = hardwareGetter.getIMU();
        targetYaw = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
    }

    @Override
    public void loop() {
        val currentYaw = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
        val yawRate = imu.getRobotAngularVelocity(AngleUnit.DEGREES).zRotationRate;
        val error = Math.IEEEremainder(currentYaw - targetYaw, 360.0);

        val turnValue = (Math.abs(error) < DriveWithCamera.CameraAimPanels.turnDeadband
                && Math.abs(yawRate) < DriveWithCamera.CameraAimPanels.velocityDeadband)
                ? 0.0
                : error * DriveWithCamera.CameraAimPanels.Kp - yawRate * DriveWithCamera.CameraAimPanels.Kd;

        telemetry.addData("targetYaw", targetYaw);
        telemetry.addData("yaw", currentYaw);
        telemetry.addData("yawRate", yawRate);
        telemetry.addData("error", error);
        telemetry.addData("turn", turnValue);
    }
}
