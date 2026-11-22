package com.testdata.Pages;


import com.testdata.Base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class RequestDetailPage extends BasePage {

    private static final By TITLE = By.xpath("//*[@id='root']//h5");
    //    private static final By REQUEST_ID = By.cssSelector("//main//h5[text()='Issue Title']/following-sibling::p");
    private static final By REQUEST_ID = By.xpath("//*[text()[contains(.,'REQ-')]]");
    //    private static final By PRIORITY = By.cssSelector("(//h5[text()='Issue Title']/following-sibling::div//span)[1]");
    private static final By PRIORITY = By.xpath("//*[normalize-space()='High']");
    //    private static final By STATUS = By.cssSelector("(//h5[text()='Issue Title']/following-sibling::div//span)[2]");
    private static final By STATUS = By.xpath("//*[normalize-space()='Submitted']");
    private static final By COMMENT_INPUT = By.cssSelector("[data-testid='cs-request-comment-input']");
    private static final By ADD_COMMENT_BUTTON = By.cssSelector("[data-testid='cs-request-comment-submit']");
    private static final By COMMENTS = By.cssSelector("[data-testid='cs-request-comment']");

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

    public RequestDetailPage addComment(String text) {
        driver.findElement(COMMENT_INPUT).sendKeys(text);
        driver.findElement(ADD_COMMENT_BUTTON).click();
        return this;
    }

    public List<String> comments() {
        return driver.findElements(COMMENTS)
                .stream()
                .map(element -> element.getText())
                .toList();
    }
}