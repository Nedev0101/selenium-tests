import Base.BaseTest;
import Components.BrowserApi;
import Models.RequestRow;
import Pages.LoginPage;
import Pages.MyRequestsPage;
import Pages.Pages;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.RepeatedTest;

import java.util.List;

public class ApiTests extends BaseTest {

    @RepeatedTest(5)
    void statusFilter_underSlowApi() {
        new LoginPage(driver, wait, baseUrl)
                .open()
                .login("john@example.com", "password123");

        BrowserApi.setFeatureFlag(driver, "API_SlowRequests", true);
        try {
            List<RequestRow> rows = Pages.open(driver, wait, MyRequestsPage.class)
                    .filterByStatus("Submitted")
                    .rows();

            rows.forEach(row ->
                    Assertions.assertEquals("Submitted", row.status(), "Wrong row: " + row));
        } finally {
            BrowserApi.setFeatureFlag(driver, "API_SlowRequests", false);
        }
    }
}