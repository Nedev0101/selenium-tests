package Components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Wait;

import java.util.ArrayList;
import java.util.List;

public class DataGrid {
    private final WebDriver driver;
    private final Wait<WebDriver> wait;

    private static final By REQUEST_ROWS = By.xpath("//div[contains(@class,'MuiDataGrid-row')]");
    private static final By REQUEST_CODE = By.xpath(".//*[@data-field='code']");
    private static final By CODE_HEADER = By.cssSelector("[role='columnheader'][data-field='code']");
    private static final By LOADING_OVERLAY = By.cssSelector(".MuiDataGrid-overlay");

    public DataGrid(WebDriver driver, Wait<WebDriver> wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void waitUntilLoaded() {
        wait.until(driver -> {
            List<WebElement> rows = driver.findElements(REQUEST_ROWS);
            boolean overlayHidden = driver.findElements(LOADING_OVERLAY)
                    .stream()
                    .noneMatch(WebElement::isDisplayed);

            return !rows.isEmpty() && overlayHidden;
        });
    }

    public void sortByRequestIdAscending() {
        waitUntilLoaded();

        WebElement header = wait.until(driver -> driver.findElement(CODE_HEADER));

        if (!"ascending".equalsIgnoreCase(header.getAttribute("aria-sort"))) {
            header.click();
        }

        wait.until(driver ->
                "ascending".equalsIgnoreCase(
                        driver.findElement(CODE_HEADER).getAttribute("aria-sort")
                ) && isAscending(getVisibleRequests())
        );
    }

    private boolean isAscending(List<String> codes) {
        if (codes.size() < 2) {
            return false;
        }

        for (int i = 1; i < codes.size(); i++) {
            long previous = getRequestNumber(codes.get(i - 1));
            long current = getRequestNumber(codes.get(i));

            if (previous > current) {
                return false;
            }
        }

        return true;
    }

    private long getRequestNumber(String code) {
        int separator = code.lastIndexOf('-');

        if (separator < 0) {
            return Long.MAX_VALUE;
        }

        try {
            return Long.parseLong(code.substring(separator + 1).trim());
        } catch (NumberFormatException exception) {
            return Long.MAX_VALUE;
        }
    }

    private List<String> getVisibleRequests() {
        List<String> codes = new ArrayList<>();

        for (WebElement row : driver.findElements(REQUEST_ROWS)) {
            List<WebElement> codeElements =
                    row.findElements(REQUEST_CODE);

            if (!codeElements.isEmpty()) {
                String code = codeElements.get(0).getText().trim();

                if (!code.isBlank()) {
                    codes.add(code);
                }
            }
        }

        return codes;
    }
}