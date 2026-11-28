package Pages.newRequestPage;


import Models.LocationDetailsFromData;
import Pages.FormPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.Keys;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class NewRequestLocationDetailsPage extends FormPage<LocationDetailsFromData> {

    private static final By STREET_ADDRESS = By.xpath("//*[@name='streetAddress']");
    private static final By CITY = By.xpath("//*[@name='city']");
    private static final By POSTAL_CODE = By.xpath("//*[@name='postalCode']");
    private static final By LOCATION = By.xpath("//*[@name='locationText']");

    public NewRequestLocationDetailsPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public void click(By locator) {wait.until(ExpectedConditions.elementToBeClickable(locator)).click();}

    @Override
    public void fillForm(LocationDetailsFromData formData) {
        inputStreetAddress(formData.address());
        inputCity(formData.city());
        inputPostalCode(formData.postalCode());
        inputLocationDescription(formData.locationDescription());
    }

    @Override
    public void submitForm() {
        wait.until(ExpectedConditions.elementToBeClickable(NEXT_BUTTON)).click();
    }

public NewRequestLocationDetailsPage inputStreetAddress(String address) {
    WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(STREET_ADDRESS));
    field.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
    field.sendKeys(address);
    return this;
}

    public NewRequestLocationDetailsPage inputCity(String city) {
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(CITY));
        field.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        field.sendKeys(city);
        return this;
    }

    public NewRequestLocationDetailsPage inputPostalCode(String postalCode) {
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(POSTAL_CODE));
        field.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        field.sendKeys(postalCode);
        return this;
    }

    public NewRequestLocationDetailsPage inputLocationDescription(String location) {
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(LOCATION));
        field.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        field.sendKeys(location);
        return this;
    }
}