package UI;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;

/**
 * Scene 1 - Vehicle Selection.
 * Each player picks a vehicle (with its stats shown), the laps are chosen,
 * then "Start Race" is pressed.
 * Use it directly as a Scene root:  new Scene(new MenuScene(), 900, 650)
 */
public class MenuScene extends VBox {

    public static final String SPORTS_CAR = "Sports Car";
    public static final String TRUCK = "Truck";
    public static final String BIKE = "Bike";

    private final ComboBox<String> player1Car = new ComboBox<>();
    private final ComboBox<String> player2Car = new ComboBox<>();
    private final ComboBox<Integer> lapsBox = new ComboBox<>();
    private final Button startButton = new Button("Start Race");

    public MenuScene() {
        super(25);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(30));
        setBackground(new Background(new BackgroundFill(
                new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#1b1f2a")),
                        new Stop(1, Color.web("#0b0d13"))),
                CornerRadii.EMPTY, Insets.EMPTY)));

        // Title
        Label title = new Label("Top-Down Racing Game");
        title.setStyle("-fx-font-size: 44px; -fx-font-weight: bold; -fx-text-fill: #ffcc00;"
                + "-fx-effect: dropshadow(gaussian, black, 8, 0.5, 0, 2);");

        // One panel per player (ComboBox + live stats)
        player1Car.setValue(SPORTS_CAR);
        player2Car.setValue(TRUCK); // different default so the cars differ
        HBox players = new HBox(40,
                playerPanel("Player 1", player1Car),
                playerPanel("Player 2", player2Car));
        players.setAlignment(Pos.CENTER);

        // Laps
        lapsBox.getItems().addAll(1, 3, 5);
        lapsBox.setValue(3);
        lapsBox.setPrefWidth(120);
        lapsBox.setStyle("-fx-font-size: 16px;");
        Label lapsLabel = new Label("Laps:");
        lapsLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: white;");
        HBox lapsRow = new HBox(12, lapsLabel, lapsBox);
        lapsRow.setAlignment(Pos.CENTER);

        // Start button
        startButton.setPrefSize(260, 60);
        String normal = "-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;"
                + "-fx-background-radius: 30; -fx-cursor: hand; -fx-background-color: ";
        startButton.setStyle(normal + "#e53935;");
        startButton.setOnMouseEntered(e -> startButton.setStyle(normal + "#ff5252;"));
        startButton.setOnMouseExited(e -> startButton.setStyle(normal + "#e53935;"));

        getChildren().addAll(title, players, lapsRow, startButton);
    }

    // ---------- UI helpers ----------

    /** Builds a panel: title, vehicle ComboBox, and 3 stat bars that follow the selection. */
    private VBox playerPanel(String name, ComboBox<String> box) {
        Label header = new Label(name);
        header.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");

        box.getItems().addAll(SPORTS_CAR, TRUCK, BIKE);
        box.setPrefWidth(200);
        box.setStyle("-fx-font-size: 16px;");

        ProgressBar speedBar = new ProgressBar();
        ProgressBar accelBar = new ProgressBar();
        ProgressBar handlingBar = new ProgressBar();

        GridPane stats = new GridPane();
        stats.setHgap(12);
        stats.setVgap(8);
        stats.setAlignment(Pos.CENTER);
        addStatRow(stats, 0, "Top Speed", speedBar);
        addStatRow(stats, 1, "Acceleration", accelBar);
        addStatRow(stats, 2, "Handling", handlingBar);

        Runnable refresh = () -> {
            double[] s = statsOf(box.getValue());
            speedBar.setProgress(s[0]);
            accelBar.setProgress(s[1]);
            handlingBar.setProgress(s[2]);
        };
        box.valueProperty().addListener((obs, o, n) -> refresh.run());
        refresh.run();

        VBox panel = new VBox(14, header, box, stats);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(20));
        panel.setPrefWidth(340);
        panel.setStyle("-fx-background-color: rgba(255,255,255,0.08); -fx-background-radius: 16;");
        return panel;
    }

    private void addStatRow(GridPane grid, int row, String label, ProgressBar bar) {
        Label l = new Label(label);
        l.setStyle("-fx-font-size: 15px; -fx-text-fill: #dddddd;");
        bar.setPrefWidth(160);
        grid.add(l, 0, row);
        grid.add(bar, 1, row);
    }

    /**
     * Stats for display only: {topSpeed, acceleration, handling}, each 0..1.
     * Matches the project table (Sports Car high/high/medium, Truck low/low/low,
     * Bike medium/medium/high). Ideally read the real values from your Vehicle
     * classes and normalise them instead of duplicating them here.
     */
    private double[] statsOf(String vehicle) {
        if (SPORTS_CAR.equals(vehicle)) return new double[]{0.9, 0.9, 0.55};
        if (TRUCK.equals(vehicle))      return new double[]{0.35, 0.3, 0.3};
        if (BIKE.equals(vehicle))       return new double[]{0.6, 0.6, 0.9};
        return new double[]{0, 0, 0};
    }

    // ---------- Getters used by Main ----------

    /** "Sports Car", "Truck" or "Bike". */
    public String getPlayer1Car() {
        return player1Car.getValue();
    }

    public String getPlayer2Car() {
        return player2Car.getValue();
    }

    public int getLaps() {
        return lapsBox.getValue();
    }

    /** Main registers what should happen when "Start Race" is pressed. */
    public void setOnStartRace(Runnable action) {
        startButton.setOnAction(e -> action.run());
    }
}