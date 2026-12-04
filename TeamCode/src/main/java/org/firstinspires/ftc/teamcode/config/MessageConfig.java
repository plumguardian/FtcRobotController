package org.firstinspires.ftc.teamcode.config;

//#if flavor != competition
import com.bylazar.configurables.annotations.Configurable;
//#endif

import org.firstinspires.ftc.robotcore.external.Telemetry;

import lombok.experimental.UtilityClass;

//#if flavor != competition
@Configurable
//#endif
@UtilityClass
public class MessageConfig {
    public String message = "";
    public int blankLines = 2;

    public void printMessage(Telemetry telemetry) {
        if (!message.isEmpty() && blankLines >= 0) {
            telemetry.addLine(
                    "\n".repeat(blankLines)
                            + message.replace("\\n", "\n")
            );
        }
    }
}
