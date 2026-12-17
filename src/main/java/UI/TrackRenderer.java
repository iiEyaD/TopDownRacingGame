package UI;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import Models.Checkpoint;
import Models.Track;
import Models.VehicleType;
import Objects.Boost;
import Objects.Obstacle;
import Objects.OilSpill;
import Objects.TrackObject;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class TrackRenderer {

    // ============ track colours (change the look of the track here) ============
    private static final Color GROUND       = Color.web("#d8b36a");   // sand
    private static final Color WALL_BASE    = Color.WHITE;
    private static final Color WALL_STRIPE  = Color.web("#1565c0");   // blue/white barrier
    private static final Color RUNOFF       = Color.web("#c99a4b");   // run-off area, outer band
    private static final Color RUNOFF_INNER = Color.web("#e6c783");   // run-off area, inner band
    private static final Color MOW_STRIPE   = Color.web("#d2a95a");
    private static final Color CURB_BASE    = Color.WHITE;
    private static final Color CURB_STRIPE  = Color.web("#1565c0");
    private static final Color ASPHALT      = Color.web("#2b2f3a");
    private static final Color CENTER_LINE  = Color.web("#ffd54f", 0.7);

    // ============ track ============

    public static Node buildBackground(Track track) {
        double[] xs = track.getPathX();
        double[] ys = track.getPathY();
        double road = track.getRoadWidth();
        double band = road + 2 * track.getGrassMargin();

        Rectangle ground = new Rectangle(0, 0, Track.WIDTH, Track.HEIGHT);
        ground.setFill(GROUND);

        Polygon wall = ring(xs, ys, band + 12, WALL_BASE);
        Polygon wallStripes = ring(xs, ys, band + 12, WALL_STRIPE);
        wallStripes.getStrokeDashArray().addAll(26.0, 26.0);

        Polygon mow = ring(xs, ys, band - 6, MOW_STRIPE);
        mow.getStrokeDashArray().addAll(50.0, 50.0);

        Polygon curbs = ring(xs, ys, road + 14, CURB_STRIPE);
        curbs.getStrokeDashArray().addAll(22.0, 22.0);

        Polygon centre = ring(xs, ys, 3, CENTER_LINE);
        centre.getStrokeDashArray().addAll(18.0, 22.0);

        return new Group(ground,
                trees(track),
                wall, wallStripes,
                ring(xs, ys, band, RUNOFF),
                ring(xs, ys, band - 6, RUNOFF_INNER),
                mow,
                ring(xs, ys, road + 14, CURB_BASE),
                curbs,
                ring(xs, ys, road, ASPHALT),
                centre,
                arrows(track),
                gridSlots(track),
                finishLine(track.getCheckpoints().get(0), road));
    }

    // A closed path drawn as a thick stroke
    private static Polygon ring(double[] xs, double[] ys, double width, Color color) {
        Polygon p = new Polygon();
        for (int i = 0; i < xs.length; i++) {
            p.getPoints().addAll(xs[i], ys[i]);
        }
        p.setFill(null);
        p.setStroke(color);
        p.setStrokeWidth(width);
        p.setStrokeLineJoin(StrokeLineJoin.ROUND);
        return p;
    }

    // Arrows painted on the road show the driving direction
    private static Node arrows(Track track) {
        Group g = new Group();
        int count = 14;
        for (int k = 0; k < count; k++) {
            double f = (k + 0.5) / count;
            if (f < 0.04 || f > 0.96) continue;
            double[] p = track.pointAt(track.getStartDistance() + f * track.getLength());
            Polygon a = new Polygon(-9, -11, 8, 0, -9, 11, -3, 0);
            a.setFill(Color.rgb(255, 255, 255, 0.28));
            a.setTranslateX(p[0]);
            a.setTranslateY(p[1]);
            a.setRotate(Math.toDegrees(Math.atan2(p[3], p[2])));
            g.getChildren().add(a);
        }
        return g;
    }

    private static Node gridSlots(Track track) {
        Group g = new Group();
        for (int i = 0; i < 2; i++) {
            double[] s = track.startPosition(i);
            Rectangle slot = new Rectangle(-24, -15, 48, 30);
            slot.setFill(Color.TRANSPARENT);
            slot.setStroke(Color.rgb(255, 255, 255, 0.55));
            slot.setStrokeWidth(2);
            slot.setTranslateX(s[0]);
            slot.setTranslateY(s[1]);
            slot.setRotate(s[2]);
            g.getChildren().add(slot);
        }
        return g;
    }

    private static Node finishLine(Checkpoint gate, double roadWidth) {
        int rows = 10;
        double cell = roadWidth / rows;
        Group line = new Group();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < 2; c++) {
                Rectangle sq = new Rectangle(-cell + c * cell, -roadWidth / 2 + r * cell, cell, cell);
                sq.setFill((r + c) % 2 == 0 ? Color.WHITE : Color.BLACK);
                line.getChildren().add(sq);
            }
        }
        line.setTranslateX(gate.getX());
        line.setTranslateY(gate.getY());
        line.setRotate(gate.getAngleDegrees());
        return line;
    }

    // ============ scenery ============

    private static Node trees(Track track) {
        Random rnd = new Random(7);
        double clear = track.getRoadWidth() / 2 + track.getGrassMargin() + 30;
        List<double[]> placed = new ArrayList<>();
        Group g = new Group();
        for (int tries = 0; tries < 4000 && placed.size() < 110; tries++) {
            double x = 20 + rnd.nextDouble() * (Track.WIDTH - 40);
            double y = 20 + rnd.nextDouble() * (Track.HEIGHT - 40);
            double r = 11 + rnd.nextDouble() * 8;
            if (reserved(x, y)) continue;
            if (track.distanceToCenter(x, y) < clear + r) continue;
            boolean crowded = false;
            for (double[] p : placed) {
                if (Math.hypot(p[0] - x, p[1] - y) < p[2] + r + 10) { crowded = true; break; }
            }
            if (crowded) continue;
            placed.add(new double[] { x, y, r });
            g.getChildren().add(tree(x, y, r));
        }
        return g;
    }

    // Corners and top middle are used by the HUD, timer and legend
    private static boolean reserved(double x, double y) {
        return (y < 190 && (x < 270 || x > Track.WIDTH - 270))
                || (y < 175 && x > Track.WIDTH / 2 - 180 && x < Track.WIDTH / 2 + 180);
    }

    private static Node tree(double x, double y, double r) {
        Ellipse shadow = new Ellipse(4, 6, r, r * 0.9);
        shadow.setFill(Color.rgb(0, 0, 0, 0.3));
        Circle shine = new Circle(r * 0.3, Color.web("#9ccc65", 0.8));
        shine.setTranslateX(-r * 0.2);
        shine.setTranslateY(-r * 0.2);
        Group t = new Group(shadow,
                new Circle(r, Color.web("#33691e")),
                new Circle(r * 0.68, Color.web("#558b2f")),
                shine);
        t.setTranslateX(x);
        t.setTranslateY(y);
        return t;
    }

    // ============ track objects ============

    public static Node createObjectNode(TrackObject o) {
        Node n;
        if (o instanceof Obstacle obs) n = obstacleNode(obs);
        else if (o instanceof Boost) n = boostNode(o);
        else if (o instanceof OilSpill) n = oilNode(o);
        else n = new Circle(o.getWidth() / 2, Color.MAGENTA);
        n.setTranslateX(o.getX());
        n.setTranslateY(o.getY());
        return n;
    }

    // Obstacles get a red danger zone with a yellow dashed ring, so they stand out
    private static Node obstacleNode(Obstacle o) {
        double r = o.getWidth() / 2;

        Circle zone = new Circle(r + 9, Color.web("#ff1744", 0.18));
        zone.setStroke(Color.web("#ffd600"));
        zone.setStrokeWidth(2.5);
        zone.getStrokeDashArray().addAll(7.0, 5.0);

        Ellipse shadow = new Ellipse(2, 3, r, r);
        shadow.setFill(Color.rgb(0, 0, 0, 0.3));
        Group g = new Group(zone, shadow);

        switch (o.getType()) {
            case CONE -> {
                Circle base = new Circle(r, Color.web("#ff7a00"));
                base.setStroke(Color.WHITE);
                base.setStrokeWidth(2);
                g.getChildren().addAll(base,
                        new Circle(r * 0.6, Color.WHITE),
                        new Circle(r * 0.3, Color.web("#d84300")));
            }
            case ROCK -> {
                Polygon rock = new Polygon(-r, -r * 0.2, -r * 0.5, -r * 0.9, r * 0.4, -r * 0.95,
                        r, -r * 0.3, r * 0.9, r * 0.5, r * 0.2, r, -r * 0.6, r * 0.8);
                rock.setFill(Color.web("#8d949c"));
                rock.setStroke(Color.web("#4b5057"));
                rock.setStrokeWidth(1.5);
                Polygon shine = new Polygon(-r * 0.5, -r * 0.5, r * 0.2, -r * 0.7, r * 0.1, -r * 0.1, -r * 0.4, 0);
                shine.setFill(Color.rgb(255, 255, 255, 0.25));
                g.getChildren().addAll(rock, shine);
            }
            case BARREL -> {
                Circle body = new Circle(r, Color.web("#b71c1c"));
                body.setStroke(Color.web("#4a0000"));
                body.setStrokeWidth(2);
                Circle band = new Circle(r * 0.72, Color.TRANSPARENT);
                band.setStroke(Color.web("#ffcdd2"));
                band.setStrokeWidth(2);
                g.getChildren().addAll(body, band, new Circle(r * 0.35, Color.web("#7f0000")));
            }
        }
        return g;
    }

    private static Node boostNode(TrackObject b) {
        double r = b.getWidth() / 2;
        Circle pad = new Circle(r, Color.web("#00bcd4", 0.55));
        pad.setStroke(Color.web("#80ffff"));
        pad.setStrokeWidth(2.5);
        Circle glow = new Circle(r * 0.65, Color.web("#00e5ff", 0.35));

        double u = r / 16;
        Polygon bolt = new Polygon(2 * u, -16 * u, -8 * u, 2 * u, -1 * u, 2 * u,
                -3 * u, 16 * u, 8 * u, -4 * u, 1 * u, -4 * u);
        bolt.setFill(Color.YELLOW);
        bolt.setStroke(Color.web("#ff8f00"));

        Group g = new Group(pad, glow, bolt);
        g.setEffect(new DropShadow(14, Color.web("#00e5ff")));
        return g;
    }

    private static Node oilNode(TrackObject o) {
        double r = o.getWidth() / 2;
        Color oil = Color.web("#0b0b0e", 0.92);
        Ellipse a = new Ellipse(0, 0, r, r * 0.85);
        Ellipse b = new Ellipse(-r * 0.45, r * 0.3, r * 0.55, r * 0.45);
        Ellipse c = new Ellipse(r * 0.5, -r * 0.25, r * 0.5, r * 0.4);
        a.setFill(oil);
        b.setFill(oil);
        c.setFill(oil);
        Ellipse sheen = new Ellipse(-r * 0.25, -r * 0.25, r * 0.35, r * 0.15);
        sheen.setFill(Color.web("#7e9cff", 0.35));
        return new Group(a, b, c, sheen);
    }

    // Small key that explains the three kinds of track object
    public static Node createLegend() {
        VBox box = new VBox(4,
                legendRow(new Obstacle(0, 0, Obstacle.Type.BARREL), "Obstacle: slows you down"),
                legendRow(new Boost(0, 0), "Boost: speed up"),
                legendRow(new OilSpill(0, 0), "Oil: lose steering"));
        box.setPadding(new Insets(6, 12, 6, 6));
        box.setStyle("-fx-background-color: rgba(0,0,0,0.55); -fx-background-radius: 10;");
        return box;
    }

    private static Node legendRow(TrackObject sample, String text) {
        Node icon = createObjectNode(sample);
        icon.setScaleX(0.7);
        icon.setScaleY(0.7);
        StackPane slot = new StackPane(new Group(icon));
        slot.setMinSize(40, 34);
        slot.setPrefSize(40, 34);

        Label label = new Label(text);
        label.setTextFill(Color.WHITE);
        label.setFont(Font.font("System", FontWeight.BOLD, 14));

        HBox row = new HBox(8, slot, label);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    // ============ vehicles ============

    // Garage artwork scaled down for the race. Artwork points up, heading 0 is east.
    public static Group createVehicleNode(VehicleType type, Color color) {
        Group art = VehicleArtwork.create(type, color);
        art.getChildren().remove(0, 2);
        art.setScaleX(0.3);
        art.setScaleY(0.3);
        art.setRotate(90);

        Ellipse shadow = new Ellipse(0, 0, 25, 16);
        shadow.setFill(Color.rgb(0, 0, 0, 0.25));
        return new Group(shadow, art);
    }

    public static Rectangle createCheckpointDebug(Checkpoint cp, int index) {
        double len = cp.getHalfLength() * 2;
        Rectangle r = new Rectangle(6, len, Color.color(1, 1, 0, 0.35));
        r.setStroke(index == 0 ? Color.LIME : Color.YELLOW);
        r.setTranslateX(cp.getX() - 3);
        r.setTranslateY(cp.getY() - len / 2);
        r.setRotate(cp.getAngleDegrees());
        return r;
    }
}
