import Base.BaseTest;
import Components.Header;
import Models.AdditionalDetailsFromData;
import Models.BasicInfoFromData;
import Models.ContactInformationFromData;
import Models.LocationDetailsFromData;
import Pages.LoginPage;
import Pages.MyRequestsPage;
import Pages.RequestDetailPage;
import Pages.newRequestPage.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.WebElement;

import java.nio.file.Paths;


import java.time.Duration;

public class E2ERequest extends BaseTest {

    private LoginPage loginPage;
    private Header header;
    private NewRequestBasicInfoPage newRequestBasicInfoPage;
    private NewRequestLocationDetailsPage newRequestLocationDetailsPage;
    private NewRequestContactInformationPage newRequestContactInformationPage;
    private NewRequestAdditionalDetailsPage newRequestAdditionalDetailsPage;
    private NewRequestReviewAndSubmitPage newRequestReviewAndSubmitPage;
    private MyRequestsPage myRequestsPage;
    private RequestDetailPage requestDetailPage;

    @BeforeEach
    void setup() {
        loginPage = new LoginPage(driver, wait, BASE_URL);
        header = new Header(driver, wait);

        newRequestBasicInfoPage = new NewRequestBasicInfoPage(driver, wait);
        newRequestLocationDetailsPage = new NewRequestLocationDetailsPage(driver, wait);
        newRequestContactInformationPage = new NewRequestContactInformationPage(driver, wait);
        newRequestAdditionalDetailsPage = new NewRequestAdditionalDetailsPage(driver, wait);
        newRequestReviewAndSubmitPage = new NewRequestReviewAndSubmitPage(driver, wait);

        myRequestsPage = new MyRequestsPage(driver, wait);
        requestDetailPage = new RequestDetailPage(driver, wait);

        loginPage.open();
        loginPage.login("john@example.com", "password123");
    }

    @Test
    void loginThroughLocalStorageInSecondBrowser() {
        Object browserStorage = ((JavascriptExecutor) driver).executeScript("""
            return {
              localStorage: Object.fromEntries(Object.entries(localStorage)),
              sessionStorage: Object.fromEntries(Object.entries(sessionStorage)),
              cookies: document.cookie
            };
            """);

        System.out.println(browserStorage);

        ChromeOptions options = new ChromeOptions();
        WebDriver secondDriver = new ChromeDriver(options);

        try {
            secondDriver.get(BASE_URL);

            for (org.openqa.selenium.Cookie cookie : driver.manage().getCookies()) {
                secondDriver.manage().addCookie(cookie);
            }

            JavascriptExecutor secondJs =
                    (JavascriptExecutor) secondDriver;

            secondJs.executeScript("""
                Object.entries(localStorage).forEach(([k,v]) => localStorage.removeItem(k));
                Object.entries(JSON.parse(arguments[0])).forEach(
                    ([k,v]) => localStorage.setItem(k, v)
                );
                """,
                    ((JavascriptExecutor) driver).executeScript(
                            "return JSON.stringify(Object.fromEntries(Object.entries(localStorage)));"));

            secondJs.executeScript("""
                Object.entries(JSON.parse(arguments[0])).forEach(
                    ([k,v]) => sessionStorage.setItem(k, v)
                );
                """,
                    ((JavascriptExecutor) driver).executeScript(
                            "return JSON.stringify(Object.fromEntries(Object.entries(sessionStorage)));"));

            secondDriver.navigate().refresh();

            WebDriverWait secondWait =
                    new WebDriverWait(secondDriver, Duration.ofSeconds(10));

            secondWait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("[data-testid='cs-app-header']")));

            secondWait.until(ExpectedConditions.invisibilityOfElementLocated(
                    By.cssSelector("[data-testid='cs-login-submit']")));
        } finally {
            secondDriver.quit();
        }
    }

    @Test
    void verifyRequestDetailsPage() {
        header.openNewRequest();

        Models.BasicInfoFromData basicInfo = new BasicInfoFromData(
                "Issue Title",
                "This is a high priority request showing something happened in the road",
                "11/10/2026",
                "Roads & Infrastructure",
                "High",
                true);

        Models.LocationDetailsFromData locationData = new LocationDetailsFromData(
                "Main Street 1",
                "Sofia",
                "1000",
                "Near city center"
        );

        Models.ContactInformationFromData contactInfoData = new ContactInformationFromData(
                "EMAIL",
                "john@example.com",
                "088123",
                "123123"
        );

        Models.AdditionalDetailsFromData additionalDetailsData = new AdditionalDetailsFromData(true);

        newRequestBasicInfoPage.fillForm(basicInfo);
        newRequestBasicInfoPage.submitForm();

        newRequestLocationDetailsPage.fillForm(locationData);
        newRequestLocationDetailsPage.submitForm();

        newRequestContactInformationPage.fillForm(contactInfoData);
        newRequestContactInformationPage.submitForm();

        String potholePath = Paths.get(
                "src/test/resources/pothole.png"
        ).toAbsolutePath().toString();

        WebElement fileInput = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.cssSelector("input[type='file']")
                )
        );

        fileInput.sendKeys(potholePath);

        newRequestAdditionalDetailsPage.fillForm(additionalDetailsData);
        newRequestAdditionalDetailsPage.submitForm();

        newRequestReviewAndSubmitPage.submitRequest();

        header.openMyRequests();
        myRequestsPage.openLatestRequest();

        Assertions.assertTrue(wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//*[contains(normalize-space(), 'pothole.png')]"))).isDisplayed(), "pothole.png was not found in Attachments");

        Assertions.assertAll(() -> Assertions.assertEquals(basicInfo.title(), requestDetailPage.title(), "Request title is incorrect."),
                () -> Assertions.assertEquals("High", requestDetailPage.priority(), "Priority is incorrect."),
                () -> Assertions.assertEquals("Submitted", requestDetailPage.status(), "Status is incorrect."),
                () -> Assertions.assertTrue(requestDetailPage.requestId().matches("REQ-\\d{4}-\\d{6}"), "Request ID format is invalid."));

    }
}