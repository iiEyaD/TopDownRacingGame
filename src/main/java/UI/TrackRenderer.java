package UI;

import Models.Checkpoint;
import Models.Track;
import Models.VehicleType;
import Objects.Boost;
import Objects.Obstacle;
import Objects.OilSpill;
import Objects.Rect;
import Objects.TrackObject;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

public class TrackRenderer {

    // Green background + grey road ring + grass island + start/finish line.
    public static Node buildBackground(Track track) {
        Group g = new Group();

        Rectangle grass = new Rectangle(0, 0, Track.WIDTH, Track.HEIGHT);
        grass.setFill(Color.web("#2e7d32"));

        Rect outer = track.getOuter();
        Rectangle road = new Rectangle(outer.getX(), outer.getY(), outer.getWidth(), outer.getHeight());
        road.setArcWidth(60); road.setArcHeight(60);
        road.setFill(Color.web("#3a3f44"));

        Rect inner = track.getInner();
        Rectangle island = new Rectangle(inner.getX(), inner.getY(), inner.getWidth(), inner.getHeight());
        island.setArcWidth(40); island.setArcHeight(40);
        island.setFill(Color.web("#2e7d32"));

        // Start/finish line (checkpoint 0 is the bottom straight)
        Checkpoint start = track.getCheckpoints().get(0);
        Rectangle line = new Rectangle(start.getX() - 4, start.getY() - start.getHeight() / 2,
                8, start.getHeight());
        line.setFill(Color.WHITE);

        g.getChildren().addAll(grass, road, island, line);
        return g;
    }

    public static Node createObjectNode(TrackObject o) {
        if (o instanceof Obstacle obs) return obstacleNode(obs);
        if (o instanceof Boost b)     return boostNode(b);
        if (o instanceof OilSpill oil) return oilNode(oil);
        // fallback
        Rectangle r = new Rectangle(o.getWidth(), o.getHeight(), Color.MAGENTA);
        r.setTranslateX(o.getX() - o.getWidth() / 2);
        r.setTranslateY(o.getY() - o.getHeight() / 2);
        return r;
    }

    private static Node obstacleNode(Obstacle o) {
        double s = o.getWidth();
        Color c = switch (o.getType()) {
            case CONE   -> Color.ORANGE;
            case ROCK   -> Color.GRAY;
            case BARREL -> Color.FIREBRICK;
        };
        Rectangle r = new Rectangle(s, s, c);
        r.setArcWidth(8); r.setArcHeight(8);
        r.setStroke(Color.BLACK);
        r.setTranslateX(o.getX() - s / 2);
        r.setTranslateY(o.getY() - s / 2);
        return r;
    }

    private static Node boostNode(Boost b) {
        Rectangle r = new Rectangle(b.getWidth(), b.getHeight(), Color.web("#00e5ff", 0.8));
        r.setArcWidth(10); r.setArcHeight(10);
        r.setTranslateX(b.getX() - b.getWidth() / 2);
        r.setTranslateY(b.getY() - b.getHeight() / 2);
        return r;
    }

    private static Node oilNode(OilSpill o) {
        Circle c = new Circle(o.getWidth() / 2, Color.web("#111111", 0.85));
        c.setTranslateX(o.getX());
        c.setTranslateY(o.getY());
        return c;
    }

    // A small triangle "car", centred on (0,0) so it rotates about its own middle.
    // The caller moves it with setTranslateX/Y and rotates it with setRotate(heading).
    public static Group createVehicleNode(VehicleType type, Color color) {
        double w = 30, h = 18;
        Polygon body = new Polygon(
                 w / 2,  0,     // nose (points along heading 0 = east)
                -w / 2, -h / 2,
                -w / 2,  h / 2);
        body.setFill(color);
        body.setStroke(Color.WHITE);
        body.setStrokeWidth(2);
        return new Group(body);
    }

    public static Rectangle createCheckpointDebug(Checkpoint cp, int index) {
        Rectangle r = new Rectangle(cp.getWidth(), cp.getHeight(),
                Color.color(1, 1, 0, 0.25));
        r.setStroke(index == 0 ? Color.LIME : Color.YELLOW);
        r.setTranslateX(cp.getX() - cp.getWidth() / 2);
        r.setTranslateY(cp.getY() - cp.getHeight() / 2);
        return r;
    }
}
