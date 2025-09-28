package org.example.config;

import javafx.scene.text.Font;
import java.util.List;

public class ProgramConfig {
    public static final List<String> iconPlacements = List.of("Bottom left", "Bottom right", "Top left", "Top right");
    public static final List<String> fontFamilies = Font.getFamilies();
    public static final List<String> translationWindowPlacements = List.of("Near floating icon", "Near mouse", "Other");
    public static final List<String> translationProviders = List.of("FT", "DeepL", "LibreTranslate", "Cohere");
    public static final List<String> languages = List.of("en", "ru", "ar", "az", "ca", "zh", "cs", "da", "nl",
            "eo", "fi", "fr", "de", "el", "he", "hi", "hu", "id", "ga", "it", "ja", "ko", "fa", "pl", "pt", "sk", "es", "sv", "tr", "uk");
    public static final String DEFAULT_ICON_PATH = "icon_type1.png";
    public static final String HOVER_ICON_PATH = "icon_type2.png";

    private ProgramConfig() {
        throw new IllegalStateException("Utility class");
    }
}
