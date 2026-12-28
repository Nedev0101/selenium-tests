package Components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;

public class SubmitButton {
    private final Wait<WebDriver> wait;
    private final By locator;

    public SubmitButton(Wait<WebDriver> wait) {
        this.wait = wait;
        this.locator = By.cssSelector("[data-testid='cs-new-request-wizard-submit']");
    }

    public void click() {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }
}