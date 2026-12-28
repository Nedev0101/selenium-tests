package Components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;

public class CharacterCounter {
    private final Wait<WebDriver> wait;
    private final By locator;

    public CharacterCounter(Wait<WebDriver> wait, String testId) {
        this.wait = wait;
        this.locator =
                By.cssSelector("[data-testid='" + testId + "']");
    }

    public String getText() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(locator)
        ).getText().trim();
    }
}