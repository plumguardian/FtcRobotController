package org.firstinspires.ftc.teamcode.config;

//#if flavor != competition
import com.bylazar.configurables.annotations.Configurable;
//#endif

import static org.firstinspires.ftc.teamcode.config.DriveConfig.DriveConfigPanels.*;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.seattlesolvers.solverslib.hardware.motors.Motor;

import java.util.HashMap;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.experimental.UtilityClass;

@UtilityClass
public class DriveConfig {
    public boolean OLD_RESET_YAW_TOGGLE = false;

//#if flavor != competition
    @Configurable
//#endif
    @UtilityClass
    public class DriveConfigPanels {
        public boolean MOTORS_ACTIVE = true;
        public boolean RESET_YAW_TOGGLE = false;
        public boolean USE_PANELS_GAMEPAD = false;
    }

    @AllArgsConstructor
    public enum MotorName {
        FLD("fld"),
        FRD("frd"),
        BLD("bld"),
        BRD("brd"),
        LAUNCH("launch"),
        INTAKE("intake");

        public final String name;
    }

    // TODO: Map does not support DcMotorSimple.Direction
//#if flavor != competition
    @Configurable
//#endif
    @UtilityClass
    public class MotorConfig {
        public Map<MotorName, DcMotorSimple.Direction> motorDirMap = new HashMap<>(Map.of(
                MotorName.FLD, DcMotorSimple.Direction.REVERSE,
                MotorName.FRD, DcMotorSimple.Direction.FORWARD,
                MotorName.BLD, DcMotorSimple.Direction.REVERSE,
                MotorName.BRD, DcMotorSimple.Direction.FORWARD,
                MotorName.LAUNCH, DcMotorSimple.Direction.FORWARD,
                MotorName.INTAKE, DcMotorSimple.Direction.FORWARD
        ));

        public Map<MotorName, Motor.GoBILDA> motorRpmMap = new HashMap<>(Map.of(
                MotorName.FLD, Motor.GoBILDA.RPM_312,
                MotorName.FRD, Motor.GoBILDA.RPM_312,
                MotorName.BLD, Motor.GoBILDA.RPM_312,
                MotorName.BRD, Motor.GoBILDA.RPM_312,
                MotorName.LAUNCH, Motor.GoBILDA.BARE,
                MotorName.INTAKE, Motor.GoBILDA.BARE
        ));
    }

//#if flavor != competition
    @Configurable
//#endif
    @UtilityClass
    public class LaunchPanels {
        public double INTAKE_LOAD = 0.5;
        public double INTAKE_EJECT = -0.4;
        public double LAUNCH_FIRE = 0.7;
        public double LAUNCH_SUCK = -0.4;
        public double ARM_LOAD = 65.0;
        public double ARM_NEUTRAL = 120.0;
        public double ARM_FIRE = 152.0;
        public int INTAKE_DECAY = 10;
    }

//#if flavor != competition
    @Configurable
//#endif
    @UtilityClass
    public class IMUPanels {
        public double X = 103.6;
        public double Y = 0.0;
        public double Z = 5.22;
    }

//#if flavor != competition
    @Configurable
//#endif
    @UtilityClass
    public class EncoderConfigPanels {
        public boolean useVelocityControl = false; // FIXME: seems to cause issues?
        public boolean enableHardwareEncoders = false; // TODO: it seems all this does it enable velocity, so idk if I need this
        public boolean useMotorExVelo = false;
    }

    @SuppressWarnings("UnusedReturnValue")
    public boolean updateYawToggle() {
        OLD_RESET_YAW_TOGGLE = RESET_YAW_TOGGLE;
        return OLD_RESET_YAW_TOGGLE;
    }

    public boolean updateAndCheckYawToggle() {
        final boolean result = RESET_YAW_TOGGLE != OLD_RESET_YAW_TOGGLE;
        updateYawToggle();
        return result;
    }
}
