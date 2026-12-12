package Pages.newRequestPage;

import Components.Checkbox;
import Components.MuiSelect;
import Components.NextButton;
import Components.RadioGroup;
import Components.SubmitButton;
import Components.TextField;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import Components.CharacterCounter;

public class NewRequestPage2 {
    private final TextField title;
    private final CharacterCounter titleCounter;
    private final TextField description;
    private final TextField date;
    private final MuiSelect category;
    private final RadioGroup priority;
    private final TextField streetAddress;
    private final TextField city;
    private final TextField postalCode;
    private final TextField location;
    private final MuiSelect contactMethod;
    private final TextField email;
    private final TextField phone;
    private final Checkbox terms;
    private final NextButton next;
    private final SubmitButton submitButton;

    public NewRequestPage2(WebDriver driver, WebDriverWait wait) {
        this.title = new TextField(wait, "cs-new-request-title", "title");
        this.titleCounter = new CharacterCounter(wait, "cs-new-request-char-count-title");
        this.description = new TextField(wait, "cs-new-request-description", "description");
        this.date = new TextField(wait, "cs-new-request-date", "dateOfRequest");
        this.category = new MuiSelect(wait, "cs-new-request-category");
        this.priority = new RadioGroup(wait);
        this.streetAddress = new TextField(wait, "cs-new-request-street-address", "streetAddress");
        this.city = new TextField(wait, "cs-new-request-city", "city");
        this.postalCode = new TextField(wait, "cs-new-request-postal-code", "postalCode");
        this.location = new TextField(wait, "cs-new-request-location", "locationText");
        this.contactMethod = new MuiSelect(wait, "cs-new-request-contact-method");
        this.email = new TextField(wait, "cs-new-request-email", "email");
        this.phone = new TextField(wait, "cs-new-request-phone", "phone");
        this.terms = new Checkbox(driver, wait, "cs-new-request-agree-terms");
        this.next = new NextButton(wait);
        this.submitButton = new SubmitButton(wait);
    }

    public NewRequestPage2 fillBasicInfo(
            String title,
            String description,
            String date,
            String categoryOptionTestId,
            String priorityOptionTestId
    ) {
        this.title.set(title);
        this.description.set(description);
        this.date.set(date);

        this.category.select(
                categoryOptionTestId,
                "roads-and-infrastructure"
        );

        this.priority.select(priorityOptionTestId);
        return this;
    }

    public boolean isOnBasicInfoStep() {
        return title.isVisible();
    }

    public String getTitleValue() {
        return title.getValue();
    }

    public String getTitleCounter() {
        return titleCounter.getText();
    }

    public NewRequestPage2 fillLocationDetails(
            String address,
            String city,
            String postalCode,
            String locationDescription
    ) {
        streetAddress.set(address);
        this.city.set(city);
        this.postalCode.set(postalCode);
        location.set(locationDescription);
        return this;
    }

    public NewRequestPage2 fillContactInformation(
            String contactMethodOptionTestId,
            String email,
            String phone
    ) {
        contactMethod.select(
                contactMethodOptionTestId,
                "EMAIL"
        );

        this.email.set(email);
        this.phone.set(phone);
        return this;
    }

    public NewRequestPage2 acceptTerms() {
        terms.check();
        return this;
    }

    public void submit() {
        next.click();
    }

    public void submitRequest() {
        submitButton.click();
    }
}