import java.awt.image.BufferedImage;
import java.awt.Color;
import java.io.File;
import javax.imageio.ImageIO;

public class VisionColorDemo {

    /** Unity-center ROI like FTC VisionPortal samples: (-1..+1) around image center. */
    static class ROI {
        final double xMin, yMax, xMax, yMin;
        ROI(double xMin, double yMax, double xMax, double yMin) {
            this.xMin=xMin; this.yMax=yMax; this.xMax=xMax; this.yMin=yMin;
        }
    }

    static class Swatch {
        final String name; final int r,g,b;
        Swatch(String name, int r, int g, int b) { this.name=name; this.r=r; this.g=g; this.b=b; }
    }

    // Approximate swatches similar to FTC sample list
    static Swatch[] SWATCHES = new Swatch[]{
        new Swatch("ARTIFACT_GREEN",  26, 177,  64),
        new Swatch("ARTIFACT_PURPLE",140,  60, 140),
        new Swatch("RED",            200,  40,  40),
        new Swatch("BLUE",            40,  90, 200),
        new Swatch("YELLOW",         220, 210,  30),
        new Swatch("BLACK",            0,   0,   0),
        new Swatch("WHITE",          255, 255, 255)
    };

    static int[] averageColor(BufferedImage img, ROI roi) {
        int w = img.getWidth(), h = img.getHeight();
        // Convert unity-center to pixel bounds
        int cx = w/2, cy = h/2;
        int x0 = (int)Math.round(cx + roi.xMin * cx);
        int x1 = (int)Math.round(cx + roi.xMax * cx);
        int y0 = (int)Math.round(cy - roi.yMax * cy);
        int y1 = (int)Math.round(cy - roi.yMin * cy);
        x0 = Math.max(0, Math.min(w-1, x0));
        x1 = Math.max(0, Math.min(w-1, x1));
        y0 = Math.max(0, Math.min(h-1, y0));
        y1 = Math.max(0, Math.min(h-1, y1));
        if (x1 < x0) { int t=x0; x0=x1; x1=t; }
        if (y1 < y0) { int t=y0; y0=y1; y1=t; }

        long r=0,g=0,b=0,count=0;
        for (int y=y0; y<=y1; y++) {
            for (int x=x0; x<=x1; x++) {
                int rgb = img.getRGB(x, y);
                int rr = (rgb>>16) & 0xFF;
                int gg = (rgb>>8)  & 0xFF;
                int bb = (rgb)     & 0xFF;
                r+=rr; g+=gg; b+=bb; count++;
            }
        }
        if (count==0) return new int[]{0,0,0};
        return new int[]{ (int)(r/count), (int)(g/count), (int)(b/count) };
    }

    static String closestSwatch(int r, int g, int b) {
        double best = Double.POSITIVE_INFINITY;
        String name = "?";
        for (Swatch s: SWATCHES) {
            double d = Math.pow(r-s.r,2)+Math.pow(g-s.g,2)+Math.pow(b-s.b,2);
            if (d < best) { best = d; name = s.name; }
        }
        return name;
    }

    static float[] rgbToHsv(int r, int g, int b) {
        float[] hsv = new float[3];
        Color.RGBtoHSB(r,g,b,hsv);
        // return degrees 0..360 for hue
        return new float[]{ hsv[0]*360f, hsv[1]*100f, hsv[2]*100f };
    }

    public static void main(String[] args) throws Exception {
        String path = args.length>0 ? args[0] : "test_images/test_scene.png";
        BufferedImage img = ImageIO.read(new File(path));
        if (img == null) {
            System.err.println("Could not read image: " + path);
            return;
        }
        // Same default ROI as the FTC sample
        ROI roi = new ROI(-0.1, 0.1, 0.1, -0.1);

        int[] rgb = averageColor(img, roi);
        float[] hsv = rgbToHsv(rgb[0], rgb[1], rgb[2]);
        String sw = closestSwatch(rgb[0], rgb[1], rgb[2]);

        System.out.printf("ROI average RGB = (%d,%d,%d)%n", rgb[0], rgb[1], rgb[2]);
        System.out.printf("HSV ≈ (H=%.1f°, S=%.1f%%, V=%.1f%%)%n", hsv[0], hsv[1], hsv[2]);
        System.out.println("Closest swatch: " + sw);
        System.out.println("\nTry changing ROI to (-0.3, 0.3, 0.3, -0.3) and re-run.");
    }
}
