package com.example.tests;

import com.example.pages.RegistrationPage;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;

import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class RegistrationTest {

    private WebDriver driver;
    private RegistrationPage registrationPage;

    private static String existingUsername; // Store username for duplicate test

    @BeforeEach
    void setUp() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        // options.addArguments("--headless=new");
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));

        registrationPage = new RegistrationPage(driver);
        registrationPage.open();
    }

    @AfterEach
    void tearDown() {
        if (driver != null) driver.quit();
    }

    @Test
    @Order(1)
    void testSuccessfulRegistration() throws Exception {
        // Generate a unique username
        existingUsername = "nithya" + System.currentTimeMillis();

        registrationPage.setFirstname("Nithya");
        registrationPage.setLastname("Jayachandran");
        registrationPage.setAddress("123 Test Street");
        registrationPage.setCity("Stockholm");
        registrationPage.setState("Sweden");
        registrationPage.setZipCode("11122");
        registrationPage.setPhoneNumber("123456789");
        registrationPage.setSSN("12345");
        registrationPage.setUsername(existingUsername);
        registrationPage.setPassword("Secret123!");
        registrationPage.setConfirmPassword("Secret123!");
        registrationPage.clickRegister();

        WebElement resultElement = registrationPage.waitForResultElement();
        try {
            Assertions.assertNotNull(resultElement, "No success or error element appeared within the timeout.");
            String resultText = resultElement.getText().trim();
            boolean success = resultText.toLowerCase().contains("accounts overview") || resultText.toLowerCase().contains("your account was created");
            Assertions.assertTrue(success, "Registration did not succeed. Found text: '" + resultText + "'");
        } catch (AssertionError ae) {
            saveDebugReport(ae);
            throw ae;
        }
    }

    @Tes
    @Order(2)
    void testDuplicateUsernameRegistration() throws Exception {
        // Use the username created in the previous test
        registrationPage.setFirstname("Nithya");
        registrationPage.setLastname("Jayachandran");
        registrationPage.setAddress("123 Test Street");
        registrationPage.setCity("Stockholm");
        registrationPage.setState("Sweden");
        registrationPage.setZipCode("11122");
        registrationPage.setPhoneNumber("123456789");
        registrationPage.setSSN("12345");
        registrationPage.setUsername(existingUsername); // duplicate
        registrationPage.setPassword("Secret123!");
        registrationPage.setConfirmPassword("Secret123!");
        registrationPage.clickRegister();

        String errorMsg = registrationPage.getErrorMessageIfPresent();
        try {
            Assertions.assertTrue(errorMsg.contains("This username already exists."),
                    "Duplicate username was allowed! Error message: " + errorMsg);
        } catch (AssertionError ae) {
            saveDebugReport(ae);
            throw ae;
        }
    }

    // --- Helper method to save detailed debug info ---
    private void saveDebugReport(AssertionError ae) {
        try {
            String reportDir = "target/surefire-reports";
            new File(reportDir).mkdirs();

            String currentUrl = driver.getCurrentUrl();
            String title = driver.getTitle();
            String errMsg = registrationPage.getErrorMessageIfPresent();
            String pageSource = driver.getPageSource();
            String snippet = pageSource.length() > 4000 ? pageSource.substring(0, 4000) : pageSource;

            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String shotPath = reportDir + File.separator + "failure-screenshot-" + System.currentTimeMillis() + ".png";
            File dest = new File(shotPath);
            Files.copy(screenshot.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);

            String reportPath = reportDir + File.separator + "failure-report-" + System.currentTimeMillis() + ".txt";
            try (PrintWriter pw = new PrintWriter(reportPath)) {
                pw.println("Assertion failure: " + ae.getMessage());
                pw.println();
                pw.println("Current URL: " + currentUrl);
                pw.println("Page title: " + title);
                pw.println("Error element text (if any): " + errMsg);
                pw.println();
                pw.println("PageSource snippet (first 4000 chars):");
                pw.println(snippet);
                pw.println();
                pw.println("Screenshot saved at: " + dest.getAbsolutePath());
            }

            System.out.println("=== Detailed failure report written ===");
            System.out.println("Report : " + reportPath);
            System.out.println("Screenshot: " + dest.getAbsolutePath());
        } catch (Exception ex) {
            System.err.println("Failed to write debug report: " + ex.getMessage());
        }
    }
}
