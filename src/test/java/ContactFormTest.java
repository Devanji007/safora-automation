import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;

public class ContactFormTest {

    WebDriver driver;
    WebDriverWait wait;

    // ── UPDATE these after inspecting the real page with F12 ─────────────────
    private static final String CONTACT_URL  = "https://safora.se/en/contact.html";
    private static final String NAME_FIELD   = "//input[@placeholder='Your Name']";
    private static final String EMAIL_FIELD  = "//input[@placeholder='Email Address']";
    private static final String PHONE_FIELD  = "//input[@placeholder='Phone Number']";
    private static final String MESSAGE_FIELD= "//textarea[@placeholder='Your Message']";
    private static final String SUBMIT_BTN   = "//button[contains(text(),'Send Message')]";
    private static final String SUCCESS_MSG  = "//p[contains(text(),'Thank you')]"; // update after seeing real text
    // ─────────────────────────────────────────────────────────────────────────

    @BeforeMethod
    public void setUp() {
        // Automatically downloads correct ChromeDriver version
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        // options.addArgument("--headless"); // uncomment to run without window

        driver = new ChromeDriver(options);
        wait   = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Navigate to Contact page before every test
        driver.get(CONTACT_URL);

        // Wait for name field to confirm page is loaded
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath(NAME_FIELD)
        ));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC-001: Fill all fields with valid data + handle reCAPTCHA + submit
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 1)
    public void testSuccessfulFormSubmission() throws InterruptedException {

        // Step 1: Fill all fields
        driver.findElement(By.xpath(NAME_FIELD))
                .sendKeys("John Doe");

        driver.findElement(By.xpath(EMAIL_FIELD))
                .sendKeys("john.doe@testmail.com");

        driver.findElement(By.xpath(PHONE_FIELD))
                .sendKeys("+46701234567");

        driver.findElement(By.xpath(MESSAGE_FIELD))
                .sendKeys("This is an automated test message from Selenium.");

        // Step 2: Handle reCAPTCHA checkbox
        // reCAPTCHA lives inside an iframe — must switch into it first
        WebElement recaptchaFrame = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//iframe[contains(@src,'recaptcha') and contains(@src,'anchor')]")
                )
        );

        driver.switchTo().frame(recaptchaFrame);

        // Click the "I'm not a robot" checkbox
        WebElement checkbox = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.id("recaptcha-anchor")
                )
        );
        checkbox.click();

        // Switch back to main page
        driver.switchTo().defaultContent();

        // Wait a moment for reCAPTCHA to process
        Thread.sleep(2000);

        // Step 3: Click Submit
        driver.findElement(By.xpath(SUBMIT_BTN)).click();

        // Step 4: Assert success message appears
        WebElement success = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath(SUCCESS_MSG)
                )
        );

        Assert.assertTrue(success.isDisplayed(),
                "Success message should appear after valid form submission");

        System.out.println("✅ TC-001 PASSED: Form submitted successfully");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC-002: Verify all form fields are present and visible
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 2)
    public void testAllFieldsAreVisible() {

        Assert.assertTrue(
                driver.findElement(By.xpath(NAME_FIELD)).isDisplayed(),
                "Name field should be visible");

        Assert.assertTrue(
                driver.findElement(By.xpath(EMAIL_FIELD)).isDisplayed(),
                "Email field should be visible");

        Assert.assertTrue(
                driver.findElement(By.xpath(PHONE_FIELD)).isDisplayed(),
                "Phone field should be visible");

        Assert.assertTrue(
                driver.findElement(By.xpath(MESSAGE_FIELD)).isDisplayed(),
                "Message field should be visible");

        Assert.assertTrue(
                driver.findElement(By.xpath(SUBMIT_BTN)).isDisplayed(),
                "Submit button should be visible");

        System.out.println("✅ TC-002 PASSED: All fields are present and visible");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC-003: Verify fields are empty on page load (no default values)
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 3)
    public void testFieldsAreEmptyOnLoad() {

        String nameValue    = driver.findElement(By.xpath(NAME_FIELD))
                .getAttribute("value");
        String emailValue   = driver.findElement(By.xpath(EMAIL_FIELD))
                .getAttribute("value");
        String messageValue = driver.findElement(By.xpath(MESSAGE_FIELD))
                .getAttribute("value");

        Assert.assertEquals(nameValue,    "", "Name field should be empty on load");
        Assert.assertEquals(emailValue,   "", "Email field should be empty on load");
        Assert.assertEquals(messageValue, "", "Message field should be empty on load");

        System.out.println("✅ TC-003 PASSED: All fields empty on page load");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC-004: Verify reCAPTCHA iframe is present on the page
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 4)
    public void testRecaptchaIsPresent() {

        java.util.List<WebElement> frames = driver.findElements(
                By.xpath("//iframe[contains(@src,'recaptcha')]")
        );

        Assert.assertTrue(frames.size() > 0,
                "reCAPTCHA iframe should be present on the Contact form");

        System.out.println("✅ TC-004 PASSED: reCAPTCHA widget found on page");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC-005: Verify Submit button text is correct
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 5)
    public void testSubmitButtonText() {

        String btnText = driver.findElement(By.xpath(SUBMIT_BTN)).getText();

        Assert.assertTrue(btnText.contains("Send Message"),
                "Submit button should say 'Send Message'");

        System.out.println("✅ TC-005 PASSED: Submit button text is correct");
    }
}