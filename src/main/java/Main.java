import Models.RaceConfig;
import Models.Track;
import UI.RaceView;
import UI.SelectionView;
import javafx.application.Application;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.NumberBinding;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

// Entry point + screen switcher. Owner: team leader.
public class Main extends Application {

    // One scene for the whole game, so full screen is kept when the screen changes
    private final StackPane window = new StackPane();
    private RaceView raceView;
    private RaceConfig lastConfig; // kept so "Restart" can rebuild the same race

    @Override
    public void start(Stage stage) {
        window.setStyle("-fx-background-color: black;");
        Scene scene = new Scene(window, 1280, 720);

        // F11 switches full screen on/off. ESC stays free for "back to menu".
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.F11) stage.setFullScreen(!stage.isFullScreen());
        });
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreenExitHint("");

        stage.setTitle("Top-Down Racing Game");
        stage.setScene(scene);
        showMenu();
        stage.setFullScreen(true);
        stage.show();
    }

    // Screen 1: vehicle selection.
    public void showMenu() {
        if (raceView != null) { raceView.stop(); raceView = null; }
        SelectionView selection = new SelectionView(this::startRace);
        switchTo(selection.createView());
    }

    // Screen 2: the race.
    private void startRace(RaceConfig config) {
        this.lastConfig = config;
        raceView = new RaceView(config, this::restart, this::showMenu);
        switchTo(raceView.getRoot());
        raceView.start();
    }

    private void restart() {
        if (lastConfig != null) startRace(lastConfig);
    }

    // Stretches the screen to fit the window while keeping its shape
    private void switchTo(Pane view) {
        view.setMinSize(Track.WIDTH, Track.HEIGHT);
        view.setPrefSize(Track.WIDTH, Track.HEIGHT);
        view.setMaxSize(Track.WIDTH, Track.HEIGHT);
        view.setClip(new Rectangle(Track.WIDTH, Track.HEIGHT));

        NumberBinding scale = Bindings.min(window.widthProperty().divide(Track.WIDTH),
                                           window.heightProperty().divide(Track.HEIGHT));
        view.scaleXProperty().bind(scale);
        view.scaleYProperty().bind(scale);

        window.getChildren().setAll(new Group(view));
        view.requestFocus(); // so the keyboard works right away
    }

    public static void main(String[] args) {
        launch(args);
    }
}