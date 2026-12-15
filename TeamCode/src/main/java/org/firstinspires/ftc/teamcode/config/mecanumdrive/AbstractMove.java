package org.firstinspires.ftc.teamcode.config.mecanumdrive;

//#if flavor != competition
import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
//#endif

import com.qualcomm.robotcore.hardware.IMU;
import com.seattlesolvers.solverslib.drivebase.MecanumDrive;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.config.DualTelemetry;
import org.firstinspires.ftc.teamcode.config.HardwareGetter;

import lombok.experimental.UtilityClass;
import lombok.val;

public abstract class AbstractMove extends OpMode {
    protected MecanumDrive mecanumDrive;
    protected IMU imu;

//#if flavor != competition
    @Configurable
//#endif
    @UtilityClass
    public class MoveToEndPanels {
        public double movePower = 0.5;
    }

    @Override
    public void init() {
//#if flavor != competition
        telemetry = new DualTelemetry(telemetry, PanelsTelemetry.INSTANCE.getFtcTelemetry());
//#endif

        for (LynxModule hub : hardwareMap.getAll(LynxModule.class))
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.AUTO);

        val hardwareGetter = new HardwareGetter(this);
        val motors = hardwareGetter.getMotors();

        mecanumDrive = new MecanumDrivePanels(
                false,
                motors.frontLeft(),
                motors.frontRight(),
                motors.backLeft(),
                motors.backRight(),
                telemetry
        );

        imu = hardwareGetter.getIMU();
        imu.resetYaw();
    }

    protected void log() {
        telemetry.addData("Yaw",
                imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES));
    }

    @Override
    public void init_loop() {
        log();
    }

    @Override
    public void loop() {
        log();
    }

    @Override
    public void stop() {
        mecanumDrive.stop();
    }
}
