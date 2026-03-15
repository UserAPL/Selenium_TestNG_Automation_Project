package com.test.utilities;

import javax.imageio.ImageIO;

import java.awt.image.BufferedImage;

import java.awt.*;

import java.io.File;

public class ImageComparisonUtil {

    public static class CompareResult {

        public final boolean passed;

        public final double similarityPercent;

        public final long diffPixels;

        public final String diffPath;

        public CompareResult(boolean passed, double similarityPercent, long diffPixels, String diffPath) {

            this.passed = passed;

            this.similarityPercent = similarityPercent;

            this.diffPixels = diffPixels;

            this.diffPath = diffPath;

        }

    }


    public static boolean compareImages(String expectedPath, String actualPath) {

        CompareResult r = compare(expectedPath, actualPath,

                                  "./Screenshots/diff_Header.png",

                                  15,          // per-channel tolerance (0..255)

                                  98.0,        // pass threshold in %

                                  true         // allow scaling actual -> expected size

        );

        System.out.printf("Similarity: %.3f%%, diffPixels=%d, diff=%s%n",

                          r.similarityPercent, r.diffPixels, r.diffPath);

        return r.passed;

    }

    public static CompareResult compare(String expectedPath, String actualPath,

                                        String diffOutPath, int channelTolerance,

                                        double passThresholdPercent, boolean scaleActualToExpected) {

        try {

            BufferedImage exp = ImageIO.read(new File(expectedPath));

            BufferedImage act = ImageIO.read(new File(actualPath));

            // Normalize sizes if needed

            if (scaleActualToExpected && (exp.getWidth() != act.getWidth() || exp.getHeight() != act.getHeight())) {

                act = resize(act, exp.getWidth(), exp.getHeight()); // bilinear resize

            } else if (exp.getWidth() != act.getWidth() || exp.getHeight() != act.getHeight()) {

                // Hard fail if not allowed to scale

                return new CompareResult(false, 0.0, -1L, diffOutPath);

            }

            int w = exp.getWidth(), h = exp.getHeight();

            long total = (long) w * h;

            long diffCount = 0;

            BufferedImage diff = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

            int tol = Math.max(0, Math.min(255, channelTolerance));

            for (int y = 0; y < h; y++) {

                for (int x = 0; x < w; x++) {

                    int e = exp.getRGB(x, y);

                    int a = act.getRGB(x, y);

                    int rE = (e >> 16) & 0xFF, gE = (e >> 8) & 0xFF, bE = e & 0xFF;

                    int rA = (a >> 16) & 0xFF, gA = (a >> 8) & 0xFF, bA = a & 0xFF;

                    boolean ok = Math.abs(rE - rA) <= tol &&

                                 Math.abs(gE - gA) <= tol &&

                                 Math.abs(bE - bA) <= tol;

                    if (!ok) {

                        diffCount++;

                        diff.setRGB(x, y, new Color(255, 0, 0, 180).getRGB()); // red overlay

                    } else {

                        // copy semi-transparent pixel so the diff highlights contrast

                        int rgba = (a & 0x00FFFFFF) | (170 << 24);

                        diff.setRGB(x, y, rgba);

                    }

                }

            }

            double similarity = 100.0 * (total - diffCount) / total;

            new File(diffOutPath).getParentFile().mkdirs();

            ImageIO.write(diff, "PNG", new File(diffOutPath));

            boolean passed = similarity >= passThresholdPercent;

            return new CompareResult(passed, similarity, diffCount, diffOutPath);

        } catch (Exception ex) {

            ex.printStackTrace();

            return new CompareResult(false, 0.0, -1L, diffOutPath);

        }

    }

    private static BufferedImage resize(BufferedImage src, int w, int h) {

        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

        Graphics2D g = out.createGraphics();

        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        g.drawImage(src, 0, 0, w, h, null);

        g.dispose();

        return out;

    }

}
 