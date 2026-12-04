package org.firstinspires.ftc.teamcode.config;

//#if flavor != competition
import com.bylazar.configurables.annotations.Configurable;
//#endif

import static org.firstinspires.ftc.teamcode.config.DriveConfig.DriveConfigPanels.*;
import androidx.annotation.NonNull;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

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

    // TODO: Map does not support DcMotorSimple.Direction
//#if flavor != competition
    @Configurable
//#endif
    @UtilityClass
    public class DriveDirPanels {
        public DcMotorSimple.Direction FLD = DcMotorSimple.Direction.REVERSE;
        public DcMotorSimple.Direction FRD = DcMotorSimple.Direction.FORWARD;
        public DcMotorSimple.Direction BLD = DcMotorSimple.Direction.REVERSE;
        public DcMotorSimple.Direction BRD = DcMotorSimple.Direction.FORWARD;
        public DcMotorSimple.Direction INTAKE = DcMotorSimple.Direction.FORWARD;

        public DcMotorSimple.Direction getDir(@NonNull String name) {
            return switch (name) {
                case "fld" -> FLD;
                case "frd" -> FRD;
                case "bld" -> BLD;
                case "brd" -> BRD;
                case "intake" -> INTAKE;
                default -> throw new IllegalArgumentException("Unexpected value: " + name);
            };
        }
    }

//#if flavor != competition
    @Configurable
//#endif
    @UtilityClass
    public class LaunchPanels {
        public double INTAKE_LOAD = 0.5;
        public double INTAKE_PUSH = -0.5;
        public double LAUNCH_FIRE = 0.7;
        public double LAUNCH_SUCK = -0.4;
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
