import Models.RaceConfig;
import UI.RaceView;
import UI.SelectionView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

// Entry point + scene switcher. Owner: team leader.
public class Main extends Application {

    private Stage stage;
    private RaceView raceView;
    private RaceConfig lastConfig; // kept so "Restart" can rebuild the same race

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        stage.setTitle("Top-Down Racing Game");
        stage.setResizable(false);
        showMenu();
        stage.show();
    }

    // Scene 1: vehicle selection.
    public void showMenu() {
        if (raceView != null) { raceView.stop(); raceView = null; }
        SelectionView selection = new SelectionView(this::startRace);
        switchTo(selection.createScene());
    }

    // Scene 2: the race.
    private void startRace(RaceConfig config) {
        this.lastConfig = config;
        raceView = new RaceView(config, this::restart, this::showMenu);
        switchTo(raceView.getScene());
        raceView.start();
    }

    private void restart() {
        if (lastConfig != null) startRace(lastConfig);
    }

    private void switchTo(Scene scene) {
        stage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
