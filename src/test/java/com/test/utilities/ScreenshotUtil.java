package com.test.utilities;

import ru.yandex.qatools.ashot.AShot;

import ru.yandex.qatools.ashot.Screenshot;

import ru.yandex.qatools.ashot.shooting.ShootingStrategies;

import org.openqa.selenium.OutputType;

import org.openqa.selenium.TakesScreenshot;

import org.openqa.selenium.WebDriver;

import org.openqa.selenium.WebElement;

import org.openqa.selenium.io.FileHandler;

import javax.imageio.ImageIO;

import java.io.File;

import java.io.IOException;

import java.nio.file.Path;

import java.nio.file.Paths;

public class ScreenshotUtil {

    public static String captureFullPage(WebDriver driver, String name) throws Exception {

        Screenshot screenshot = new AShot()

                .shootingStrategy(ShootingStrategies.viewportPasting(100))

                .takeScreenshot(driver);

        String path = "Screenshots/" + name + ".png";

        ImageIO.write(screenshot.getImage(), "PNG", new File(path));

        return path;

    }

    public static String screenPrint(WebDriver driver,String png) throws IOException {

		Path abspath=Paths.get("").toAbsolutePath();

		Path desPath=abspath.resolve("Screenshots").resolve(png);

		File src=((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);

		File des=new File(desPath+".png");

		FileHandler.copy(src, des);

		return des.getAbsolutePath();

	}

	public static String screenPrint(WebElement element,String png) throws IOException {

		Path abspath=Paths.get("").toAbsolutePath();

		Path desPath=abspath.resolve("Screenshots").resolve(png);

		File src=((TakesScreenshot) element).getScreenshotAs(OutputType.FILE);

		File des=new File(desPath+".png");

		FileHandler.copy(src, des);

		return des.getAbsolutePath();

	}

}
 