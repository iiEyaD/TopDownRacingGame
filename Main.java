import UI.GameScene;
import UI.MenuScene;
import UI.NameScene;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.stage.Screen;
import javafx.stage.Stage;

// Entry point and scene switcher (team leader only). F11 toggles full screen.
// Flow: Menu -> Names -> Race
public class Main extends Application {

    private double width;
    private double height;

    private Stage primaryStage;
    private MenuScene menuScene;
    private GameScene gameScene;

    // Remembered so the name fields are filled in again next time
    private String player1Name = "";
    private String player2Name = "";

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;

        Rectangle2D screen = Screen.getPrimary().getBounds();
        width = screen.getWidth();
        height = screen.getHeight();

        primaryStage.setTitle("Top-Down Racing Game");
        primaryStage.setFullScreenExitHint("Press F11 to leave full screen");
        primaryStage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH); // ESC is used by the game

        showMenuScene();
        primaryStage.setFullScreen(true);
        primaryStage.show();
    }

    // Scene 1: menu
    public void showMenuScene() {
        if (gameScene != null) gameScene.stop();

        menuScene = new MenuScene(width, height, this::showNameScene);
        switchTo(menuScene.getScene());
    }

    // Scene 2: enter player names
    public void showNameScene() {
        if (menuScene != null) menuScene.stop();

        NameScene nameScene = new NameScene(width, height, player1Name, player2Name,
                this::showGameScene, this::showMenuScene);
        switchTo(nameScene.getScene());
    }

    // Scene 3: race
    public void showGameScene(String p1, String p2) {
        player1Name = p1;
        player2Name = p2;

        // TODO: pass the chosen cars and laps from menuScene into the race
        gameScene = new GameScene(width, height, this::showMenuScene);
        gameScene.setPlayerNames(p1, p2);
        switchTo(gameScene.getScene());
        gameScene.start();
    }

    private void switchTo(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.F11) {
                primaryStage.setFullScreen(!primaryStage.isFullScreen());
                e.consume();
            }
        });
        primaryStage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}