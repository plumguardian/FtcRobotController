package org.firstinspires.ftc.teamcode.config

import com.pedropathing.algorithm.Foresight
import com.pedropathing.algorithm.ForesightConfig
import com.pedropathing.follower.Follower
import com.pedropathing.revhub.drivetrains.Mecanum
import com.pedropathing.revhub.drivetrains.MecanumConfig
import com.qualcomm.robotcore.hardware.HardwareMap
import org.jetbrains.annotations.Contract

object Constants {
    @JvmField
    val MECANUM_CONFIG = MecanumConfig { c ->
        c.frontLeftName.set(DriveConfig.MotorName.FLD.name)
        c.backLeftName.set(DriveConfig.MotorName.BLD.name)
        c.frontRightName.set(DriveConfig.MotorName.FRD.name)
        c.backRightName.set(DriveConfig.MotorName.BRD.name)

        c.frontLeftDirection.set(DriveConfig.MotorConfig.motorDirMap[DriveConfig.MotorName.FLD])
        c.backLeftDirection.set(DriveConfig.MotorConfig.motorDirMap[DriveConfig.MotorName.BLD])
        c.frontRightDirection.set(DriveConfig.MotorConfig.motorDirMap[DriveConfig.MotorName.FRD])
        c.backRightDirection.set(DriveConfig.MotorConfig.motorDirMap[DriveConfig.MotorName.BRD])
    }

    @JvmField
    val FORESIGHT_CONFIG = ForesightConfig { c ->
        // TODO: tune
    }

    @JvmStatic
    @Contract("_ -> new")
    fun create(hardwareMap: HardwareMap) =
        Follower(
            null,
            Mecanum(hardwareMap, MECANUM_CONFIG),
            Foresight(FORESIGHT_CONFIG)
        )
}
