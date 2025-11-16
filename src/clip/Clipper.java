package clip;

import model.Point;

import java.util.List;
import java.util.ArrayList;

public class Clipper {
    public ArrayList<Point> clip(List<Point> clipperPoints, List<Point> pointsToClip) {
        ArrayList<Point> output = new ArrayList<>(pointsToClip);
        if (clipperPoints == null || clipperPoints.size() < 3 || output.isEmpty()) {
            return new ArrayList<>(output);
        }

        int clipSize = clipperPoints.size();

        for (int i = 0; i < clipSize; i++) {
            Point clipA = clipperPoints.get(i);
            Point clipB = clipperPoints.get((i + 1) % clipSize);

            ArrayList<Point> input = output;
            output = new ArrayList<>();
            if (input.isEmpty()) break;

            Point v1 = input.get(input.size() - 1);

            for (Point v2 : input) {
                boolean v2Inside = isInside(v2, clipA, clipB);
                boolean v1Inside = isInside(v1, clipA, clipB);

                if (v2Inside) {
                    if (!v1Inside) {
                        Point inter = intersection(v1, v2, clipA, clipB);
                        if (inter != null) {
                            output.add(inter);
                        }
                    }
                    output.add(v2);
                } else {
                    if (v1Inside) {
                        Point inter = intersection(v1, v2, clipA, clipB);
                        if (inter != null) {
                            output.add(inter);
                        }
                    }
                }
                v1 = v2;
            }
        }

        return output;
    }

    // bod je „uvnitř“, pokud leží zleva od hrany clipA -> clipB
    private boolean isInside(Point p, Point a, Point b) {
        long cross =
                (long) (b.getX() - a.getX()) * (p.getY() - a.getY()) -
                        (long) (b.getY() - a.getY()) * (p.getX() - a.getX());
        return cross >= 0;
    }

    private Point intersection(Point p1, Point p2, Point a, Point b) {
        double x1 = p1.getX();
        double y1 = p1.getY();
        double x2 = p2.getX();
        double y2 = p2.getY();

        double x3 = a.getX();
        double y3 = a.getY();
        double x4 = b.getX();
        double y4 = b.getY();

        double denom = (x1 - x2) * (y3 - y4) - (y1 - y2) * (x3 - x4);
        if (Math.abs(denom) < 1e-9) {
            return null;
        }

        double px = ((x1 * y2 - y1 * x2) * (x3 - x4)
                - (x1 - x2) * (x3 * y4 - y3 * x4)) / denom;
        double py = ((x1 * y2 - y1 * x2) * (y3 - y4)
                - (y1 - y2) * (x3 * y4 - y3 * x4)) / denom;

        int ix = (int) Math.round(px);
        int iy = (int) Math.round(py);
        return new Point(ix, iy);
    }
}
