package fill;

import model.Edge;
import model.Point;
import model.Polygon;
import rasterize.LineRasterizer;
import rasterize.PolygonRasterizer;

import java.util.ArrayList;
import java.util.Collections;

public class ScanLineFill implements Fill{
    private LineRasterizer lineRasterizer;
    private PolygonRasterizer polygonRasterizer;
    private Polygon polygon;

    public ScanLineFill(LineRasterizer lineRasterizer, PolygonRasterizer polygonRasterizer, Polygon polygon) {
        this.lineRasterizer = lineRasterizer;
        this.polygonRasterizer = polygonRasterizer;
        this.polygon = polygon;
    }

    @Override
    public void fill() {
        if (polygon == null || polygon.getSize() < 3) {
            return;
        }

        // Potřebujeme vytvořit seznam hran
        ArrayList<Edge> edges = new ArrayList<>();

        for (int i = 0; i < polygon.getSize(); i++) {
            int indexA = i;
            int indexB = (i + 1) % polygon.getSize();

            Point a = polygon.getPoint(indexA);
            Point b = polygon.getPoint(indexB);

            Edge edge = new Edge(a, b);
            if (edge.isHorizontal()) continue;

            edge.orientate();
            edges.add(edge);
        }

        // yMin / yMax z polygonu
        int yMin = Integer.MAX_VALUE;
        int yMax = Integer.MIN_VALUE;

        for (int i = 0; i < polygon.getSize(); i++) {
            int y = polygon.getPoint(i).getY();
            if (y < yMin) yMin = y;
            if (y > yMax) yMax = y;
        }

        // průchody scan-line
        for (int y = yMin; y <= yMax; y++) {
            ArrayList<Integer> intersections = new ArrayList<>();

            for (Edge edge : edges) {
                if (!edge.isIntersection(y)) continue;
                int x = edge.getIntersection(y);
                intersections.add(x);
            }

            Collections.sort(intersections);

            for (int i = 0; i + 1 < intersections.size(); i += 2) {
                int x1 = intersections.get(i);
                int x2 = intersections.get(i + 1);
                lineRasterizer.rasterize(x1, y, x2, y);
            }
        }

        polygonRasterizer.rasterize(polygon);
    }

}
