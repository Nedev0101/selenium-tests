package Components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;

public class NextButton {
    private final Wait<WebDriver> wait;
    private final By locator;

    public NextButton(Wait<WebDriver> wait) {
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