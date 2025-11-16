package controller;

import clip.Clipper;
import fill.Fill;
import fill.ScanLineFill;
import fill.SeedFill;
import model.Line;
import model.Point;
import model.Polygon;
import model.Rectangle;
import raster.RasterBufferedImage;
import rasterize.*;
import view.Panel;
import rasterize.PolygonRasterizer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class Controller2D {
    private final Panel panel;
    private int color = 0xffffff; // default barva

    private final LineRasterizer trivial;
    private final LineRasterizer gradient;
    private LineRasterizer lineRasterizer;
    private PolygonRasterizer polygonRasterizer;

    private ArrayList<Line> lines = new ArrayList<>();
    private Point point;
    private Polygon polygon = new Polygon();
    private Polygon polygonClipper = new Polygon();

    private Clipper clipper = new Clipper();

    private int lineStartX, lineStartY;
    private boolean isLineDrawing = false;

    private boolean solid = true; // pokud true tak vykreslování jedné barvy, pokud false tak vykreslení gradient barvy

    // Rectangle
    private Polygon rectangle;
    private Point rectangleA;
    private Point rectangleB;

    // SeedFill
    private Fill seedFiller;
    private Point seedFillerStart;

    // ScanLineFill
    private Fill scanLineFill;

    public Controller2D(Panel panel) {
        this.panel = panel;

//        lineRasterizer = new LineRasterizerTrivial(panel.getRaster());
//        lineRasterizer = new LineRasterizerGradient(panel.getRaster());

        RasterBufferedImage r = panel.getRaster();
        this.trivial  = new LineRasterizerTrivial(r);
        this.gradient = new LineRasterizerGradient(r);

        this.lineRasterizer = trivial;
        polygonRasterizer = new PolygonRasterizer(lineRasterizer);

        initListeners();
    }

    // Formula pro Snappování do 8 směrů
    private java.awt.Point snapTo8(int x1, int y1, int x, int y) {
        int dx = x - x1, dy = y - y1;
        if (dx == 0 && dy == 0) return new java.awt.Point(x1, y1);

        double angle = Math.atan2(dy, dx);
        double step  = Math.PI / 4.0;
        int sector   = (int)Math.round(angle / step);
        double a     = sector * step;

        double len = Math.hypot(dx, dy);
        int sx = x1 + (int)Math.round(Math.cos(a) * len);
        int sy = y1 + (int)Math.round(Math.sin(a) * len);
        return new java.awt.Point(sx, sy);
    }

    // Toggler mezi solid a gradient
    public void toggleRasterizer() {
        solid = !solid;
        lineRasterizer = solid ? trivial : gradient;
        drawScene();
    }

    private void initListeners() {
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                // Kliknutí mimo rastr
                if (e.getX() < 0 || e.getX() >= panel.getRaster().getWidth() || e.getY() < 0 || e.getY() >= panel.getRaster().getHeight()) {
                    return;
                }

                // vykreslení normálního polygonu
                if (SwingUtilities.isLeftMouseButton(e) && !e.isControlDown()) {
                    Point point = new Point( e.getX() ,  e.getY() );
                    polygon.addPoint(point);
                    drawScene();
                }

                // Vykreslení Obdělníku (CTRL + LMB)
                Point p = new Point(e.getX(), e.getY());
                if (SwingUtilities.isLeftMouseButton(e) && e.isControlDown()) {
                    // Je to sekvence tří kliknutí (přidáme dva body a na třetí se vezme výška a vykreslí se obdělník)
                    if (rectangleA == null) {
                        rectangleA = p;
                        return;
                    }
                    if (rectangleB == null) {
                        rectangleB = p;
                        return;
                    }
                    rectangle = new Rectangle(rectangleA, rectangleB, p);
                    rectangleA = null;
                    rectangleB = null;
                    drawScene();
                    return;
                }

                // Polygon Clipper (RMB)
                if (SwingUtilities.isRightMouseButton(e) && !e.isControlDown()) {
                    Point point = new Point( e.getX() ,  e.getY() );
                    polygonClipper.addPoint(point);
                    drawScene();
                }

                // Úsečka (CTRL + RMB)
                if (SwingUtilities.isRightMouseButton(e) && e.isControlDown()) {
                    lineStartX =  e.getX();
                    lineStartY =  e.getY();
                    isLineDrawing = true;
                }

                // SeedFill (MiddleMouseButton)
                if(SwingUtilities.isMiddleMouseButton(e)) {
                    drawScene();
                    seedFillerStart = new Point(e.getX(), e.getY());
                    seedFiller = new SeedFill(panel.getRaster(), seedFillerStart.getX(), seedFillerStart.getY(), 0xff0000);
                    drawScene();
                    seedFiller.fill();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e) && isLineDrawing) {
                    int x = e.getX();
                    int y = e.getY();

                    if (e.isShiftDown()) {
                        java.awt.Point p = snapTo8(lineStartX, lineStartY, x, y);
                        x = p.x; y = p.y;
                    }

                    x = Math.max(0, Math.min(x, panel.getRaster().getWidth() - 1));
                    y = Math.max(0, Math.min(y, panel.getRaster().getHeight() - 1));

                   // lineRasterizer.rasterize(lineStartX, lineStartY, x, y);
                    isLineDrawing = false;
                    panel.repaint();
                }
            }
        });

        panel.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (!isLineDrawing) return; // Mohl jsem to udělat jako u mouseReleased, jen jsem testoval

                int x = e.getX();
                int y = e.getY();

                if (e.isShiftDown()) {
                    java.awt.Point p = snapTo8(lineStartX, lineStartY, x, y);
                    x = p.x; y = p.y;
                }

                x = Math.max(0, Math.min(x, panel.getRaster().getWidth()  - 1));
                y = Math.max(0, Math.min(y, panel.getRaster().getHeight() - 1));

                drawScene();
                lineRasterizer.rasterize(lineStartX, lineStartY, x, y);
                panel.repaint();
            }
        });

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {

                // gradient toggle (klávesa G)
                if(e.getKeyCode() == KeyEvent.VK_G) {
                    toggleRasterizer();
                }

                // Mazání pomocí klávesy C
                if(e.getKeyCode() == KeyEvent.VK_C) {
                    polygon = new Polygon();
                    polygonClipper = new Polygon();
                    polygon.getPoints().clear();
                    polygonClipper.getPoints().clear();
                    panel.clearRaster();
                    panel.repaint();
                }
            }
        });

    }
    private void drawScene(){
        panel.getRaster().clear();

        // Pokud aspoň 2 body, vykreslí se
        if (polygon.getPoints().size() >= 2) {
            for (int i = 0; i < polygon.getPoints().size() - 1; i++) {
                var p1 = polygon.getPoint(i);
                var p2 = polygon.getPoint(i + 1);
                lineRasterizer.rasterize(p1.getX(), p1.getY(), p2.getX(), p2.getY());
            }
        }
        // Spojení Prvního a posledního bodu
        if (polygon.getPoints().size() > 2) {
            var p1 = polygon.getPoint(0);
            var p2 = polygon.getPoint(polygon.getPoints().size() - 1);
            lineRasterizer.rasterize(p1.getX(), p1.getY(), p2.getX(), p2.getY());
        }

        // <-- ScanLineFill TEST -->
        if (polygonClipper.getPoints().size() < 3) {
            Fill scanLine = new ScanLineFill(lineRasterizer, polygonRasterizer, polygon);
            scanLine.fill();
        } else if (polygon.getPoints().size() >= 3 && polygonClipper.getPoints().size() >= 3) {
            clipper = new Clipper();
            ArrayList<Point> clippedPoints = clipper.clip(polygonClipper.getPoints(), polygon.getPoints());
            if (clippedPoints.size() >= 3) {
                Polygon clippedPolygon = new Polygon();
                Fill scanLine = new ScanLineFill(lineRasterizer, polygonRasterizer, clippedPolygon);
                scanLine.fill();
            }
        }

        // Vykreslení Obdélníku
        if (rectangle != null && rectangle.getPoints().size() >= 2) {
            for (int i = 0; i < rectangle.getPoints().size(); i++) {
                Point p1 = rectangle.getPoint(i);
                Point p2 = rectangle.getPoint((i + 1) % rectangle.getPoints().size());
                lineRasterizer.rasterize(p1.getX(), p1.getY(), p2.getX(), p2.getY());
            }
        }

        if (polygonClipper.getPoints().size() >= 2) {
            for (int i = 0; i < polygonClipper.getPoints().size() - 1; i++) {
                var p1 = polygonClipper.getPoint(i);
                var p2 = polygonClipper.getPoint(i + 1);
                lineRasterizer.rasterize(p1.getX(), p1.getY(), p2.getX(), p2.getY());
            }
        }

        if (polygonClipper.getPoints().size() > 2) {
            var p1 = polygonClipper.getPoint(0);
            var p2 = polygonClipper.getPoint(polygonClipper.getPoints().size() - 1);
            lineRasterizer.rasterize(p1.getX(), p1.getY(), p2.getX(), p2.getY());
        }

//        // Ořezání
//        Clipper clipper = new Clipper();
//        List<Point> clippedPoint = clipper.clip(polygonClipper.getPoints(), polygonClipper.getPoints());
//        // Použiju scanline
//        Box.Filler scanLine = new ScanLineFill(lineRasterizer, polygonRasterizer, new Polygon(clippedPoints));


//        if (seedFillerStart != null) {
//            seedFiller = new SeedFill(
//                    panel.getRaster(),
//                    seedFillerStart.getX(),
//                    seedFillerStart.getY(),
//                    0x00ff00
//            );
//            seedFiller.fill();
//        }
        panel.repaint();
    }
}
