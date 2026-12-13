package Components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class RadioGroup {
    private final WebDriverWait wait;

    public RadioGroup(WebDriverWait wait) {
        this.wait = wait;
    }

    public void select(String optionTestId) {
        String priorityValue = optionTestId.substring(
                optionTestId.lastIndexOf('-') + 1
        ).toUpperCase();

        By priorityInput = By.xpath(
                "//div[@data-testid='cs-new-request-priority']"
                        + "//input[@value='" + priorityValue + "']"
        );

        WebElement input = wait.until(
                ExpectedConditions.presenceOfElementLocated(priorityInput)
        );

        WebElement label = input.findElement(
                By.xpath("./ancestor::label")
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(label)
        ).click();

        wait.until(driver -> input.isSelected());
    }
}