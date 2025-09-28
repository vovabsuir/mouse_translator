package org.example.util;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.StringProperty;
import org.example.config.AppSettings;
import org.example.exception.SettingsMappingException;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.util.Locale;
import java.util.Properties;

public class SettingsAdapter {
    private SettingsAdapter() {
        throw new IllegalStateException("Utility class");
    }

    public static void propertiesToSettings(AppSettings appSettings, Properties props) {
        for (Field field : AppSettings.class.getDeclaredFields()) {
            Property key = field.getAnnotation(Property.class);
            if (key == null) continue;

            String value = props.getProperty(key.value());
            if (value == null) continue;

            try {
                field.setAccessible(true);

                Object property = field.get(appSettings);
                if (property instanceof StringProperty stringProperty) {
                    stringProperty.set(value);
                } else if (property instanceof BooleanProperty booleanProperty) {
                    booleanProperty.set(Boolean.parseBoolean(value));
                } else if (property instanceof DoubleProperty doubleProperty) {
                    doubleProperty.set(Double.parseDouble(value));
                } else if (property instanceof ObjectProperty) {
                    ParameterizedType type = (ParameterizedType) field.getGenericType();
                    Class<?> paramType = (Class<?>) type.getActualTypeArguments()[0];
                    if (paramType == Integer.class) {
                        ((ObjectProperty<Integer>) property).set(Integer.parseInt(value));
                    } else if (paramType == String.class) {
                        ((ObjectProperty<String>) property).set(value);
                    }
                }
            } catch (Exception ex) {
                throw new SettingsMappingException("Failed to map settings from properties: " + ex.getMessage());
            }
        }
    }

    public static void settingsToProperties(AppSettings appSettings, Properties props) {
        for (Field field : AppSettings.class.getDeclaredFields()) {
            Property key = field.getAnnotation(Property.class);
            if (key == null) continue;

            try {
                field.setAccessible(true);
                Object property = field.get(appSettings);

                if (property instanceof StringProperty stringProperty) {
                    props.setProperty(key.value(), stringProperty.get());
                } else if (property instanceof BooleanProperty booleanProperty) {
                    props.setProperty(key.value(), booleanProperty.getValue().toString());
                } else if (property instanceof DoubleProperty doubleProperty) {
                    props.setProperty(key.value(), String.format(Locale.US, "%.5f", doubleProperty.get()));
                } else if (property instanceof ObjectProperty<?> objectProperty) {
                    props.setProperty(key.value(), String.valueOf(objectProperty.get()));
                }
            } catch (Exception ex) {
                throw new SettingsMappingException("Failed to map settings from properties: "
                        + ex.getMessage());
            }
        }
    }
}
