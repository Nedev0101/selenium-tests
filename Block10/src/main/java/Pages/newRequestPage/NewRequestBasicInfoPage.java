package Pages.newRequestPage;

import Models.BasicInfoFromData;
import Pages.FormPage;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class NewRequestBasicInfoPage extends FormPage<BasicInfoFromData> {

    private static final By REQUEST_TITLE_FIELD = By.xpath("//*[@name='title']");
    private static final By DESCRIPTION = By.xpath("//*[@name='description']");
    private static final By DATE_OF_REQUEST = By.xpath("//*[@name='dateOfRequest']");
    private static final By CATEGORY_DROPDOWN = By.xpath("//*[@id='mui-component-select-category']");
    private static final By OPEN_DROPDOWN_LIST = By.cssSelector("ul[role='listbox']");
    private static final By CATEGORY_ROADS = By.xpath("//li[@data-value='roads-and-infrastructure']");
    private static final By HIGH_PRIORITY = By.xpath("//span[normalize-space()='High']");
    private static final By EMERGENCY_BUTTON = By.xpath("//*[@data-testid='cs-new-request-emergency']");

    public void click(By locator) {wait.until(ExpectedConditions.elementToBeClickable(locator)).click();}

    public NewRequestBasicInfoPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
        this.driver = driver;
        this.wait = wait;
    }

public NewRequestBasicInfoPage inputRequestTitle(String title) {
    WebElement field = wait.until(ExpectedConditions.elementToBeClickable(REQUEST_TITLE_FIELD));
    field.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
    field.sendKeys(title);
    return this;
}

    public NewRequestBasicInfoPage inputDescription(String description) {
        WebElement field = wait.until(ExpectedConditions.elementToBeClickable(DESCRIPTION));
        field.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        field.sendKeys(description);
        return this;
    }

    public NewRequestBasicInfoPage inputDate(String date) {
        WebElement field = wait.until(ExpectedConditions.elementToBeClickable(DATE_OF_REQUEST));
        field.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        field.sendKeys(date);
        return this;
    }


    public NewRequestBasicInfoPage clickEmergency() {
        click(EMERGENCY_BUTTON);
        return this;
    }

    public NewRequestBasicInfoPage selectCategory(String category) {
        wait.until(ExpectedConditions.elementToBeClickable(CATEGORY_DROPDOWN))
                .click();

        By categoryOption = By.xpath(
                "//li[@role='option' and normalize-space()='" + category + "']"
        );

        wait.until(ExpectedConditions.elementToBeClickable(categoryOption))
                .click();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(categoryOption));

        return this;
    }

    public NewRequestBasicInfoPage selectPriority(String priority) {
        By priorityInput = By.xpath(
                "//div[@data-testid='cs-new-request-priority']"
                        + "//input[@value='" + priority.toUpperCase() + "']"
        );

        WebElement input = wait.until(
                ExpectedConditions.presenceOfElementLocated(priorityInput)
        );

        WebElement label = input.findElement(
                By.xpath("./ancestor::label")
        );

        wait.until(ExpectedConditions.elementToBeClickable(label));
        label.click();

        wait.until(driver -> input.isSelected());

        return this;
    }

    @Override
    public void fillForm(BasicInfoFromData formData) {
        inputRequestTitle(formData.title());
        inputDescription(formData.description());
        inputDate(formData.inputDate());
        selectCategory(formData.category());
        selectPriority(formData.priority());
        if (formData.isEmergency()) {
            clickEmergency();
        }
    }

    @Override
    public void submitForm() {
        wait.until(ExpectedConditions.elementToBeClickable(NEXT_BUTTON)).click();
    }
}