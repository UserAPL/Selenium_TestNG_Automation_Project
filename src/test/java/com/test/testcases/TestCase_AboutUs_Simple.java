
package com.test.testcases;

import static org.testng.Assert.assertTrue;

import java.io.File;

import java.io.IOException;

import org.testng.annotations.Test;

import com.test.Page.AboutUsPage;

import com.test.report.ExtendListener;

//import com.test.utilities.CookieClicker;

public class TestCase_AboutUs_Simple extends TestBase {

	@Test

	public void openHome_andOpenAboutUs() throws IOException {

		// Step 1: open home

		driver.get(baseURL);

//		CookieClicker.acceptAndWait(driver);

		AboutUsPage about = new AboutUsPage(driver);

//		ExtendListener.logger().info("Navigating to About Us and extracting text");

		about.move_to_About_Us();

		String filePath = about.writeToFile();

		File opFile = new File(filePath);

//		ExtendListener.logger().info("Verifying output file existence & content");

		assertTrue(opFile.exists(), "File was not created");

		assertTrue(opFile.length() > 0, "File is Empty");

//		ExtendListener.logger().pass("About Us text written to file successfully: " + filePath);

	}

}
