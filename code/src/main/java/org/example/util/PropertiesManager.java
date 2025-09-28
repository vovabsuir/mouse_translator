package org.example.util;

import lombok.Getter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.Properties;

@Getter
public class PropertiesManager {
    private Properties properties;

    public void loadProperties() {
        properties = new Properties();
        try (Reader reader = new InputStreamReader(new FileInputStream(Paths.get(System.getProperty("user.dir"),
                "app", "configs", "app.properties").toFile()), StandardCharsets.UTF_8)) {
            properties.load(reader);
        } catch (IOException e) {
            ErrorDialog.showError(Localization.get("error.file"), e.getMessage());
        }
    }

    public void saveProperties() {
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(Paths.get(System.getProperty("user.dir"),
                "app", "configs", "app.properties").toFile()), StandardCharsets.UTF_8)) {
            properties.store(writer, null);
        } catch (IOException e) {
            ErrorDialog.showError(Localization.get("error.file"), e.getMessage());
        }
    }
}
