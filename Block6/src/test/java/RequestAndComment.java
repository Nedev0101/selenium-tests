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

import java.util.List;

public class RequestAndComment extends BaseTest {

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

        String commentText = "This traffic is unusual for this time of the day";


        header.openNewRequest();

        BasicInfoFromData basicInfo = new BasicInfoFromData(
                "Issue Title",
                "This is a high priority request including something unusual that has to be reported",
                "11/10/2026",
                "Roads & Infrastructure",
                "High",
                true);

        LocationDetailsFromData locationData = new LocationDetailsFromData(
                "Main Street 1",
                "Sofia",
                "1000",
                "Near city center"
        );

        ContactInformationFromData contactInfoData = new ContactInformationFromData(
                "EMAIL",
                "john@example.com",
                "088123",
                "123123"
        );

        AdditionalDetailsFromData additionalDetailsData = new AdditionalDetailsFromData(true);

        newRequestBasicInfoPage.fillForm(basicInfo);
        newRequestBasicInfoPage.submitForm();

        newRequestLocationDetailsPage.fillForm(locationData);
        newRequestLocationDetailsPage.submitForm();

        newRequestContactInformationPage.fillForm(contactInfoData);
        newRequestContactInformationPage.submitForm();

        newRequestAdditionalDetailsPage.fillForm(additionalDetailsData);
        newRequestAdditionalDetailsPage.submitForm();

        newRequestReviewAndSubmitPage.submitRequest();

        header.openMyRequests();
        myRequestsPage.openLatestRequest();

        requestDetailPage.clickOnAddCommentButton();
        requestDetailPage.addComment(commentText);

        driver.navigate().refresh();

        List<String> comments = wait.until(driver -> {
            List<String> result = requestDetailPage.comments();
            return result.stream().anyMatch(comment -> comment.contains(commentText))
                    ? result
                    : null;
        });

        Assertions.assertTrue(comments.stream().anyMatch(comment -> comment.contains(commentText)), "Comment was not found after page refresh.");

        header.openMyRequests();

        myRequestsPage.filterHighPriority();

        wait.until(driver -> !myRequestsPage.priorities().isEmpty());

        for (String priority : myRequestsPage.priorities()) {
            Assertions.assertEquals("High", priority, "Found a request that is not high priority.");
        }
    }
}