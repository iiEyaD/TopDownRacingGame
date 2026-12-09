package UI;

import Models.VehicleType;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Paint;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Path;
import javafx.scene.shape.CubicCurveTo;
import javafx.scene.shape.ClosePath;
import javafx.scene.shape.Line;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.QuadCurveTo;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.scene.effect.DropShadow;

/** Original top-down vector silhouettes for the garage carousel. */
final class VehicleArtwork {
    private static final Color DARK = Color.web("#08111b");
    private static final Color GLASS = Color.web("#122d42");
    private static final Color LIGHT = Color.web("#ecf7ff");

    private VehicleArtwork() {
    }

    static Group create(VehicleType type, Color accent) {
        Group vehicle = new Group();
        Ellipse groundGlow = new Ellipse(0, 8, type == VehicleType.BIKE ? 45 : 72, 76);
        groundGlow.setFill(accent.deriveColor(0, 1, 1, 0.14));
        groundGlow.setEffect(new DropShadow(22, accent.deriveColor(0, 1, 1, 0.45)));
        Ellipse shadow = new Ellipse(3, 10, type == VehicleType.BIKE ? 24 : 45, 72);
        shadow.setFill(Color.rgb(0, 0, 0, 0.45));
        vehicle.getChildren().addAll(groundGlow, shadow);

        if (type == VehicleType.SPORTS_CAR)
            buildSportsCar(vehicle, accent);
        else if (type == VehicleType.TRUCK)
            buildTruck(vehicle, accent);
        else
            buildBike(vehicle, accent);

        vehicle.setScaleX(0.9);
        vehicle.setScaleY(0.9);
        return vehicle;
    }

    private static void buildSportsCar(Group g, Color accent) {
        addWheel(g, -42, -42, 17, 37);
        addWheel(g, 25, -42, 17, 37);
        addWheel(g, -42, 25, 17, 37);
        addWheel(g, 25, 25, 17, 37);

        Path shell = new Path(
                new MoveTo(0, -82), new CubicCurveTo(22, -79, 31, -63, 37, -45),
                new LineTo(46, -13), new CubicCurveTo(52, 4, 49, 34, 40, 53),
                new LineTo(29, 72), new CubicCurveTo(21, 83, 12, 86, 0, 86),
                new CubicCurveTo(-12, 86, -21, 83, -29, 72), new LineTo(-40, 53),
                new CubicCurveTo(-49, 34, -52, 4, -46, -13), new LineTo(-37, -45),
                new CubicCurveTo(-31, -63, -22, -79, 0, -82), new ClosePath());
        shell.setFill(paint(accent, accent.brighter()));
        shell.setStroke(Color.rgb(255, 255, 255, 0.68));
        shell.setStrokeWidth(1.5);
        shell.setEffect(new DropShadow(10, Color.rgb(0, 0, 0, 0.35)));
        g.getChildren().add(shell);

        Path hood = new Path(new MoveTo(-24, -47), new QuadCurveTo(0, -60, 24, -47),
                new LineTo(19, -27), new QuadCurveTo(0, -33, -19, -27), new ClosePath());
        hood.setFill(accent.brighter().deriveColor(0, 0.85, 1.22, 0.9));
        hood.setStroke(Color.rgb(255, 255, 255, 0.22));
        g.getChildren().add(hood);

        Path windshield = new Path(new MoveTo(-26, -20), new QuadCurveTo(0, -31, 26, -20),
                new LineTo(22, 11), new QuadCurveTo(0, 20, -22, 11), new ClosePath());
        windshield.setFill(paint(GLASS, Color.web("#335a73")));
        windshield.setStroke(Color.rgb(219, 241, 255, 0.55));
        g.getChildren().add(windshield);

        Path rearGlass = new Path(new MoveTo(-19, 23), new QuadCurveTo(0, 30, 19, 23),
                new LineTo(15, 44), new QuadCurveTo(0, 49, -15, 44), new ClosePath());
        rearGlass.setFill(paint(Color.web("#172d3e"), Color.web("#28465d")));
        rearGlass.setStroke(Color.rgb(219, 241, 255, 0.4));
        g.getChildren().add(rearGlass);

        addStripe(g, -3, -53, 2, 26, Color.rgb(255, 255, 255, 0.75));
        addStripe(g, 2, -53, 2, 26, accent.brighter());
        addHeadlight(g, -26, -67, -1);
        addHeadlight(g, 26, -67, 1);
        addTailLight(g, -23, 65);
        addTailLight(g, 23, 65);
        addSideHighlight(g, -31, -6, accent.brighter());
        addSideHighlight(g, 31, -6, accent.brighter());
    }

    private static void buildTruck(Group g, Color accent) {
        addWheel(g, -48, -39, 19, 38);
        addWheel(g, 29, -39, 19, 38);
        addWheel(g, -48, 29, 19, 38);
        addWheel(g, 29, 29, 19, 38);

        Path shell = new Path(new MoveTo(-34, -72), new QuadCurveTo(0, -81, 34, -72),
                new LineTo(45, -56), new LineTo(45, 54), new QuadCurveTo(42, 72, 25, 77),
                new LineTo(-25, 77), new QuadCurveTo(-42, 72, -45, 54), new LineTo(-45, -56),
                new ClosePath());
        shell.setFill(paint(accent.darker(), accent.brighter()));
        shell.setStroke(Color.rgb(255, 255, 255, 0.68));
        shell.setStrokeWidth(1.5);
        shell.setEffect(new DropShadow(10, Color.rgb(0, 0, 0, 0.35)));
        g.getChildren().add(shell);

        Rectangle hood = rounded(-31, -64, 62, 25, 13, paint(accent, accent.brighter()));
        hood.setStroke(Color.rgb(255, 255, 255, 0.28));
        g.getChildren().add(hood);

        Path windshield = new Path(new MoveTo(-33, -35), new QuadCurveTo(0, -47, 33, -35),
                new LineTo(30, -10), new QuadCurveTo(0, -1, -30, -10), new ClosePath());
        windshield.setFill(paint(GLASS, Color.web("#31546c")));
        windshield.setStroke(Color.rgb(219, 241, 255, 0.52));
        g.getChildren().add(windshield);

        Path cabin = new Path(new MoveTo(-30, -5), new QuadCurveTo(0, -12, 30, -5),
                new LineTo(28, 22), new QuadCurveTo(0, 30, -28, 22), new ClosePath());
        cabin.setFill(paint(accent.brighter(), accent));
        cabin.setStroke(Color.rgb(255, 255, 255, 0.38));
        g.getChildren().add(cabin);

        Rectangle bed = rounded(-29, 31, 58, 34, 5, paint(Color.web("#121d27"), Color.web("#263744")));
        bed.setStroke(Color.rgb(231, 243, 251, 0.58));
        bed.setStrokeWidth(1.3);
        Rectangle bedInset = rounded(-22, 36, 44, 24, 3, Color.rgb(8, 17, 27, 0.72));
        bedInset.setStroke(Color.rgb(255, 255, 255, 0.12));
        g.getChildren().addAll(bed, bedInset);

        addStripe(g, -4, -66, 3, 22, Color.rgb(255, 255, 255, 0.72));
        addStripe(g, 2, -66, 3, 22, accent.brighter());
        addHeadlight(g, -27, -69, -1);
        addHeadlight(g, 27, -69, 1);
        addTailLight(g, -33, 68);
        addTailLight(g, 33, 68);
    }

    private static void buildBike(Group g, Color accent) {
        Ellipse rearTire = new Ellipse(0, 57, 15, 31);
        rearTire.setFill(DARK);
        rearTire.setStroke(Color.web("#8797a5"));
        rearTire.setStrokeWidth(2);
        Ellipse frontTire = new Ellipse(0, -57, 15, 31);
        frontTire.setFill(DARK);
        frontTire.setStroke(Color.web("#8797a5"));
        frontTire.setStrokeWidth(2);
        g.getChildren().addAll(rearTire, frontTire);

        Line forkLeft = new Line(-6, -52, -8, -15);
        Line forkRight = new Line(6, -52, 8, -15);
        forkLeft.setStroke(Color.web("#b8c6d1"));
        forkRight.setStroke(Color.web("#b8c6d1"));
        forkLeft.setStrokeWidth(2.5);
        forkRight.setStrokeWidth(2.5);
        g.getChildren().addAll(forkLeft, forkRight);

        Line handlebar = new Line(-27, -40, 27, -40);
        handlebar.setStroke(Color.web("#d6e2eb"));
        handlebar.setStrokeWidth(4);
        handlebar.setStrokeLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        g.getChildren().add(handlebar);

        Path tank = new Path(new MoveTo(0, -36), new CubicCurveTo(20, -24, 23, -5, 14, 12),
                new CubicCurveTo(10, 22, -10, 22, -14, 12),
                new CubicCurveTo(-23, -5, -20, -24, 0, -36), new ClosePath());
        tank.setFill(paint(accent, accent.brighter()));
        tank.setStroke(Color.rgb(255, 255, 255, 0.68));
        tank.setStrokeWidth(1.4);
        tank.setEffect(new DropShadow(9, Color.rgb(0, 0, 0, 0.4)));
        g.getChildren().add(tank);

        Path seat = new Path(new MoveTo(-9, 15), new QuadCurveTo(0, 9, 9, 15),
                new LineTo(7, 39), new QuadCurveTo(0, 44, -7, 39), new ClosePath());
        seat.setFill(Color.web("#111a23"));
        seat.setStroke(Color.rgb(255, 255, 255, 0.25));
        g.getChildren().add(seat);

        Circle headlamp = new Circle(0, -48, 5, Color.web("#f7fbff"));
        headlamp.setEffect(new DropShadow(12, Color.web("#b8edff")));
        Circle tailLamp = new Circle(0, 47, 3.5, Color.web("#ff516b"));
        tailLamp.setEffect(new DropShadow(8, Color.web("#ff4968")));
        g.getChildren().addAll(headlamp, tailLamp);

        Line leftFairing = new Line(-13, -10, -20, 15);
        Line rightFairing = new Line(13, -10, 20, 15);
        leftFairing.setStroke(accent.brighter());
        rightFairing.setStroke(accent.brighter());
        leftFairing.setStrokeWidth(3);
        rightFairing.setStrokeWidth(3);
        g.getChildren().addAll(leftFairing, rightFairing);
    }

    private static void addWheel(Group g, double x, double y, double width, double height) {
        Rectangle tire = rounded(x, y, width, height, 7, DARK);
        tire.setStroke(Color.web("#8797a5"));
        tire.setStrokeWidth(1.2);
        Rectangle tread = rounded(x + width * 0.19, y + 5, width * 0.62, height - 10,
                5, Color.web("#202b35"));
        g.getChildren().addAll(tire, tread);
    }

    private static void addHeadlight(Group g, double x, double y, int side) {
        Rectangle lamp = rounded(x, y, 9, 4, 2, LIGHT);
        lamp.setEffect(new DropShadow(8, Color.rgb(208, 244, 255, 0.85)));
        g.getChildren().add(lamp);
        Line beam = new Line(x + (side < 0 ? -3 : 4), y - 4, x + (side < 0 ? -8 : 9), y - 10);
        beam.setStroke(Color.rgb(193, 236, 255, 0.58));
        beam.setStrokeWidth(1.4);
        g.getChildren().add(beam);
    }

    private static void addTailLight(Group g, double x, double y) {
        Rectangle lamp = rounded(x, y, 11, 4, 2, Color.web("#ff435f"));
        lamp.setEffect(new DropShadow(6, Color.rgb(255, 52, 84, 0.6)));
        g.getChildren().add(lamp);
    }

    private static void addSideHighlight(Group g, double x, double y, Color color) {
        Line line = new Line(x, y, x * 0.96, y + 34);
        line.setStroke(color.deriveColor(0, 1, 1, 0.65));
        line.setStrokeWidth(1.6);
        g.getChildren().add(line);
    }

    private static void addStripe(Group g, double x, double y, double width, double height, Color color) {
        Rectangle stripe = rounded(x, y, width, height, 1, color);
        g.getChildren().add(stripe);
    }

    private static Rectangle rounded(double x, double y, double width, double height,
            double radius, Paint fill) {
        Rectangle rectangle = new Rectangle(x, y, width, height);
        rectangle.setArcWidth(radius * 2);
        rectangle.setArcHeight(radius * 2);
        rectangle.setFill(fill);
        return rectangle;
    }

    private static LinearGradient paint(Color first, Color second) {
        return new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, second), new Stop(0.5, first), new Stop(1, first.darker()));
    }
}