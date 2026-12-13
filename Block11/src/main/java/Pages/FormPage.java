package Pages;


import Base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Wait;

public abstract class FormPage<TForm> extends BasePage {
    protected Wait<WebDriver> wait;
    protected WebDriver driver;

    protected FormPage(WebDriver driver, Wait<WebDriver> wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public static final By NEXT_BUTTON = By.xpath("//*[@data-testid='cs-new-request-wizard-next']");
    protected static final By CANCEL_BUTTON = By.xpath("//*[@data-testid='cs-new-request-wizard-cancel']");

    public FormPage() {
        super();
    }

    public abstract void fillForm(TForm formData);
    public abstract void submitForm();
}