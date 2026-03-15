package com.test.Page;
 
import java.time.Duration;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
 
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;
 
 
public class HomePage {
 
	
	private WebDriver driver;
 
private final WebDriverWait wait;
 
 
	public HomePage(WebDriver driver) {
		this.driver = driver;
		PageFactory.initElements(driver, this);
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
	}
	public List<String> primaryMenuTexts()
	{
		List<WebElement> primarytoplinks=driver.findElements(By.xpath("//*[@id=\"block-mainnavigationbt\"]/ul/li/a"));
		return primarytoplinks.stream().filter(WebElement::isDisplayed).map(x->x.getAttribute("textContent"))
				               .filter(x->!x.isEmpty()).distinct().collect(Collectors.toList());
	}
	public int countmenulinks()
	{
		return primaryMenuTexts().size();
	}

 
public void clickPrimaryMenu(String visibleText) {
        // Try main nav first
        By mainNav = By.xpath(
            "//*[@id='block-mainnavigationbt']//ul/li/a[normalize-space()='" + visibleText +
            "' or .//span[normalize-space()='" + visibleText + "']]");
        try {
            WebElement link = wait.until(ExpectedConditions.elementToBeClickable(mainNav));
            link.click();
            return;
        } catch (TimeoutException | NoSuchElementException ignored) {
        }
 
        By stickyNav = By.xpath(
            "//*[@id='block-mainnavigationbtsticky2']//a[normalize-space()='" + visibleText +
            "' or .//span[normalize-space()='" + visibleText + "']]");
        WebElement linkSticky = wait.until(ExpectedConditions.elementToBeClickable(stickyNav));
        linkSticky.click();
    }
 
  
 
	public void goToContactUs() {
        clickPrimaryMenu("Contact Us");
	}
 
}