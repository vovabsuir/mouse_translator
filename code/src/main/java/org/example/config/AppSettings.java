package org.example.config;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import lombok.Getter;
import lombok.Setter;
import org.example.util.Property;

@Getter
public class AppSettings {
    @Property("cohereApiKey")
    private StringProperty cohereApiKey;
    @Property("deepLApiKey")
    private StringProperty deepLApiKey;
    @Property("translationProvider")
    private StringProperty translationProvider;
    @Property("enableAutostart")
    private BooleanProperty enableAutostart;
    @Property("defaultSourceLanguage")
    private StringProperty defaultSourceLanguage;
    @Property("defaultTargetLanguage")
    private StringProperty defaultTargetLanguage;

    @Setter
    @Property("defaultIconPath")
    private StringProperty defaultIconPath;
    @Setter
    @Property("hoverIconPath")
    private StringProperty hoverIconPath;
    @Property("iconPlacement")
    private StringProperty iconPlacement;
    @Property("iconWidth")
    private ObjectProperty<Integer> iconWidth;
    @Property("iconHeight")
    private ObjectProperty<Integer> iconHeight;

    @Property("translationWindowXFactor")
    private DoubleProperty translationWindowXFactor;
    @Property("translationWindowYFactor")
    private DoubleProperty translationWindowYFactor;
    @Property("translationWindowWidth")
    private ObjectProperty<Integer> translationWindowWidth;
    @Property("translationWindowHeight")
    private ObjectProperty<Integer> translationWindowHeight;
    @Property("fontSize")
    private ObjectProperty<Integer> fontSize;
    @Property("fontFamily")
    private StringProperty fontFamily;
    @Property("showInitialText")
    private BooleanProperty showInitialText;
    @Property("translationWindowPlacement")
    private StringProperty translationWindowPlacement;
    @Property("timeBeforeClosing")
    private ObjectProperty<Integer> timeBeforeClosing;
    @Property("enableAutoClosing")
    private BooleanProperty enableAutoClosing;

    private final BooleanProperty isSettingsChanged = new SimpleBooleanProperty(false);
    @Setter
    private boolean isLoading = false;

    public AppSettings() {
        translationWindowXFactor = new SimpleDoubleProperty();
        translationWindowYFactor = new SimpleDoubleProperty();
        deepLApiKey = new SimpleStringProperty();
        cohereApiKey = new SimpleStringProperty();
        translationWindowWidth = new SimpleObjectProperty<>();
        translationWindowHeight = new SimpleObjectProperty<>();
        defaultSourceLanguage = new SimpleStringProperty();
        defaultTargetLanguage = new SimpleStringProperty();
        translationProvider = new SimpleStringProperty();
        iconPlacement = new SimpleStringProperty();
        defaultIconPath = new SimpleStringProperty();
        hoverIconPath = new SimpleStringProperty();
        iconWidth = new SimpleObjectProperty<>();
        iconHeight = new SimpleObjectProperty<>();
        fontSize = new SimpleObjectProperty<>();
        fontFamily = new SimpleStringProperty();
        showInitialText = new SimpleBooleanProperty();
        translationWindowPlacement = new SimpleStringProperty();
        timeBeforeClosing = new SimpleObjectProperty<>();
        enableAutoClosing = new SimpleBooleanProperty();
        enableAutostart = new SimpleBooleanProperty();

        setupChangeListeners();
    }

    public void copyObject(AppSettings appSettings) {
        this.cohereApiKey =  new SimpleStringProperty(appSettings.cohereApiKey.get());
        this.deepLApiKey =  new SimpleStringProperty(appSettings.deepLApiKey.get());
        this.translationProvider = new SimpleStringProperty(appSettings.translationProvider.get());
        this.iconPlacement = new SimpleStringProperty(appSettings.iconPlacement.get());
        this.iconWidth = new SimpleObjectProperty<>(appSettings.iconWidth.get());
        this.iconHeight = new SimpleObjectProperty<>(appSettings.iconHeight.get());
        this.defaultIconPath = new SimpleStringProperty(appSettings.defaultIconPath.get());
        this.hoverIconPath = new SimpleStringProperty(appSettings.hoverIconPath.get());
        this.defaultSourceLanguage = new SimpleStringProperty(appSettings.defaultSourceLanguage.get());
        this.defaultTargetLanguage = new SimpleStringProperty(appSettings.defaultTargetLanguage.get());
        this.translationWindowXFactor = new SimpleDoubleProperty(appSettings.translationWindowXFactor.get());
        this.translationWindowYFactor = new SimpleDoubleProperty(appSettings.translationWindowYFactor.get());
        this.translationWindowWidth = new SimpleObjectProperty<>(appSettings.translationWindowWidth.get());
        this.translationWindowHeight = new SimpleObjectProperty<>(appSettings.translationWindowHeight.get());
        this.fontSize = new SimpleObjectProperty<>(appSettings.fontSize.get());
        this.fontFamily = new SimpleStringProperty(appSettings.fontFamily.get());
        this.showInitialText = new SimpleBooleanProperty(appSettings.showInitialText.get());
        this.translationWindowPlacement = new SimpleStringProperty(appSettings.translationWindowPlacement.get());
        this.timeBeforeClosing = new SimpleObjectProperty<>(appSettings.timeBeforeClosing.get());
        this.enableAutoClosing = new SimpleBooleanProperty(appSettings.enableAutoClosing.get());
        this.enableAutostart = new SimpleBooleanProperty(appSettings.enableAutostart.get());
    }

    private void setupChangeListeners() {
        addChangeListener(translationProvider);
        addChangeListener(defaultIconPath);
        addChangeListener(iconPlacement);
        addChangeListener(iconWidth);
        addChangeListener(iconHeight);
        addChangeListener(fontSize);
        addChangeListener(fontFamily);
        addChangeListener(showInitialText);
        addChangeListener(translationWindowPlacement);
        addChangeListener(timeBeforeClosing);
        addChangeListener(enableAutoClosing);
        addChangeListener(enableAutostart);
    }

    private<T> void addChangeListener(javafx.beans.property.Property<T> property) {
        property.addListener((_, _, _) -> {
            if (!isLoading) {
                isSettingsChanged.set(true);
            }
        });
    }

    public boolean isSettingsChanged() {
        return isSettingsChanged.get();
    }

    public void setIsSettingsChanged(boolean isSettingsChanged) {
        this.isSettingsChanged.set(isSettingsChanged);
    }
}
