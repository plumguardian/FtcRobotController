package org.firstinspires.ftc.teamcode.config.warnings;

import androidx.annotation.Nullable;

import java.util.LinkedHashSet;

@SuppressWarnings({"UnusedReturnValue", "unused"})
public final class WarningSet extends WarningBase {
    /** Protected by lock */
    private final LinkedHashSet<String> warnings;

    public WarningSet(int initialCapacity, float loadFactor) {
        warnings = new LinkedHashSet<>(initialCapacity, loadFactor);
    }

    public WarningSet(int initialCapacity) {
        warnings = new LinkedHashSet<>(initialCapacity);
    }

    public WarningSet() {
        warnings = new LinkedHashSet<>();
    }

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
