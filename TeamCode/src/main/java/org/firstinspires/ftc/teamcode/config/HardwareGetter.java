package org.firstinspires.ftc.teamcode.config;

import android.util.Log;
import android.util.Size;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.qualcomm.ftcrobotcontroller.BuildConfig;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Position;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import org.firstinspires.ftc.teamcode.config.mecanumdrive.MotorExVelo;
import org.firstinspires.ftc.teamcode.config.warnings.Warnings;
import org.firstinspires.ftc.teamcode.vision.MultiSolverAprilTagProcessorBuilder;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.MultiSolverAprilTagProcessorAltImpl;
import org.firstinspires.ftc.vision.apriltag.MultiSolverAprilTagProcessorImpl;
import org.jetbrains.annotations.Contract;

import lombok.Builder;
import lombok.val;

@SuppressWarnings("unused")
public record HardwareGetter(
        HardwareMap hardwareMap,
        @Nullable Telemetry telemetry,
        boolean useMotorExVelo
) {
    public static final String TAG = HardwareGetter.class.getSimpleName();

    public HardwareGetter(final HardwareMap hardwareMap) {
        this(hardwareMap, null);
    }

    public HardwareGetter(final HardwareMap hardwareMap, @Nullable Telemetry telemetry) {
        this(hardwareMap, telemetry, DriveConfig.EncoderConfigPanels.useMotorExVelo);
    }

    public HardwareGetter(final HardwareMap hardwareMap, boolean useMotorExVelo) {
        this(hardwareMap, null, useMotorExVelo);
    }

    public HardwareGetter(@NonNull final OpMode opMode) {
        this(opMode.hardwareMap, opMode.telemetry);
    }

    public HardwareGetter(@NonNull final OpMode opMode, boolean useMotorExVelo) {
        this(opMode.hardwareMap, opMode.telemetry, useMotorExVelo);
    }

    public Motor.GoBILDA getMotorRpm(final DriveConfig.MotorName name) {
        final Motor.GoBILDA motor = DriveConfig.MotorConfig.motorRpmMap.get(name);

        val prefix = "Motor not in RPM map";
        val error = prefix + ": " + name.name;

        if (motor == null) {
            if (telemetry != null) {
                telemetry.addData(prefix, name);
                telemetry.update();
            }
            Log.w(TAG, error);
            Warnings.MOTOR_RPM.addWarning(error);

            return Motor.GoBILDA.NONE;
        }

        Warnings.MOTOR_RPM.removeWarning(error);
        return motor;
    }

    public record Vision<T extends AprilTagProcessor>(
            T aprilTagProcessor,
            VisionPortal visionPortal
    ) {}

    public record Motors(
            MotorEx frontLeft,
            MotorEx frontRight,
            MotorEx backLeft,
            MotorEx backRight
    ) {}

    @NonNull
    public IMU getIMU() {
        val imu = hardwareMap.get(IMU.class, "imu");

        val orientationOnRobot = new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.xyzOrientation(
                        DriveConfig.IMUPanels.X,
                        DriveConfig.IMUPanels.Y,
                        DriveConfig.IMUPanels.Z
                )
        );

        if (!imu.initialize(new IMU.Parameters(orientationOnRobot))) {
            val error = "IMU failed to init";
            if (telemetry != null) {
                telemetry.addLine(error);
                telemetry.update();
            }
            Log.w(TAG, error);
            Warnings.IMU.setGlobalWarning(error);
        } else {
            Warnings.IMU.clearGlobalWarning();
        }

        return imu;
    }

    @NonNull
    @Contract("_, _ -> new")
    @Builder(builderMethodName = "visionBuilder", buildMethodName = "get")
    public Vision<AprilTagProcessor> createVision(
            String webcamName,
            AngleUnit angleUnit
    ) {
        webcamName = webcamName == null ? "Webcam 1" : webcamName;
        angleUnit = angleUnit == null ? AngleUnit.RADIANS : angleUnit;

        final AprilTagProcessor aprilTagProcessor = new AprilTagProcessor.Builder()
                .setSuppressCalibrationWarnings(false)
                .setNumThreads(4)
                .setDrawAxes(BuildConfig.DEBUG)
                .setDrawCubeProjection(BuildConfig.DEBUG)
                .setDrawTagID(BuildConfig.DEBUG)
                .setDrawTagOutline(BuildConfig.DEBUG)
                .setCameraPose( // TODO: tune
                        new Position(
                                DistanceUnit.MM,
                                165.0, 0.0, 0.0,
                                0L
                        ),
                        new YawPitchRollAngles(
                                AngleUnit.DEGREES,
                                0.0, 44.0, 0.0,
                                0L
                        )
                )
                .setOutputUnits(DistanceUnit.INCH, angleUnit)
                .build();

        // TODO: test SQPNP, ITERATIVE, IPPE_SQUARE, and IPPE (BUILTIN and EPNP are not good for this use)
        aprilTagProcessor.setPoseSolver(AprilTagProcessor.PoseSolver.OPENCV_SQPNP);
        aprilTagProcessor.setDecimation(1.5F);

        // BuiltinCameraDirection.BACK can be used as a camera if it exists
        final VisionPortal visionPortal = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, webcamName))
                .addProcessors(aprilTagProcessor)
                .setShowStatsOverlay(BuildConfig.DEBUG)
                .setStreamFormat(VisionPortal.StreamFormat.MJPEG)
                .setCameraResolution(new Size(640, 480))
                .build();

        return new Vision<>(aprilTagProcessor, visionPortal);
    }

    @Deprecated
    @NonNull
    @Contract("_, _ -> new")
    @Builder(builderMethodName = "multiSolverVisionBuilder", buildMethodName = "getMultiSolver")
    public Vision<MultiSolverAprilTagProcessorImpl> createMultiSolverVision(
            String webcamName,
            AngleUnit angleUnit
    ) {
        webcamName = webcamName == null ? "Webcam 1" : webcamName;
        angleUnit = angleUnit == null ? AngleUnit.RADIANS : angleUnit;

        final MultiSolverAprilTagProcessorImpl aprilTagProcessor = new MultiSolverAprilTagProcessorBuilder()
                .setSuppressCalibrationWarnings(false)
                .setNumThreads(5)
                .setDrawAxes(BuildConfig.DEBUG)
                .setDrawCubeProjection(BuildConfig.DEBUG)
                .setDrawTagID(BuildConfig.DEBUG)
                .setDrawTagOutline(BuildConfig.DEBUG)
//                    .setCameraPose()
                .setOutputUnits(DistanceUnit.INCH, angleUnit)
                .build(MultiSolverAprilTagProcessorImpl::new);

        aprilTagProcessor.setDecimation(1.5F);

        // BuiltinCameraDirection.BACK can be used as a camera if it exists
        final VisionPortal visionPortal = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, webcamName))
                .addProcessors(aprilTagProcessor)
                .setShowStatsOverlay(BuildConfig.DEBUG)
                .setStreamFormat(VisionPortal.StreamFormat.MJPEG)
                .setCameraResolution(new Size(640, 480))
                .build();

        return new Vision<>(aprilTagProcessor, visionPortal);
    }

    @Deprecated
    @NonNull
    @Contract("_, _ -> new")
    @Builder(builderMethodName = "multiSolverAltVisionBuilder", buildMethodName = "getMultiSolverAlt")
    public Vision<MultiSolverAprilTagProcessorAltImpl> createMultiSolverAltVision(
            String webcamName,
            AngleUnit angleUnit
    ) {
        webcamName = webcamName == null ? "Webcam 1" : webcamName;
        angleUnit = angleUnit == null ? AngleUnit.RADIANS : angleUnit;

        final MultiSolverAprilTagProcessorAltImpl aprilTagProcessor = new MultiSolverAprilTagProcessorBuilder()
                .setSuppressCalibrationWarnings(false)
                .setNumThreads(5)
                .setDrawAxes(BuildConfig.DEBUG)
                .setDrawCubeProjection(BuildConfig.DEBUG)
                .setDrawTagID(BuildConfig.DEBUG)
                .setDrawTagOutline(BuildConfig.DEBUG)
//                    .setCameraPose()
                .setOutputUnits(DistanceUnit.INCH, angleUnit)
                .build(MultiSolverAprilTagProcessorAltImpl::new);

        aprilTagProcessor.setDecimation(1.5F);

        // BuiltinCameraDirection.BACK can be used as a camera if it exists
        final VisionPortal visionPortal = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, webcamName))
                .addProcessors(aprilTagProcessor)
                .setShowStatsOverlay(BuildConfig.DEBUG)
                .setStreamFormat(VisionPortal.StreamFormat.MJPEG)
                .setCameraResolution(new Size(640, 480))
                .build();

        return new Vision<>(aprilTagProcessor, visionPortal);
    }

    public void waitForVision(final VisionPortal visionPortal) throws InterruptedException {
        waitForVision(visionPortal, 50);
    }

    @SuppressWarnings("BusyWait")
    public void waitForVision(final VisionPortal visionPortal, final long sleepMillis) throws InterruptedException {
        if (telemetry != null) { // Only do one check instead of every loop
            while (visionPortal.getCameraState() != VisionPortal.CameraState.STREAMING) {
                telemetry.addData("Camera State", visionPortal.getCameraState());
                telemetry.update();
                Thread.sleep(sleepMillis);
            }
        } else {
            while (visionPortal.getCameraState() != VisionPortal.CameraState.STREAMING)
                Thread.sleep(sleepMillis);
        }
    }

    @NonNull
    @Contract("_ -> new")
    public MotorEx getMotor(final DriveConfig.MotorName name) {
        final MotorEx m = useMotorExVelo
                ? new MotorExVelo(hardwareMap, name.name, getMotorRpm(name))
                : new MotorEx(hardwareMap, name.name, getMotorRpm(name));
        m.setZeroPowerBehavior(Motor.ZeroPowerBehavior.BRAKE);
        m.setInverted(DriveConfig.MotorConfig.motorDirMap.get(name) == DcMotorSimple.Direction.REVERSE);
        m.stopAndResetEncoder();
        return m;
    }

    @NonNull
    @Contract(" -> new")
    public Motors getMotors() {
        return new Motors(
                getMotor(DriveConfig.MotorName.FLD),
                getMotor(DriveConfig.MotorName.FRD),
                getMotor(DriveConfig.MotorName.BLD),
                getMotor(DriveConfig.MotorName.BRD)
        );
    }
}
