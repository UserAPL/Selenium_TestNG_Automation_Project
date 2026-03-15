package com.test.Page;
 
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
 
import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
 
public class ContactUsPage {
 
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final JavascriptExecutor js;
 
    public ContactUsPage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.js = (JavascriptExecutor) driver;
    }
 
    /** OUTER <form> wrapping the Contact Us inputs (id from your markup). */
    public WebElement getFormRoot() {
        // Primary: exact id
        By byId = By.id("webform-submission-contact-us-request-for-services-paragraph-37409-add-form");
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(byId));
        } catch (Exception ignored) {
            // Fallback: data-drupal-selector attribute
            By byData = By.cssSelector(
                "form[data-drupal-selector='webform-submission-contact-us-request-for-services-paragraph-37409-add-form']"
            );
            return wait.until(ExpectedConditions.visibilityOfElementLocated(byData));
        }
    }
 
    // -------- TEXT FIELDS --------
    @FindBy(xpath = "//*[@id='edit-full-name']")
    private WebElement fullName;
 
    @FindBy(xpath = "//*[@id='edit-email-address']")
    private WebElement businessEmail;
 
    @FindBy(xpath = "//*[@id='edit-organization']")
    private WebElement organization;
 
    @FindBy(xpath = "//*[@id='edit-phone']")
    private WebElement phone;
 
    @FindBy(xpath = "//*[@id='edit-message-comments']")
    private WebElement message;
 
    // -------- DROPDOWN TRIGGERS --------
    @FindBy(xpath = "//*[@id='edit-country']")
    private WebElement countryTrigger;
 
    @FindBy(xpath = "//*[@id='edit-designation']")
    private WebElement jobTitleTrigger;
 
    // -------- UPLOAD --------
    @FindBy(id = "edit-upload-multifile-upload")     // <input type="file" multiple>
    private WebElement uploadInput;
 
    @FindBy(id = "edit-upload-multifile")            // container where file row appears
    private WebElement uploadContainer;
 
    private final By uploadButton = By.id("edit-upload-multifile-upload-button");
    private final By uploadFids   = By.id("edit-upload-multifile-fids");
 
    // -------------------- Q4 --------------------
    public boolean isFormReady() {
        try {
            return fullName.isDisplayed() && businessEmail.isDisplayed();
        } catch (Exception e) { return false; }
    }
 
    // -------------------- Q5 --------------------
    public void fillAllFields(String fullNameVal, String emailVal, String orgVal, String phoneVal, String messageVal) {
        fullName.clear();        fullName.sendKeys(fullNameVal);
        businessEmail.clear();   businessEmail.sendKeys(emailVal);
        organization.clear();    organization.sendKeys(orgVal);
        phone.clear();           phone.sendKeys(phoneVal);
        message.clear();         message.sendKeys(messageVal);
    }
 
    public void selectCountry(String countryText)  { selectFromDropdown(countryTrigger, countryText); }
    public void selectJobTitle(String titleText)   { selectFromDropdown(jobTitleTrigger, titleText); }
 
    private void selectFromDropdown(WebElement trigger, String visibleText) {
        String tag = trigger.getTagName().toLowerCase(Locale.ROOT);
 
        if ("select".equals(tag)) {
            Select s = new Select(wait.until(ExpectedConditions.elementToBeClickable(trigger)));
            wait.until(d -> !s.getOptions().isEmpty());
 
            boolean selected = selectExact(s, visibleText);
            if (!selected) selected = selectContainsIgnoreCase(s, visibleText);
 
            if (!selected) {
                String options = s.getOptions().stream()
                        .map(e -> e.getText().trim())
                        .collect(Collectors.joining(" | "));
                throw new NoSuchElementException("Option '" + visibleText +
                        "' not found in <select>. Available: " + options);
            }
            return;
        }
 
        // Custom dropdown path:
        wait.until(ExpectedConditions.elementToBeClickable(trigger)).click();
 
        By openPanel = By.xpath(
            "(//div[@role='listbox' or @role='menu' or contains(@class,'menu') or contains(@class,'listbox')])[last()]"
          + "|(//ul[contains(@class,'menu') or contains(@class,'list')])[last()]"
        );
        WebElement panel = wait.until(ExpectedConditions.visibilityOfElementLocated(openPanel));
 
        if (!clickOption(panel, visibleText, false)) {
            boolean clicked = clickOption(panel, visibleText, true);
            if (!clicked) {
                List<WebElement> opts = panel.findElements(By.xpath(".//*[self::div or self::span or self::li or self::a][normalize-space()]"));
                String options = opts.stream().map(e -> e.getText().trim()).filter(t -> !t.isEmpty()).distinct()
                        .collect(Collectors.joining(" | "));
                throw new NoSuchElementException("Option '" + visibleText +
                        "' not found in custom dropdown. Visible options: " + options);
            }
        }
    }
 
    private boolean selectExact(Select s, String text) {
        try { s.selectByVisibleText(text); return true; }
        catch (NoSuchElementException e) { return false; }
    }
 
    private boolean selectContainsIgnoreCase(Select s, String wanted) {
        String want = wanted.trim().toLowerCase(Locale.ROOT);
        for (WebElement opt : s.getOptions()) {
            String t = opt.getText().trim();
            if (t.toLowerCase(Locale.ROOT).contains(want)) { opt.click(); return true; }
        }
        return false;
    }
 
    private boolean clickOption(WebElement panel, String text, boolean contains) {
        By option = !contains
                ? By.xpath(".//*[self::div or self::span or self::li or self::a][normalize-space()='" + text + "']")
                : By.xpath(".//*[self::div or self::span or self::li or self::a]"
                         + "[contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'), '" + text.toLowerCase(Locale.ROOT) + "')]");
        List<WebElement> candidates = panel.findElements(option);
        if (candidates.isEmpty()) return false;
 
        WebElement opt = candidates.get(0);
        try { js.executeScript("arguments[0].scrollIntoView({block:'center'});", opt); } catch (Exception ignored) {}
        try { wait.until(ExpectedConditions.elementToBeClickable(opt)).click(); }
        catch (ElementNotInteractableException e) { js.executeScript("arguments[0].click();", opt); }
        return true;
    }
 
    public void trySelectRelationshipIfPresent(String visibleText) {
        try {
            WebElement label = driver.findElement(By.xpath("//label[contains(.,'Relationship')]"));
            WebElement trigger = label.findElement(By.xpath(
                "following::*[(self::button or @role='button' or contains(@class,'select') or contains(@class,'dropdown'))][1]"
            ));
            selectFromDropdown(trigger, visibleText);
        } catch (NoSuchElementException ignored) {}
    }
 
    // -------------------- Q6 --------------------
    public void uploadOptionalFile(String absolutePath) {
        uploadInput.sendKeys(absolutePath);
    }
 
    /** If the explicit Upload button exists on this variant, click it. */
    public void clickUploadIfPresent() {
        try {
            WebElement btn = driver.findElement(uploadButton);
            if (btn.isDisplayed() && btn.isEnabled()) {
                btn.click();
            }
        } catch (Exception ignored) {}
    }
 
    /** Wait until upload completes: EITHER FIDs input gets value OR list shows file (full/prefix). */
    public void waitForUploadComplete(String absolutePath, long timeoutSeconds) {
        final String fullName  = Paths.get(absolutePath).getFileName().toString();
        final String shortName = fullName.length() > 10 ? fullName.substring(0, 10) : fullName;
 
        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        w.until(d -> {
            try {
                // 1) FIDs input value present
                WebElement fids = d.findElement(uploadFids);
                String val = fids.getAttribute("value");
                if (val != null && !val.trim().isEmpty()) return true;
            } catch (Exception ignored) {}
 
            try {
                // 2) Upload list shows full name
                uploadContainer.findElement(By.xpath(".//*[contains(normalize-space(), '" + fullName + "')]"));
                return true;
            } catch (Exception ignored) {}
 
            try {
                // 3) Or a prefix (when UI truncates)
                uploadContainer.findElement(By.xpath(".//*[contains(normalize-space(), '" + shortName + "')]"));
                return true;
            } catch (Exception ignored) {}
 
            return false;
        });
    }
 
    /** Legacy check used by your waits (kept for compatibility). */
    public boolean isFileListed(String absolutePath) {
        String fileName = Paths.get(absolutePath).getFileName().toString();
        String shortName = fileName.length() > 10 ? fileName.substring(0, 10) : fileName;
 
        try {
            // FIDs value is the strongest signal
            WebElement fids = driver.findElement(uploadFids);
            String val = fids.getAttribute("value");
            if (val != null && !val.trim().isEmpty()) return true;
        } catch (Exception ignored) {}
 
        try {
            uploadContainer.findElement(By.xpath(".//*[contains(normalize-space(), '" + fileName + "')]"));
            return true;
        } catch (NoSuchElementException ignored) {}
 
        try {
            uploadContainer.findElement(By.xpath(".//*[contains(normalize-space(), '" + shortName + "')]"));
            return true;
        } catch (NoSuchElementException ignored) {}
 
        return false;
    }
}