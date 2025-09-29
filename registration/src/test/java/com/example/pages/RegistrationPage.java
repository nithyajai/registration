package com.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class RegistrationPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    // Locators
    private final By firstName       = By.id("customer.firstName");
    private final By lastName        = By.id("customer.lastName");
    private final By address         = By.id("customer.address.street");
    private final By city            = By.id("customer.address.city");
    private final By state           = By.id("customer.address.state");
    private final By zipCode         = By.id("customer.address.zipCode");
    private final By phoneNumber     = By.id("customer.phoneNumber");
    private final By ssn             = By.id("customer.ssn");
    private final By username        = By.id("customer.username");
    private final By password        = By.id("customer.password");
    private final By confirmPassword = By.id("repeatedPassword");
    private final By registerBtn     = By.xpath("//input[@value='Register']");

    // Result selectors we will check after submit
    private final By successHeader = By.xpath("//h1[contains(normalize-space(),'Accounts Overview')]");
    private final By errorMessageLocator = By.xpath("//*[contains(text(),'This username already exists') or contains(@class,'error')]");

    public RegistrationPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void open() {
        driver.get("https://parabank.parasoft.com/parabank/register.htm");
        // wait for known element on registration page
        wait.until(ExpectedConditions.visibilityOfElementLocated(firstName));
    }

    // setters that wait for element to be clickable
    public void setFirstname(String value)     { wait.until(ExpectedConditions.elementToBeClickable(firstName)).sendKeys(value); }
    public void setLastname(String value)      { wait.until(ExpectedConditions.elementToBeClickable(lastName)).sendKeys(value); }
    public void setAddress(String value)       { wait.until(ExpectedConditions.elementToBeClickable(address)).sendKeys(value); }
    public void setCity(String value)          { wait.until(ExpectedConditions.elementToBeClickable(city)).sendKeys(value); }
    public void setState(String value)         { wait.until(ExpectedConditions.elementToBeClickable(state)).sendKeys(value); }
    public void setZipCode(String value)       { wait.until(ExpectedConditions.elementToBeClickable(zipCode)).sendKeys(value); }
    public void setPhoneNumber(String value)   { wait.until(ExpectedConditions.elementToBeClickable(phoneNumber)).sendKeys(value); }
    public void setSSN(String value)           { wait.until(ExpectedConditions.elementToBeClickable(ssn)).sendKeys(value); }
    public void setUsername(String value)      { wait.until(ExpectedConditions.elementToBeClickable(username)).sendKeys(value); }
    public void setPassword(String value)      { wait.until(ExpectedConditions.elementToBeClickable(password)).sendKeys(value); }
    public void setConfirmPassword(String value){ wait.until(ExpectedConditions.elementToBeClickable(confirmPassword)).sendKeys(value); }

    public void clickRegister() {
        wait.until(ExpectedConditions.elementToBeClickable(registerBtn)).click();
    }

    /**
     * Wait for either a success header (Accounts Overview) OR an error message to appear.
     * Returns the WebElement that appeared (could be the header or the error element), or null on timeout.
     */
    public WebElement waitForResultElement() {
        return wait.until(driver -> {
            List<WebElement> success = driver.findElements(successHeader);
            if (!success.isEmpty() && success.get(0).isDisplayed()) {
                return success.get(0);
            }
            List<WebElement> errors = driver.findElements(errorMessageLocator);
            if (!errors.isEmpty() && errors.get(0).isDisplayed()) {
                return errors.get(0);
            }
            return null;
        });
    }

    /** Returns text of error message if present, otherwise empty string. */
    public String getErrorMessageIfPresent() {
        List<WebElement> errors = driver.findElements(errorMessageLocator);
        if (!errors.isEmpty()) return errors.get(0).getText().trim();
        return "";
    }
}
