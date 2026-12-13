package Components;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Checkbox {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final By locator;

    public Checkbox(WebDriver driver, WebDriverWait wait, String testId) {
        this.driver = driver;
        this.wait = wait;
        this.locator =
                By.cssSelector("[data-testid='" + testId + "']");
    }

    public void check() {
        WebElement root = wait.until(ExpectedConditions.presenceOfElementLocated(locator));

        JavascriptExecutor javascript = (JavascriptExecutor) driver;

        javascript.executeScript("""
                const root = arguments[0];
                const input = root.matches('input')
                        ? root
                        : root.querySelector('input');
                
                if (input) {
                    if (!input.checked) {
                        input.click();
                    }
                } else {
                    root.click();
                }
                """, root);

        wait.until(driver -> {
            WebElement element =
                    driver.findElement(locator);

            WebElement input = element.findElements(By.cssSelector("input"))
                    .stream()
                    .findFirst()
                    .orElse(element);

            return input.isSelected() || "true".equals(element.getAttribute("aria-checked"));
        });
    }
}