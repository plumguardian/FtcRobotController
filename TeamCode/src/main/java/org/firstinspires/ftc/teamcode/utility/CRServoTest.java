package org.firstinspires.ftc.teamcode.utility;

//#if flavor != competition
import com.bylazar.configurables.annotations.Configurable;
//#endif

import com.bylazar.telemetry.PanelsTelemetry;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.seattlesolvers.solverslib.hardware.motors.CRServoEx;

import org.firstinspires.ftc.teamcode.config.DualTelemetry;

import lombok.experimental.UtilityClass;

@Utility(name = "Continuous Rotation Servo Test", description = "Moves the provided servo")
public class CRServoTest extends OpMode {
    private CRServoEx servo;

//#if flavor != competition
    @Configurable
//#endif
    @UtilityClass
    private class CRServoTestPanels {
        public String ID = "testCRServo";
        public double speed = 0.4;
    }

    @Override
    public void init() {
//#if flavor != competition
        telemetry = new DualTelemetry(telemetry, PanelsTelemetry.INSTANCE.getFtcTelemetry());
//#endif

        for (LynxModule hub : hardwareMap.getAll(LynxModule.class))
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.AUTO);

        servo = new CRServoEx(hardwareMap, CRServoTestPanels.ID);

        telemetry.addData("Name", servo.getServo().getDeviceName());
        telemetry.update();
    }

    @Override
    public void loop() {
        servo.set(CRServoTestPanels.speed);
    }
}
