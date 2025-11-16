package fill;

import raster.Raster;

import java.util.OptionalInt;

public class SeedFill implements Fill {
    private Raster raster;
    private int startX, startY;
    private int fillColor;
    private int backgroundColor;

    public SeedFill(Raster raster, int strartX, int strartY, int fillColor) {
        this.raster = raster;
        this.startX = strartX;
        this.startY = strartY;
        this.fillColor = fillColor;


        OptionalInt pixelColor = raster.getPixel(startX, startY);
        if (pixelColor.isPresent()) {
            this.backgroundColor = pixelColor.getAsInt();
        }
    }

    @Override
    public void fill() {
        seedFill(startX, startY);
    }

    private void seedFill(int x, int y) {
        OptionalInt pixelColor = raster.getPixel(x, y);
        if (pixelColor.isEmpty()) {
            return;
        }

        // Podmínka na obarvení
        if (pixelColor.getAsInt() != backgroundColor) {
            return;
        }

        if(pixelColor.getAsInt() == fillColor) {
            return;
        }

        if(x % 2 == 0) {
            raster.setPixel(x, y, fillColor);
        } else {
            raster.setPixel(x, y, 0xff0000);
        }

        seedFill(x + 1, y);
        seedFill(x, y + 1);
        seedFill(x - 1, y);
        seedFill(x, y - 1);
    }
}
