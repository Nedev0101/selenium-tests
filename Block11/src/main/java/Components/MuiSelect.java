package Components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;

public class MuiSelect {
    private final Wait<WebDriver> wait;
    private final By trigger;

    public MuiSelect(Wait<WebDriver> wait, String triggerTestId) {
        this.wait = wait;
        this.trigger = By.cssSelector(
                "[data-testid='" + triggerTestId + "'], "
                        + "#mui-component-select-category"
        );
    }

    public void select(String optionTestId, String optionDataValue) {
        WebElement triggerElement = wait.until(
                ExpectedConditions.elementToBeClickable(trigger)
        );
        triggerElement.click();

        By option = By.cssSelector(
                "[data-testid='" + optionTestId + "'], "
                        + "li[data-value='" + optionDataValue + "']"
        );

        WebElement optionElement = wait.until(
                ExpectedConditions.visibilityOfElementLocated(option)
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(optionElement)
        ).click();
    }
}