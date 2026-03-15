package com.test.testcases;
 
import org.testng.annotations.Test;
 
public class TestCase_OpenHomePage extends TestBase{
	
	@Test
	public void open()
	{
		driver.get(baseURL);
		System.out.println("Open URL="+baseURL);
	}
 
}