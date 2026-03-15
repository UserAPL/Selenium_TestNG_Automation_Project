 
package com.test.testcases;
 

import com.test.Page.HomePage;
import com.test.Page.ContactUsPage;
import com.test.validators.ContactUsValidator;
import com.test.utilities.CookieClicker;
import com.test.report.ExtendListener;
 
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
 
import java.io.FileInputStream;
import java.nio.file.Paths;
import java.util.List;
import java.util.Properties;
 
import java.io.File;
 
import com.aventstack.extentreports.MediaEntityBuilder;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
 
@Listeners(ExtendListener.class) // Extent listener
public class TestCase_ContactUs_Q4_Q5_Q6 extends TestBase {
 
    private Properties prop;
    private String uploadedFilePath; // remember what we uploaded
 
    // -------------------- TEST 1: Fill (Q4, Q5, Q6) - NO SUBMIT --------------------
    @Test(priority = 1)
    public void do_Q4_Q5_Q6_viaMenu_noSubmit() throws Exception {
        // load config
        prop = new Properties();
        try (FileInputStream fis = new FileInputStream(
                Paths.get("src", "test", "resources", "application.properties").toFile())) {
            prop.load(fis);
        }
 
        // go to Contact Us
        driver.get(prop.getProperty("baseURL"));
        new HomePage(driver).goToContactUs();
        CookieClicker.acceptAndWait(driver);
 
        // Q4: validate form
        boolean validated = ContactUsValidator.validateCoreFields(driver);
        if (!validated) {
            List<String> missing = ContactUsValidator.missingCoreFields(driver);
            System.out.println("Q4 validation FAILED. Missing/Not interactable: " + String.join(", ", missing));
        }
        Assert.assertTrue(validated, "Q4 validation failed. See console for missing fields.");
 
        ContactUsPage cp = new ContactUsPage(driver);
        Assert.assertTrue(cp.isFormReady(), "Contact Us form not visible/ready");
 
        // Q5: fill fields
        cp.fillAllFields(
                prop.getProperty("contact.fullName"),
                prop.getProperty("contact.email"),
                prop.getProperty("contact.organization"),
                prop.getProperty("contact.phone"),
                prop.getProperty("contact.message")
        );
 
        // dropdowns
        cp.selectCountry(prop.getProperty("contact.country"));
        cp.selectJobTitle(prop.getProperty("contact.jobTitle"));
        cp.trySelectRelationshipIfPresent(prop.getProperty("contact.relationship", "Services"));
 
        // Q6: optional upload (if file exists)
        String uploadPath = prop.getProperty("contact.uploadPath");
        if (uploadPath != null) {
            File f = Paths.get(uploadPath).toFile();
            if (f.exists()) {
                uploadedFilePath = f.getAbsolutePath();
                cp.uploadOptionalFile(uploadedFilePath);   // sendKeys to input
 
                // Some variants require explicit "Upload" click
                cp.clickUploadIfPresent();
 
                // ✅ Wait robustly until upload completes (FIDs value or list shows file/prefix)
                try {
                    cp.waitForUploadComplete(uploadedFilePath, 20);
                } catch (Exception e) {
                    System.out.println("[WARN] Upload row did not appear in time. Proceeding. " + e.getMessage());
                }
            } else {
                System.out.println("[WARN] Upload file not found: " + f.getAbsolutePath());
            }
        }
 
        // NO submit
        System.out.println("Q4, Q5, Q6 completed (no submit).");
    }
 
    // -------------------- TEST 2: Screenshot ONLY the FULL form (Q7 & Q8) --------------------
    @Test(priority = 2, dependsOnMethods = "do_Q4_Q5_Q6_viaMenu_noSubmit")
    public void q7_q8_formOnlyAfterFill() {
 
        ContactUsPage cp = new ContactUsPage(driver);
 
        // Short guard (5s) in case upload completed late
        if (uploadedFilePath != null) {
            try { cp.waitForUploadComplete(uploadedFilePath, 5); }
            catch (Exception ignored) {}
        }
 
        WebElement form = cp.getFormRoot();
 
        // Expand form width to avoid right black bar in element screenshot
        ((JavascriptExecutor) driver).executeScript(
            "arguments[0].style.width='100%';" +
            "arguments[0].style.maxWidth='100%';" +
            "arguments[0].style.margin='0';" +
            "arguments[0].style.padding='0';",
            form
        );
 
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'start'});", form);
 
        String rel = captureFormScreenshot(form, "Q8_ContactUs_Form");
 
        ExtendListener.logger().info(
                "Q8: FORM Screenshot",
                MediaEntityBuilder.createScreenCaptureFromPath(rel).build()
        );
    }
 
    private String captureFormScreenshot(WebElement form, String label) {
        try {
            String reportsDir = System.getProperty("user.dir") + File.separator + "reports";
            String shotsDir   = reportsDir + File.separator + "screenshots";
            new File(shotsDir).mkdirs();
 
            String fileName = label + "_" + System.currentTimeMillis() + ".png";
            String absPath  = shotsDir + File.separator + fileName;
 
            File src = form.getScreenshotAs(OutputType.FILE);
            File dest = new File(absPath);
            org.openqa.selenium.io.FileHandler.copy(src, dest);
 
            return "screenshots" + File.separator + fileName;
        } catch (Exception e) {
            System.out.println("Form screenshot failed: " + e.getMessage());
            return null;
        }
    }
}