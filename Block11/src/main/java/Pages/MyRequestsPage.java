package Pages;


import Base.BasePage;
import Base.PageUrl;
import Models.RequestRow;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;
import Components.DataGrid;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import Components.AjaxTracker;

@PageUrl("/citizen/requests")
public class MyRequestsPage extends BasePage {

    private static final By FIRST_ROW_TITLE = By.xpath("(//*[@data-field='title'])[2]");
    private static final By FIRST_ROW_PRIORITY = By.xpath("(//*[@data-field='priority'])[2]");
    private static final By FIRST_ROW_STATUS = By.xpath("(//*[@data-field='status'])[2]");
    private static final By FIRST_ROW = By.xpath("(//*[contains(@class,'MuiDataGrid-row')])[1]");
    private static final By PRIORITY_FILTER = By.xpath("//*[@aria-label='Priority']"); // dropdown-а
    private static final By STATUS_FILTER = By.xpath("//label[normalize-space()='Status']" + "/ancestor::*[contains(@class,'MuiFormControl-root')][1]" + "//*[@role='combobox']");
    private static final By FILTERED_PRIORITIES = By.xpath("//div[@data-field='priority']//span[normalize-space()='High']");
    private static final By ROW_PRIORITY = By.xpath(".//*[@data-field='priority']");
    private static final By REQUEST_ROWS = By.xpath("//div[contains(@class,'MuiDataGrid-row')]");
    private static final By ROW_ID = By.xpath(".//*[@data-field='code']");
    private static final By ROW_TITLE = By.xpath(".//*[@data-field='title']");
    private static final By ROW_STATUS = By.xpath(".//*[@data-field='status']");

    private final DataGrid dataGrid;
    private final AjaxTracker ajaxTracker;

    public MyRequestsPage(WebDriver driver, Wait<WebDriver> wait) {
        super(driver, wait);
        this.dataGrid = new DataGrid(driver, wait);
        this.ajaxTracker = new AjaxTracker(driver, wait);
        this.ajaxTracker.install();
    }

    public MyRequestsPage filterByStatus(String status) {
        wait.until(ExpectedConditions.elementToBeClickable(STATUS_FILTER)).click();

        By option = By.xpath(
                "//*[@role='option' and normalize-space()='" + status + "']");
        wait.until(ExpectedConditions.elementToBeClickable(option)).click();

        ajaxTracker.waitUntilIdle();
        return this;
    }

    public DataGrid dataGrid() {
        return dataGrid;
    }

    public AjaxTracker ajaxTracker() {
        return ajaxTracker;
    }

    public Map<String, String> requestMap() {
        ajaxTracker.waitUntilIdle();
        return wait.until(driver ->
                driver.findElements(REQUEST_ROWS).stream()
                        .collect(Collectors.toMap(
                                row -> row.findElement(ROW_ID).getText().trim(),
                                row -> row.findElement(ROW_TITLE).getText().trim(),
                                (first, duplicate) -> duplicate
                        ))
        );
    }

    public static final Function<RequestRow, String> toTitle = RequestRow::title;

    public static final Function<RequestRow, String> toPriority = RequestRow::priority;

    public static final Function<RequestRow, String> normalizedTitle = toTitle.andThen(String::trim).andThen(String::toUpperCase);

    public static final Predicate<RequestRow> isHigh = row -> "HIGH".equalsIgnoreCase(row.priority().trim());

    public static final Predicate<RequestRow> isUrgent = row -> "URGENT".equalsIgnoreCase(row.priority().trim());

    public static final Predicate<RequestRow> isHighOrUrgent = isHigh.or(isUrgent);

    public static final Predicate<RequestRow> isNeitherHighNorUrgent = isHighOrUrgent.negate();

    public String getLatestRequestTitle() {
        ajaxTracker.waitUntilIdle();
        return driver.findElement(FIRST_ROW_TITLE).getText();
    }

    public String getLatestRequestPriority() {
        ajaxTracker.waitUntilIdle();
        return driver.findElement(FIRST_ROW_PRIORITY).getText();
    }

    public String getLatestRequestStatus() {
        ajaxTracker.waitUntilIdle();
        return driver.findElement(FIRST_ROW_STATUS).getText();
    }

    public String getPriorityForTitle(String title) {
        ajaxTracker.waitUntilIdle();
        return wait.until(driver -> Objects.requireNonNull(requestRows().stream()
                .filter(row -> row.title().equalsIgnoreCase(title))
                .findFirst()
                .map(RequestRow::priority)
                .orElse(null)));
    }

    public void openLatestRequest() {
        WebElement firstRow = wait.until(
                ExpectedConditions.visibilityOfElementLocated(FIRST_ROW)
        );
        firstRow.click();
    }

    public WebElement row(String code) {
        ajaxTracker.waitUntilIdle();
        return wait.until(driver -> driver.findElements(REQUEST_ROWS).stream()
                        .filter(row -> row.findElements(ROW_ID).stream().findFirst()
                                        .map(element -> element.getText().trim().equalsIgnoreCase(code.trim()))
                                        .orElse(false)).findFirst().orElse(null));
    }

    public RequestDetailPage openDetailsByCode(String code) {
        row(code).findElement(ROW_TITLE).click();
        return new RequestDetailPage(driver, wait);
    }

    public List<RequestRow> requestRows() {
        ajaxTracker.waitUntilIdle();
        return driver.findElements(REQUEST_ROWS).stream()
                .map(row -> new RequestRow(
                        row.findElement(ROW_TITLE).getText().trim(),
                        row.findElement(ROW_PRIORITY).getText().trim(),
                        row.findElement(ROW_STATUS).getText().trim()))
                .toList();
    }

    public List<RequestRow> rows() {
        return requestRows();
    }

    public void filterHighPriority() {
        wait.until(ExpectedConditions.elementToBeClickable(PRIORITY_FILTER)).click();
        ajaxTracker.waitUntilIdle();
    }

    public List<String> titles() {
        ajaxTracker.waitUntilIdle();
        return requestRows().stream()
                .map(toTitle)
                .toList();
    }

    public List<String> priorities() {
        ajaxTracker.waitUntilIdle();
        return requestRows().stream()
                .map(toPriority)
                .toList();
    }
}