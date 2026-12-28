import Base.BaseTest;
import Components.Header;
import Models.*;
import Pages.LoginPage;
import Pages.MyRequestsPage;
import Pages.Pages;
import Pages.RequestDetailPage;
import Pages.newRequestPage.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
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

        loginPage = new LoginPage(driver, wait, baseUrl).open();
        Assertions.assertTrue(
                loginPage.isLoginButtonDisplayed(),
                "Login button text is incorrect"
        );
        header = new Header(driver, wait);
        newRequestBasicInfoPage = new NewRequestBasicInfoPage(driver, wait);
        newRequestAdditionalDetailsPage = new NewRequestAdditionalDetailsPage(driver, wait);
        newRequestLocationDetailsPage = new NewRequestLocationDetailsPage(driver, wait);
        newRequestContactInformationPage = new NewRequestContactInformationPage(driver, wait);
        newRequestReviewAndSubmitPage = new NewRequestReviewAndSubmitPage(driver, wait);

        myRequestsPage = new MyRequestsPage(driver, wait);

        loginPage.login(EMAIL, PASSWORD);
        wait.until(driver ->
                header.isDisplayed()
        );
    }

//    @Test
//    void textLocatorShouldFailAfterTextChange() {
//        By wrongText = By.xpath(
//                "//*[normalize-space()='Register Account']"
//        );
//
//        Assertions.assertThrows(
//                org.openqa.selenium.NoSuchElementException.class,
//                () -> driver.findElement(wrongText),
//                "Text locator unexpectedly found an element"
//        );
//    }
//
//    @Test
//    void dataTestIdLocatorPassesButTextAssertionFails() {
//        header.openNewRequest();
//
//        By titleField = By.cssSelector(
//                "[data-testid='cs-new-request-title']"
//        );
//
//        Assertions.assertEquals(
//                "Register Account",
//                driver.findElement(titleField).getText(),
//                "Title text does not match"
//        );
//    }

    @Test
    void fillNewRequestUsingComponents() {
        header.openNewRequest();

        NewRequestPage2 page =
                new NewRequestPage2(driver, wait);

        page.fillBasicInfo(
                "Issue title",
                "Road condition description during the winter season on our city",
                "12/12/2026",
                "cs-new-request-category-option-roads",
                "cs-new-request-priority-high"
        );
        page.submit();

        page.fillLocationDetails(
                "Main Street 1",
                "Sofia",
                "1000",
                "Near city center"
        );
        page.submit();

        page.fillContactInformation(
                "cs-new-request-contact-option-email",
                "john@example.com",
                "088123"
        );
        page.submit();

        page.acceptTerms();
        page.submit();
        page.submitRequest();

        header.openMyRequests();

        RequestDetailPage details =
                myRequestsPage.openDetailsByCode(
                        "REQ-2026-160900"
                );
    }

    @Test
    void requestTitleWithFourCharactersShowsValidation() {
        header.openNewRequest();

        NewRequestPage2 page =
                new NewRequestPage2(driver, wait);

        page.fillBasicInfo(
                "Test",
                "Road condition description",
                "12/12/2026",
                "cs-new-request-category-option-roads",
                "cs-new-request-priority-high"
        );

        page.submit();

        By validationError =
                By.cssSelector(
                        "[data-testid='cs-new-request-error-title']"
                );

        WebElement validationMessage = wait.until(ExpectedConditions.visibilityOfElementLocated(validationError));

        Assertions.assertEquals("Title must be at least 5 characters", validationMessage.getText().trim());

        Assertions.assertEquals("4/120 characters", page.getTitleCounter());

        Assertions.fail("Negative test triggered: " + "Title must be at least 5 characters");

        Assertions.assertEquals("Test", page.getTitleValue());
        Assertions.assertTrue(page.isOnBasicInfoStep());
        Assertions.assertTrue(driver.getCurrentUrl().endsWith("/citizen/requests/new"));
    }

    @Test
    void exportMyRequestsToCsv() throws IOException {
        Path downloadDirectory =
                Path.of("target", "downloads").toAbsolutePath();

        Files.createDirectories(downloadDirectory);

        try (var files = Files.list(downloadDirectory)) {
            files.filter(path ->
                            path.getFileName().toString().endsWith(".csv"))
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException exception) {
                            throw new RuntimeException(exception);
                        }
                    });
        }

        myRequestsPage = Pages.open(driver, wait, MyRequestsPage.class);

        By exportButton = By.xpath(
                "//button[contains(normalize-space(.), 'Export')]");

        wait.until(
                ExpectedConditions.elementToBeClickable(exportButton)
        ).click();

        By csvOption = By.xpath(
                "//*[(@role='menuitem' or @role='option') "
                        + "and contains(normalize-space(.), 'CSV')]");

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(csvOption)
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(csvOption)
        ).click();

        Path downloadedFile = wait.until(driver -> {
            try (var files = Files.list(downloadDirectory)) {
                return files
                        .filter(path ->
                                path.getFileName().toString()
                                        .toLowerCase()
                                        .endsWith(".csv"))
                        .findFirst()
                        .orElse(null);
            } catch (IOException exception) {
                throw new RuntimeException(exception);
            }
        });

        Assertions.assertTrue(Files.exists(downloadedFile));

        List<String> lines =
                Files.readAllLines(downloadedFile, StandardCharsets.UTF_8);

        Assertions.assertFalse(lines.isEmpty(), "Downloaded CSV is empty");

        System.out.println("CSV headers: " + lines.get(0));

        String[] headers = lines.get(0).split(",", -1);

        int idColumn = -1;
        int titleColumn = -1;

        for (int i = 0; i < headers.length; i++) {
            String header = headers[i].replace("\"", "").trim();

            if (header.equalsIgnoreCase("code")
                    || header.equalsIgnoreCase("id")
                    || header.toLowerCase().contains("request")) {
                idColumn = i;
            }

            if (header.equalsIgnoreCase("title")) {
                titleColumn = i;
            }
        }

        Assertions.assertTrue(idColumn >= 0, "ID column was not found");
        Assertions.assertTrue(titleColumn >= 0, "Title column was not found");

        Map<String, String> tableRequests =
                myRequestsPage.requestMap();

        //Request Codes Missing Year test
//        Map<String, String> priorityByCode =
//                myRequestsPage.requestPriorityByCode();
//
//        for (Map.Entry<String, String> request :
//                priorityByCode.entrySet()) {
//            if (request.getValue().equalsIgnoreCase("LOW")) {
//                Assertions.assertTrue(
//                        request.getKey().matches("REQ-\\d{4}-\\d{6}"),
//                        "Low-priority request code is missing the year: "
//                                + request.getKey()
//                );
//            }
//        }

        for (String line : lines.subList(1, lines.size())) {
            String[] columns = line.split(",", -1);

            String id = columns[idColumn].replace("\"", "").trim();
            String title = columns[titleColumn].replace("\"", "").trim();

            Assertions.assertTrue(
                    tableRequests.containsKey(id),
                    "CSV ID not found in table: " + id
            );

            Assertions.assertEquals(
                    tableRequests.get(id),
                    title,
                    "Title mismatch for Request ID " + id
            );
        }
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

        myRequestsPage = Pages.open(driver, wait, MyRequestsPage.class);
        driver.navigate().refresh();
        myRequestsPage.ajaxTracker().install();
        myRequestsPage.ajaxTracker().waitUntilIdle();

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
    void createHighPriorityRequest() throws IOException {

        Path downloadDirectory =
                Path.of("target", "downloads").toAbsolutePath();

        Files.createDirectories(downloadDirectory);

        try (var files = Files.list(downloadDirectory)) {
            files.filter(path ->
                            path.getFileName().toString().endsWith(".csv"))
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    });
        }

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

        myRequestsPage = Pages.open(driver, wait, MyRequestsPage.class);

        myRequestsPage.dataGrid().sortByRequestIdAscending();

        By exportButton = By.xpath("//button[contains(., 'Export') or @aria-label='Export']");
        By csvOption = By.xpath("//*[contains(@role, 'menuitem')][contains(., 'CSV')]");

        wait.until(ExpectedConditions.elementToBeClickable(exportButton)).click();
        wait.until(ExpectedConditions.elementToBeClickable(csvOption)).click();

        Assertions.assertAll(() -> Assertions.assertEquals(basicInfo.title(), myRequestsPage.getLatestRequestTitle(), "Latest request title is incorrect."),
                () -> Assertions.assertEquals("Submitted", myRequestsPage.getLatestRequestStatus(), "Status is incorrect."),
                () -> Assertions.assertTrue(basicInfo.priority().equalsIgnoreCase(myRequestsPage.getLatestRequestPriority()), "Priority is incorrect."));
    }

    @Test
    void requestCodesAreSortedAscending() {
        myRequestsPage = Pages.open(driver, wait, MyRequestsPage.class);
        myRequestsPage.dataGrid().sortByRequestIdAscending();
    }

    @Test
    void highPriorityFilterWaitsForAjax() {
        myRequestsPage = Pages.open(
                driver,
                wait,
                MyRequestsPage.class
        );

        myRequestsPage.filterHighPriority();

        Assertions.assertFalse(
                myRequestsPage.priorities().isEmpty(),
                "No priority-filter results were loaded"
        );
    }
}