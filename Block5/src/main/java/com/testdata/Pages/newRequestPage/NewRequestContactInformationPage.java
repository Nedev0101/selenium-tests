package com.testdata.Pages.newRequestPage;


import com.testdata.Models.ContactInformationFromData;

import com.testdata.Pages.FormPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class NewRequestContactInformationPage extends FormPage<ContactInformationFromData> {

    public NewRequestContactInformationPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }
    private static final By CONTACT_METHOD = By.xpath("//*[@id='mui-component-select-contactMethod']");
    private static final By EMAIL_METHOD = By.xpath("//li[@data-value='EMAIL']");
    private static final By EMAIL_FIELD = By.xpath("//*[@name='email']");
    private static final By PHONE_FIELD = By.xpath("//*[@name='phone']");
    private static final By ALTERNATIVE_PHONE = By.xpath("//input[@name='alternatePhone']");

    public void selectContactMethod(String method) {
        wait.until(ExpectedConditions.elementToBeClickable(CONTACT_METHOD)).click();
        By option = By.xpath("//li[@data-value='" + method + "']");
        wait.until(ExpectedConditions.elementToBeClickable(option)).click();
    }

    public void click(By locator) {wait.until(ExpectedConditions.elementToBeClickable(locator)).click();}

    public void inputEmail(String email) {
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(EMAIL_FIELD));
        field.clear();
        field.sendKeys(email);
    }

    public void inputPhone(String phone) {
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(PHONE_FIELD));
        field.clear();
        field.sendKeys(phone);
    }

    private void inputAlternativePhone(String phone) {
        // Alternate phone is optional and may not exist.
        if (driver.findElements(ALTERNATIVE_PHONE).isEmpty()) {
            return;
        }

        WebElement field = wait.until(
                ExpectedConditions.visibilityOfElementLocated(ALTERNATIVE_PHONE));
        field.clear();
        field.sendKeys(phone);
    }

    @Override
    public void fillForm(ContactInformationFromData formData) {
        selectContactMethod(formData.contactMethod());
        inputEmail(formData.email());
        inputPhone(formData.phoneNumber());
        inputAlternativePhone(formData.alternativePhone());
    }

    @Override
    public void submitForm() {
        wait.until(ExpectedConditions.elementToBeClickable(NEXT_BUTTON)).click();
    }
}
