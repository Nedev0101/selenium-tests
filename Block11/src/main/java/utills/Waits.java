package utills;

import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Properties;

public final class Waits {
    private Waits() {}

    public static Wait<WebDriver> of(WebDriver driver) {
        Properties properties = new Properties();

        try (InputStream input =
                     Waits.class.getResourceAsStream("/config.properties")) {
            if (input == null) {
                throw new IllegalStateException("config.properties was not found");
            }
            properties.load(input);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not load config.properties",
                    exception
            );
        }

        int timeout = Integer.parseInt(System.getProperty(
                "timeout",
                properties.getProperty("timeout", "10")
        ));

        int polling = Integer.parseInt(System.getProperty(
                "timeout.polling.ms",
                properties.getProperty("timeout.polling.ms", "200")
        ));

        return new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(timeout))
                .pollingEvery(Duration.ofMillis(polling))
                .ignoring(StaleElementReferenceException.class);
    }
}