package UI;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import UI.Hudpanel.HudPanel;
import javafx.animation.AnimationTimer;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import racing.model.Player;
import racing.model.RaceConfig;
import racing.model.RaceEngine;
import racing.model.RaceState;
import racing.model.Rect;
import racing.model.Track;
import racing.model.TrackObject;
import racing.model.Vehicle;

public class RaceView {

    private static final Color[] PLAYER_COLORS = {Color.CRIMSON, Color.DODGERBLUE};

    private final RaceEngine engine;
    private final Runnable onRestart;
    private final Runnable onMenu;

    private final Pane root = new Pane();
    private final Scene scene = new Scene(root, Track.WIDTH, Track.HEIGHT);

    private final InputHandler inputHandler = new InputHandler();
    private final Map<Vehicle, Group> vehicleNodes = new HashMap<>();
    private final Map<TrackObject, Node> objectNodes = new LinkedHashMap<>();
    private final List<Node> debugNodes = new ArrayList<>();
    private final List<HudPanel> huds = new ArrayList<>();

    private final Label timerLabel = new Label("00:00.00");
    private final Label countdownLabel = new Label();
    private final StackPane winnerOverlay = new StackPane();
    private final Label winnerTitle = new Label();
    private final Label winnerTime = new Label();

    private final AnimationTimer loop;
    private boolean winnerShown;
    private boolean debug;

    public RaceView(RaceConfig config, Runnable onRestart, Runnable onMenu) {
        this.engine = new RaceEngine(config);
        this.onRestart = onRestart;
        this.onMenu = onMenu;

        buildTrack();
        buildVehicles(config);
        buildHud();
        buildOverlays();
        registerKeys();

        loop = new AnimationTimer() {
            private long last;

            @Override
            public void handle(long now) {
                if (last == 0) { last = now; return; }
                double dt = Math.min((now - last) / 1e9, 0.05);
                last = now;
                tick(dt);
            }
        };
    }

    public Scene getScene() { return scene; }
    public void start() { loop.start(); }
    public void stop() { loop.stop(); }

    // ======================= building the scene =======================

    private void buildTrack() {
        Track track = engine.getTrack();
        root.getChildren().add(TrackRenderer.buildBackground(track));

        for (TrackObject o : track.getObjects()) {
            Node n = TrackRenderer.createObjectNode(o);
            objectNodes.put(o, n);
            root.getChildren().add(n);
        }

        List<Rect> cps = track.getCheckpoints();
        for (int i = 0; i < cps.size(); i++) {
            Rectangle r = TrackRenderer.createCheckpointDebug(cps.get(i), i);
            r.setVisible(false);
            debugNodes.add(r);
            root.getChildren().add(r);
        }
    }

    private void buildVehicles(RaceConfig config) {
        var types = List.of(config.player1(), config.player2());
        List<Player> players = engine.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            Group node = TrackRenderer.createVehicleNode(types.get(i), PLAYER_COLORS[i]);
            vehicleNodes.put(players.get(i).getVehicle(), node);
            root.getChildren().add(node);
        }
    }

    private void buildHud() {
        List<Player> players = engine.getPlayers();
        double[] xs = {275, 505};
        for (int i = 0; i < players.size(); i++) {
            HudPanel hud = new HudPanel(players.get(i), PLAYER_COLORS[i]);
            hud.setLayoutX(xs[i]);
            hud.setLayoutY(225);
            huds.add(hud);
            root.getChildren().add(hud);
        }

        timerLabel.setFont(Font.font("Monospaced", FontWeight.BOLD, 40));
        timerLabel.setTextFill(Color.WHITE);
        timerLabel.setPrefWidth(500);
        timerLabel.setAlignment(Pos.CENTER);
        timerLabel.setLayoutX(250);
        timerLabel.setLayoutY(395);
        root.getChildren().add(timerLabel);

        Label hint = new Label("F3: show checkpoints");
        hint.setTextFill(Color.web("#ffffff", 0.6));
        hint.setLayoutX(260);
        hint.setLayoutY(470);
        root.getChildren().add(hint);
    }

    private void buildOverlays() {
        countdownLabel.setFont(Font.font("System", FontWeight.BOLD, 90));
        countdownLabel.setTextFill(Color.GOLD);
        countdownLabel.setStyle("-fx-effect: dropshadow(gaussian, black, 8, 0.8, 0, 0);");
        countdownLabel.setPrefWidth(500);
        countdownLabel.setAlignment(Pos.CENTER);
        countdownLabel.setLayoutX(250);
        countdownLabel.setLayoutY(300);
        root.getChildren().add(countdownLabel);

        winnerTitle.setFont(Font.font("System", FontWeight.BOLD, 40));
        winnerTitle.setTextFill(Color.GOLD);
        winnerTitle.setTextAlignment(TextAlignment.CENTER);
        winnerTime.setFont(Font.font(24));
        winnerTime.setTextFill(Color.WHITE);

        Button restart = new Button("Restart");
        restart.setFont(Font.font(20));
        restart.setOnAction(e -> { stop(); onRestart.run(); });
        Button menu = new Button("Back to Menu");
        menu.setFont(Font.font(20));
        menu.setOnAction(e -> { stop(); onMenu.run(); });

        VBox box = new VBox(20, winnerTitle, winnerTime, restart, menu);
        box.setAlignment(Pos.CENTER);
        box.setMaxSize(500, 350);
        box.setStyle("-fx-background-color: #2f3640; -fx-background-radius: 16; -fx-padding: 30;");

        winnerOverlay.getChildren().add(box);
        winnerOverlay.setPrefSize(Track.WIDTH, Track.HEIGHT);
        winnerOverlay.setStyle("-fx-background-color: rgba(0,0,0,0.6);");
        winnerOverlay.setVisible(false);
        root.getChildren().add(winnerOverlay);
    }

    // ======================= keyboard =======================

    private void registerKeys() {
        inputHandler.attachTo(scene);   // player controls (HashSet of held keys)
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.F3) {
                debug = !debug;
                debugNodes.forEach(n -> n.setVisible(debug));
            }
        });
    }

    private void readInput() {
        List<Player> p = engine.getPlayers();
        inputHandler.fill(p.get(0).getInput(), InputHandler.Controls.PLAYER_1);
        inputHandler.fill(p.get(1).getInput(), InputHandler.Controls.PLAYER_2);
    }

    // ======================= game loop =======================

    private void tick(double dt) {
        readInput();
        engine.update(dt);
        render();

        if (engine.getState() == RaceState.FINISHED && !winnerShown) {
            showWinner();
        }
    }

    private void render() {
        List<Player> players = engine.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            Vehicle v = players.get(i).getVehicle();
            Group node = vehicleNodes.get(v);
            node.setTranslateX(v.getX());
            node.setTranslateY(v.getY());
            double wobble = v.isOutOfControl() ? Math.sin(engine.getRaceTime() * 30) * 25 : 0;
            node.setRotate(v.getHeading() + wobble);   // sprite follows the heading
            huds.get(i).update(players.get(i), engine.getRequiredLaps());
        }

        for (Map.Entry<TrackObject, Node> e : objectNodes.entrySet()) {
            e.getValue().setVisible(e.getKey().isActive());
        }

        timerLabel.setText(HudPanel.formatTime(engine.getRaceTime()));
        countdownLabel.setText(engine.getCountdownText());
    }

    private void showWinner() {
        winnerShown = true;
        Player w = engine.getWinner();
        winnerTitle.setText("Winner: " + w.getName() + "\n(" + w.getVehicle().getName() + ")");
        winnerTime.setText("Total race time: " + HudPanel.formatTime(w.getFinishTime()));
        winnerOverlay.setVisible(true);
        loop.stop();
    }
}
