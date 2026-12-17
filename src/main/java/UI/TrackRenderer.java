package UI;

import Models.Checkpoint;
import Models.Track;
import Models.VehicleType;
import Objects.Boost;
import Objects.Obstacle;
import Objects.OilSpill;
import Objects.TrackObject;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineJoin;

public class TrackRenderer {

    public static Node buildBackground(Track track) {
        double[] xs = track.getPathX();
        double[] ys = track.getPathY();
        double road = track.getRoadWidth();
        double band = road + 2 * track.getGrassMargin();

        Rectangle outside = new Rectangle(0, 0, Track.WIDTH, Track.HEIGHT);
        outside.setFill(Color.web("#10261a"));

        Polygon curbs = ring(xs, ys, road + 14, Color.web("#d32f2f"));
        curbs.getStrokeDashArray().addAll(22.0, 22.0);

        Polygon centre = ring(xs, ys, 3, Color.web("#ffffff", 0.55));
        centre.getStrokeDashArray().addAll(18.0, 22.0);

        return new Group(outside,
                ring(xs, ys, band + 10, Color.web("#cfd8dc")),
                ring(xs, ys, band - 6, Color.web("#2e7d32")),
                ring(xs, ys, road + 14, Color.WHITE),
                curbs,
                ring(xs, ys, road, Color.web("#3a3f44")),
                centre,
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

    private static Node finishLine(Checkpoint gate, double roadWidth) {
        int rows = 12;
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

    private static Node obstacleNode(Obstacle o) {
        double r = o.getWidth() / 2;
        Ellipse shadow = new Ellipse(2, 3, r, r);
        shadow.setFill(Color.rgb(0, 0, 0, 0.3));
        Group g = new Group(shadow);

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