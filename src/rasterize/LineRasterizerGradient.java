package rasterize;

import raster.RasterBufferedImage;
import java.awt.Color;

public class LineRasterizerGradient extends LineRasterizer {

    private final LineRasterizerTrivial trivial;

    public LineRasterizerGradient(RasterBufferedImage raster) {
        super(raster);
        this.trivial = new LineRasterizerTrivial(raster);
    }

    @Override
    public void rasterize(int x1, int y1, int x2, int y2) {
        int dx = Math.abs(x2 - x1), dy = Math.abs(y2 - y1);
        int steps = Math.max(dx, dy);
        if (steps == 0) { raster.setPixel(x1, y1, 0xFF0000); return; }

        Color cStart = Color.RED;
        Color cEnd   = Color.BLUE;

        float x = x1, y = y1;
        float xInc = (x2 - x1) / (float) steps;
        float yInc = (y2 - y1) / (float) steps;

        for (int i = 0; i <= steps; i++) {
            float t = i / (float) steps;               // 0..1 po délce
            int col = lerpRGB(cStart, cEnd, t);        // RGB bez alfy
            raster.setPixel(Math.round(x), Math.round(y), col);
            x += xInc; y += yInc;
        }
    }

    private static int lerpRGB(Color a, Color b, float t) {
        int r = (int)(a.getRed()   + (b.getRed()   - a.getRed())   * t);
        int g = (int)(a.getGreen() + (b.getGreen() - a.getGreen()) * t);
        int bl= (int)(a.getBlue()  + (b.getBlue()  - a.getBlue())  * t);
        return (r << 16) | (g << 8) | bl;   // žádná alfa
    }
}
