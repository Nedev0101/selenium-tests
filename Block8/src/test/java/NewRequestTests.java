import Base.BaseTest;
import Components.Header;
import Models.AdditionalDetailsFromData;
import Models.BasicInfoFromData;
import Models.ContactInformationFromData;
import Models.LocationDetailsFromData;
import Pages.LoginPage;
import Pages.MyRequestsPage;
import Pages.newRequestPage.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import Models.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

import java.util.stream.Stream;

public class NewRequestTests extends BaseTest {

    private LoginPage loginPage;
    private Header header;
    private NewRequestBasicInfoPage newRequestBasicInfoPage;
    private NewRequestAdditionalDetailsPage newRequestAdditionalDetailsPage;
    private NewRequestContactInformationPage newRequestContactInformationPage;
    private NewRequestLocationDetailsPage newRequestLocationDetailsPage;
    private NewRequestReviewAndSubmitPage newRequestReviewAndSubmitPage;
    private MyRequestsPage myRequestsPage;

    private static final String EMAIL = "john@example.com";
    private static final String PASSWORD = "password123";

    @BeforeEach
    void setupTest() {

        loginPage = new LoginPage(driver, wait, BASE_URL).open();
        header = new Header(driver, wait);
        newRequestBasicInfoPage = new NewRequestBasicInfoPage(driver, wait);
        newRequestAdditionalDetailsPage = new NewRequestAdditionalDetailsPage(driver, wait);
        newRequestLocationDetailsPage = new NewRequestLocationDetailsPage(driver, wait);
        newRequestContactInformationPage = new NewRequestContactInformationPage(driver, wait);
        newRequestReviewAndSubmitPage = new NewRequestReviewAndSubmitPage(driver, wait);

        myRequestsPage = new MyRequestsPage(driver, wait);

        loginPage.login(EMAIL, PASSWORD);
    }

    @ParameterizedTest
    @CsvFileSource(resources = "/new-request-data.csv", numLinesToSkip = 1)
    void createsRequest(String title, String description, String inputDate,
                        String category, Priority priority, boolean emergency) {
        NewRequestData data = NewRequestData.builder()
                .title(title)
                .description(description)
                .inputDate(inputDate)
                .category(category)
                .priority(priority)
                .isEmergency(emergency)
                .build();

        System.out.println(data);
    }

    @ParameterizedTest
    @CsvSource({
            "LOW, false",
            "HIGH, false",
            "URGENT, true"
    })
    void createsRequestWithInlineCsv(Priority priority, boolean emergency) {
        NewRequestData data = NewRequestData.builder()
                .priority(priority)
                .isEmergency(emergency)
                .build();

        System.out.println(data);
    }

    static Stream<Arguments> requestCases() throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();

        try (InputStream input = NewRequestTests.class
                .getResourceAsStream("/requests.json")) {

            if (input == null) {
                throw new IOException("requests.json was not found");
            }

            NewRequestData[] requests =
                    objectMapper.readValue(input, NewRequestData[].class);

            return Arrays.stream(requests).map(Arguments::of);
        }
    }

    @ParameterizedTest
    @EnumSource(Priority.class)
    void createsRequestForEveryPriority(Priority priority) {
        NewRequestData data = NewRequestData.builder()
                .priority(priority)
                .build();

        System.out.println(data);
    }

    @ParameterizedTest
    @MethodSource("requestCases")
    void createsRequestUsingMethodSource(NewRequestData data) {
        System.out.println(data);
    }

    @ParameterizedTest
    @EnumSource(Priority.class)
    void savedPriorityEqualsSelectedPriority(Priority priority) {
        NewRequestData data = NewRequestData.builder()
                .title("Priority test " + priority.name())
                .priority(priority)
                .isEmergency(false)
                .build();

        BasicInfoFromData basicInfo = new BasicInfoFromData(
                data.title(),
                data.description(),
                data.inputDate(),
                data.category(),
                data.priority().name(),
                data.isEmergency()
        );

        header.openNewRequest();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[@name='title']")
        ));

        newRequestBasicInfoPage.fillForm(basicInfo);
        newRequestBasicInfoPage.submitForm();

        LocationDetailsFromData location = new LocationDetailsFromData(
                "Main Street 1",
                "Sofia",
                "1000",
                "Near city center"
        );
        newRequestLocationDetailsPage.fillForm(location);
        newRequestLocationDetailsPage.submitForm();

        ContactInformationFromData contact = new ContactInformationFromData(
                "EMAIL",
                "john@example.com",
                "088123",
                "123123"
        );
        newRequestContactInformationPage.fillForm(contact);
        newRequestContactInformationPage.submitForm();

        AdditionalDetailsFromData additional =
                new AdditionalDetailsFromData(true);
        newRequestAdditionalDetailsPage.fillForm(additional);
        newRequestAdditionalDetailsPage.submitForm();

        newRequestReviewAndSubmitPage.submitRequest();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.xpath("//*[@data-testid='cs-new-request-wizard-submit']")));

        header.openMyRequests();
        driver.navigate().refresh();

        wait.until(driver ->
                myRequestsPage.requestRows().stream()
                        .anyMatch(row ->
                                row.title().equalsIgnoreCase(data.title())
                        )
        );

        String savedPriority = myRequestsPage.requestRows().stream()
                .filter(row -> row.title().contains(data.title()))
                .findFirst()
                .map(RequestRow::priority)
                .orElseThrow();

        Assertions.assertTrue(
                priority.name().equalsIgnoreCase(savedPriority),
                "Selected priority was " + priority.name()
                        + ", but saved priority was " + savedPriority
        );
    }

    @Test
    void createHighPriorityRequest() {

        NewRequestData requestData = NewRequestData.builder().priority(Priority.HIGH).build();

        header.openNewRequest();

        var basicInfo = new BasicInfoFromData(
                requestData.title(),
                requestData.description(),
                requestData.inputDate(),
                requestData.category(),
                requestData.priority().name(),
                requestData.isEmergency()
        );

        newRequestBasicInfoPage.fillForm(basicInfo);
        newRequestBasicInfoPage.submitForm();


        var locationData = new LocationDetailsFromData(
                "Main Street 1",
                "Sofia",
                "1000",
                "Near city center"
        );

        ContactInformationFromData contactInfoData = new ContactInformationFromData(
                "EMAIL",
                "john@example.com",
                "088123",
                "123123");

        AdditionalDetailsFromData additionalDetailsFromData = new AdditionalDetailsFromData(
                true
        );

        newRequestLocationDetailsPage.fillForm(locationData);
        newRequestLocationDetailsPage.submitForm();

        newRequestContactInformationPage.fillForm(contactInfoData);
        newRequestContactInformationPage.submitForm();

        newRequestAdditionalDetailsPage.fillForm(additionalDetailsFromData);
        newRequestAdditionalDetailsPage.submitForm();

        newRequestReviewAndSubmitPage.submitRequest();

        header.openMyRequests();

        Assertions.assertAll(() -> Assertions.assertEquals(basicInfo.title(), myRequestsPage.getLatestRequestTitle(), "Latest request title is incorrect."),
                () -> Assertions.assertEquals("Submitted", myRequestsPage.getLatestRequestStatus(), "Status is incorrect."),
                () -> Assertions.assertTrue(basicInfo.priority().equalsIgnoreCase(myRequestsPage.getLatestRequestPriority()), "Priority is incorrect."));
    }
}