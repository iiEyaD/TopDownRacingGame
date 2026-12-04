package UI;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;


public class GameOverScene extends StackPane {

    private final Label resultLabel = new Label();
    private final Button restartButton = new Button("Restart");
    private final Button menuButton = new Button("Back to Menu");

    public GameOverScene() {
       
        setBackground(new Background(new BackgroundFill(
                Color.rgb(0, 0, 0, 0.65), CornerRadii.EMPTY, Insets.EMPTY)));

        resultLabel.setStyle("-fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: #ffcc00;");

        styleButton(restartButton, "#43a047");
        styleButton(menuButton, "#1e88e5");

        VBox panel = new VBox(25, resultLabel, restartButton, menuButton);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(40));
        panel.setMaxSize(550, 380);
        panel.setStyle("-fx-background-color: #1b1f2a; -fx-background-radius: 20;"
                + "-fx-border-color: #ffcc00; -fx-border-width: 3; -fx-border-radius: 20;");

        getChildren().add(panel);
        setAlignment(Pos.CENTER);
    }

    private void styleButton(Button b, String color) {
        b.setPrefSize(240, 50);
        b.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;"
                + "-fx-background-color: " + color + "; -fx-background-radius: 25; -fx-cursor: hand;");
    }

    /**
     * @param winner  1 or 2
     * @param seconds race time of the winner in seconds
     */
    public void setResult(int winner, double seconds) {
        resultLabel.setText(String.format("Winner: Player %d! Time: %.1fs", winner, seconds));
    }

    /** Reset counters, put the cars on the start line, start again with the same settings. */
    public void setOnRestart(Runnable action) {
        restartButton.setOnAction(e -> action.run());
    }

    /** Close the race and go back to MenuScene. */
    public void setOnBackToMenu(Runnable action) {
        menuButton.setOnAction(e -> action.run());
    }
}
