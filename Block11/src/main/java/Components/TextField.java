package Components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;

import java.util.Objects;

public class TextField {
    private final Wait<WebDriver> wait;
    private final By testIdLocator;
    private final By nameLocator;

    public TextField(Wait<WebDriver> wait, String testId, String name) {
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
        WebElement root = wait.until(driver ->
                Objects.requireNonNull(findElement(driver.findElements(testIdLocator))
                        .orElseGet(() -> findElement(driver.findElements(nameLocator)).orElse(null)))
        );

        WebElement field = isTextField(root)
                ? root
                : root.findElement(By.cssSelector("input, textarea"));

        field = wait.until(ExpectedConditions.elementToBeClickable(field));
        field.clear();
        field.sendKeys(value);

        if (field.getAttribute("value").isBlank()) {
            throw new AssertionError("Field was not populated: " + testIdLocator);
        }
    }

    private java.util.Optional<WebElement> findElement(java.util.List<WebElement> elements) {
        return elements.stream().findFirst();
    }

    private boolean isTextField(WebElement element) {
        String tagName = element.getTagName();
        return "input".equalsIgnoreCase(tagName)
                || "textarea".equalsIgnoreCase(tagName);
    }
}