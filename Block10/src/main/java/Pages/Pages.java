package Pages;

import Base.BasePage;
import Base.PageUrl;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.time.Duration;
import java.util.Properties;

public final class Pages {

    private Pages() {
    }

    public static <T extends BasePage> T open(
            WebDriver driver,
            Class<T> pageClass) {
        WebDriverWait wait =
                new WebDriverWait(driver, Duration.ofSeconds(10));
        return open(driver, wait, pageClass);
    }

    public static <T extends BasePage> T open(
            WebDriver driver,
            WebDriverWait wait,
            Class<T> pageClass) {

        Properties properties = new Properties();

        try (InputStream input =
                     Pages.class.getResourceAsStream("/config.properties")) {
            if (input == null) {
                throw new IllegalStateException("config.properties not found");
            }
            properties.load(input);
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }

        String baseUrl = System.getProperty(
                "baseUrl",
                properties.getProperty("baseUrl")
        );

        PageUrl annotation =
                pageClass.getAnnotation(PageUrl.class);

        if (annotation == null) {
            throw new IllegalArgumentException(
                    pageClass.getSimpleName()
                            + " does not have @PageUrl"
            );
        }

        String pageUrl = baseUrl + annotation.value();
        driver.get(pageUrl);

        try {
            Constructor<T> constructor =
                    pageClass.getConstructor(WebDriver.class, WebDriverWait.class);

            return constructor.newInstance(driver, wait);
        } catch (ReflectiveOperationException exception) {
            throw new RuntimeException(
                    "Could not create page: " + pageClass.getName(),
                    exception
            );
        }
    }
}
