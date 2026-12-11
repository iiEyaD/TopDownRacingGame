package UI;

import java.io.InputStream;

import Models.VehicleType;
import javafx.scene.Group;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

// Builds the vehicle sprite. Uses /images/<type>-<colour>.png when present,
// otherwise a vector drawing. Both face RIGHT (heading 0) and are centred on (0,0).
public final class VehicleRenderer {

    private VehicleRenderer() {}

    public static Group create(VehicleType type, Color playerColour) {
        String colour = playerColour.getBlue() > playerColour.getRed() ? "blue" : "red";
        String file = switch (type) {
            case SPORTS_CAR -> "sports-car";
            case TRUCK -> "truck";
            case BIKE -> "bike";
        };
        InputStream in = VehicleRenderer.class.getResourceAsStream("/images/" + file + "-" + colour + ".png");
        return in != null ? fromImage(type, in) : fromShapes(type, playerColour);
    }

    private static Group fromImage(VehicleType type, InputStream in) {
        Image img = new Image(in);
        double w = switch (type) {
            case SPORTS_CAR -> 52;
            case TRUCK -> 60;
            case BIKE -> 42;
        };
        double h = img.getHeight() * w / img.getWidth();
        ImageView view = new ImageView(img);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        view.setFitWidth(w);
        view.setTranslateX(-w / 2);
        view.setTranslateY(-h / 2);
        view.setEffect(new DropShadow(7, 3, 4, Color.web("#000000", 0.55)));
        return new Group(view);
    }

    private static Group fromShapes(VehicleType type, Color c) {
        return switch (type) {
            case SPORTS_CAR -> sportsCar(c);
            case TRUCK -> truck(c);
            case BIKE -> bike(c);
        };
    }

    private static Group sportsCar(Color c) {
        Rectangle body = box(-25, -11, 50, 22, 15, c);
        body.setStroke(c.darker().darker());
        body.setStrokeWidth(2);

        Polygon nose = new Polygon(25, -8, 32, 0, 25, 8);
        nose.setFill(c.brighter());

        Rectangle stripe = box(-22, -2, 45, 4, 0, Color.web("#ffffff", 0.72));
        Rectangle windscreen = box(1, -8, 11, 16, 5, Color.web("#9ddcff"));
        Rectangle rearWindow = box(-14, -7, 8, 14, 4, Color.web("#537f99"));

        return new Group(shadow(-21, -7, 50, 24),
                wheel(10, -14), wheel(10, 9), wheel(-17, -14), wheel(-17, 9),
                body, nose, stripe, rearWindow, windscreen);
    }

    private static Group truck(Color c) {
        Rectangle cargo = box(-32, -13, 37, 26, 6, c.darker());
        cargo.setStroke(c.darker().darker());
        cargo.setStrokeWidth(2);

        Rectangle cab = box(3, -13, 27, 26, 9, c);
        cab.setStroke(c.darker().darker());
        cab.setStrokeWidth(2);

        Polygon bonnet = new Polygon(30, -10, 37, -6, 37, 6, 30, 10);
        bonnet.setFill(c.brighter());

        Rectangle windscreen = box(9, -10, 9, 20, 4, Color.web("#9ddcff"));
        Rectangle s1 = box(-25, -8, 24, 4, 0, Color.web("#ffffff", 0.25));
        Rectangle s2 = box(-25, 4, 24, 4, 0, Color.web("#ffffff", 0.25));

        return new Group(shadow(-28, -10, 66, 30),
                wheel(15, -17), wheel(15, 11), wheel(-23, -17), wheel(-23, 11),
                cargo, s1, s2, cab, bonnet, windscreen);
    }

    private static Group bike(Color c) {
        Ellipse shadow = new Ellipse(2, 3, 28, 10);
        shadow.setFill(Color.web("#000000", 0.35));

        Circle rear = tyre(-19), front = tyre(20);

        Polygon frame = new Polygon(-16, 0, -3, -7, 12, 0, -3, 7);
        frame.setFill(c);
        frame.setStroke(c.darker());
        frame.setStrokeWidth(2);

        Rectangle seat = box(-9, -5, 13, 10, 5, Color.web("#25282a"));

        Polygon fairing = new Polygon(8, -7, 22, 0, 8, 7);
        fairing.setFill(c.brighter());

        Circle rider = new Circle(1, 0, 6, Color.web("#ececec"));
        rider.setStroke(Color.web("#252525"));

        return new Group(shadow, rear, front, frame, seat, fairing, rider);
    }

    // small helpers
    private static Rectangle box(double x, double y, double w, double h, double arc, Color fill) {
        Rectangle r = new Rectangle(x, y, w, h);
        r.setArcWidth(arc);
        r.setArcHeight(arc);
        r.setFill(fill);
        return r;
    }

    private static Rectangle wheel(double x, double y) {
        return box(x, y, 11, 5, 4, Color.web("#151719"));
    }

    private static Circle tyre(double x) {
        Circle t = new Circle(x, 0, 8, Color.web("#151719"));
        t.setStroke(Color.web("#60666a"));
        t.setStrokeWidth(2);
        return t;
    }

    private static Rectangle shadow(double x, double y, double w, double h) {
        return box(x, y, w, h, 12, Color.web("#000000", 0.35));
    }
}