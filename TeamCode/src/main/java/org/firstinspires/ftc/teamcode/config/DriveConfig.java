package org.firstinspires.ftc.teamcode.config;

//#if flavor != competition
import com.bylazar.configurables.annotations.Configurable;
//#endif

import static org.firstinspires.ftc.teamcode.config.DriveConfig.DriveConfigPanels.RESET_YAW_TOGGLE;
import androidx.annotation.NonNull;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

public class DriveConfig {
    public static boolean OLD_RESET_YAW_TOGGLE = false;

//#if flavor != competition
    @Configurable
//#endif
    public static class DriveConfigPanels {
        public static boolean MOTORS_ACTIVE = true;
        public static boolean RESET_YAW_TOGGLE = false;
        public static boolean USE_PANELS_GAMEPAD = false;
    }

    // TODO: Map does not support DcMotorSimple.Direction
//#if flavor != competition
    @Configurable
//#endif
    public static class DriveDirPanels {
        public static DcMotorSimple.Direction FLD = DcMotorSimple.Direction.REVERSE;
        public static DcMotorSimple.Direction FRD = DcMotorSimple.Direction.FORWARD;
        public static DcMotorSimple.Direction BLD = DcMotorSimple.Direction.REVERSE;
        public static DcMotorSimple.Direction BRD = DcMotorSimple.Direction.FORWARD;
        public static DcMotorSimple.Direction INTAKE = DcMotorSimple.Direction.FORWARD;

        public static DcMotorSimple.Direction getDir(@NonNull String name) {
            return switch (name) {
                case "fld" -> FLD;
                case "frd" -> FRD;
                case "bld" -> BLD;
                case "brd" -> BRD;
                case "intake" -> INTAKE;
                default -> throw new IllegalStateException("Unexpected value: " + name);
            };
        }
    }

//#if flavor != competition
    @Configurable
//#endif
    public static class LaunchPanels {
        public static double INTAKE_LOAD = 0.5;
        public static double INTAKE_PUSH = -0.5;
        public static double LAUNCH_FIRE = 0.7;
        public static double LAUNCH_SUCK = -0.4;
    }

//#if flavor != competition
    @Configurable
//#endif
    public static class IMUPanels {
        public static double X = 103.6;
        public static double Y = 0.0;
        public static double Z = 5.22;
    }

//#if flavor != competition
    @Configurable
//#endif
    public static class EncoderConfigPanels {
        public static boolean useVelocityControl = false; // FIXME: seems to cause issues?
        public static boolean enableHardwareEncoders = false; // TODO: it seems all this does it enable velocity, so idk if I need this
        public static boolean useMotorExVelo = false;
    }

    @SuppressWarnings("UnusedReturnValue")
    public static boolean updateYawToggle() {
        OLD_RESET_YAW_TOGGLE = RESET_YAW_TOGGLE;
        return OLD_RESET_YAW_TOGGLE;
    }

    public static boolean updateAndCheckYawToggle() {
        final boolean result = RESET_YAW_TOGGLE != OLD_RESET_YAW_TOGGLE;
        updateYawToggle();
        return result;
    }
}
