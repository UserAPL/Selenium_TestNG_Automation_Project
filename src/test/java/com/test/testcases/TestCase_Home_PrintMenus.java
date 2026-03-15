package com.test.testcases;
 
import java.util.List;
 
import org.testng.Assert;
import org.testng.annotations.Test;
 
import com.test.Page.HomePage;
import com.test.report.ExtendListener;
 
 
public class TestCase_Home_PrintMenus extends TestBase{
	@Test
	public void TestTopMenuItems()
	{
		ExtendListener.logger().info("Printing top navigation menu items to console");
		driver.get(baseURL);
		HomePage home=new HomePage(driver);
		List<String> items=home.primaryMenuTexts();
		System.out.println("Names of menu items");
		for(String item:items)
		{
			System.out.print(item+"   ");
		}
		System.out.println();
		System.out.println("Total items="+items.size());
		Assert.assertTrue(items.size()>0,"Expected atleast one top-level menu");
		ExtendListener.logger().pass("Menu items printed successfully.");
	}
 
}