package org.firstinspires.ftc.teamcode.config.warnings;

import androidx.annotation.Nullable;

import java.util.LinkedHashSet;
import java.util.SequencedSet;

@SuppressWarnings("UnusedReturnValue")
public final class WarningSet extends WarningBase {
    /** Protected by lock */
    private final SequencedSet<String> warnings
            = new LinkedHashSet<>(8);

    @Nullable
    @Override
    public String getGlobalWarning() {
        synchronized(lock) {
            if (suppressionCount > 0)
                return "";
            if (warnings.isEmpty())
                return null;
            return String.join("\n", warnings);
        }
    }

    @Override
    public void setGlobalWarning(@Nullable String warning) {
        synchronized(lock) {
            removeAllWarnings();
            addWarning(warning);
        }
    }

    @Override
    public void clearGlobalWarning() {
        synchronized(lock) {
            removeAllWarnings();
            suppressionCount = 0;
        }
    }

    public boolean addWarning(@Nullable String warning) {
        synchronized (lock) {
            return warnings.add(warning);
        }
    }

    public boolean removeWarning(@Nullable String warning) {
        synchronized (lock) {
            return warnings.remove(warning);
        }
    }

    public void removeAllWarnings() {
        synchronized (lock) {
            warnings.clear();
        }
    }
}
