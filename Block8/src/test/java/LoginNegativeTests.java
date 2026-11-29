import Base.BaseTest;
import Pages.LoginPage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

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
                new LoginPage(driver, wait, BASE_URL).open();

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
}