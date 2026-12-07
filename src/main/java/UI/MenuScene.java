package UI;

import javafx.animation.AnimationTimer;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * MAIN MENU SCENE.
 *
 * Owner: Teammate A (feature-ui-and-hud).
 * Currently a styled placeholder made by the team leader.
 * Includes an OPTIONS button that shows the game controls.
 *
 * TODO (Teammate A):
 *  - Add two ComboBoxes: Player 1 car / Player 2 car ("Sports Car", "Truck", "Bike")
 *  - Add a ComboBox or Slider for laps (1, 3, 5)
 *  - Make the getters below return what the player actually selected
 *
 * RULES: keep the constructor signature and the public methods below,
 * because Main.java depends on them.
 */
public class MenuScene {

    private final Scene scene;
    private AnimationTimer backgroundLoop;
    private VBox menuCard;
    private VBox controlsCard;

    // TODO (Teammate A): replace these with the real ComboBox / Slider values
    private String player1Car = "Sports Car";
    private String player2Car = "Truck";
    private int laps = 3;

    /**
     * @param width       window width
     * @param height      window height
     * @param onStartRace called when the "Start Race" button is clicked
     */
    public MenuScene(double width, double height, Runnable onStartRace) {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #0f0c29, #1a1a2e, #16213e);");

        menuCard = buildMenuCard(onStartRace);
        controlsCard = buildControlsCard();
        controlsCard.setVisible(false);

        root.getChildren().addAll(buildRoad(width, height), menuCard, controlsCard);
        scene = new Scene(root, width, height);

        // ESC closes the controls panel
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE && controlsCard.isVisible()) showControls(false);
        });
    }

    // ---------- PUBLIC API (used by Main.java) ----------

    public Scene getScene() {
        return scene;
    }

    /** Stops the background animation. Main calls this when leaving the menu. */
    public void stop() {
        if (backgroundLoop != null) backgroundLoop.stop();
    }

    public String getPlayer1Car() { return player1Car; }
    public String getPlayer2Car() { return player2Car; }
    public int getLaps()          { return laps; }

    // ---------- PRIVATE BUILDING BLOCKS ----------

    private void showControls(boolean show) {
        controlsCard.setVisible(show);
        menuCard.setVisible(!show);
    }

    private Pane buildRoad(double width, double height) {
        Pane layer = new Pane();
        double roadW = Math.min(620, width * 0.4);

        Rectangle road = new Rectangle(roadW, height, Color.web("#23252e"));
        road.setX((width - roadW) / 2);

        Rectangle edgeL = new Rectangle(10, height, Color.web("#ff3b3b"));
        edgeL.setX((width - roadW) / 2 - 10);
        Rectangle edgeR = new Rectangle(10, height, Color.web("#ff3b3b"));
        edgeR.setX((width + roadW) / 2);

        layer.getChildren().addAll(road, edgeL, edgeR);

        final double stripeH = 90, step = 180;
        final int count = (int) (height / step) + 2;
        final double loopHeight = count * step;
        List<Rectangle> stripes = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Rectangle s = new Rectangle(16, stripeH, Color.web("#f5f5f5", 0.85));
            s.setX(width / 2 - 8);
            s.setY(i * step);
            stripes.add(s);
            layer.getChildren().add(s);
        }

        backgroundLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                for (Rectangle s : stripes) {
                    s.setY(s.getY() + 6);
                    if (s.getY() > height) s.setY(s.getY() - loopHeight);
                }
            }
        };
        backgroundLoop.start();
        return layer;
    }

    private VBox buildMenuCard(Runnable onStartRace) {
        Label kicker = new Label("T O P - D O W N");
        kicker.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 22px; -fx-font-weight: bold;"
                + "-fx-text-fill: #9aa5ff;");

        Label title = new Label("RACING");
        title.setStyle("-fx-font-family: 'Segoe UI Black', 'Impact'; -fx-font-size: 90px;"
                + "-fx-font-style: italic; -fx-text-fill: white;");
        title.setEffect(new DropShadow(30, Color.web("#ff3b3b")));

        Label subtitle = new Label("Floor it. Beat the clock.");
        subtitle.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 16px; -fx-text-fill: #b8bcd6;");

        VBox titleBox = new VBox(0, kicker, title, subtitle);
        titleBox.setAlignment(Pos.CENTER);

        // TODO (Teammate A): add the car ComboBoxes and laps selector HERE,
        // between titleBox and the buttons.

        Button start = createMenuButton("START RACE", "#ff3b3b", "#ff6161");
        start.setOnAction(e -> onStartRace.run());

        Button options = createMenuButton("OPTIONS", "#3a3f5c", "#505678");
        options.setOnAction(e -> showControls(true));

        Button quit = createMenuButton("QUIT", "#3a3f5c", "#505678");
        quit.setOnAction(e -> Platform.exit());

        VBox card = new VBox(22, titleBox, start, options, quit);
        styleCard(card);
        return card;
    }

    /** The OPTIONS panel: shows the keyboard controls for both players. */
    private VBox buildControlsCard() {
        Label heading = new Label("CONTROLS");
        heading.setStyle("-fx-font-family: 'Segoe UI Black', 'Impact'; -fx-font-size: 48px;"
                + "-fx-font-style: italic; -fx-text-fill: white;");
        heading.setEffect(new DropShadow(20, Color.web("#ff3b3b")));

        VBox p1 = controlsColumn("PLAYER 1", "#4da3ff",
                new String[][]{{"Accelerate", "W"}, {"Brake / Reverse", "S"},
                               {"Steer Left", "A"}, {"Steer Right", "D"}});
        VBox p2 = controlsColumn("PLAYER 2", "#ff9f43",
                new String[][]{{"Accelerate", "↑"}, {"Brake / Reverse", "↓"},
                               {"Steer Left", "←"}, {"Steer Right", "→"}});

        HBox columns = new HBox(60, p1, p2);
        columns.setAlignment(Pos.CENTER);

        Label hint = new Label("ESC  =  back to menu during a race      F11  =  toggle full screen");
        hint.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 15px; -fx-text-fill: #b8bcd6;");

        Button back = createMenuButton("BACK", "#ff3b3b", "#ff6161");
        back.setOnAction(e -> showControls(false));

        VBox card = new VBox(28, heading, columns, hint, back);
        styleCard(card);
        return card;
    }

    private VBox controlsColumn(String name, String color, String[][] rows) {
        Label header = new Label(name);
        header.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 24px; -fx-font-weight: bold;"
                + "-fx-text-fill: " + color + ";");

        VBox col = new VBox(14, header);
        col.setAlignment(Pos.TOP_LEFT);

        for (String[] r : rows) {
            Label action = new Label(r[0]);
            action.setMinWidth(160);
            action.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 18px; -fx-text-fill: #dfe3ff;");

            Label key = new Label(r[1]);
            key.setMinSize(48, 48);
            key.setAlignment(Pos.CENTER);
            key.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 22px; -fx-font-weight: bold;"
                    + "-fx-text-fill: white; -fx-background-color: #2d3250;"
                    + "-fx-background-radius: 10; -fx-border-radius: 10;"
                    + "-fx-border-color: " + color + "; -fx-border-width: 2;");

            HBox row = new HBox(16, action, key);
            row.setAlignment(Pos.CENTER_LEFT);
            col.getChildren().add(row);
        }
        return col;
    }

    private void styleCard(VBox card) {
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(40, 60, 40, 60));
        card.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE);
        card.setStyle("-fx-background-color: rgba(10, 10, 25, 0.85);"
                + "-fx-background-radius: 28; -fx-border-radius: 28;"
                + "-fx-border-color: rgba(255,255,255,0.12); -fx-border-width: 1.5;");
        card.setEffect(new DropShadow(40, Color.rgb(0, 0, 0, 0.7)));
    }

    private Button createMenuButton(String text, String baseColor, String hoverColor) {
        Button b = new Button(text);
        b.setPrefWidth(320);
        b.setPrefHeight(54);

        String common = "-fx-font-family: 'Segoe UI'; -fx-font-size: 19px; -fx-font-weight: bold;"
                + "-fx-text-fill: white; -fx-background-radius: 30; -fx-cursor: hand;";
        String normal = common + "-fx-background-color: " + baseColor + ";";
        String hover = common + "-fx-background-color: " + hoverColor + ";";

        b.setStyle(normal);
        b.setEffect(new DropShadow(12, Color.rgb(0, 0, 0, 0.5)));

        ScaleTransition grow = new ScaleTransition(Duration.millis(120), b);
        grow.setToX(1.06);
        grow.setToY(1.06);
        ScaleTransition shrink = new ScaleTransition(Duration.millis(120), b);
        shrink.setToX(1.0);
        shrink.setToY(1.0);

        b.setOnMouseEntered(e -> { b.setStyle(hover); shrink.stop(); grow.playFromStart(); });
        b.setOnMouseExited(e -> { b.setStyle(normal); grow.stop(); shrink.playFromStart(); });
        return b;
    }
}