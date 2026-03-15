package com.test.testcases;
 
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.Properties;
 
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
 
import io.github.bonigarcia.wdm.WebDriverManager;
 
public class TestBase {
	protected WebDriver driver;
	protected String baseURL;
	@BeforeClass
	public void method_testbase() throws IOException
	{
		String propsPath = Paths.get("src", "test", "resources", "application.properties").toString();
		Properties prop=new Properties();
		FileInputStream input=new FileInputStream(propsPath);
		prop.load(input);
		baseURL=prop.getProperty("baseURL");
		WebDriverManager.chromedriver().setup();
		driver=new ChromeDriver();
		driver.manage().window().maximize();

	}
	@AfterClass(alwaysRun = true)
	public void end()
	{
		driver.quit();
	}
 
}