import javafx.animation.AnimationTimer;
import javafx.animation.ScaleTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public class Main extends Application {

    private static final double WIDTH = 1920;
    private static final double HEIGHT = 1080;

    private Stage primaryStage;
    private AnimationTimer menuLoop;
    private AnimationTimer gameLoop;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Top-Down Racing Game");
        showMenuScene();
        primaryStage.show();
    }

    // MENU
    
    public void showMenuScene() {
        stopLoops();

        Background: dark gradient + animated road ---
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #0f0c29, #1a1a2e, #16213e);");

        Pane roadLayer = new Pane();

        Rectangle road = new Rectangle(560, HEIGHT);
        road.setX((WIDTH - 560) / 2);
        road.setFill(Color.web("#23252e"));

        Rectangle edgeLeft = new Rectangle(10, HEIGHT, Color.web("#ff3b3b"));
        edgeLeft.setX((WIDTH - 560) / 2 - 10);
        Rectangle edgeRight = new Rectangle(10, HEIGHT, Color.web("#ff3b3b"));
        edgeRight.setX((WIDTH + 560) / 2);

        roadLayer.getChildren().addAll(road, edgeLeft, edgeRight);

        // dashed center line
        List<Rectangle> stripes = new ArrayList<>();
        final double stripeH = 90, gap = 90, step = stripeH + gap;
        int count = (int) (HEIGHT / step) + 2;
        for (int i = 0; i < count; i++) {
            Rectangle s = new Rectangle(16, stripeH, Color.web("#f5f5f5", 0.85));
            s.setX(WIDTH / 2 - 8);
            s.setY(i * step);
            stripes.add(s);
            roadLayer.getChildren().add(s);
        }
        final double loopHeight = count * step;

        menuLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                for (Rectangle s : stripes) {
                    s.setY(s.getY() + 6);
                    if (s.getY() > HEIGHT) {
                        s.setY(s.getY() - loopHeight);
                    }
                }
            }
        };
        menuLoop.start();

        // --- Title ---
        Label kicker = new Label("T O P - D O W N");
        kicker.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 26px; -fx-font-weight: bold;"
                + "-fx-text-fill: #9aa5ff;");

        Label title = new Label("RACING");
        title.setStyle("-fx-font-family: 'Segoe UI Black', 'Impact'; -fx-font-size: 120px;"
                + "-fx-font-style: italic; -fx-text-fill: white;");
        title.setEffect(new DropShadow(30, Color.web("#ff3b3b")));

        Label subtitle = new Label("Floor it. Beat the clock.");
        subtitle.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 18px; -fx-text-fill: #b8bcd6;");

        VBox titleBox = new VBox(0, kicker, title, subtitle);
        titleBox.setAlignment(Pos.CENTER);

        // --- Buttons ---
        Button startButton = createMenuButton("START RACE", "#ff3b3b", "#ff6161");
        startButton.setOnAction(e -> showGameScene());

        Button optionsButton = createMenuButton("OPTIONS", "#3a3f5c", "#505678");
        optionsButton.setOnAction(e -> System.out.println("Options clicked (TODO)"));

        Button quitButton = createMenuButton("QUIT", "#3a3f5c", "#505678");
        quitButton.setOnAction(e -> Platform.exit());

        // --- Card holding everything ---
        VBox card = new VBox(28, titleBox, startButton, optionsButton, quitButton);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(50, 70, 50, 70));
        card.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE);
        card.setStyle("-fx-background-color: rgba(10, 10, 25, 0.78);"
                + "-fx-background-radius: 28;"
                + "-fx-border-radius: 28;"
                + "-fx-border-color: rgba(255,255,255,0.12);"
                + "-fx-border-width: 1.5;");
        card.setEffect(new DropShadow(40, Color.rgb(0, 0, 0, 0.7)));

        Label version = new Label("v0.1  •  Press ESC in-game to return");
        version.setStyle("-fx-text-fill: rgba(255,255,255,0.4); -fx-font-size: 13px;");
        StackPane.setAlignment(version, Pos.BOTTOM_CENTER);
        StackPane.setMargin(version, new Insets(0, 0, 20, 0));

        root.getChildren().addAll(roadLayer, card, version);

        Scene scene = new Scene(root, WIDTH, HEIGHT);
        primaryStage.setScene(scene);
    }

    /** A pill-shaped button with hover + press animation. */
    private Button createMenuButton(String text, String baseColor, String hoverColor) {
        Button b = new Button(text);
        b.setPrefWidth(340);
        b.setPrefHeight(58);

        String common = "-fx-font-family: 'Segoe UI'; -fx-font-size: 20px; -fx-font-weight: bold;"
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

        b.setOnMouseEntered(e -> {
            b.setStyle(hover);
            shrink.stop();
            grow.playFromStart();
        });
        b.setOnMouseExited(e -> {
            b.setStyle(normal);
            grow.stop();
            shrink.playFromStart();
        });
        return b;
    }

    // GAME
  
    public void showGameScene() {
        stopLoops();

        Pane root = new Pane();
        root.setStyle("-fx-background-color: #335533;");

        // simple HUD
        Label hud = new Label("SPEED: 0 km/h   |   LAP 1/3");
        hud.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 22px; -fx-font-weight: bold;"
                + "-fx-text-fill: white; -fx-background-color: rgba(0,0,0,0.55);"
                + "-fx-background-radius: 14; -fx-padding: 10 20 10 20;");
        hud.setLayoutX(24);
        hud.setLayoutY(24);
        root.getChildren().add(hud);

        Scene gameScene = new Scene(root, WIDTH, HEIGHT);
        gameScene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                showMenuScene();
            }
        });
        primaryStage.setScene(gameScene);

        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                // game update + render goes here
            }
        };
        gameLoop.start();
    }

    private void stopLoops() {
        if (menuLoop != null) menuLoop.stop();
        if (gameLoop != null) gameLoop.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}