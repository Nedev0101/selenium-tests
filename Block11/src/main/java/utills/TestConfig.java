package utills;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class TestConfig {
    private TestConfig() {
    }

    public static String apiUrl() {
        String systemValue = System.getProperty("apiUrl");
        if (systemValue != null && !systemValue.isBlank()) {
            return systemValue;
        }

        Properties properties = new Properties();
        try (InputStream input =
                     TestConfig.class.getResourceAsStream("/config.properties")) {
            if (input == null) {
                throw new IllegalStateException(
                        "config.properties was not found on the test classpath");
            }
            properties.load(input);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not read config.properties", exception);
        }

        String value = properties.getProperty("apiUrl");
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "apiUrl is missing from config.properties");
        }
        return value;
    }
}