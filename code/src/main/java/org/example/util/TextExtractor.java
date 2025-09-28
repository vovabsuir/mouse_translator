package org.example.util;

import org.example.exception.PlatformConfigurationException;
import org.example.exception.TextReceivingException;
import java.awt.AWTException;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.KeyEvent;

public class TextExtractor {
    private final Robot robot;
    private final Clipboard clipboard;

    public TextExtractor() {
        try {
            robot = new Robot();
            clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        } catch (AWTException _) {
            throw new PlatformConfigurationException("Platform configuration does not allow low-level input control.");
        }
    }

    public void simulateCopy() {
        robot.keyPress(KeyEvent.VK_CONTROL);
        robot.keyPress(KeyEvent.VK_C);
        robot.keyRelease(KeyEvent.VK_C);
        robot.keyRelease(KeyEvent.VK_CONTROL);

        robot.delay(100);
    }

    public String getCopiedText() {
        try {
            if (clipboard.isDataFlavorAvailable(DataFlavor.stringFlavor)) {
                return (String) clipboard.getData(DataFlavor.stringFlavor);
            } else return null;
        } catch (Exception _) {
            throw new TextReceivingException("Text is null or clipboard is currently unavailable.");
        }
    }

    public String copyAndGetText() {
        simulateCopy();
        return getCopiedText();
    }
}
