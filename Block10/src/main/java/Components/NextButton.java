package Components;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class NextButton {
    private final WebDriverWait wait;
    private final By locator;

    public NextButton(WebDriverWait wait) {
        this.wait = wait;
        this.locator = By.cssSelector(
                "[data-testid='cs-new-request-wizard-next']"
        );
    }

    public void click() {
        wait.until(
                ExpectedConditions.elementToBeClickable(locator)
        ).click();
    }
}