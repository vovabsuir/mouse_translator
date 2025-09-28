package org.example.gui;

import org.example.util.ErrorDialog;
import org.example.util.Localization;
import java.awt.AWTException;
import java.awt.Image;
import java.awt.MenuItem;
import java.awt.PopupMenu;
import java.awt.SystemTray;
import java.awt.Toolkit;
import java.awt.TrayIcon;

public class TrayManager {
    private TrayIcon trayIcon;
    private Runnable openAction;
    private Runnable exitAction;

    public void createTrayIcon() {
        if (!SystemTray.isSupported()) {
            ErrorDialog.showError(Localization.get("error.system"), Localization.get("error.message.system_tray"));
            return;
        }

        Image image = Toolkit.getDefaultToolkit().createImage(getClass().getResource("/logo.png"));

        PopupMenu popup = createPopupMenu();

        trayIcon = new TrayIcon(image, "Mouse Translator", popup);
        trayIcon.setImageAutoSize(true);

        trayIcon.addActionListener(e -> {
            if (openAction != null) {
                openAction.run();
            }
        });

        try {
            SystemTray.getSystemTray().add(trayIcon);
        } catch (AWTException _) {
            ErrorDialog.showError(Localization.get("error.system"), Localization.get("error.message.system_tray"));
        }
    }

    private PopupMenu createPopupMenu() {
        PopupMenu popup = new PopupMenu();

        MenuItem openItem = new MenuItem(Localization.get("ui.utils.tray_manager.item1"));
        openItem.addActionListener(e -> {
            if (openAction != null) {
                openAction.run();
            }
        });

        MenuItem exitItem = new MenuItem(Localization.get("ui.utils.tray_manager.item2"));
        exitItem.addActionListener(e -> {
            if (exitAction != null) {
                exitAction.run();
            }
        });

        popup.add(openItem);
        popup.addSeparator();
        popup.add(exitItem);

        return popup;
    }

    public void removeTrayIcon() {
        if (trayIcon != null) {
            SystemTray.getSystemTray().remove(trayIcon);
        }
    }

    public void setOnOpenAction(Runnable action) {
        this.openAction = action;
    }

    public void setOnExitAction(Runnable action) {
        this.exitAction = action;
    }
}
