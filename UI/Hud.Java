package UI; // must match the folder name (your repo folder is "UI")

import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Transparent in-game HUD. Put it in a StackPane ABOVE the race canvas:
 *
 *   Hud hud = new Hud(2, 3, 200);      // 2 players, 3 laps, max speed 200 km/h
 *   root.getChildren().addAll(raceCanvas, hud);
 *   hud.setVehicleName(1, "Sports Car");
 *   hud.setVehicleName(2, "Truck");
 *   hud.startTimer();
 *
 * Then, from the game loop / checkpoint code (Person 4):
 *
 *   hud.setSpeed(1, car1.getSpeed() * SCALE);   // every frame
 *   hud.setLap(1, car1.getLap());               // when a lap is completed
 *   hud.stopTimer();                            // when the race ends
 */
public class Hud extends StackPane {

    private final PlayerPanel p1;
    private final PlayerPanel p2;
    private final int totalLaps;
    private final double maxSpeed;

    private AnimationTimer clock;
    private long startNanos;
    private boolean running = false;

    public Hud(int players, int totalLaps, double maxSpeedKmh) {
        this.totalLaps = totalLaps;
        this.maxSpeed = maxSpeedKmh;

        setPickOnBounds(false);   // let mouse/keys pass through to the game
        setMouseTransparent(true);
        setStyle("-fx-background-color: transparent;");
        setPadding(new Insets(12));

        p1 = new PlayerPanel("Player 1");
        setAlignment(p1, Pos.TOP_LEFT);
        getChildren().add(p1);

        if (players >= 2) {
            p2 = new PlayerPanel("Player 2");
            setAlignment(p2, Pos.TOP_RIGHT);
            getChildren().add(p2);
        } else {
            p2 = null;
        }

        setLap(1, 1);
        setLap(2, 1);
        setSpeed(1, 0);
        setSpeed(2, 0);
        setTime(0);
    }

    // ---------- API for the game code ----------

    public void setLap(int player, int currentLap) {
        PlayerPanel p = panel(player);
        if (p != null) p.lap.setText("Lap: " + Math.min(currentLap, totalLaps) + "/" + totalLaps);
    }

    public void setVehicleName(int player, String name) {
        PlayerPanel p = panel(player);
        if (p != null) p.vehicle.setText(name);
    }

    /** Speed in km/h (scale your internal pixels/sec value before passing it). */
    public void setSpeed(int player, double kmh) {
        PlayerPanel p = panel(player);
        if (p == null) return;
        p.speed.setText(String.format("Speed: %d km/h", Math.round(kmh)));
        p.speedBar.setProgress(Math.max(0, Math.min(1, kmh / maxSpeed)));
    }

    public void startTimer() {
        if (running) return;
        running = true;
        startNanos = System.nanoTime();
        clock = new AnimationTimer() {
            @Override public void handle(long now) {
                setTime((now - startNanos) / 1_000_000_000L);
            }
        };
        clock.start();
    }

    public void stopTimer() {
        if (clock != null) clock.stop();
        running = false;
    }

    public void resetTimer() {
        stopTimer();
        setTime(0);
    }

    // ---------- internals ----------

    private void setTime(long seconds) {
        String t = String.format("Time: %02d:%02d", seconds / 60, seconds % 60);
        p1.time.setText(t);
        if (p2 != null) p2.time.setText(t);
    }

    private PlayerPanel panel(int player) {
        return player == 1 ? p1 : p2;
    }

    private static class PlayerPanel extends VBox {
        final Label title = new Label();
        final Label vehicle = new Label("-");
        final Label lap = new Label();
        final Label speed = new Label();
        final Label time = new Label();
        final ProgressBar speedBar = new ProgressBar(0);

        PlayerPanel(String name) {
            super(4);
            title.setText(name);
            title.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
            speedBar.setPrefWidth(160);

            for (Label l : new Label[]{title, vehicle, lap, speed, time}) {
                l.setStyle(l.getStyle() + "-fx-text-fill: white;");
            }
            setPadding(new Insets(8));
            setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
            setStyle("-fx-background-color: rgba(0,0,0,0.5); -fx-background-radius: 8;");
            getChildren().addAll(title, vehicle, lap, speed, speedBar, time);
        }
    }
}