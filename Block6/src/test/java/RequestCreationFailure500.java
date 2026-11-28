import Base.BaseTest;
import Components.Header;
import Models.AdditionalDetailsFromData;
import Models.BasicInfoFromData;
import Models.ContactInformationFromData;
import Models.LocationDetailsFromData;
import Pages.LoginPage;
import Pages.newRequestPage.NewRequestAdditionalDetailsPage;
import Pages.newRequestPage.NewRequestBasicInfoPage;
import Pages.newRequestPage.NewRequestContactInformationPage;
import Pages.newRequestPage.NewRequestLocationDetailsPage;
import Pages.newRequestPage.NewRequestReviewAndSubmitPage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.devtools.DevTools;
import org.openqa.selenium.devtools.v155.fetch.Fetch;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public class RequestCreationFailure500 extends BaseTest {

    private Header header;
    private NewRequestBasicInfoPage basicInfo;
    private NewRequestLocationDetailsPage location;
    private NewRequestContactInformationPage contact;
    private NewRequestAdditionalDetailsPage details;
    private NewRequestReviewAndSubmitPage review;

    @BeforeEach
    void setUpTest() {
        LoginPage loginPage = new LoginPage(driver, wait, BASE_URL);
        header = new Header(driver, wait);
        location = new NewRequestLocationDetailsPage(driver, wait);
        contact = new NewRequestContactInformationPage(driver, wait);

        basicInfo = new NewRequestBasicInfoPage(driver, wait);
        details = new NewRequestAdditionalDetailsPage(driver, wait);
        review = new NewRequestReviewAndSubmitPage(driver, wait);

        loginPage.open();
        loginPage.login("john@example.com", "password123");
    }

    @Test
    void shouldReturn500AndRemainOnWizardPage() {
        header.openNewRequest();

        basicInfo.fillForm(new BasicInfoFromData(
                "Request Failure Test",
                "Testing the service request error state with returning error 500",
                "11/10/2026",
                "Roads & Infrastructure",
                "High",
                true
        ));
        basicInfo.submitForm();

        location.fillForm(new LocationDetailsFromData(
                "Main Street 1",
                "Sofia",
                "1000",
                "Near city center"
        ));
        location.submitForm();

        contact.fillForm(new ContactInformationFromData(
                "EMAIL",
                "john@example.com",
                "088123",
                "123123"
        ));
        contact.submitForm();

        details.fillForm(new AdditionalDetailsFromData(true));
        details.submitForm();

        AtomicInteger postCount = new AtomicInteger();
        String wizardUrl = driver.getCurrentUrl();

        ChromeDriver chromeDriver = (ChromeDriver) driver;
        DevTools devTools = chromeDriver.getDevTools();
        devTools.createSession();

        devTools.send(Fetch.enable(
                Optional.of(List.of(
                        new org.openqa.selenium.devtools.v155.fetch.model.RequestPattern(
                                Optional.of("*api/v1/requests*"),
                                Optional.empty(),
                                Optional.empty()
                        )
                )),
                Optional.empty()
        ));

        devTools.addListener(
                Fetch.requestPaused(),
                pausedRequest -> {
                    String method =
                            pausedRequest.getRequest().getMethod();

                    if ("OPTIONS".equalsIgnoreCase(method)) {
                        devTools.send(Fetch.fulfillRequest(
                                pausedRequest.getRequestId(),
                                204,
                                Optional.empty(),
                                Optional.empty(),
                                Optional.empty(),
                                Optional.empty()
                        ));
                        return;
                    }

                    postCount.incrementAndGet();

                    String responseBody =
                            "{\"message\":\"Unable to create service request at this time\"}";

                    devTools.send(Fetch.fulfillRequest(
                            pausedRequest.getRequestId(),
                            500,
                            Optional.empty(),
                            Optional.of(Base64.getEncoder().encodeToString(
                                    responseBody.getBytes(StandardCharsets.UTF_8)
                            )),
                            Optional.of("Internal Server Error"),
                            Optional.empty()
                    ));
                }
        );

        review.submitRequest();

        WebElement error = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath(
                                "//*[contains(normalize-space(), "
                                        + "'Unable to create service request at this time')]"
                        )
                )
        );

        Assertions.assertAll(
                () -> Assertions.assertTrue(
                        error.isDisplayed(),
                        "The service request error was not displayed."
                ),
                () -> Assertions.assertEquals(
                        1,
                        postCount.get(),
                        "POST /api/v1/requests was not intercepted once."
                ),
                () -> Assertions.assertEquals(
                        wizardUrl,
                        driver.getCurrentUrl(),
                        "The wizard should remain on the review page."
                ),
                () -> Assertions.assertTrue(
                        driver.findElement(
                                By.xpath(
                                        "//*[@data-testid='cs-new-request-wizard-submit']"
                                )
                        ).isDisplayed(),
                        "The submit button should remain visible."
                )
        );
        devTools.send(Fetch.disable());
    }
}


