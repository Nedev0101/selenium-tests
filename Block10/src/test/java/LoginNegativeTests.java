import Base.BaseTest;
import Pages.LoginPage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class LoginNegativeTests extends BaseTest {

    @ParameterizedTest
    @CsvFileSource(
            resources = "/login-negative.csv",
            numLinesToSkip = 1,
            useHeadersInDisplayName = true
    )
    void negativeLoginTest(
            String email,
            String password,
            String expectedMessage
    ) {
        LoginPage loginPage =
                new LoginPage(driver, wait, baseUrl).open();

        loginPage.login(email, password);

        String actualMessage = loginPage.getErrorMessage();

        System.out.println(
                "Expected: " + expectedMessage
                        + ", Actual: " + actualMessage
        );

        Assertions.assertTrue(
                loginPage.isErrorMessageDisplayed(expectedMessage),
                "Expected login error: " + expectedMessage
                        + ", actual: " + actualMessage
        );
    }

    @Test
    void textLocatorShouldFailAfterTextChange() {
        new LoginPage(driver, wait, baseUrl).open();

        By loginText = By.xpath(
                "//button[normalize-space()='Login']"
        );

        driver.findElement(loginText);
    }

    @Test
    void dataTestIdLocatorPassesButTextAssertionFails() {
        new LoginPage(driver, wait, baseUrl).open();

        By loginButton = By.cssSelector(
                "[data-testid='cs-login-submit']"
        );

        WebElement button = wait.until(
                ExpectedConditions.elementToBeClickable(loginButton)
        );

        Assertions.assertEquals(
                "Login",
                button.getText().trim(),
                "Text changed but data-testid locator still works"
        );
    }
}