import UI.GameScene;
import UI.MenuScene;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * Entry point + scene switcher. Owner: team leader.
 * Other teammates should NOT edit this file.
 *
 * The game starts in full screen. Press F11 to toggle full screen.
 */
public class Main extends Application {

    private double width;
    private double height;

    private Stage primaryStage;
    private MenuScene menuScene;
    private GameScene gameScene;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;

        // Use the full size of the player's screen
        Rectangle2D screen = Screen.getPrimary().getBounds();
        width = screen.getWidth();
        height = screen.getHeight();

        primaryStage.setTitle("Top-Down Racing Game");
        primaryStage.setFullScreenExitHint("Press F11 to leave full screen");
        // ESC is used by the game (back to menu), so don't let it exit full screen
        primaryStage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);

        showMenuScene();
        primaryStage.setFullScreen(true);
        primaryStage.show();
    }

    /** Scene 1: the menu. */
    public void showMenuScene() {
        if (gameScene != null) gameScene.stop();

        menuScene = new MenuScene(width, height, this::showGameScene);
        switchTo(menuScene.getScene());
    }

    /** Scene 2: the race. */
    public void showGameScene() {
        if (menuScene != null) menuScene.stop();

        // Later: pass menuScene.getPlayer1Car(), getPlayer2Car(), getLaps() into the race
        gameScene = new GameScene(width, height, this::showMenuScene);
        switchTo(gameScene.getScene());
        gameScene.start();
    }

    /** Sets the scene and makes F11 toggle full screen on it. */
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