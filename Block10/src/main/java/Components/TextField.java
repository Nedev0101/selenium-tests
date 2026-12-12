package Components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class TextField {
    private final WebDriverWait wait;
    private final By testIdLocator;
    private final By nameLocator;

    public TextField(WebDriverWait wait, String testId, String name) {
        this.wait = wait;
        this.testIdLocator = By.cssSelector("[data-testid='" + testId + "']");
        this.nameLocator = name == null ? null : By.cssSelector("[name='" + name + "']");
    }

    public boolean isVisible() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(testIdLocator)
        ) != null;
    }

    public String getValue() {
        WebElement root = wait.until(
                ExpectedConditions.visibilityOfElementLocated(testIdLocator)
        );

        WebElement field =
                root.findElements(By.cssSelector("input, textarea"))
                        .stream()
                        .findFirst()
                        .orElse(root);

        return field.getAttribute("value");
    }

    public void set(String value) {
        WebElement root = wait.until(driver -> {
            WebElement found = driver.findElements(testIdLocator)
                    .stream()
                    .findFirst()
                    .orElse(null);

            if (found != null) {
                return found;
            }

            if (nameLocator == null) {
                return null;
            }

            return driver.findElements(nameLocator)
                    .stream()
                    .findFirst()
                    .orElse(null);
        });

        WebElement field =
                "input".equalsIgnoreCase(root.getTagName())
                        || "textarea".equalsIgnoreCase(root.getTagName())
                        ? root
                        : root.findElement(
                        By.cssSelector("input, textarea")
                );

        wait.until(
                ExpectedConditions.elementToBeClickable(field)
        );

        field.clear();
        field.sendKeys(value);

        if (field.getAttribute("value").isBlank()) {
            throw new AssertionError(
                    "Field was not populated: " + testIdLocator
            );
        }
    }
}