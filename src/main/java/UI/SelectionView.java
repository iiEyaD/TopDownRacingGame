package UI;
import Models.VehicleType;
import java.util.function.Consumer;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import racing.model.RaceConfig;
import racing.model.Track;
import racing.model.Vehicle;
import racing.model.VehicleType;

public class SelectionView {

    rivate final Consumer<RaceConfig> onStart;

    public SelectionView(Consumer<RaceConfig> onStart) {
        this.onStart = onStart;
    }

    public Scene createScene() {
        Label title = new Label("TOP-DOWN RACING");
        title.setFont(Font.font("System", FontWeight.BOLD, 44));
        title.setTextFill(Color.WHITE);

        ComboBox<VehicleType> box1 = vehicleBox();
        ComboBox<VehicleType> box2 = vehicleBox();
        box2.setValue(VehicleType.BIKE);

        StatsPanel stats1 = new StatsPanel("Player 1   (W / A / S / D)", Color.CRIMSON, box1);
        StatsPanel stats2 = new StatsPanel("Player 2   (Arrow keys)", Color.DODGERBLUE, box2);
        box1.valueProperty().addListener((o, a, b) -> stats1.show(b));
        box2.valueProperty().addListener((o, a, b) -> stats2.show(b));
        stats1.show(box1.getValue());
        stats2.show(box2.getValue());

        ComboBox<Integer> lapsBox = new ComboBox<>(FXCollections.observableArrayList(1, 3, 5));
        lapsBox.setValue(3);
        Label lapsLabel = new Label("Number of laps:");
        lapsLabel.setTextFill(Color.WHITE);
        lapsLabel.setFont(Font.font(18));
        HBox lapsRow = new HBox(12, lapsLabel, lapsBox);
        lapsRow.setAlignment(Pos.CENTER);

        Button start = new Button("Start Race");
        start.setFont(Font.font("System", FontWeight.BOLD, 22));
        start.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-padding: 10 40 10 40;");
        start.setOnAction(e -> onStart.accept(
                new RaceConfig(box1.getValue(), box2.getValue(), lapsBox.getValue())));

        HBox panels = new HBox(40, stats1, stats2);
        panels.setAlignment(Pos.CENTER);

        VBox root = new VBox(28, title, panels, lapsRow, start);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #1e272e;");
        return new Scene(root, Track.WIDTH, Track.HEIGHT);
    }

    private ComboBox<VehicleType> vehicleBox() {
        ComboBox<VehicleType> box = new ComboBox<>(FXCollections.observableArrayList(VehicleType.values()));
        box.setValue(VehicleType.SPORTS_CAR);
        box.setPrefWidth(220);
        return box;
    }

    /** Card showing the stats of the currently selected vehicle. */
    private static class StatsPanel extends VBox {
        private static final double SPEED_REF = 400, ACCEL_REF = 250;

        private final Label special = new Label();
        private final ProgressBar speedBar = new ProgressBar();
        private final ProgressBar accelBar = new ProgressBar();
        private final ProgressBar handlingBar = new ProgressBar();

        StatsPanel(String heading, Color accent, ComboBox<VehicleType> box) {
            super(12);
            setPadding(new Insets(20));
            setAlignment(Pos.TOP_CENTER);
            setPrefWidth(400);
            setStyle("-fx-background-color: #2f3640; -fx-background-radius: 12; "
                    + "-fx-border-color: " + toHex(accent) + "; -fx-border-width: 3; -fx-border-radius: 12;");

            Label head = new Label(heading);
            head.setFont(Font.font("System", FontWeight.BOLD, 20));
            head.setTextFill(accent);

            special.setTextFill(Color.LIGHTGRAY);
            special.setWrapText(true);

            getChildren().addAll(head, box,
                    row("Top speed", speedBar), row("Acceleration", accelBar), row("Handling", handlingBar),
                    special);
        }

        void show(VehicleType type) {
            Vehicle v = type.create();
            speedBar.setProgress(v.getTopSpeed() / SPEED_REF);
            accelBar.setProgress(v.getAcceleration() / ACCEL_REF);
            handlingBar.setProgress(v.getHandling());
            special.setText("Special: " + v.getSpecialEffect());
        }

        private HBox row(String text, ProgressBar bar) {
            Label l = new Label(text);
            l.setTextFill(Color.WHITE);
            l.setPrefWidth(110);
            bar.setPrefWidth(220);
            HBox r = new HBox(10, l, bar);
            r.setAlignment(Pos.CENTER_LEFT);
            return r;
        }

        private static String toHex(Color c) {
            return String.format("#%02x%02x%02x",
                    (int) (c.getRed() * 255), (int) (c.getGreen() * 255), (int) (c.getBlue() * 255));
        }
    }
}

