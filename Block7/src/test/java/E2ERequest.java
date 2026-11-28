import Base.BaseTest;
import Components.Header;
import Models.*;
import Pages.LoginPage;
import Pages.MyRequestsPage;
import Pages.RequestDetailPage;
import Pages.newRequestPage.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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
    void verifyRequestDetailsPage() {
        BasicInfoFromData highRequest = new BasicInfoFromData(
                "High Priority Request",
                "This is a high priority request for something happen on th road",
                "11/10/2026",
                "Roads & Infrastructure",
                "High",
                true
        );

        BasicInfoFromData urgentRequest = new BasicInfoFromData(
                "Urgent Priority Request",
                "This is a urgent priority request for something happen on th road",
                "11/10/2026",
                "Roads & Infrastructure",
                "Urgent",
                true
        );

        LocationDetailsFromData locationData =
                new LocationDetailsFromData(
                        "Main Street 1",
                        "Sofia",
                        "1000",
                        "Near city center"
                );

        ContactInformationFromData contactInfoData =
                new ContactInformationFromData(
                        "EMAIL",
                        "john@example.com",
                        "088123",
                        "123123"
                );

        AdditionalDetailsFromData additionalDetailsData = new AdditionalDetailsFromData(true);
        List<String> wrongPriorityDetails = new ArrayList<>();

        for (BasicInfoFromData request : List.of(highRequest, urgentRequest)) {

            header.openMyRequests();
            header.openNewRequest();

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@name='title']")));

            newRequestBasicInfoPage.fillForm(request);
            newRequestBasicInfoPage.submitForm();

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@name='streetAddress']")));
            newRequestLocationDetailsPage.fillForm(locationData);
            newRequestLocationDetailsPage.submitForm();

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@name='email']")));
            newRequestContactInformationPage.fillForm(contactInfoData);
            newRequestContactInformationPage.submitForm();

            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath("//*[@name='email']")));

            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//*[@data-testid='cs-new-request-agree-terms']")));
            newRequestAdditionalDetailsPage.fillForm(additionalDetailsData);
            newRequestAdditionalDetailsPage.submitForm();

            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//*[@data-testid='cs-new-request-wizard-submit']")));
            newRequestReviewAndSubmitPage.submitRequest();

            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath("//*[@data-testid='cs-new-request-wizard-submit']")));

            header.openMyRequests();
            RequestRow createdRequest = wait.until(driver -> {
                String expectedTitle = request.title().trim().toUpperCase();
                return Objects.requireNonNull(myRequestsPage.requestRows().stream().filter(row -> row.title().trim().toUpperCase()
                        .equals(expectedTitle)).findFirst().orElse(null));
            });

            String expectedPriority = request.priority().trim();
            if (!expectedPriority.equalsIgnoreCase(createdRequest.priority().trim())) {
                wrongPriorityDetails.add(
                        createdRequest.title().trim()
                                + " (expected " + expectedPriority
                                + " but was " + createdRequest.priority().trim() + ")"
                );
            }

            driver.navigate().refresh();
        }

        header.openMyRequests();

        List<RequestRow> rows = wait.until(driver -> {
            List<RequestRow> result = myRequestsPage.requestRows();
            return result.isEmpty() ? null : result;
        });

        List<RequestRow> highOrUrgent = rows.stream().filter(MyRequestsPage.isHighOrUrgent).toList();

        List<RequestRow> remaining = rows.stream().filter(MyRequestsPage.isNeitherHighNorUrgent).toList();

        List<String> filteredTitles = highOrUrgent.stream()
                .map(RequestRow::title)
                .map(String::trim)
                .map(String::toUpperCase)
                .toList();

        List<RequestRow> createdHighRequests = rows.stream()
                .filter(row -> "HIGH PRIORITY REQUEST".equalsIgnoreCase(row.title().trim()))
                .toList();

        List<RequestRow> createdUrgentRequests = rows.stream()
                .filter(row -> "URGENT PRIORITY REQUEST".equalsIgnoreCase(row.title().trim()))
                .toList();


        Assertions.assertAll(
                () -> Assertions.assertTrue(
                        wrongPriorityDetails.isEmpty(),
                        () -> "Wrong request priorities: "
                                + String.join(", ", wrongPriorityDetails)
                ),
                () -> Assertions.assertFalse(createdHighRequests.isEmpty(), "High priority request was not created"),
                () -> Assertions.assertFalse(createdUrgentRequests.isEmpty(), "Urgent priority request was not created"),
                () -> Assertions.assertTrue(filteredTitles.contains("HIGH PRIORITY REQUEST"), "High request was not found in the HIGH/URGENT filter result"),
                () -> Assertions.assertTrue(remaining.stream().noneMatch(MyRequestsPage.isHighOrUrgent), "The negate predicate accepted a matching row"),
                () -> Assertions.assertTrue(highOrUrgent.stream().allMatch(MyRequestsPage.isHighOrUrgent), "The OR predicate accepted a non-HIGH/non-URGENT row"));
    }
}