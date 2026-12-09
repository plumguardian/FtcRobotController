package org.firstinspires.ftc.teamcode.config.camera;

//#if flavor != competition
import com.bylazar.camerastream.PanelsCameraStream;
import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import org.firstinspires.ftc.teamcode.config.DualTelemetry;
//#endif

import androidx.annotation.NonNull;

import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.config.HardwareGetter;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.List;
import java.util.function.Function;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.UtilityClass;
import lombok.val;

@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class CameraOpMode<T extends AprilTagProcessor> extends OpMode {
    protected T aprilTagProcessor;
    private VisionPortal visionPortal;
    private float oldDecimation = 1.5F;

    @NonNull
    private final Function<
            HardwareGetter,
            HardwareGetter.Vision<T>
    > visionSupplier;

//#if flavor != competition
    @Configurable
//#endif
    @UtilityClass
    public class CameraTestConfig {
        public AprilTagProcessor.PoseSolver poseSolver = AprilTagProcessor.PoseSolver.OPENCV_SQPNP;
        public float decimation = 1.5F;
        /** The fps for the camera (Logitech C270 HD Webcam) */
        public int fps = 30;
    }

    @NonNull
    protected final HardwareGetter initHardware() {
//#if flavor != competition
        telemetry = new DualTelemetry(telemetry, PanelsTelemetry.INSTANCE.getFtcTelemetry());
//#endif

        for (LynxModule hub : hardwareMap.getAll(LynxModule.class))
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.AUTO);

        val hardwareGetter = new HardwareGetter(this);
        val vision = visionSupplier.apply(hardwareGetter);
        visionPortal = vision.visionPortal();
        try {
            hardwareGetter.waitForVision(visionPortal);
        } catch (InterruptedException e) {
            telemetry.addData("Wait for vision was interrupted", e.getMessage());
            telemetry.update();
        }
        aprilTagProcessor = vision.aprilTagProcessor();
        return hardwareGetter;
    }

    @Override
    public void init() {
        initHardware();
    }

    @Override
    public void start() {
//#if flavor != competition
        PanelsCameraStream.INSTANCE.startStream(visionPortal, CameraTestConfig.fps);
//#endif
        visionPortal = null;
    }

    @Override
    public void loop() {
        updateCamera();

        final List<AprilTagDetection> detections = aprilTagProcessor.getDetections();
        if (detections.isEmpty()) {
            telemetry.addLine("No tags found");
            return;
        }

        processDetections(detections);
    }

    protected void updateCamera() {
        float decimation = CameraTestConfig.decimation;
        if (decimation != oldDecimation) {
            oldDecimation = decimation;
            aprilTagProcessor.setDecimation(decimation);
        }
        aprilTagProcessor.setPoseSolver(CameraTestConfig.poseSolver);
    }

    protected void processDetections(List<AprilTagDetection> detections) {
        for (final AprilTagDetection rawDetection : detections) {
            if (!(rawDetection instanceof AprilTagClusterDetection detection)) {
                telemetry.addData("Unexpected AprilTag class", rawDetection.getClass().getSimpleName());
                continue;
            }

            if (processCluster(detection))
                return;
        }
    }

    protected abstract boolean processCluster(@NonNull AprilTagClusterDetection detection);

    @Override
    public void stop() {
//#if flavor != competition
        PanelsCameraStream.INSTANCE.stopStream();
//#endif
    }
}
