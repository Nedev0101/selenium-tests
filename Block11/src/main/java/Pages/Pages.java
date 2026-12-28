package Pages;

import Base.BasePage;
import Base.PageUrl;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Wait;
import utills.Waits;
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
        Wait<WebDriver> wait = Waits.of(driver);
        return open(driver, wait, pageClass);
    }

    public static <T extends BasePage> T open(
            WebDriver driver,
            Wait<WebDriver> wait,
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
                    pageClass.getConstructor(WebDriver.class, Wait.class);

            return constructor.newInstance(driver, wait);
        } catch (ReflectiveOperationException exception) {
            throw new RuntimeException(
                    "Could not create page: " + pageClass.getName(),
                    exception
            );
        }
    }
}
