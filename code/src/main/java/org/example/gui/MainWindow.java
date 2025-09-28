package org.example.gui;

import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.Spinner;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.example.config.AppSettings;
import org.example.config.ProgramConfig;
import org.example.util.Localization;
import org.example.util.PropertiesManager;
import org.example.util.SettingsAdapter;
import java.io.File;
import java.util.Objects;
import java.util.Optional;

public class MainWindow {
    private final Stage stage;
    private final StackPane root;
    private final GuiManager guiManager;
    private final AppSettings appSettings;
    private final PropertiesManager propertiesManager;
    private boolean isSettingsApplied = false;
    private static final String SECTION_TITLE_STYLE = "section-title";
    private static final String BUTTON_STYLE = "button";
    private static final String LABEL_STYLE = "label";
    private static final String COMBOBOX_STYLE = "combo-box";
    private static final String SPINNER_STYLE = "spinner";
    private static final String CHECKBOX_STYLE = "check-box";
    private static final String DEEPL = "DeepL";
    private static final String COHERE = "Cohere";

    private AppSettings settingsCopy;

    public MainWindow(AppSettings settings, PropertiesManager propertiesManager, GuiManager guiManager) {
        this.guiManager = guiManager;
        this.appSettings = settings;
        this.propertiesManager = propertiesManager;

        stage = new Stage();
        stage.setTitle("Mouse Translator");
        stage.getIcons().add(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/logo.png"))));

        root = new StackPane();
        setBaseState();

        Scene scene = new Scene(root, 700, 800);
        scene.getStylesheets().add(Objects.requireNonNull(
                getClass().getClassLoader().getResource("styles/main_window.css")).toExternalForm());
        stage.setScene(scene);
        stage.initStyle(StageStyle.UNIFIED);
    }

    private void setBaseState() {
        Label titleLabel = new Label(Localization.get("ui.base_state.title"));
        titleLabel.getStyleClass().add("title");

        Label subtitleLabel = new Label(Localization.get("ui.base_state.subtitle"));
        subtitleLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");

        Button closeButton = new Button(Localization.get("ui.base_state.button.close"));
        closeButton.getStyleClass().add(BUTTON_STYLE);
        closeButton.setOnAction(_ -> stage.hide());

        Button settingsButton = new Button(Localization.get("ui.base_state.button.settings"));
        settingsButton.getStyleClass().add(BUTTON_STYLE);
        settingsButton.setOnAction(_ -> setSettingsState());

        VBox baseState = new VBox(20, titleLabel, subtitleLabel, settingsButton, closeButton);
        baseState.setPadding(new Insets(30));
        baseState.setAlignment(Pos.CENTER);

        root.getChildren().setAll(baseState);
    }

    private void setSettingsState() {
        settingsCopy = new AppSettings();
        settingsCopy.copyObject(appSettings);

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.getStyleClass().add("tab-pane");

        Tab generalTab = new Tab(Localization.get("ui.settings_state.tab.general"));
        generalTab.setContent(getGeneralParameters());
        generalTab.getStyleClass().add("tab");

        Tab floatingIconTab = new Tab(Localization.get("ui.settings_state.tab.icon"));
        floatingIconTab.setContent(getFloatingIconParameters());
        generalTab.getStyleClass().add("tab");

        Tab translationWindowTab = new Tab(Localization.get("ui.settings_state.tab.window"));
        translationWindowTab.setContent(getTranslationWindowParameters());
        generalTab.getStyleClass().add("tab");

        tabPane.getTabs().addAll(generalTab, floatingIconTab, translationWindowTab);

        HBox controlPanel = new HBox(10);
        controlPanel.getStyleClass().add("control-panel");
        controlPanel.setAlignment(Pos.CENTER_RIGHT);
        controlPanel.setPadding(new Insets(15));

        Button applyButton = new Button(Localization.get("ui.settings_state.button.apply"));
        applyButton.getStyleClass().add(BUTTON_STYLE);
        applyButton.setOnAction(_ -> {
            if (appSettings.isSettingsChanged()) {
                SettingsAdapter.settingsToProperties(appSettings, propertiesManager.getProperties());

                isSettingsApplied = true;
                appSettings.setIsSettingsChanged(false);
            }
        });

        Button closeButton = new Button(Localization.get("ui.settings_state.button.save"));
        closeButton.getStyleClass().add(BUTTON_STYLE);
        closeButton.setStyle("-fx-background-color: #27ae60;");
        closeButton.setOnAction(_ -> {
            if (!saveSettings()) return;

            isSettingsApplied = false;
            setBaseState();
        });

        stage.setOnCloseRequest(event -> {
            event.consume();

            if (!saveSettings()) return;

            isSettingsApplied = false;
            stage.hide();
        });

        controlPanel.getChildren().addAll(applyButton, closeButton);

        VBox settingsLayout = new VBox(15, tabPane, controlPanel);
        settingsLayout.setPadding(new Insets(15));

        ScrollPane settingsState = new ScrollPane(settingsLayout);
        settingsState.setFitToHeight(true);
        settingsState.setFitToWidth(true);
        settingsState.getStyleClass().add("scroll-pane");

        root.getChildren().setAll(settingsState);
    }

    private boolean saveSettings() {
        if (isSettingsApplied) {
            propertiesManager.saveProperties();
            guiManager.applySettingsToComponents(appSettings);
        } else if (appSettings.isSettingsChanged()) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, Localization.get("ui.alert.confirmation"),
                    ButtonType.YES, ButtonType.NO, ButtonType.CANCEL);
            confirm.setTitle("Confirm close");
            confirm.setHeaderText("Unsaved changes");

            Optional<ButtonType> button = confirm.showAndWait();
            if (button.isPresent() && button.get() == ButtonType.YES) {
                SettingsAdapter.settingsToProperties(appSettings, propertiesManager.getProperties());
                propertiesManager.saveProperties();
                guiManager.applySettingsToComponents(appSettings);
                appSettings.setIsSettingsChanged(false);
            } else if (button.isPresent() && button.get() == ButtonType.NO) {
                appSettings.copyObject(settingsCopy);
                settingsCopy = null;
            } else return button.isEmpty() || button.get() != ButtonType.CANCEL;
        }

        return true;
    }

    private VBox getGeneralParameters() {
        VBox generalParameters = new VBox(15);
        generalParameters.setPadding(new Insets(15));

        Label titleLabel = new Label(Localization.get("ui.settings.general_parameters.title"));
        titleLabel.getStyleClass().add(SECTION_TITLE_STYLE);

        Label translationProvidersLabel = new Label(Localization.get("ui.settings.general_parameters.label1"));
        translationProvidersLabel.getStyleClass().add(LABEL_STYLE);
        ComboBox<String> translationProviders = new ComboBox<>(
                FXCollections.observableArrayList(ProgramConfig.translationProviders));
        translationProviders.getStyleClass().add(COMBOBOX_STYLE);
        translationProviders.setPrefWidth(200);
        translationProvidersLabel.setLabelFor(translationProviders);
        translationProviders.valueProperty().bindBidirectional(appSettings.getTranslationProvider());

        TextField apiKey = new TextField();
        apiKey.getStyleClass().add("text-field");
        apiKey.setPromptText(Localization.get("ui.settings.general_parameters.text_field1"));
        apiKey.setPrefWidth(250);

        apiKey.visibleProperty().bind(Bindings.createBooleanBinding(() -> {
            String provider = translationProviders.getValue();
            return DEEPL.equals(provider) || COHERE.equals(provider);
        }, translationProviders.valueProperty()));

        translationProviders.valueProperty().addListener((_, oldVal, newVal) -> {
            if (oldVal.equals(COHERE)) {
                apiKey.textProperty().unbindBidirectional(appSettings.getCohereApiKey());
            } else if (oldVal.equals(DEEPL)) {
                apiKey.textProperty().unbindBidirectional(appSettings.getDeepLApiKey());
            }

            if (DEEPL.equals(newVal)) {
                apiKey.textProperty().bindBidirectional(appSettings.getDeepLApiKey());
            } else if (COHERE.equals(newVal)) {
                apiKey.textProperty().bindBidirectional(appSettings.getCohereApiKey());
            }
        });
        String currentProvider = translationProviders.getValue();
        if (DEEPL.equals(currentProvider)) {
            apiKey.textProperty().bindBidirectional(appSettings.getDeepLApiKey());
        } else if (COHERE.equals(currentProvider)) {
            apiKey.textProperty().bindBidirectional(appSettings.getCohereApiKey());
        }

        HBox languageBox = new HBox(15);
        VBox defaultSourceLanguageBox = new VBox(5);
        Label defaultSourceLanguageLabel = new Label(Localization.get("ui.settings.general_parameters.label2"));
        defaultSourceLanguageLabel.getStyleClass().add(LABEL_STYLE);
        ComboBox<String> defaultSourceLanguage = new ComboBox<>(FXCollections.observableArrayList(ProgramConfig.languages));
        defaultSourceLanguage.getItems().add("auto");
        defaultSourceLanguage.getStyleClass().add(COMBOBOX_STYLE);
        defaultSourceLanguageLabel.setLabelFor(defaultSourceLanguage);
        defaultSourceLanguage.valueProperty().bindBidirectional(appSettings.getDefaultSourceLanguage());
        defaultSourceLanguageBox.getChildren().addAll(defaultSourceLanguageLabel, defaultSourceLanguage);

        VBox defaultTargetLanguageBox = new VBox(5);
        Label defaultTargetLanguageLabel = new Label(Localization.get("ui.settings.general_parameters.label3"));
        defaultTargetLanguageLabel.getStyleClass().add(LABEL_STYLE);
        ComboBox<String> defaultTargetLanguage = new ComboBox<>(FXCollections.observableArrayList(ProgramConfig.languages));
        defaultTargetLanguage.getStyleClass().add(COMBOBOX_STYLE);
        defaultTargetLanguageLabel.setLabelFor(defaultTargetLanguage);
        defaultTargetLanguage.valueProperty().bindBidirectional(appSettings.getDefaultTargetLanguage());
        defaultTargetLanguageBox.getChildren().addAll(defaultTargetLanguageLabel, defaultTargetLanguage);

        languageBox.getChildren().addAll(defaultSourceLanguageBox, defaultTargetLanguageBox);

        CheckBox enableAutostart = new CheckBox(Localization.get("ui.settings.general_parameters.checkbox1"));
        enableAutostart.getStyleClass().add(CHECKBOX_STYLE);
        enableAutostart.selectedProperty().bindBidirectional(appSettings.getEnableAutostart());

        generalParameters.getChildren().addAll(titleLabel, translationProvidersLabel, translationProviders, apiKey,
                languageBox, enableAutostart);
        VBox.setMargin(enableAutostart, new Insets(15, 0, 0, 0));
        return generalParameters;
    }

    private VBox getFloatingIconParameters() {
        VBox floatingIconParameters = new VBox(15);
        floatingIconParameters.setPadding(new Insets(15));

        Label titleLabel = new Label(Localization.get("ui.settings.icon_parameters.title"));
        titleLabel.getStyleClass().add(SECTION_TITLE_STYLE);

        Label iconPlacementLabel = new Label(Localization.get("ui.settings.icon_parameters.label1"));
        iconPlacementLabel.getStyleClass().add(LABEL_STYLE);
        ComboBox<String> iconPlacements = new ComboBox<>(
                FXCollections.observableArrayList(ProgramConfig.iconPlacements));
        iconPlacements.getStyleClass().add(COMBOBOX_STYLE);
        iconPlacementLabel.setLabelFor(iconPlacements);
        iconPlacements.valueProperty().bindBidirectional(appSettings.getIconPlacement());

        Label iconSizeLabel = new Label(Localization.get("ui.settings.icon_parameters.label2"));
        iconSizeLabel.getStyleClass().add(LABEL_STYLE);
        GridPane sizes = new GridPane();
        sizes.setHgap(10);
        sizes.setVgap(5);
        iconSizeLabel.setLabelFor(sizes);
        Label iconWidthLabel = new Label(Localization.get("ui.settings.icon_parameters.label3"));
        iconWidthLabel.getStyleClass().add(LABEL_STYLE);
        Spinner<Integer> iconWidth = new Spinner<>(64, 256, 64, 1);
        iconWidth.getStyleClass().add(SPINNER_STYLE);
        iconWidth.setEditable(true);
        iconWidthLabel.setLabelFor(iconWidth);
        Label iconHeightLabel = new Label(Localization.get("ui.settings.icon_parameters.label4"));
        iconHeightLabel.getStyleClass().add(LABEL_STYLE);
        Spinner<Integer> iconHeight = new Spinner<>(64, 256, 64, 1);
        iconHeight.getStyleClass().add(SPINNER_STYLE);
        iconHeight.setEditable(true);
        iconHeightLabel.setLabelFor(iconHeight);
        sizes.add(iconWidthLabel, 0, 0);
        sizes.add(iconWidth, 1, 0);
        sizes.add(iconHeightLabel, 0, 1);
        sizes.add(iconHeight, 1, 1);
        Bindings.bindBidirectional(iconWidth.getValueFactory().valueProperty(), appSettings.getIconWidth());
        Bindings.bindBidirectional(iconHeight.getValueFactory().valueProperty(), appSettings.getIconHeight());

        Label iconImageLabel = new Label(Localization.get("ui.settings.icon_parameters.label5"));
        iconImageLabel.getStyleClass().add(LABEL_STYLE);
        HBox iconButtons = new HBox(10);
        Button useDefaultIconImageButton = new Button(Localization.get("ui.settings.icon_parameters.button1"));
        useDefaultIconImageButton.getStyleClass().add(BUTTON_STYLE);
        useDefaultIconImageButton.setOnAction(_ -> appSettings.getDefaultIconPath().set("Default"));
        Button iconImageButton = new Button(Localization.get("ui.settings.icon_parameters.button2"));
        iconImageButton.getStyleClass().add(BUTTON_STYLE);
        FileChooser imageChooser = new FileChooser();
        imageChooser.setTitle(Localization.get("ui.settings.icon_parameters.chooser"));
        imageChooser.getExtensionFilters().setAll(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.gif", "*.bmp"));
        iconImageButton.setOnAction(_ -> {
            File selectedImage = imageChooser.showOpenDialog(stage);
            if (selectedImage != null) {
                appSettings.getDefaultIconPath().set(selectedImage.getAbsolutePath());
            }
        });
        iconButtons.getChildren().addAll(useDefaultIconImageButton, iconImageButton);

        floatingIconParameters.getChildren().setAll(titleLabel, iconPlacementLabel, iconPlacements, iconSizeLabel, sizes,
                iconImageLabel, iconButtons);
        VBox.setMargin(iconSizeLabel, new Insets(15, 0, 0, 0));
        VBox.setMargin(iconImageLabel, new Insets(15, 0, 0, 0));
        return floatingIconParameters;
    }

    private VBox getTranslationWindowParameters() {
        VBox translationWindowParameters = new VBox(15);
        translationWindowParameters.setPadding(new Insets(15));

        Label titleLabel = new Label(Localization.get("ui.settings.window_parameters.title"));
        titleLabel.getStyleClass().add(SECTION_TITLE_STYLE);

        Label windowSizeLabel = new Label(Localization.get("ui.settings.window_parameters.label1"));
        windowSizeLabel.getStyleClass().add(LABEL_STYLE);
        GridPane sizes = new GridPane();
        sizes.setHgap(10);
        sizes.setVgap(5);
        Label windowWidthLabel = new Label(Localization.get("ui.settings.window_parameters.label2"));
        windowWidthLabel.getStyleClass().add(LABEL_STYLE);
        Spinner<Integer> windowWidth = new Spinner<>(128, 512, 128, 16);
        windowWidth.getStyleClass().add(SPINNER_STYLE);
        windowWidth.setEditable(true);
        windowWidthLabel.setLabelFor(windowWidth);
        Label windowHeightLabel = new Label(Localization.get("ui.settings.window_parameters.label3"));
        windowHeightLabel.getStyleClass().add(LABEL_STYLE);
        Spinner<Integer> windowHeight = new Spinner<>(128, 512, 128, 16);
        windowHeight.getStyleClass().add(SPINNER_STYLE);
        windowHeight.setEditable(true);
        windowHeightLabel.setLabelFor(windowHeight);
        sizes.add(windowWidthLabel, 0, 0);
        sizes.add(windowWidth, 1, 0);
        sizes.add(windowHeightLabel, 0, 1);
        sizes.add(windowHeight, 1, 1);
        Bindings.bindBidirectional(windowWidth.getValueFactory().valueProperty(), appSettings.getTranslationWindowWidth());
        Bindings.bindBidirectional(windowHeight.getValueFactory().valueProperty(), appSettings.getTranslationWindowHeight());

        Label fontLabel = new Label(Localization.get("ui.settings.window_parameters.label4"));
        fontLabel.getStyleClass().add(LABEL_STYLE);
        GridPane font = new GridPane();
        font.setHgap(10);
        font.setVgap(5);
        Label fontFamilyLabel = new Label(Localization.get("ui.settings.window_parameters.label5"));
        fontFamilyLabel.getStyleClass().add(LABEL_STYLE);
        ComboBox<String> fontFamily = new ComboBox<>(FXCollections.observableArrayList(ProgramConfig.fontFamilies));
        fontFamily.getStyleClass().add(COMBOBOX_STYLE);
        fontFamilyLabel.setLabelFor(fontFamily);
        Label fontSizeLabel = new Label(Localization.get("ui.settings.window_parameters.label6"));
        fontSizeLabel.getStyleClass().add(LABEL_STYLE);
        Spinner<Integer> fontSize = new Spinner<>(8, 32, 14, 1);
        fontSize.getStyleClass().add(SPINNER_STYLE);
        fontSize.setEditable(true);
        fontSizeLabel.setLabelFor(fontSize);
        font.add(fontFamilyLabel, 0, 0);
        font.add(fontFamily, 1, 0);
        font.add(fontSizeLabel, 0,1 );
        font.add(fontSize, 1, 1);
        Bindings.bindBidirectional(fontSize.getValueFactory().valueProperty(), appSettings.getFontSize());
        fontFamily.valueProperty().bindBidirectional(appSettings.getFontFamily());

        CheckBox showInitialText = new CheckBox(Localization.get("ui.settings.window_parameters.checkbox1"));
        showInitialText.getStyleClass().add(CHECKBOX_STYLE);
        showInitialText.selectedProperty().bindBidirectional(appSettings.getShowInitialText());

        Label translationWindowPlacemenetsLabel = new Label(Localization.get("ui.settings.window_parameters.label7"));
        translationWindowPlacemenetsLabel.getStyleClass().add(LABEL_STYLE);
        ComboBox<String> translationWindowPlacements = new ComboBox<>(
                FXCollections.observableArrayList(ProgramConfig.translationWindowPlacements));
        translationWindowPlacements.getStyleClass().add(COMBOBOX_STYLE);
        translationWindowPlacemenetsLabel.setLabelFor(translationWindowPlacements);
        translationWindowPlacements.setOnAction(_ -> {
            if ("Other".equals(translationWindowPlacements.getValue())) {
                PositionSelectionWindow selector = new PositionSelectionWindow();
                PositionSelectionWindow.Result result = selector.showAndWait();

                appSettings.getTranslationWindowXFactor().set(result.xFactor());
                appSettings.getTranslationWindowYFactor().set(result.yFactor());
            }
        });
        translationWindowPlacements.valueProperty().bindBidirectional(appSettings.getTranslationWindowPlacement());

        HBox autoClosePanel = new HBox(15);
        autoClosePanel.setAlignment(Pos.CENTER_LEFT);
        CheckBox enableAutoClosing = new CheckBox(Localization.get("ui.settings.window_parameters.checkbox2"));
        enableAutoClosing.getStyleClass().add(CHECKBOX_STYLE);
        enableAutoClosing.selectedProperty().bindBidirectional(appSettings.getEnableAutoClosing());

        Spinner<Integer> timeBeforeClosing = new Spinner<>(5, 60, 5, 1);
        timeBeforeClosing.getStyleClass().add(SPINNER_STYLE);
        timeBeforeClosing.disableProperty().bind(enableAutoClosing.selectedProperty().not());
        timeBeforeClosing.setEditable(true);
        Bindings.bindBidirectional(timeBeforeClosing.getValueFactory().valueProperty(),
                appSettings.getTimeBeforeClosing());
        Label secondsLabel = new Label(Localization.get("ui.settings.window_parameters.label8"));
        secondsLabel.getStyleClass().add(LABEL_STYLE);
        autoClosePanel.getChildren().addAll(enableAutoClosing, timeBeforeClosing, secondsLabel);

        translationWindowParameters.getChildren().setAll(titleLabel, windowSizeLabel, sizes,
                translationWindowPlacemenetsLabel, translationWindowPlacements, createSeparator(), fontLabel, font,
                createSeparator(), showInitialText, autoClosePanel);
        VBox.setMargin(autoClosePanel, new Insets(15, 0, 0,0));
        return translationWindowParameters;
    }

    private Separator createSeparator() {
        Separator separator = new Separator();
        separator.getStyleClass().add("separator");
        VBox.setMargin(separator, new Insets(5, 0, 5, 0));

        return separator;
    }

    public void show() {
        stage.show();
        stage.toFront();
    }
}
