package ui;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;
import model.Checkpoint;
import model.Rect;
import model.Track;

// Draws the static track: grass, road ring, kerbs, lane markings, finish line.
public final class TrackRenderer {

    private static final Color GRASS = Color.web("#2f7b3d");
    private static final Color GRASS_DARK = Color.web("#236532");
    private static final Color ROAD = Color.web("#30353a");
    private static final Color KERB = Color.web("#d9dde0");
    private static final Color DASH = Color.web("#ffffff", 0.55);

    private TrackRenderer() {}

    public static Node buildBackground(Track track) {
        Rect o = track.getOuter();
        Rect in = track.getInner();
        Group g = new Group();

        g.getChildren().add(new Rectangle(0, 0, Track.WIDTH, Track.HEIGHT) {{
            setFill(GRASS);
        }});
        g.getChildren().add(grassStripes());
        g.getChildren().add(rounded(o.getX() - 12, o.getY() - 12, o.getWidth() + 24,
                o.getHeight() + 24, 125, KERB));
        g.getChildren().add(rounded(o.getX(), o.getY(), o.getWidth(), o.getHeight(), 110,
                ROAD));
        g.getChildren().add(laneMarkings(o, in));
        g.getChildren().add(rounded(in.getX() - 12, in.getY() - 12, in.getWidth() + 24,
                in.getHeight() + 24, 100, KERB));
        g.getChildren().add(rounded(in.getX(), in.getY(), in.getWidth(), in.getHeight(),
                90, GRASS_DARK));
        g.getChildren().add(islandDecoration(in));
        g.getChildren().add(finishLine(track.getCheckpoints().get(0)));
        g.getChildren().add(startBoxes(track));

        return g;
    }

    private static Group grassStripes() {
        Group g = new Group();
        for (int x = -700; x < Track.WIDTH + 700; x += 90) {
            Rectangle s = new Rectangle(x, -350, 42, Track.HEIGHT + 700);
            s.setFill(Color.web("#ffffff", 0.035));
            s.setRotate(-28);
            g.getChildren().add(s);
        }
        return g;
    }

    private static Rectangle rounded(double x, double y, double w, double h, double r,
                                     Color fill) {
        Rectangle rect = new Rectangle(x, y, w, h);
        rect.setArcWidth(r);
        rect.setArcHeight(r);
        rect.setFill(fill);
        return rect;
    }

    private static Group laneMarkings(Rect o, Rect in) {
        Group g = new Group();
        double leftX = (o.getX() + in.getX()) / 2;
        double rightX = (o.getX() + o.getWidth() + in.getX() + in.getWidth()) / 2;
        double topY = (o.getY() + in.getY()) / 2;
        double bottomY = (o.getY() + o.getHeight() + in.getY() + in.getHeight()) / 2;

        for (double x = in.getX() + 20; x < in.getX() + in.getWidth() - 10; x += 58) {
            g.getChildren().addAll(dash(x, topY, 32, 4), dash(x, bottomY, 32, 4));
        }
        for (double y = in.getY() + 20; y < in.getY() + in.getHeight() - 10; y += 58) {
            g.getChildren().addAll(dash(leftX, y, 4, 32), dash(rightX, y, 4, 32));
        }
        return g;
    }

    private static Rectangle dash(double cx, double cy, double w, double h) {
        Rectangle d = new Rectangle(cx - w / 2, cy - h / 2, w, h);
        d.setArcWidth(4);
        d.setArcHeight(4);
        d.setFill(DASH);
        return d;
    }

    private static Group islandDecoration(Rect in) {
        double cx = in.getX() + in.getWidth() / 2;
        double cy = in.getY() + in.getHeight() / 2;

        Ellipse shadow = new Ellipse(cx, cy + 10, 125, 46);
        shadow.setFill(Color.web("#143f20", 0.4));

        Ellipse pad = new Ellipse(cx, cy, 118, 40);
        pad.setFill(Color.web("#3f914b"));
        pad.setStroke(Color.web("#65ad68"));
        pad.setStrokeWidth(3);

        return new Group(shadow, pad);
    }

    // Chequered start/finish line drawn over checkpoint 0.
    private static Group finishLine(Checkpoint cp) {
        Group g = new Group();
        int cols = 2, rows = 12;
        double tw = 9, th = cp.getHeight() / rows;
        double left = cp.getX() - cols * tw / 2, top = cp.getY() - cp.getHeight() / 2;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Rectangle t = new Rectangle(left + c * tw, top + r * th, tw, th);
                t.setFill((r + c) % 2 == 0 ? Color.WHITE : Color.BLACK);
                g.getChildren().add(t);
            }
        }
        return g;
    }

    private static Group startBoxes(Track track) {
        Group g = new Group();
        for (int i = 0; i < 2; i++) {
            double[] s = track.startPosition(i);
            Rectangle box = new Rectangle(s[0] - 28, s[1] - 14, 56, 28);
            box.setFill(Color.TRANSPARENT);
            box.setStroke(Color.web("#ffffff", 0.55));
            box.setStrokeWidth(2);
            g.getChildren().add(box);
        }
        return g;
    }

    public static Rectangle createCheckpointDebug(Checkpoint cp, int index) {
        Rectangle r = new Rectangle(cp.getWidth(), cp.getHeight());
        r.setTranslateX(cp.getX() - cp.getWidth() / 2);
        r.setTranslateY(cp.getY() - cp.getHeight() / 2);
        r.setFill(index == 0 ? Color.web("#00ff66", 0.22) : Color.web("#ffe600", 0.20));
        r.setStroke(index == 0 ? Color.LIME : Color.YELLOW);
        r.setStrokeWidth(2);
        return r;
    }
}