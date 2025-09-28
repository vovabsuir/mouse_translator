package org.example.gui;

import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;
import com.github.kwhat.jnativehook.keyboard.NativeKeyListener;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.example.config.AppSettings;
import org.example.config.ProgramConfig;
import org.example.exception.UnknownException;
import org.example.util.AutorunManager;
import org.example.util.ErrorDialog;
import org.example.util.Localization;
import org.example.util.SettingsAdapter;
import org.example.util.PropertiesManager;
import javax.swing.ImageIcon;
import javax.swing.SwingUtilities;
import java.awt.Frame;
import java.awt.Image;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.util.Objects;

public class GuiManager extends Application {
    private static FileLock lock;
    private static FileChannel channel;
    private static File lockFile;

    private TrayManager trayManager;
    private FloatingIcon floatingIcon;
    private MainWindow mainWindow;
    private AppSettings appSettings;

    @Override
    public void start(Stage primaryStage) {
        if (isAppAlreadyRunning()) {
            Platform.exit();
            return;
        }

        Platform.setImplicitExit(false);

        PropertiesManager propertiesManager = new PropertiesManager();
        propertiesManager.loadProperties();
        appSettings = new AppSettings();
        appSettings.setLoading(true);
        SettingsAdapter.propertiesToSettings(appSettings, propertiesManager.getProperties());
        appSettings.setLoading(false);

        trayManager = new TrayManager();
        floatingIcon = new FloatingIcon();
        mainWindow = new MainWindow(appSettings, propertiesManager, this);

        setupEventHandlers();
        setupHotkey();

        trayManager.createTrayIcon();

        SwingUtilities.invokeLater(() -> floatingIcon.createFloatingIcon(appSettings));

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                if (lock != null) lock.release();
                if (channel != null) channel.close();
                if (lockFile != null) lockFile.delete();
            } catch (IOException _) {
                throw new UnknownException("Error while clearing lock");
            }
        }));
    }

    private static boolean isAppAlreadyRunning() {
        lockFile = new File("mouse_translator.lock");

        try {
            channel = new RandomAccessFile(lockFile, "rw").getChannel();
            lock = channel.tryLock();

            return lock == null;
        } catch (Exception _) {
            ErrorDialog.showError(Localization.get("error.app"), Localization.get("error.message.app_running"));
            return true;
        }
    }

    private void setupEventHandlers() {
        trayManager.setOnOpenAction(() -> Platform.runLater(() -> mainWindow.show()));
        trayManager.setOnExitAction(() -> {
            for (Frame frame : Frame.getFrames()) {
                frame.dispose();
            }
            Platform.exit();
            System.exit(0);
        });
    }

    public void applySettingsToComponents(AppSettings appSettings) {
        String defaultIconPath = appSettings.getDefaultIconPath().get();
        if (defaultIconPath.equals("Default")) {
             floatingIcon.setDefaultIcon(new ImageIcon(Objects.requireNonNull(
                     getClass().getClassLoader().getResource(ProgramConfig.DEFAULT_ICON_PATH))));
        } else {
            floatingIcon.setDefaultIcon(new ImageIcon(defaultIconPath));
        }

        String hoverIconPath = appSettings.getHoverIconPath().get();
        if (hoverIconPath.equals("Default")) {
            floatingIcon.setHoverIcon(new ImageIcon(Objects.requireNonNull(
                    getClass().getClassLoader().getResource(ProgramConfig.HOVER_ICON_PATH))));
        } else {
            floatingIcon.setHoverIcon(new ImageIcon(hoverIconPath));
        }

        int iconWidth = appSettings.getIconWidth().get();
        int iconHeight = appSettings.getIconHeight().get();

        ImageIcon defaultIcon = floatingIcon.getDefaultIcon();
        defaultIcon.setImage(defaultIcon.getImage().getScaledInstance(iconWidth, iconHeight, Image.SCALE_SMOOTH));
        ImageIcon hoverIcon = floatingIcon.getHoverIcon();
        hoverIcon.setImage(hoverIcon.getImage().getScaledInstance(iconWidth, iconHeight, Image.SCALE_SMOOTH));

        floatingIcon.getIconLabel().setIcon(defaultIcon);
        floatingIcon.getFloatingWindow().setSize(iconWidth, iconHeight);

        if (appSettings.getEnableAutoClosing().get()) {
            AutorunManager.addToStartup("MouseTranslator");
        } else AutorunManager.removeFromStartup("MouseTranslator");
    }

    private void setupHotkey() {
        try {
            GlobalScreen.registerNativeHook();
        } catch (Exception _) {
            ErrorDialog.showError(Localization.get("error.app"), Localization.get("error.message.hotkey"));
            return;
        }

        GlobalScreen.addNativeKeyListener(new NativeKeyListener() {
            @Override
            public void nativeKeyPressed(NativeKeyEvent e) {
                if (e.getKeyCode() == NativeKeyEvent.VC_Q &&
                        e.getModifiers() == 3) {
                    floatingIcon.performTranslation();
                }
            }
        });
    }

    @Override
    public void stop() {
        if (trayManager != null) {
            trayManager.removeTrayIcon();
        }
    }

    public static void initialize(String[] args) {
        launch(args);
    }
}
