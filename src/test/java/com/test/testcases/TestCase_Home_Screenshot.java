package com.test.testcases;
 
import com.test.utilities.CookieClicker;

import com.test.utilities.ImageComparisonUtil;

import com.test.utilities.ScreenshotAshotUtil;

import com.test.utilities.ScreenshotUtil;
 
import org.openqa.selenium.By;

import org.openqa.selenium.WebElement;

import org.openqa.selenium.support.FindBy;

import org.testng.Assert;

import org.testng.annotations.Test;
 
public class TestCase_Home_Screenshot extends TestBase {
 
	
 
	

    @Test

    public void compareHomePageScreenshot() throws Exception {

 
        // Load home

        driver.get(baseURL);

    	WebElement header=driver.findElement(By.xpath("//div[@data-title='Best AI Solutions company']"));

        // Accept cookies and wait for banner to disappear

        CookieClicker.acceptAndWait(driver);
 
        // Compare with baseline (Screenshots/expected/HomePage.png)

        String scPath=ScreenshotUtil.screenPrint(header, "HomePageSC");

        boolean match = ImageComparisonUtil.compareImages("./Screenshots/HomePage.png", scPath);

        Assert.assertEquals(match, true, "HomePage screenshot mismatch.");

    }

}
 