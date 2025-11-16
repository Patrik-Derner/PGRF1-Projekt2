package raster;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.OptionalInt;

public class RasterBufferedImage implements Raster {

    private BufferedImage image;

    public RasterBufferedImage(int width, int height) {
        image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
    }

    @Override
    public void setPixel(int x, int y, int color) {

        if (x < 0 || y < 0 || x >= image.getWidth() || y >= image.getHeight()) return;
        image.setRGB(x, y, color & 0x00FFFFFF);
    }

    @Override
    public OptionalInt getPixel(int x, int y) {

        if(x < 0 || x > getWidth() - 1|| y < 0 || y > getHeight() - 1) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(image.getRGB(x, y));

//        return OptionalInt.empty();
    }

    @Override
    public int getWidth() {
        return image.getWidth();
    }

    @Override
    public int getHeight() {
        return image.getHeight();
    }

    @Override
    public void clear() {
        Graphics g = image.getGraphics();
        g.clearRect(0, 0, image.getWidth(), image.getHeight());
    }

    public BufferedImage getImage() {
        return image;
    }
}