package UI;

import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.control.Label;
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

    private final Scene scene;
    private final Pane world = new Pane();     // track, obstacles, cars
    private final Pane hudLayer = new Pane();  // HUD overlay (transparent)
    private AnimationTimer gameLoop;

    /**
     * @param width        window width
     * @param height       window height
     * @param onBackToMenu called when the player presses ESC
     */
    public GameScene(double width, double height, Runnable onBackToMenu) {
        world.setStyle("-fx-background-color: #335533;");
        hudLayer.setPickOnBounds(false); // lets mouse/keys pass through the overlay

        // Temporary placeholder text (delete when the real HUD exists)
        Label placeholder = new Label("RACE SCREEN  -  press ESC to return to menu");
        placeholder.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 22px; -fx-font-weight: bold;"
                + "-fx-text-fill: white; -fx-background-color: rgba(0,0,0,0.55);"
                + "-fx-background-radius: 14; -fx-padding: 10 20 10 20;");
        placeholder.setLayoutX(24);
        placeholder.setLayoutY(24);
        hudLayer.getChildren().add(placeholder);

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

    /** Starts the game loop. Main calls this after switching to this scene. */
    public void start() {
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
        if (gameLoop != null) gameLoop.stop();
    }

    /** Called ~60 times per second. Teammates add their update calls here. */
    private void update(long now) {
        // TODO (Person 4): read InputHandler, move cars
        // TODO (Person 5): check checkpoints, obstacles, boosts
        // TODO (Teammate B): refresh the HUD
    }
}