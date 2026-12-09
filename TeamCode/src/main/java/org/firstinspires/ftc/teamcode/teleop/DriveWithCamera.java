package org.firstinspires.ftc.teamcode.teleop;

import static org.firstinspires.ftc.teamcode.config.DriveConfig.DriveConfigPanels.*;
import static org.firstinspires.ftc.teamcode.config.DriveConfig.EncoderConfigPanels.*;

//#if type != release
import static org.firstinspires.ftc.teamcode.config.MessageConfig.*;
//#endif

import androidx.annotation.NonNull;

//#if flavor != competition
import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.gamepad.PanelsGamepad;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import org.firstinspires.ftc.teamcode.config.DualTelemetry;
import org.firstinspires.ftc.teamcode.config.mecanumdrive.MecanumDrivePanels;
//#endif

import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.seattlesolvers.solverslib.drivebase.MecanumDrive;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;
import com.seattlesolvers.solverslib.hardware.servos.ServoEx;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.config.DriveConfig;
import org.firstinspires.ftc.teamcode.config.camera.CameraOpMode;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import lombok.val;

@TeleOp(name = "Drive (Camera)", group = "TeleOp")
public class DriveWithCamera extends CameraOpMode<AprilTagProcessor> {
    private MecanumDrive mecanumDrive;
    private IMU imu;
    private DcMotorEx launch;
    private double launchTicks;
    private MotorEx intake;
    private ServoEx arm;
    private GamepadEx gamepad;
//#if flavor != competition
    private TelemetryManager.TelemetryWrapper panelsTelemetry;
//#endif
    private double currentYaw;
    private double targetYaw;
    private int continueIntake;

//#if flavor != competition
    @Configurable
//#endif
    private static class CameraAimPanels {
        public static double Kp = 0.04;
        public static double turnDeadband = 1.0;
        public static char target = 'B';
    }

    public DriveWithCamera() {
        super(hardwareGetter -> hardwareGetter
                .visionBuilder()
                .angleUnit(AngleUnit.DEGREES)
                .get()
        );
    }

    @Override
    public void init() {
//#if flavor != competition
        panelsTelemetry = PanelsTelemetry.INSTANCE.getFtcTelemetry();
        telemetry = new DualTelemetry(telemetry, panelsTelemetry);
//#endif

        for (LynxModule hub : hardwareMap.getAll(LynxModule.class))
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.AUTO);

        val hardwareGetter = super.initHardware();
        val motors = hardwareGetter.getMotors();
        val frontLeftDrive = motors.frontLeft();
        val frontRightDrive = motors.frontRight();
        val backLeftDrive = motors.backLeft();
        val backRightDrive = motors.backRight();

//#if type != release
        // TODO: compare motor.getMotorType().getAchieveableMaxTicksPerSecond(); and gobildaType.getAchievableMaxTicksPerSecond();
        telemetry.addLine(backRightDrive.motor.getMotorType().getAchieveableMaxTicksPerSecond() + " | " + hardwareGetter.getMotorRpm(DriveConfig.MotorName.BRD).getAchievableMaxTicksPerSecond()); // TODO: delete
//#endif

        if (useVelocityControl) {
            telemetry.addLine("Using velocity control");
            frontLeftDrive.setRunMode(Motor.RunMode.VelocityControl);
            frontRightDrive.setRunMode(Motor.RunMode.VelocityControl);
            backLeftDrive.setRunMode(Motor.RunMode.VelocityControl);
            backRightDrive.setRunMode(Motor.RunMode.VelocityControl);
        } else {
            telemetry.addLine("Using raw power");
            frontLeftDrive.setRunMode(Motor.RunMode.RawPower);
            frontRightDrive.setRunMode(Motor.RunMode.RawPower);
            backLeftDrive.setRunMode(Motor.RunMode.RawPower);
            backRightDrive.setRunMode(Motor.RunMode.RawPower);
        }

        if (enableHardwareEncoders || useMotorExVelo && useVelocityControl) {
            telemetry.addLine("Using hardware encoders");
            frontLeftDrive.motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            frontRightDrive.motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            backLeftDrive.motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            backRightDrive.motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        } else
            telemetry.addLine("Not using hardware encoders");

        telemetry.update();

        frontLeftDrive.setCachingTolerance(0.00005);
        frontRightDrive.setCachingTolerance(0.00005);
        backLeftDrive.setCachingTolerance(0.00005);
        backRightDrive.setCachingTolerance(0.00005);

        /*
        // TODO: Find
        // Only needed for !useMotorExVelo && useVelocityControl
        frontLeftDrive.setVeloCoefficients();
        frontRightDrive.setVeloCoefficients();
        backLeftDrive.setVeloCoefficients();
        backRightDrive.setVeloCoefficients();

        frontLeftDrive.setFeedforwardCoefficients();
        frontRightDrive.setFeedforwardCoefficients();
        backLeftDrive.setFeedforwardCoefficients();
        backRightDrive.setFeedforwardCoefficients();
        */

        mecanumDrive =
//#if flavor != competition
                new MecanumDrivePanels(false, frontLeftDrive, frontRightDrive, backLeftDrive, backRightDrive, PanelsTelemetry.INSTANCE.getFtcTelemetry());
//#else
//$$                 new MecanumDrive(false, frontLeftDrive, frontRightDrive, backLeftDrive, backRightDrive);
//#endif

        imu = hardwareGetter.getIMU();
        currentYaw = imu.getRobotYawPitchRollAngles().getYaw();
        telemetry.addData("Yaw", currentYaw);
        targetYaw = 0.0;

        launch = hardwareMap.get(DcMotorEx.class, DriveConfig.MotorName.LAUNCH.name);
        launch.setDirection(DriveConfig.MotorConfig.motorDirMap.get(DriveConfig.MotorName.LAUNCH));
        launch.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        launch.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        launch.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        launchTicks = launch.getMotorType().getAchieveableMaxTicksPerSecond();
//#if flavor != competition
        telemetry.addData("RPM", launch.getMotorType().getMaxRPM());
        telemetry.addData("ticks/second", launchTicks);
        telemetry.addData("SolversLib ticks/second", hardwareGetter.getMotorRpm(DriveConfig.MotorName.LAUNCH).getAchievableMaxTicksPerSecond());
//#endif

        intake = hardwareGetter.getMotor(DriveConfig.MotorName.INTAKE);
        continueIntake = 0;

        arm = new ServoEx(hardwareMap, "arm", 300.0)
                .setInverted(false)
                .setPwm(new PwmControl.PwmRange(500.0, 2500.0));

//#if flavor != competition
        if (USE_PANELS_GAMEPAD) {
            gamepad = new GamepadEx(PanelsGamepad.INSTANCE.getFirstManager().getAsFTCGamepad());
            telemetry.addLine("Using online gamepad");
        } else
//#endif
            gamepad = new GamepadEx(gamepad1);

        telemetry.update();
    }

    @Override
    public void start() {
        super.start();
        DriveConfig.updateYawToggle();
    }

    @Override
    public void loop() {
//#if flavor != competition
        if (USE_PANELS_GAMEPAD) {
            gamepad.gamepad = PanelsGamepad.INSTANCE.getFirstManager().getAsFTCGamepad();
            telemetry.addLine("Using online gamepad");
        }
//#endif

        gamepad.readButtons();

        if (gamepad.wasJustPressed(GamepadKeys.Button.OPTIONS))
            CameraAimPanels.target = CameraAimPanels.target == 'B' ? 'R' : 'B';

//#if flavor != competition
        if (DriveConfig.updateAndCheckYawToggle()) {
            telemetry.addLine("IMU reset (panels)");
            imu.resetYaw();
        }
//#endif

//#if type != release
        printMessage(telemetry);
//#endif

        if (gamepad.getButton(GamepadKeys.Button.SHARE)) {
            telemetry.addLine("IMU reset");
            imu.resetYaw();
        }

        val angles = imu.getRobotYawPitchRollAngles();
        currentYaw = angles.getYaw(AngleUnit.DEGREES);

        super.loop();

        telemetry.addLine("Press SHARE to reset Yaw");
        telemetry.addLine("Press OPTION to swap targets");
        telemetry.addLine("Press TRACKPAD to aim");
        telemetry.addLine("Hold left bumper to drive robot centric");
        telemetry.addLine("Hold right bumper to square the speed");
        telemetry.addLine("Left joystick moves the robot");
        telemetry.addLine("Right joystick turns the robot");
        telemetry.addLine("Dpad up/down changes launch speed by .1");
        telemetry.addLine("Dpad left/right changes launch speed by .01");
        telemetry.addLine("Press CROSS to shoot (launch)");
        telemetry.addLine("Press SQUARE to suck (launch)");
        telemetry.addLine("Press TRIANGLE to push (arm)");
        telemetry.addLine("Press CIRCLE to load (intake & arm)");
        telemetry.addLine("Press PS to eject (intake & arm)");
        telemetry.addData("Target", CameraAimPanels.target);

//#if flavor != competition
        panelsTelemetry.addData("yaw", currentYaw);
        panelsTelemetry.addData("pitch", angles.getPitch(AngleUnit.DEGREES));
        panelsTelemetry.addData("roll", angles.getRoll(AngleUnit.DEGREES));
//#endif

        if (!MOTORS_ACTIVE) {
            mecanumDrive.stop();
        } else if (gamepad.getButton(GamepadKeys.Button.TOUCHPAD)) {
            val error = Math.IEEEremainder(currentYaw - targetYaw, 360.0);

            val turnValue = Math.abs(error) < CameraAimPanels.turnDeadband
                    ? 0.0
                    : error * CameraAimPanels.Kp;

            mecanumDrive.driveRobotCentric(
                    0.0, 0.0,
                    turnValue,
                    gamepad.getButton(GamepadKeys.Button.RIGHT_BUMPER)
            );
        } else if (gamepad.getButton(GamepadKeys.Button.LEFT_BUMPER)) {
            mecanumDrive.driveRobotCentric(
                    gamepad.getLeftX(), gamepad.getLeftY(),
                    gamepad.getRightX(),
                    gamepad.getButton(GamepadKeys.Button.RIGHT_BUMPER)
            );
        } else {
            mecanumDrive.driveFieldCentric(
                    gamepad.getLeftX(), gamepad.getLeftY(),
                    gamepad.getRightX(), currentYaw,
                    gamepad.getButton(GamepadKeys.Button.RIGHT_BUMPER)
            );
        }

        // TODO: does this break panels?
        if (gamepad.wasJustPressed(GamepadKeys.Button.DPAD_RIGHT))
            DriveConfig.LaunchPanels.LAUNCH_FIRE += 0.01;
        if (gamepad.wasJustPressed(GamepadKeys.Button.DPAD_LEFT))
            DriveConfig.LaunchPanels.LAUNCH_FIRE -= 0.01;
        if (gamepad.wasJustPressed(GamepadKeys.Button.DPAD_UP))
            DriveConfig.LaunchPanels.LAUNCH_FIRE += 0.1;
        if (gamepad.wasJustPressed(GamepadKeys.Button.DPAD_DOWN))
            DriveConfig.LaunchPanels.LAUNCH_FIRE -= 0.1;

        telemetry.addData("Shooting speed", DriveConfig.LaunchPanels.LAUNCH_FIRE);

        double speed;
        if (gamepad.getButton(GamepadKeys.Button.CROSS))
            speed = DriveConfig.LaunchPanels.LAUNCH_FIRE;
        else if (gamepad.getButton(GamepadKeys.Button.SQUARE))
            speed = DriveConfig.LaunchPanels.LAUNCH_SUCK;
        else
            speed = 0.0;
        launch.setVelocity(speed * launchTicks);
//#if flavor != competition
        panelsTelemetry.addData("Launch pos", launch.getCurrentPosition());
        panelsTelemetry.addData("Launch target pos", launch.getTargetPosition());
        panelsTelemetry.addData("Launch velo", launch.getVelocity());
//#endif

        final boolean circle = gamepad.getButton(GamepadKeys.Button.CIRCLE);
        if (circle)
            continueIntake = DriveConfig.LaunchPanels.INTAKE_DECAY;
        else
            continueIntake--;

        final boolean ps = gamepad.getButton(GamepadKeys.Button.PS);
        if (circle || continueIntake > 0)
            speed = DriveConfig.LaunchPanels.INTAKE_LOAD;
        else if (ps)
            speed = DriveConfig.LaunchPanels.INTAKE_EJECT;
        else
            speed = 0.0;
        intake.set(speed);

        final double angle;
        if (circle || ps)
            angle = DriveConfig.LaunchPanels.ARM_LOAD;
        else if (gamepad.getButton(GamepadKeys.Button.TRIANGLE))
            angle = DriveConfig.LaunchPanels.ARM_FIRE;
        else
            angle = DriveConfig.LaunchPanels.ARM_NEUTRAL;
        arm.set(angle);
    }

    @Override
    protected boolean processCluster(@NonNull AprilTagClusterDetection detection) {
        if (detection.metadata == null
                || detection.metadata.name.charAt(0) != CameraAimPanels.target
                || Math.abs(detection.ftcPose.roll) >= 90.0)
            return false;

        targetYaw = currentYaw + detection.ftcPose.bearing;

        telemetry.addLine();
        telemetry.addData("name", detection.metadata.name);
        telemetry.addData("dist (in)", DistanceUnit.INCH.fromUnit(detection.metadata.distanceUnit, detection.ftcPose.range));
        telemetry.addData("alignment", detection.ftcPose.yaw);
        telemetry.addData("bearing", detection.ftcPose.bearing);
        telemetry.addLine();

        return true;
    }
}
