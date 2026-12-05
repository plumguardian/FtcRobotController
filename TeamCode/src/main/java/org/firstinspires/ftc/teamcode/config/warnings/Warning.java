package org.firstinspires.ftc.teamcode.config.warnings;

import androidx.annotation.Nullable;

public final class Warning extends WarningBase {
    /** Protected by lock */
    @Nullable
    private String warning = null;

    @Nullable
    @Override
    public String getGlobalWarning() {
        synchronized(lock) {
            if (suppressionCount > 0)
                return "";
            return warning;
        }
    }

    @Override
    public void setGlobalWarning(@Nullable String warning) {
        synchronized(lock) {
            this.warning = warning;
        }
    }

    @Override
    public void clearGlobalWarning() {
        synchronized(lock) {
            warning = null;
            suppressionCount = 0;
        }
    }
}
