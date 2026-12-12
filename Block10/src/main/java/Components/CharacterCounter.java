package Components;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class CharacterCounter {
    private final WebDriverWait wait;
    private final By locator;

    public CharacterCounter(WebDriverWait wait, String testId) {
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