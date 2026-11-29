package Pages;


import Models.LoginForm;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.util.Locale;

public class LoginPage extends FormPage<LoginForm> {

    private static final By EMAIL = By.xpath("//input[@type='email']");
    private static final By PASSWORD = By.xpath("//input[@type='password']");
    private static final By LOGIN_BUTTON = By.xpath("//*[@data-testid='cs-login-submit']");
    private static final By ERROR_MESSAGE = By.xpath("//*[@data-testid='cs-login-error']");

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String url;

    public LoginPage(WebDriver driver, WebDriverWait wait, String baseUrl) {
        this.driver = driver;
        this.wait = wait;
        this.url = baseUrl + "/Login/";
    }

    public LoginPage open() {
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOfElementLocated(LOGIN_BUTTON));
        return this;
    }

    public void login(String email, String password) {
        if (email != null && !email.isBlank()) {
            driver.findElement(EMAIL).sendKeys(email);
        }

        if (password != null && !password.isBlank()) {
            driver.findElement(PASSWORD).sendKeys(password);
        }

        driver.findElement(LOGIN_BUTTON).click();
    }

    public String getErrorMessage() {
        try {
            WebElement error = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(ERROR_MESSAGE)
            );

            String text = error.getText();
            if (!text.isBlank()) {
                return text;
            }
        } catch (org.openqa.selenium.TimeoutException ignored) {
        }

        WebElement email = driver.findElement(EMAIL);

        Object nativeMessage =
                ((org.openqa.selenium.JavascriptExecutor) driver)
                        .executeScript(
                                "return arguments[0].validationMessage;",
                                email
                        );

        return nativeMessage == null ? "" : nativeMessage.toString();
    }

    public boolean isErrorMessageDisplayed(String expectedMessage) {
        String actualMessage = getErrorMessage();

        return actualMessage.toLowerCase(Locale.ROOT)
                .contains(expectedMessage.toLowerCase(Locale.ROOT));
    }

    public boolean isLoginButtonDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(LOGIN_BUTTON)).isDisplayed();
    }

    @Override
    public void fillForm(LoginForm formData) {
        driver.findElement(EMAIL).sendKeys(formData.email());
        driver.findElement(PASSWORD).sendKeys(formData.password());
    }

    @Override
    public void submitForm() {
        driver.findElement(LOGIN_BUTTON).click();
    }
}