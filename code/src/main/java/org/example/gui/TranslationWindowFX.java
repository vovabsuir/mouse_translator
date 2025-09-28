package org.example.gui;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import org.example.config.AppSettings;
import org.example.config.ProgramConfig;
import org.example.util.ErrorDialog;
import org.example.util.Localization;
import org.example.util.TranslationProviderFactory;
import java.awt.MouseInfo;
import java.awt.Point;
import java.util.Objects;

public class TranslationWindowFX {
    private final Stage stage;
    private final AppSettings appSettings;
    private static final String COMBOBOX_STYLE = "combo-box";

    public TranslationWindowFX(Point iconLocation, String translatedText, String initialText,
                               AppSettings appSettings) {
        this.appSettings = appSettings;

        stage = new Stage();
        stage.initStyle(StageStyle.UTILITY);
        stage.initModality(Modality.NONE);
        stage.setAlwaysOnTop(true);

        VBox root = new VBox(10);
        root.setPadding(new Insets(10));
        root.getStyleClass().add("translation-window");

        HBox controlPanel = new HBox(10);
        controlPanel.getStyleClass().add("control-panel");
        controlPanel.setAlignment(Pos.CENTER);

        ComboBox<String> sourceLanguageBox = new ComboBox<>(FXCollections.observableArrayList(ProgramConfig.languages));
        sourceLanguageBox.getItems().add("auto");
        sourceLanguageBox.setValue(appSettings.getDefaultSourceLanguage().get());
        sourceLanguageBox.getStyleClass().add(COMBOBOX_STYLE);

        ComboBox<String> targetLanguageBox = new ComboBox<>(FXCollections.observableArrayList(ProgramConfig.languages));
        targetLanguageBox.setValue(appSettings.getDefaultTargetLanguage().get());
        targetLanguageBox.getStyleClass().add(COMBOBOX_STYLE);

        ComboBox<String> translationProviderBox = new ComboBox<>(FXCollections.observableArrayList(ProgramConfig.translationProviders));
        translationProviderBox.setValue(appSettings.getTranslationProvider().get());
        translationProviderBox.getStyleClass().add(COMBOBOX_STYLE);

        controlPanel.getChildren().addAll(sourceLanguageBox, translationProviderBox, targetLanguageBox);

        HBox textAreas = new HBox(10);
        textAreas.getStyleClass().add("text-areas");

        TextArea initialTextArea;
        if (appSettings.getShowInitialText().get()) {
            initialTextArea = new TextArea(initialText);
            initialTextArea.getStyleClass().add("text-area");
            initialTextArea.setWrapText(true);
            initialTextArea.setEditable(true);
            initialTextArea.setFont(Font.font(appSettings.getFontFamily().get(), appSettings.getFontSize().get()));
            textAreas.getChildren().add(initialTextArea);
        } else initialTextArea = null;

        TextArea translatedTextArea = new TextArea(translatedText);
        translatedTextArea.getStyleClass().add("text-area");
        translatedTextArea.setWrapText(true);
        translatedTextArea.setEditable(true);
        translatedTextArea.setFont(Font.font(appSettings.getFontFamily().get(), appSettings.getFontSize().get()));
        textAreas.getChildren().add(translatedTextArea);

        Button translateButton = new Button(Localization.get("ui.windows.translation.button1"));
        translateButton.getStyleClass().add("translate-button");
        translateButton.setOnAction(_ -> {
            String textToTranslate = (initialTextArea != null) ? initialTextArea.getText() : initialText;

            String translationProvider = translationProviderBox.getValue();
            Task<String> translationTask = new Task<>() {
                @Override
                protected String call() {
                    return TranslationProviderFactory.getTranslationProvider(
                            translationProvider,
                            getApiKey(translationProvider)
                    ).translate(textToTranslate, sourceLanguageBox.getValue(), targetLanguageBox.getValue());
                }
            };
            translationTask.setOnSucceeded(_ -> translatedTextArea.setText(translationTask.getValue()));
            translationTask.setOnFailed(_ -> {
               Throwable exception = translationTask.getException();
               Platform.runLater(() -> ErrorDialog.showError(Localization.get("error.translation"), exception.getMessage()));
            });

            new Thread(translationTask).start();
        });

        root.getChildren().addAll(controlPanel, textAreas, translateButton);

        Scene scene = new Scene(root, appSettings.getTranslationWindowWidth().get(),
                appSettings.getTranslationWindowHeight().get());
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getClassLoader()
                .getResource("styles/translation_window.css")).toExternalForm());
        stage.setScene(scene);

        switch (appSettings.getTranslationWindowPlacement().get()) {
            case "Near floating icon" -> {
                stage.setX(iconLocation.x - scene.getWidth() - 20);
                stage.setY(iconLocation.y);
            }
            case "Near mouse" -> {
                Point mouseLocation = MouseInfo.getPointerInfo().getLocation();
                stage.setX(mouseLocation.x - scene.getWidth() - 20);
                stage.setY(mouseLocation.y);
            }
            case "Other" -> {
                Rectangle2D screenSize = Screen.getPrimary().getVisualBounds();

                stage.setX(screenSize.getWidth() * appSettings.getTranslationWindowXFactor().get());
                stage.setY(screenSize.getHeight() * appSettings.getTranslationWindowYFactor().get());
            }
            default -> stage.centerOnScreen();
        }
    }

    public void show() {
        stage.show();
        stage.toFront();

        if (appSettings.getEnableAutoClosing().get()) {
            PauseTransition delay = new PauseTransition(Duration.seconds(appSettings.getTimeBeforeClosing().get()));
            delay.setOnFinished(_ -> stage.close());
            delay.play();
        }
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
