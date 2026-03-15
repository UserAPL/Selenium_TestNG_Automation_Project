package com.test.utilities;
 
import org.openqa.selenium.*;

import org.openqa.selenium.support.ui.ExpectedConditions;

import org.openqa.selenium.support.ui.WebDriverWait;
 
import java.time.Duration;
 
/** Clicks OneTrust “Accept All Cookies” and waits until the banner is gone. */

public class CookieClicker {
 
    private CookieClicker() {}
 
    public static void acceptAndWait(WebDriver driver) {

//        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));

        WebDriverWait wait      = new WebDriverWait(driver, Duration.ofSeconds(10));
 
        

        if (!tryClickHere(driver, wait)) {

            try {

                WebElement iframe = wait.until(ExpectedConditions.presenceOfElementLocated(

                    By.cssSelector("iframe#onetrust-consent-sdk, iframe[id^='onetrust-'], iframe[src*='onetrust']")));

                driver.switchTo().frame(iframe);

                tryClickHere(driver, wait);

            } catch (Exception ignored) {

            } finally {

                try { driver.switchTo().defaultContent(); } catch (Exception ignored) {}

            }

        }
 
        // Wait until banner container is gone in top DOM

        try {

            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("onetrust-banner-sdk")));

        } catch (Exception ignored) {}
 
        try { Thread.sleep(300); } catch (InterruptedException ignored) {}

    }
 
    private static boolean tryClickHere(WebDriver driver, WebDriverWait wait) {

        try {

            // Accept button

            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(

                By.id("onetrust-accept-btn-handler")));

            btn.click();

            return true;

        } catch (Exception ignored) {

            try {

                WebElement btn2 = wait.until(ExpectedConditions.elementToBeClickable(

                    By.xpath("//button[normalize-space()='Accept All Cookies' or contains(.,'Accept All')]")));

                btn2.click();

                return true;

            } catch (Exception ignored2) {

                return false;

            }

        }

    }

}
 