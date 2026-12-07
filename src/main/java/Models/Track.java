package Models;

import java.util.ArrayList;
import java.util.List;

import Objects.Boost;
import Objects.Obstacle;
import Objects.OilSpill;
import Objects.Rect;
import Objects.TrackObject;

public class Track {

    // Scene size. The whole game is laid out against these.
    public static final double WIDTH  = 1000;
    public static final double HEIGHT = 700;

    // The ring: road is the band between the outer edge and the inner island.
    private static final double MARGIN     = 70;  // gap from screen edge to outer road edge
    private static final double ROAD_WIDTH = 150; // thickness of the road band

    private final Rect outer; // outer edge of the road
    private final Rect inner; // inner edge (grass island) - inside here is NOT road

    private final List<Checkpoint> checkpoints = new ArrayList<>();
    private final List<TrackObject> objects = new ArrayList<>();

    public Track() {
        outer = new Rect(MARGIN, MARGIN, WIDTH - 2 * MARGIN, HEIGHT - 2 * MARGIN);
        inner = new Rect(MARGIN + ROAD_WIDTH, MARGIN + ROAD_WIDTH,
                         WIDTH - 2 * MARGIN - 2 * ROAD_WIDTH,
                         HEIGHT - 2 * MARGIN - 2 * ROAD_WIDTH);
        buildCheckpoints();
        buildObjects();
    }

    // The centre line of the road band, used to place checkpoints and starting grid.
    private double midLeft()   { return MARGIN + ROAD_WIDTH / 2; }
    private double midRight()  { return WIDTH - MARGIN - ROAD_WIDTH / 2; }
    private double midTop()    { return MARGIN + ROAD_WIDTH / 2; }
    private double midBottom() { return HEIGHT - MARGIN - ROAD_WIDTH / 2; }

    // Checkpoint 0 is the start/finish line (bottom straight, right side).
    // The rest go clockwise around the ring so a lap must be driven the right way.
    private void buildCheckpoints() {
        double t = ROAD_WIDTH; // gate thickness so it's easy to cross
        // 0: start/finish - bottom straight
        checkpoints.add(new Checkpoint(midRight() - 120, midBottom(), 20, t));
        // 1: bottom-left corner
        checkpoints.add(new Checkpoint(midLeft(), midBottom() - 60, t, 20));
        // 2: left straight / top-left
        checkpoints.add(new Checkpoint(midLeft(), midTop() + 60, t, 20));
        // 3: top straight
        checkpoints.add(new Checkpoint(midLeft() + 120, midTop(), 20, t));
        // 4: top-right / right straight
        checkpoints.add(new Checkpoint(midRight(), midTop() + 60, t, 20));
        // 5: bottom-right corner
        checkpoints.add(new Checkpoint(midRight(), midBottom() - 60, t, 20));
    }

    private void buildObjects() {
        // Obstacles on the straights
        objects.add(new Obstacle(midLeft() + 260, midTop(), Obstacle.Type.CONE));
        objects.add(new Obstacle(midRight(), midTop() + 200, Obstacle.Type.ROCK));
        objects.add(new Obstacle(midLeft() + 360, midBottom(), Obstacle.Type.BARREL));

        // Boosts (speed pads)
        objects.add(new Boost(midLeft(), (midTop() + midBottom()) / 2));
        objects.add(new Boost(midRight() - 260, midBottom()));

        // Oil spill (bonus)
        objects.add(new OilSpill(midLeft() + 500, midTop()));
    }

    // ============ queries used by the engine ============

    // True if the point is on the road band (between outer and inner), not on grass.
    public boolean isOnRoad(double x, double y) {
        return outer.contains(x, y) && !inner.contains(x, y);
    }

    // Keeps a vehicle inside the outer wall and off the grass island.
    // Returns true if a wall was hit (so the engine can slow the car).
    public boolean clampInside(Vehicle v) {
        boolean hit = false;
        double x = v.getX(), y = v.getY();
        double pad = Vehicle.HITBOX_SIZE / 2;

        // outer wall
        double minX = outer.getX() + pad, maxX = outer.getX() + outer.getWidth() - pad;
        double minY = outer.getY() + pad, maxY = outer.getY() + outer.getHeight() - pad;
        if (x < minX) { x = minX; hit = true; }
        if (x > maxX) { x = maxX; hit = true; }
        if (y < minY) { y = minY; hit = true; }
        if (y > maxY) { y = maxY; hit = true; }

        v.setPosition(x, y);
        return hit;
    }

   
    public double[] startPosition(int playerIndex) {
        double y = midBottom() + (playerIndex == 0 ? -22 : 22);
        double x = midRight() - 60;
        return new double[] { x, y, 180 };
    }

    public List<Checkpoint> getCheckpoints() { return checkpoints; }
    public List<TrackObject> getObjects()    { return objects; }

    public Rect getOuter() { return outer; }
    public Rect getInner() { return inner; }
    public double getRoadWidth() { return ROAD_WIDTH; }
}
