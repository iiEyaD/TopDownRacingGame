package ui;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import objects.Boost;
import objects.Obstacle;
import objects.OilSpill;
import objects.TrackObject;

// Draws track objects. Every node is centred on (0,0) then translated to the object's position.
public final class ObjectRenderer {

    private ObjectRenderer() {}

    public static Node create(TrackObject o) {
        Group node;
        if (o instanceof Obstacle ob) {
            node = switch (ob.getType()) {
                case CONE -> cone();
                case ROCK -> rock();
                case BARREL -> barrel();
            };
        } else if (o instanceof Boost) {
            node = boostPad();
        } else if (o instanceof OilSpill) {
            node = oilSpill();
        } else {
            node = new Group(new Rectangle(-15, -15, 30, 30) {{
                setFill(Color.MAGENTA);
            }});
        }

        node.setTranslateX(o.getX());
        node.setTranslateY(o.getY());
        return node;
    }

    private static Group cone() {
        Polygon body = new Polygon(0, -17, -11, 12, 11, 12);
        body.setFill(Color.web("#ff7a00"));
        body.setStroke(Color.web("#873b00"));
        body.setStrokeWidth(1.5);

        Rectangle stripe = new Rectangle(-8, 1, 16, 5);
        stripe.setFill(Color.WHITE);

        Rectangle base = new Rectangle(-15, 11, 30, 6);
        base.setArcWidth(3);
        base.setArcHeight(3);
        base.setFill(Color.web("#c95a00"));

        return new Group(shadow(0, 14, 16, 5), body, stripe, base);
    }

    private static Group rock() {
        Polygon shape = new Polygon(-15, 5, -10, -9, 0, -15, 13, -8, 17, 4, 8, 14, -7, 13);
        shape.setFill(Color.web("#777f86"));
        shape.setStroke(Color.web("#3f474d"));
        shape.setStrokeWidth(2);

        Polygon highlight = new Polygon(-8, -5, 0, -11, 8, -6, 1, -2);
        highlight.setFill(Color.web("#aeb5ba", 0.65));

        return new Group(shadow(1, 10, 16, 7), shape, highlight);
    }

    private static Group barrel() {
        Rectangle body = new Rectangle(-13, -16, 26, 31);
        body.setArcWidth(8);
        body.setArcHeight(8);
        body.setFill(Color.web("#b52828"));
        body.setStroke(Color.web("#5f1111"));
        body.setStrokeWidth(2);

        Rectangle band1 = new Rectangle(-13, -9, 26, 4);
        Rectangle band2 = new Rectangle(-13, 6, 26, 4);
        band1.setFill(Color.web("#e4b12f"));
        band2.setFill(Color.web("#e4b12f"));

        return new Group(shadow(0, 14, 16, 5), body, band1, band2);
    }

    private static Group boostPad() {
        Rectangle glow = new Rectangle(-27, -18, 54, 36);
        glow.setArcWidth(13);
        glow.setArcHeight(13);
        glow.setFill(Color.web("#00eaff", 0.18));

        Rectangle base = new Rectangle(-24, -15, 48, 30);
        base.setArcWidth(10);
        base.setArcHeight(10);
        base.setFill(Color.web("#073c50"));
        base.setStroke(Color.web("#00eaff"));
        base.setStrokeWidth(2);

        return new Group(glow, base, arrow(-8), arrow(8));
    }

    private static Polygon arrow(double dx) {
        Polygon a = new Polygon(dx - 6, -9, dx + 6, 0, dx - 6, 9, dx - 1, 0);
        a.setFill(Color.web("#00f5ff"));
        return a;
    }

    private static Group oilSpill() {
        Color oil = Color.web("#0d1114", 0.93);
        Ellipse main = new Ellipse(0, 0, 26, 19);
        Ellipse b1 = new Ellipse(-16, 8, 12, 9);
        Ellipse b2 = new Ellipse(17, -7, 10, 8);
        main.setFill(oil);
        b1.setFill(oil);
        b2.setFill(oil);

        Ellipse shine = new Ellipse(-6, -6, 7, 3);
        shine.setRotate(-20);
        shine.setFill(Color.web("#59646b", 0.55));

        return new Group(main, b1, b2, shine);
    }

    private static Ellipse shadow(double x, double y, double rx, double ry) {
        Ellipse e = new Ellipse(x, y, rx, ry);
        e.setFill(Color.web("#000000", 0.28));
        return e;
    }
}