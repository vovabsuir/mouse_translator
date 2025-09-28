package org.example.gui;

import javafx.application.Platform;
import javafx.concurrent.Task;
import lombok.Getter;
import lombok.Setter;
import org.example.config.AppSettings;
import org.example.config.ProgramConfig;
import org.example.util.ErrorDialog;
import org.example.util.Localization;
import org.example.util.TextExtractor;
import org.example.util.TranslationProviderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JWindow;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class FloatingIcon {
    @Getter
    private JWindow floatingWindow;
    @Getter
    private JLabel iconLabel;
    @Setter
    @Getter
    private ImageIcon defaultIcon;
    @Setter
    @Getter
    private ImageIcon hoverIcon;
    private final TextExtractor textExtractor = new TextExtractor();
    private AppSettings appSettings;

    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "translator");
        t.setDaemon(true);
        return t;
    });

    public void createFloatingIcon(AppSettings appSettings) {
        this.appSettings = appSettings;

        floatingWindow = new JWindow();
        floatingWindow.setAlwaysOnTop(true);
        floatingWindow.setBackground(new Color(0, 0, 0, 0));

        String defaultIconPath = appSettings.getDefaultIconPath().get();
        if (defaultIconPath.equals("Default")) {
            defaultIcon = new ImageIcon(Objects.requireNonNull(
                    getClass().getClassLoader().getResource(ProgramConfig.DEFAULT_ICON_PATH)));
        } else defaultIcon = new ImageIcon(defaultIconPath);
        defaultIcon.setImage(defaultIcon.getImage().getScaledInstance(appSettings.getIconWidth().get(),
                appSettings.getIconHeight().get(), Image.SCALE_SMOOTH));
        iconLabel = new JLabel(defaultIcon);

        String hoverIconPath = appSettings.getHoverIconPath().get();
        if (hoverIconPath.equals("Default")) {
            hoverIcon = new ImageIcon(Objects.requireNonNull(
                    getClass().getClassLoader().getResource(ProgramConfig.HOVER_ICON_PATH)));
        } else hoverIcon = new ImageIcon(hoverIconPath);
        hoverIcon.setImage(hoverIcon.getImage().getScaledInstance(appSettings.getIconWidth().get(),
                appSettings.getIconHeight().get(), Image.SCALE_SMOOTH));

        iconLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                iconLabel.setIcon(hoverIcon);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                iconLabel.setIcon(defaultIcon);
            }
        });

        floatingWindow.setLayout(new BorderLayout());
        floatingWindow.add(iconLabel, BorderLayout.CENTER);
        floatingWindow.setSize(defaultIcon.getIconWidth(), defaultIcon.getIconHeight());

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int x = 0;
        int y = 0;
        String iconPlacement = appSettings.getIconPlacement().get();
        switch (iconPlacement) {
            case "Bottom right" -> {
                x = screenSize.width - defaultIcon.getIconWidth();
                y = screenSize.height - defaultIcon.getIconHeight() - 45;
            }
            case "Bottom left" -> y = screenSize.height - defaultIcon.getIconHeight() - 45;
            case "Top right" -> x = screenSize.width - defaultIcon.getIconWidth();
            default -> {
                // x and y are already 0
            }
        }
        floatingWindow.setLocation(x, y);

        setupDragAndDrop();
        setupLeftClick();

        floatingWindow.setVisible(true);

        handleExecutorShutdown();
    }

    private void setupDragAndDrop() {
        final Point[] offset = new Point[1];

        iconLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                offset[0] = new Point(e.getPoint());
            }
        });

        iconLabel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                Point newLocation = floatingWindow.getLocation();
                newLocation.translate(e.getX() - offset[0].x, e.getY() - offset[0].y);
                floatingWindow.setLocation(newLocation);
            }
        });
    }

    private void setupLeftClick() {
        iconLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1 && e.getButton() == MouseEvent.BUTTON1) {
                    performTranslation();
                }
            }
        });
    }

    public void performTranslation() {
        String initialText = textExtractor.copyAndGetText();
        Task<String> translationTask = new Task<>() {
            @Override
            protected String call() {
                return translateText(initialText);
            }
        };
        translationTask.setOnSucceeded(_ -> showTranslationWindow(initialText, translationTask.getValue()));
        translationTask.setOnFailed(_ -> Platform.runLater(() -> {
            Throwable exception = translationTask.getException();
            ErrorDialog.showError(Localization.get("error.translation"),
                    (exception != null) ? exception.getMessage() : Localization.get("error.message.unknown"));
        }));
        executor.submit(translationTask);
    }

    private String translateText(String text) {
        String translationProvider = appSettings.getTranslationProvider().get();

        return TranslationProviderFactory.getTranslationProvider(translationProvider,
                getApiKey(translationProvider)).translate(text, appSettings.getDefaultSourceLanguage().get(),
                appSettings.getDefaultTargetLanguage().get());
    }

    private void showTranslationWindow(String initialText, String translatedText) {
        Point iconLocation = iconLabel.getLocationOnScreen();

        Platform.runLater(() -> new TranslationWindowFX(iconLocation, translatedText, initialText, appSettings).show());
    }

    private void handleExecutorShutdown() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException _) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }));
    }

    public String getApiKey(String translationProvider) {
        switch (translationProvider) {
            case "DeepL" -> {
                return appSettings.getDeepLApiKey().get();
            }
            case "Cohere" -> {
                return appSettings.getCohereApiKey().get();
            }
            default -> {
                return "none";
            }
        }
    }
}
