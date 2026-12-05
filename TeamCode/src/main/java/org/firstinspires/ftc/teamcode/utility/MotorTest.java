package org.firstinspires.ftc.teamcode.utility;

//#if flavor != competition
import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import org.firstinspires.ftc.teamcode.config.DualTelemetry;
//#endif

import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;

import lombok.experimental.UtilityClass;

@Utility(name = "Motor Test", description = "Moves the provided motor")
public class MotorTest extends OpMode {
    private MotorEx motor;

//#if flavor != competition
    @Configurable
//#endif
    @UtilityClass
    private class MotorTestPanels {
        public String ID = "testMotor";
        public double speed = 0.4;
    }

    @Override
    public void init() {
//#if flavor != competition
        telemetry = new DualTelemetry(telemetry, PanelsTelemetry.INSTANCE.getFtcTelemetry());
//#endif

        for (LynxModule hub : hardwareMap.getAll(LynxModule.class))
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.AUTO);

        motor = new MotorEx(hardwareMap, MotorTestPanels.ID);
        motor.setInverted(false);
        motor.setZeroPowerBehavior(Motor.ZeroPowerBehavior.BRAKE);
        motor.stopAndResetEncoder();
        motor.setRunMode(Motor.RunMode.RawPower);

        telemetry.addData("Name", motor.motor.getDeviceName());
        telemetry.update();
    }

    @Override
    public void loop() {
        telemetry.addData("Position", motor.encoder.getPosition());
        telemetry.addData("Corrected Velocity", motor.encoder.getCorrectedVelocity());
        telemetry.addData("Raw Velocity", motor.encoder.getRawVelocity());
        telemetry.addData("Internal Velocity", motor.getVelocity());
        telemetry.update();
        motor.set(MotorTestPanels.speed);
    }
}
