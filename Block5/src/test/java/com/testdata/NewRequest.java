package com.testdata;

import com.testdata.Base.BaseTest;

import com.testdata.Pages.newRequestPage.NewRequestBasicInfoPage;
import com.testdata.Pages.newRequestPage.NewRequestLocationDetailsPage;
import com.testdata.Pages.newRequestPage.NewRequestContactInformationPage;
import com.testdata.Pages.newRequestPage.NewRequestAdditionalDetailsPage;
import com.testdata.Pages.newRequestPage.NewRequestReviewAndSubmitPage;
import com.testdata.Components.Header;
import com.testdata.Pages.LoginPage;
import com.testdata.Models.BasicInfoFromData;
import com.testdata.Models.LocationDetailsFromData;
import com.testdata.Models.ContactInformationFromData;
import com.testdata.Models.AdditionalDetailsFromData;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class NewRequest extends BaseTest {

    @Test
    void createRequest() {

        LoginPage loginPage = new LoginPage(driver, wait, BASE_URL);
        loginPage.open();
        loginPage.login("john@example.com", "password123");

        Header header = new Header(driver, wait);
        header.openNewRequest();

        NewRequestBasicInfoPage basicInfo =
                new NewRequestBasicInfoPage(driver, wait);

        basicInfo.fillForm(new BasicInfoFromData(
                "Road damage",
                "Road damage description describing some accident on the main street of the city next to the bridge",
                "11/21/2026",
                "Roads & Infrastructure",
                "High",
                false));
        basicInfo.submitForm();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@name='streetAddress']")));

        NewRequestLocationDetailsPage location =
                new NewRequestLocationDetailsPage(driver, wait);

        location.fillForm(new LocationDetailsFromData(
                "Main Street 1",
                "Sofia",
                "1000",
                "Near city center"));
        location.submitForm();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@id='mui-component-select-contactMethod']")));


        NewRequestContactInformationPage contact =
                new NewRequestContactInformationPage(driver, wait);

        contact.fillForm(new ContactInformationFromData(
                "EMAIL",
                "john@example.com",
                "088123",
                "123123"));
        contact.submitForm();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@data-testid='cs-new-request-agree-terms']")));

        NewRequestAdditionalDetailsPage details =
                new NewRequestAdditionalDetailsPage(driver, wait);

        details.fillForm(new AdditionalDetailsFromData(true));
        details.submitForm();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@data-testid='cs-new-request-wizard-submit']")));

        NewRequestReviewAndSubmitPage review =
                new NewRequestReviewAndSubmitPage(driver, wait);

        review.submitRequest();
    }
}