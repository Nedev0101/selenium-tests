package Base;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

@ExtendWith({
        BaseTest.ScreenshotExtension.class,
        BaseTest.TestRunLogger.class
})
public abstract class BaseTest {

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected String baseUrl;
    protected boolean headless;
    protected int timeout;

    public static class ScreenshotExtension
            implements AfterTestExecutionCallback {

        @Override
        public void afterTestExecution(ExtensionContext context)
                throws Exception {
            if (context.getExecutionException().isEmpty()) {
                return;
            }

            Object testInstance = context.getTestInstance().orElse(null);

            if (testInstance instanceof BaseTest baseTest
                    && baseTest.driver instanceof TakesScreenshot screenshot) {

                String testName =
                        context.getRequiredTestMethod().getName();

                byte[] image =
                        screenshot.getScreenshotAs(OutputType.BYTES);

                Path directory =
                        Path.of("target", "screenshots");

                Files.createDirectories(directory);
                Files.write(directory.resolve(testName + ".png"), image);
            }
        }
    }

    public static class TestRunLogger
            implements AfterTestExecutionCallback {

        private static final DateTimeFormatter FORMATTER =
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        @Override
        public void afterTestExecution(ExtensionContext context)
                throws Exception {
            String testName =
                    context.getRequiredTestClass().getSimpleName()
                            + "."
                            + context.getRequiredTestMethod().getName();

            String status = context.getExecutionException().isPresent()
                    ? "FAILED"
                    : "PASSED";

            String row =
                    LocalDateTime.now().format(FORMATTER)
                            + ", "
                            + testName
                            + ", "
                            + status
                            + System.lineSeparator();

            Path logDirectory = Path.of("target", "logs");
            Files.createDirectories(logDirectory);

            Files.writeString(
                    logDirectory.resolve("test-run.log"),
                    row,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        }
    }

    @BeforeEach
    void setUp() throws IOException {
        Properties properties = new Properties();

        try (InputStream input =
                     getClass().getResourceAsStream("/config.properties")) {
            if (input == null) {
                throw new IllegalStateException(
                        "config.properties was not found in src/test/resources"
                );
            }

            properties.load(input);
        }

        baseUrl = System.getProperty(
                "baseUrl",
                properties.getProperty("baseUrl")
        );

        headless = Boolean.parseBoolean(System.getProperty(
                "headless",
                properties.getProperty("headless")
        ));

        timeout = Integer.parseInt(System.getProperty(
                "timeout",
                properties.getProperty("timeout")
        ));

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1400,900");

        if (headless) {
            options.addArguments("--headless=new");
        }

        Path downloadDirectory =
                Path.of("target", "downloads").toAbsolutePath();

        Files.createDirectories(downloadDirectory);

        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory",
                downloadDirectory.toString());
        prefs.put("download.prompt_for_download", false);
        prefs.put("download.directory_upgrade", true);
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);

        options.setExperimentalOption("prefs", prefs);

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(timeout)
        );
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}