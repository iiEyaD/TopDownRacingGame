package Models;

import java.util.ArrayList;
import java.util.List;

import Objects.Boost;
import Objects.Obstacle;
import Objects.OilSpill;
import Objects.TrackObject;

public class Track {

    public static final double WIDTH  = 1000;
    public static final double HEIGHT = 700;

    private static final double ROAD_WIDTH   = 100;
    private static final double GRASS_MARGIN = 28;
    private static final int SAMPLES = 24;
    // Gate positions as a fraction of the lap. Chosen away from tight bends.
    private static final double[] GATE_FRACTIONS = { 0, 0.17, 0.33, 0.52, 0.67, 0.83 };
    private static final double GRID_BEHIND_LINE = 55;
    private static final double GRID_SIDE = 22;

    // Centre line of the road, driven in this order. Smoothed into a closed curve.
    private static final double[][] CONTROL = {
        {300, 603}, {500, 605}, {740, 600}, {845, 572}, {900, 505}, {905, 415},
        {885, 335}, {835, 270}, {760, 250}, {690, 262}, {630, 305}, {565, 335},
        {500, 330}, {452, 288}, {430, 225}, {395, 172}, {335, 152}, {255, 190},
        {165, 258}, {115, 355}, {112, 455}, {132, 530}, {185, 585}
    };

    private final double[] px;
    private final double[] py;
    private final double[] cum;
    private final double length;
    private final double startDistance;

    private final List<Checkpoint> checkpoints = new ArrayList<>();
    private final List<TrackObject> objects = new ArrayList<>();

    public Track() {
        int n = CONTROL.length;
        int total = n * SAMPLES;
        px = new double[total];
        py = new double[total];

        for (int i = 0; i < n; i++) {
            double[] p0 = CONTROL[(i - 1 + n) % n];
            double[] p1 = CONTROL[i];
            double[] p2 = CONTROL[(i + 1) % n];
            double[] p3 = CONTROL[(i + 2) % n];
            for (int k = 0; k < SAMPLES; k++) {
                double t = (double) k / SAMPLES;
                px[i * SAMPLES + k] = spline(p0[0], p1[0], p2[0], p3[0], t);
                py[i * SAMPLES + k] = spline(p0[1], p1[1], p2[1], p3[1], t);
            }
        }

        cum = new double[total + 1];
        for (int i = 0; i < total; i++) {
            int j = (i + 1) % total;
            cum[i + 1] = cum[i] + Math.hypot(px[j] - px[i], py[j] - py[i]);
        }
        length = cum[total];
        startDistance = cum[SAMPLES];

        buildCheckpoints();
        buildObjects();
    }

    private static double spline(double a, double b, double c, double d, double t) {
        return 0.5 * ((2 * b) + (-a + c) * t
                + (2 * a - 5 * b + 4 * c - d) * t * t
                + (-a + 3 * b - 3 * c + d) * t * t * t);
    }

    // Gate 0 is the start/finish line, the others follow in driving order.
    private void buildCheckpoints() {
        double half = ROAD_WIDTH / 2 + GRASS_MARGIN;
        for (double f : GATE_FRACTIONS) {
            double[] p = pointAt(startDistance + f * length);
            checkpoints.add(new Checkpoint(p[0], p[1], p[2], p[3], half));
        }
    }

    private void buildObjects() {
        addObstacle(0.10, -22, Obstacle.Type.CONE);
        addBoost(0.20, 0);
        addObstacle(0.30, 24, Obstacle.Type.ROCK);
        addOil(0.42, 0);
        addObstacle(0.57, -20, Obstacle.Type.BARREL);
        addBoost(0.62, 15);
        addObstacle(0.72, 22, Obstacle.Type.CONE);
        addOil(0.77, -18);
        addObstacle(0.92, 12, Obstacle.Type.BARREL);
    }

    private void addObstacle(double fraction, double lateral, Obstacle.Type type) {
        double[] p = at(fraction, lateral);
        objects.add(new Obstacle(p[0], p[1], type));
    }

    private void addBoost(double fraction, double lateral) {
        double[] p = at(fraction, lateral);
        objects.add(new Boost(p[0], p[1]));
    }

    private void addOil(double fraction, double lateral) {
        double[] p = at(fraction, lateral);
        objects.add(new OilSpill(p[0], p[1]));
    }

    // ============ geometry ============

    // {x, y, tangentX, tangentY} at a distance along the centre line
    public double[] pointAt(double distance) {
        double s = ((distance % length) + length) % length;
        int lo = 0, hi = px.length;
        while (lo < hi - 1) {
            int mid = (lo + hi) / 2;
            if (cum[mid] <= s) lo = mid; else hi = mid;
        }
        int j = (lo + 1) % px.length;
        double segLen = cum[lo + 1] - cum[lo];
        double f = segLen == 0 ? 0 : (s - cum[lo]) / segLen;
        double dx = px[j] - px[lo], dy = py[j] - py[lo];
        double len = Math.hypot(dx, dy);
        return new double[] { px[lo] + dx * f, py[lo] + dy * f, dx / len, dy / len };
    }

    // lateral > 0 is to the right of the driving direction
    private double[] offsetPoint(double distance, double lateral) {
        double[] p = pointAt(distance);
        return new double[] { p[0] - p[3] * lateral, p[1] + p[2] * lateral };
    }

    private double[] at(double fraction, double lateral) {
        return offsetPoint(startDistance + fraction * length, lateral);
    }

    // {distance, closestX, closestY}
    private double[] nearest(double x, double y) {
        double best = Double.MAX_VALUE, bx = 0, by = 0;
        int n = px.length;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            double ax = px[i], ay = py[i];
            double dx = px[j] - ax, dy = py[j] - ay;
            double len2 = dx * dx + dy * dy;
            double t = len2 == 0 ? 0 : ((x - ax) * dx + (y - ay) * dy) / len2;
            t = Math.max(0, Math.min(1, t));
            double cx = ax + dx * t, cy = ay + dy * t;
            double d = Math.hypot(x - cx, y - cy);
            if (d < best) { best = d; bx = cx; by = cy; }
        }
        return new double[] { best, bx, by };
    }

    // ============ queries used by the engine ============

    public boolean isOnRoad(double x, double y) {
        return nearest(x, y)[0] <= ROAD_WIDTH / 2;
    }

    // Keeps the vehicle between the walls. Returns true if it touched a wall.
    public boolean clampInside(Vehicle v) {
        double limit = ROAD_WIDTH / 2 + GRASS_MARGIN - Vehicle.HITBOX_SIZE / 2;
        double[] n = nearest(v.getX(), v.getY());
        if (n[0] <= limit) return false;

        double k = limit / n[0];
        v.setPosition(n[1] + (v.getX() - n[1]) * k, n[2] + (v.getY() - n[2]) * k);
        return true;
    }

    // {x, y, headingDegrees} on the grid, behind the start line
    public double[] startPosition(int playerIndex) {
        double side = playerIndex == 0 ? -GRID_SIDE : GRID_SIDE;
        double[] p = pointAt(startDistance - GRID_BEHIND_LINE);
        double[] o = offsetPoint(startDistance - GRID_BEHIND_LINE, side);
        return new double[] { o[0], o[1], Math.toDegrees(Math.atan2(p[3], p[2])) };
    }

    public List<Checkpoint> getCheckpoints() { return checkpoints; }
    public List<TrackObject> getObjects()    { return objects; }

    public double[] getPathX()      { return px.clone(); }
    public double[] getPathY()      { return py.clone(); }
    public double getRoadWidth()    { return ROAD_WIDTH; }
    public double getGrassMargin()  { return GRASS_MARGIN; }
    public double getLength()       { return length; }
    public double getStartDistance() { return startDistance; }

    public double distanceToCenter(double x, double y) { return nearest(x, y)[0]; }
}
