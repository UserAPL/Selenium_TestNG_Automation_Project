package com.test.Page;
 
 
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
 
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
 
public class AboutUsPage {
 
    private WebDriver driver;
    Actions action;
 
    public AboutUsPage(WebDriver driver) {
        this.driver = driver;
        this.action=new Actions(driver);
        PageFactory.initElements(driver, this);
    }
 
    @FindBy(xpath="//a[text()='Who We Are']")
    WebElement ParentMenu;
    @FindBy(xpath="//section[@id='overview']//p")
	List<WebElement> TextContent;
    @FindBy(xpath="//a[@title='About Us' and @class='nav-link--about-us']")
	WebElement aboutUs;


 
	
	public String writeToFile() throws IOException {
	    String text = "";
	    String outputPath="./output.txt";
	    for (WebElement ele : TextContent) {
	        text += ele.getText();
	    }
	    FileWriter writer = new FileWriter(outputPath);
	    writer.write(text);
	    writer.close();
	    return outputPath;
	}
 
 
	public void move_to_About_Us() {
		action.moveToElement(ParentMenu).perform();
		aboutUs.click();
	}

}