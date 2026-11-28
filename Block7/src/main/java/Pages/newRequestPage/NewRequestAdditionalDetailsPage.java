package Pages.newRequestPage;


import Models.AdditionalDetailsFromData;
import Pages.FormPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class NewRequestAdditionalDetailsPage extends FormPage<AdditionalDetailsFromData> {

    private static final By TERMS_BUTTON = By.xpath("//*[@data-testid='cs-new-request-agree-terms']");
//    WebDriverWait wait;

    public NewRequestAdditionalDetailsPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
        this.driver = driver;
        this.wait = wait;
    }

    @Override
    public void fillForm(AdditionalDetailsFromData formData) {

        if (formData.shouldAcceptTerms())
            acceptTerms();
    }

    @Override
    public void submitForm() {
        click(NEXT_BUTTON);
    }

    public NewRequestAdditionalDetailsPage acceptTerms() {
        WebElement terms = wait.until(
                ExpectedConditions.presenceOfElementLocated(TERMS_BUTTON));

        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("""
                const root = arguments[0];
                const input = root.matches('input')
                        ? root
                        : root.querySelector('input');
                if (input && !input.checked) input.click();
                else if (!input) root.click();
                """, terms);

        wait.until(driver -> (Boolean)
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("""
                        const root = document.querySelector(
                                '[data-testid=\\"cs-new-request-agree-terms\\"]');
                        if (!root) return false;
                        const input = root.matches('input')
                                ? root
                                : root.querySelector('input');
                        return input ? input.checked
                                : root.getAttribute('aria-checked') === 'true';
                        """));
        return this;
    }

    public void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }
}