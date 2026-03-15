package com.test.validators;
 
import org.openqa.selenium.*;

import org.openqa.selenium.support.ui.ExpectedConditions;

import org.openqa.selenium.support.ui.WebDriverWait;
 
import java.time.Duration;

import java.util.ArrayList;

import java.util.List;
 
/**

* Q4 validator for Contact Us page.

* Returns a boolean and also exposes a helper to get the missing items list.

* Uses the same field IDs you already use in ContactUsPage.

*/

public class ContactUsValidator {
 
    private static final Duration TIMEOUT = Duration.ofSeconds(10);
 
    // Core field locators (match your ContactUsPage)

    private static final By FULL_NAME       = By.id("edit-full-name");

    private static final By EMAIL           = By.id("edit-email-address");

    private static final By ORGANIZATION    = By.id("edit-organization");

    private static final By PHONE           = By.id("edit-phone");

    private static final By MESSAGE         = By.id("edit-message-comments");

    private static final By COUNTRY_TRIG    = By.id("edit-country");        // <select> or custom trigger

    private static final By JOBTITLE_TRIG   = By.id("edit-designation");    // <select> or custom trigger

    private static final By UPLOAD_CONT     = By.id("edit-upload-multifile");// container for uploaded files

    private static final By UPLOAD_INPUT    = By.id("edit-upload-multifile-upload");

    private static final By UPLOAD_BUTTON   = By.id("edit-upload-multifile-upload-button");
 
    /**

     * Validate the Contact Us page core fields.

     * @return true if all core fields are present & interactable, else false.

     */

    public static boolean validateCoreFields(WebDriver driver) {

        return missingCoreFields(driver).isEmpty();

    }
 
    /**

     * Returns a list of missing/not-interactable field names.

     * If list is empty → validation passed.

     */

    public static List<String> missingCoreFields(WebDriver driver) {

        WebDriverWait wait = new WebDriverWait(driver, TIMEOUT);

        List<String> missing = new ArrayList<>();
 
        // Make sure DOM settled a bit (optional)

        try { wait.until(d -> ((JavascriptExecutor)d).executeScript("return document.readyState").equals("complete")); }

        catch (Exception ignored) {}
 
        // Text fields

        if (!visibleAndEnabled(driver, wait, FULL_NAME))    missing.add("Full Name");

        if (!visibleAndEnabled(driver, wait, EMAIL))        missing.add("Business Email");

        if (!visibleAndEnabled(driver, wait, ORGANIZATION)) missing.add("Organization");

        if (!visibleAndEnabled(driver, wait, PHONE))        missing.add("Phone");

        if (!visibleAndEnabled(driver, wait, MESSAGE))      missing.add("Message");
 
        // Dropdown triggers (just need visible)

        if (!visible(driver, wait, COUNTRY_TRIG))           missing.add("Country dropdown");

        if (!visible(driver, wait, JOBTITLE_TRIG))          missing.add("Job Title dropdown");
 
        // Upload control – either container or input/button should exist

        boolean hasUpload =

               visible(driver, wait, UPLOAD_CONT)

            || visible(driver, wait, UPLOAD_INPUT)

            || visible(driver, wait, UPLOAD_BUTTON);

        if (!hasUpload) missing.add("Upload control");
 
        return missing;

    }
 
    // ---------- tiny helpers ----------

    private static boolean visibleAndEnabled(WebDriver driver, WebDriverWait wait, By by) {

        try {

            WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(by));

            return el.isDisplayed() && el.isEnabled();

        } catch (Exception e) { return false; }

    }
 
    private static boolean visible(WebDriver driver, WebDriverWait wait, By by) {

        try {

            WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(by));

            return el.isDisplayed();

        } catch (Exception e) { return false; }

    }

}
 