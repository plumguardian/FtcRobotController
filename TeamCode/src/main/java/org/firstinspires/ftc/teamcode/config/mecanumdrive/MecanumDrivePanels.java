package org.firstinspires.ftc.teamcode.config.mecanumdrive;

import androidx.annotation.NonNull;

//#if flavor != competition
import com.bylazar.telemetry.PanelsTelemetry;
//#endif

import com.seattlesolvers.solverslib.drivebase.MecanumDrive;
import com.seattlesolvers.solverslib.hardware.motors.Motor;

import org.firstinspires.ftc.robotcore.external.Telemetry;

@SuppressWarnings("unused")
public class MecanumDrivePanels extends MecanumDrive {
    @NonNull
    protected final Telemetry telemetry;

    public MecanumDrivePanels(
            final Motor frontLeft,
            final Motor frontRight,
            final Motor backLeft,
            final Motor backRight,
            @NonNull final Telemetry telemetry
    ) {
        super(
                frontLeft,
                frontRight,
                backLeft,
                backRight
        );
        this.telemetry = telemetry;
    }

    public MecanumDrivePanels(
            final boolean autoInvert,
            final Motor frontLeft,
            final Motor frontRight,
            final Motor backLeft,
            final Motor backRight,
            @NonNull final Telemetry telemetry
    ) {
        super(
                autoInvert,
                frontLeft,
                frontRight,
                backLeft,
                backRight
        );
        this.telemetry = telemetry;
    }

//#if flavor != competition
    public MecanumDrivePanels(
            final Motor frontLeft,
            final Motor frontRight,
            final Motor backLeft,
            final Motor backRight
    ) {
        this(
                frontLeft,
                frontRight,
                backLeft,
                backRight,
                PanelsTelemetry.INSTANCE.getFtcTelemetry()
        );
    }

    public MecanumDrivePanels(
            final boolean autoInvert,
            final Motor frontLeft,
            final Motor frontRight,
            final Motor backLeft,
            final Motor backRight
    ) {
        this(
                autoInvert,
                frontLeft,
                frontRight,
                backLeft,
                backRight,
                PanelsTelemetry.INSTANCE.getFtcTelemetry()
        );
    }
//#endif

    @Override
    public void driveWithMotorPowers(
            final double frontLeftSpeed,
            final double frontRightSpeed,
            final double backLeftSpeed,
            final double backRightSpeed
    ) {
        final double rightSideMultiplier =
                isRightSideInverted() ? -1.0 : 1.0;
        telemetry.addData("frontLeft",
                frontLeftSpeed * maxOutput);
        telemetry.addData("frontRight",
                frontRightSpeed * rightSideMultiplier * maxOutput);
        telemetry.addData("backLeft",
                backLeftSpeed * maxOutput);
        telemetry.addData("backRight",
                backRightSpeed * rightSideMultiplier * maxOutput);
        telemetry.update();

        super.driveWithMotorPowers(
                frontLeftSpeed,
                frontRightSpeed,
                backLeftSpeed,
                backRightSpeed
        );
    }
}
