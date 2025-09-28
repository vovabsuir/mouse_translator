package org.example.util;

import org.example.exception.ExecutingCommandException;
import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;

public class AutorunManager {

    private AutorunManager() {
        throw new IllegalStateException("Utility class");
    }

    public static void addToStartup(String appName) {
        try {
            String executablePath = getExecutablePath().replace("\"", "");
            String command = String.format(
                    "reg add HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Run /v \"%s\" /t REG_SZ /d \"%s\" /f",
                    appName, executablePath
            );
            Runtime.getRuntime().exec(new String[]{"cmd", "/c", command});
        } catch (Exception e) {
            throw new ExecutingCommandException("Failed to enable autorun. " + e.getMessage());
        }
    }

    public static void removeFromStartup(String appName) {
        try {
            String command = String.format(
                    "reg delete HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Run /v \"%s\" /f",
                    appName
            );
            Runtime.getRuntime().exec(new String[]{"cmd", "/c", command});
        } catch (IOException e) {
            throw new ExecutingCommandException("Failed to disable autorun. " + e.getMessage());
        }
    }

    private static String getExecutablePath() throws URISyntaxException {
        return new File(AutorunManager.class
                .getProtectionDomain()
                .getCodeSource()
                .getLocation()
                .toURI())
                .getAbsolutePath();
    }
}
