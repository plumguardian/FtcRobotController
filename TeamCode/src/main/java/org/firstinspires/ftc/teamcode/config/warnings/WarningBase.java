package org.firstinspires.ftc.teamcode.config.warnings;

import com.qualcomm.robotcore.util.GlobalWarningSource;
import com.qualcomm.robotcore.util.RobotLog;

abstract class WarningBase implements GlobalWarningSource {
    protected WarningBase() {
        RobotLog.registerGlobalWarningSource(this);
    }

    public final Object lock = new Object();
    /** Protected by lock */
    protected int suppressionCount = 0;

    @Override
    public boolean shouldTriggerWarningSound() {
        return false;
    }

    @Override
    public void suppressGlobalWarning(boolean suppress) {
        synchronized(lock) {
            if (suppress)
                suppressionCount++;
            else if (suppressionCount > 0)
                suppressionCount--;
        }
    }
}
