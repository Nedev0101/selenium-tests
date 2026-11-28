package Base;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.nio.file.Files;
import java.nio.file.Path;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@ExtendWith(BaseTest.ScreenshotExtension.class)
public abstract class BaseTest {

    public static final String BASE_URL = "http://localhost:5173";

    protected WebDriver driver;
    protected WebDriverWait wait;

    public static class ScreenshotExtension
            implements AfterTestExecutionCallback {

        @Override
        public void afterTestExecution(ExtensionContext context) throws Exception {
            if (context.getExecutionException().isEmpty()) {
                return;
            }

            Object testInstance = context.getTestInstance().orElse(null);

            if (testInstance instanceof BaseTest baseTest
                    && baseTest.driver instanceof TakesScreenshot screenshot) {

                String testName = context.getRequiredTestMethod().getName();

                byte[] image =
                        screenshot.getScreenshotAs(OutputType.BYTES);

                Path directory = Path.of("target", "screenshots");
                Files.createDirectories(directory);
                Files.write(directory.resolve(testName + ".png"), image);
            }
        }
    }

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1400,900");

        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        options.setExperimentalOption("prefs", prefs);

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
