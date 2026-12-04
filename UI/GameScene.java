package UI;

import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;

/**
 * RACE SCREEN (the scene shown after "Start Race").
 *
 * Created by the team leader as a placeholder. Other teammates plug in here:
 *  - Person 5 (track):    add the Track and TrackObjects to 'world'
 *  - Person 4 (vehicles): add the cars to 'world' and call the InputHandler in update()
 *  - Teammate B (HUD):    add the Hud node to 'hudLayer' and refresh it in update()
 *
 * Layers (bottom to top):  world  ->  hudLayer
 */
public class GameScene {

    // Placeholder values until the menu passes the real ones in (see Main.showGameScene)
    private static final int TOTAL_LAPS = 3;
    private static final double MAX_SPEED_KMH = 200;
    // Multiply your cars' internal speed by this to get a km/h number for the HUD
    private static final double SPEED_SCALE = 1.0;

    private final Scene scene;
    private final Pane world = new Pane();     // track, obstacles, cars
    private final Pane hudLayer = new Pane();  // HUD overlay (transparent)
    private AnimationTimer gameLoop;
    private final Hud hud;
    private static final int COUNTDOWN_SECONDS = 5;
    private boolean racing = false;   // false during the countdown: cars can't move

    /**
     * @param width        window width
     * @param height       window height
     * @param onBackToMenu called when the player presses ESC
     */
    public GameScene(double width, double height, Runnable onBackToMenu) {
        world.setStyle("-fx-background-color: #335533;");
        hudLayer.setPickOnBounds(false); // lets mouse/keys pass through the overlay

        // HUD: fills the whole layer so Player 1 sits top-left and Player 2 top-right
        hud = new Hud(2, TOTAL_LAPS, MAX_SPEED_KMH);
        hud.setPrefSize(width, height);
        hud.setVehicleName(1, "Car 1");   // TODO: use menuScene.getPlayer1Car() name
        hud.setVehicleName(2, "Car 2");   // TODO: use menuScene.getPlayer2Car() name
        hudLayer.getChildren().add(hud);

        Pane root = new Pane(world, hudLayer);
        world.setPrefSize(width, height);
        hudLayer.setPrefSize(width, height);

        scene = new Scene(root, width, height);
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) onBackToMenu.run();
        });
    }

    // ---------- PUBLIC API (used by Main.java) ----------

    public Scene getScene() { return scene; }

    /** Pane for track, obstacles and cars. */
    public Pane getWorld() { return world; }

    /** Transparent pane for the HUD overlay. */
    public Pane getHudLayer() { return hudLayer; }

    /** The HUD, so Person 4/5 can call hud.setLap(...) when a checkpoint is passed. */
    public Hud getHud() { return hud; }

    /** Called by Main with the car names chosen in the menu; shows them on the HUD. */
    public void setPlayerNames(String player1Name, String player2Name) {
        hud.setVehicleName(1, player1Name);
        hud.setVehicleName(2, player2Name);
    }

    /** Starts the game loop. Main calls this after switching to this scene. */
    public void start() {
        racing = false;
        hud.startCountdown(COUNTDOWN_SECONDS, () -> {
            racing = true;
            hud.startTimer();
        });
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                update(now);
            }
        };
        gameLoop.start();
    }

    /** Stops the game loop. Main calls this when leaving the race. */
    public void stop() {
        hud.cancelCountdown();
        hud.stopTimer();
        racing = false;
        if (gameLoop != null) gameLoop.stop();
    }

    /** Called ~60 times per second. Teammates add their update calls here. */
    private void update(long now) {
        if (!racing) return;   // countdown still running: no movement yet

        // TODO (Person 4): read InputHandler, move cars
        // TODO (Person 5): check checkpoints, obstacles, boosts

        // HUD refresh (uncomment once the cars exist):
        // hud.setSpeed(1, car1.getSpeed() * SPEED_SCALE);
        // hud.setSpeed(2, car2.getSpeed() * SPEED_SCALE);
        // hud.setLap(1, car1.getLap());
        // hud.setLap(2, car2.getLap());
    }
}