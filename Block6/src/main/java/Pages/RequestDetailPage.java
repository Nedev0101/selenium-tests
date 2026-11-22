package Pages;


import Base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;


public class RequestDetailPage extends BasePage {

    private static final By TITLE = By.xpath("//*[@id='root']//h5");
    private static final By REQUEST_ID = By.xpath("//*[text()[contains(.,'REQ-')]]");
    private static final By PRIORITY = By.xpath("//*[normalize-space()='High']");
    private static final By STATUS = By.xpath("//*[normalize-space()='Submitted']");
    private static final By COMMENT_INPUT = By.name("content");
    private static final By ADD_COMMENT_BUTTON = By.xpath("//*[@data-testid='cs-request-comment-button']");
    private static final By COMMENTS = By.cssSelector("[data-testid='cs-comments-list']");
    private static final By SUBMIT_COMMENT_BUTTON = By.xpath("//*[@data-testid='cs-comment-submit']");

    public RequestDetailPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public String title() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(TITLE)).getText();
    }

    public String requestId() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(REQUEST_ID)).getText();
    }

    public String priority() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PRIORITY)).getText();
    }

    public String status() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(STATUS)).getText();
    }

    public void clickOnAddCommentButton() {
        wait.until(ExpectedConditions.elementToBeClickable(ADD_COMMENT_BUTTON)).click();
    }

    public RequestDetailPage addComment(String text) {
        WebElement field =
                wait.until(ExpectedConditions.visibilityOfElementLocated(COMMENT_INPUT));
        field.clear();
        field.sendKeys(text);

        wait.until(
                ExpectedConditions.elementToBeClickable(SUBMIT_COMMENT_BUTTON)
        ).click();

        return this;
    }

    public List<String> comments() {
        return wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(COMMENTS)).stream()
                .map(WebElement::getText)
                .toList();
    }
}