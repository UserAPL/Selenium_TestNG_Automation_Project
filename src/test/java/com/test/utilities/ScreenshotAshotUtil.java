package com.test.utilities;
 
import org.openqa.selenium.*;

import org.openqa.selenium.interactions.Actions;
 
import ru.yandex.qatools.ashot.AShot;

import ru.yandex.qatools.ashot.Screenshot;

import ru.yandex.qatools.ashot.comparison.ImageDiff;

import ru.yandex.qatools.ashot.comparison.ImageDiffer;

import ru.yandex.qatools.ashot.coordinates.WebDriverCoordsProvider;

import ru.yandex.qatools.ashot.shooting.ShootingStrategies;
 
import javax.imageio.ImageIO;

import java.awt.image.BufferedImage;

import java.io.File;

import java.text.SimpleDateFormat;

import java.util.Date;
 
/** Central utility: Visual compare + simple capture-to-reports (full page / element). */

public class ScreenshotAshotUtil {
 
    // ===================== SIMPLE CAPTURE APIs (to /reports/screenshots) =====================
 
    /** Capture a stitched FULL-PAGE screenshot, save under /reports/screenshots, attach to Extent. */

    public static String saveFullPageToReports(WebDriver driver, String label) {

        try {

            stabilize(driver);

            float dpr = getDpr(driver);
 
            Screenshot shot = new AShot()

                    .coordsProvider(new WebDriverCoordsProvider())

                    .shootingStrategy(

                            // scale with devicePixelRatio to avoid narrow look / black bars

                            ShootingStrategies.viewportPasting(ShootingStrategies.scaling(dpr), 300) // 300ms scroll delay

                    )

                    .takeScreenshot(driver);
 
            return saveAndAttach(label, shot.getImage());

        } catch (Exception e) {

            softLog(label + " (full-page capture failed: " + e.getMessage() + ")");

            return null;

        }

    }
 
    /** Capture ONLY the given element area (stitches then crops), save under /reports/screenshots, attach to Extent. */

    public static String saveElementToReports(WebDriver driver, WebElement element, String label) {

        try {

            stabilize(driver);
 
            // Ensure the element and its ancestors do not clip content

            try {

                ((JavascriptExecutor) driver).executeScript(

                    "let el=arguments[0];" +

                    "for(let n=el;n && n!==document.body;n=n.parentElement){" +

                    "  n.style.overflow='visible'; n.style.maxHeight='none'; n.style.height='auto'; }" +

                    "el.style.overflow='visible'; el.style.maxHeight='none'; el.style.height='auto';" +

                    "el.scrollIntoView({block:'start'});"

                    , element

                );

                Thread.sleep(200);

                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'end'});", element);

                Thread.sleep(250);

                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'start'});", element);

                Thread.sleep(250);

            } catch (Exception ignored) {}
 
            Screenshot shot = new AShot()

                    .coordsProvider(new WebDriverCoordsProvider())

                    .shootingStrategy(ShootingStrategies.viewportPasting(350))

                    .takeScreenshot(driver, element);
 
            return saveAndAttach(label, shot.getImage());

        } catch (Exception e) {

            softLog(label + " (element capture failed: " + e.getMessage() + ")");

            return null;

        }

    }
 
    // ----------------------- internals for the simple capture APIs -----------------------
 
    /** Make page stable so stitched images are proper (wide, 100% zoom, top, white bg, freeze anim, unstick). */

    private static void stabilize(WebDriver driver) {

        try {

            driver.manage().window().setSize(new Dimension(1800, 1200)); // wider desktop layout

        } catch (Exception ignored) {}

        try {

            new Actions(driver).keyDown(Keys.CONTROL).sendKeys("0").keyUp(Keys.CONTROL).perform(); // 100% zoom

        } catch (Exception ignored) {}

        try {

            ((JavascriptExecutor) driver).executeScript(

                "window.scrollTo(0,0);" +

                "document.documentElement.style.background='#fff';" +

                "document.body.style.background='#fff';" +

                // freeze animations/transitions

                "if(!window.__freeze){var st=document.createElement('style');" +

                "st.innerHTML='*{animation:none!important;transition:none!important;}';" +

                "document.head.appendChild(st);window.__freeze=true;}" +

                // unstick/defix common sticky/fixed elements that cause black bars

                "document.querySelectorAll('header,.sticky,[style*=\"position: sticky\"],[style*=\"position:fixed\"]," +

                "[class*=\"sticky\"],[class*=\"fixed\"]').forEach(e=>{e.style.position='static';});" +

                // ensure document can expand

                "document.documentElement.style.overflow='visible'; document.body.style.overflow='visible';"

            );

        } catch (Exception ignored) {}

    }
 
    private static float getDpr(WebDriver driver) {

        try {

            Object n = ((JavascriptExecutor) driver).executeScript("return window.devicePixelRatio||1;");

            if (n instanceof Number) {

                float v = ((Number) n).floatValue();

                return v > 0f ? v : 1.0f;   // <-- FIXED: no HTML entity

            }

        } catch (Exception ignored) {}

        return 1.0f;

    }
 
    /** Save PNG under /reports/screenshots and attach to Extent (relative path). */

    private static String saveAndAttach(String label, BufferedImage img) throws Exception {

        String reportsDir = System.getProperty("user.dir") + File.separator + "reports";

        String shotsDir   = reportsDir + File.separator + "screenshots";

        new File(shotsDir).mkdirs();
 
        String safe = label.replaceAll("[^a-zA-Z0-9._-]+", "_");

        String ts   = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS").format(new Date());

        String file = safe + "_" + ts + ".png";
 
        String abs = shotsDir + File.separator + file;

        ImageIO.write(img, "png", new File(abs));

        String rel = "screenshots" + File.separator + file;
 
        // Attach to Extent (if listener is active)

        try {

            com.aventstack.extentreports.ExtentTest t = com.test.report.ExtendListener.logger();

            if (t != null) {

                t.info(label,

                        com.aventstack.extentreports.MediaEntityBuilder.createScreenCaptureFromPath(rel).build());

            }

        } catch (Exception ignored) {}
 
        System.out.println("Saved: " + abs);

        return rel;

    }
 
    private static void softLog(String msg) {

        try {

            com.aventstack.extentreports.ExtentTest t = com.test.report.ExtendListener.logger();

            if (t != null) t.info(msg); else System.out.println(msg);

        } catch (Exception ex) {

            System.out.println(msg);

        }

    }
 
    // ===================== YOUR EXISTING COMPARE (kept so other code still works) =====================
 
    /** Minimal page screenshot compare using AShot + ImageDiff (stabilized). */

    public static boolean compareWithBaseline(WebDriver driver, String name) throws Exception {

        File expectedDir = new File("Screenshots/expected");

        File actualDir   = new File("Screenshots/actual");

        expectedDir.mkdirs();

        actualDir.mkdirs();
 
        File baseline = new File(expectedDir, name + ".png");

        File actual   = new File(actualDir,   name + ".png");
 
        if (!baseline.exists()) {

            throw new RuntimeException("Baseline not found at: " + baseline.getAbsolutePath());

        }
 
        // --- Stabilize viewport and page before capture ---

        try { driver.manage().window().setSize(new Dimension(1366, 768)); } catch (Exception ignored) {}

        try { new Actions(driver).keyDown(Keys.CONTROL).sendKeys("0").keyUp(Keys.CONTROL).perform(); } catch (Exception ignored) {}

        try { ((JavascriptExecutor) driver).executeScript("window.scrollTo(0,0);"); } catch (Exception ignored) {}

        freezeDynamicPage(driver);

        // --- End stabilization ---
 
        // Capture viewport

        Screenshot shot = new AShot().takeScreenshot(driver);

        BufferedImage actualImg   = shot.getImage();

        BufferedImage expectedImg = ImageIO.read(baseline);
 
        // Save actual for inspection

        ImageIO.write(actualImg, "png", actual);
 
        // Ensure same dimensions before diff (only resizes expected if needed)

        if (expectedImg.getWidth() != actualImg.getWidth() || expectedImg.getHeight() != actualImg.getHeight()) {

            expectedImg = resizeTo(expectedImg, actualImg.getWidth(), actualImg.getHeight());

        }
 
        ImageDiff diff = new ImageDiffer().makeDiff(expectedImg, actualImg);

        return !diff.hasDiff();

    }
 
    // Add a tiny CSS to disable animations/transitions; pause videos; ensure fonts are loaded

    private static void freezeDynamicPage(WebDriver driver) {

        try {

            ((JavascriptExecutor) driver).executeScript(

                "try{" +

                " if(!window.__freezeAdded){" +

                "   var st=document.createElement('style');" +

                "   st.id='__freeze_css';" +

                "   st.innerHTML='*{animation:none!important;transition:none!important;scroll-behavior:auto!important;}';" +

                "   document.head.appendChild(st);" +

                "   document.querySelectorAll('video').forEach(function(v){try{v.pause();}catch(e){}});" +

                "   window.__freezeAdded=true;" +

                " }" +

                "}catch(e){}"

            );

            Thread.sleep(100);

        } catch (Throwable ignored) {}

    }
 
    // Simple high-quality resize (only used if sizes differ)

    private static BufferedImage resizeTo(BufferedImage src, int w, int h) {

        BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

        java.awt.Graphics2D g2 = dst.createGraphics();

        try {

            g2.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,

                                java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            g2.setRenderingHint(java.awt.RenderingHints.KEY_RENDERING,

                                java.awt.RenderingHints.VALUE_RENDER_QUALITY);

            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,

                                java.awt.RenderingHints.VALUE_ANTIALIAS_ON);

            g2.drawImage(src, 0, 0, w, h, null);

        } finally {

            g2.dispose();

        }

        return dst;

    }

}
 