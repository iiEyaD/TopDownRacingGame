package UI;

import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.util.function.BiConsumer;

// Screen where both players type their names before the race.
public class NameScene {

    private static final int MAX_NAME_LENGTH = 12;

    private final Scene scene;

    public NameScene(double width, double height, String p1Default, String p2Default,
                     BiConsumer<String, String> onConfirm, Runnable onBack) {

        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #0f0c29, #1a1a2e, #16213e);");

        Label heading = new Label("WHO'S RACING?");
        heading.setStyle("-fx-font-family: 'Segoe UI Black', 'Impact'; -fx-font-size: 56px;"
                + "-fx-font-style: italic; -fx-text-fill: white;");
        heading.setEffect(new DropShadow(20, Color.web("#ff3b3b")));

        TextField p1Field = createNameField("Player 1", p1Default, "#4da3ff");
        TextField p2Field = createNameField("Player 2", p2Default, "#ff9f43");

        Label error = new Label("");
        error.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 16px; -fx-text-fill: #ff6b6b;");

        Button go = createButton("GO!", "#ff3b3b", "#ff6161");
        Button back = createButton("BACK", "#3a3f5c", "#505678");

        Runnable submit = () -> {
            String n1 = clean(p1Field.getText(), "Player 1");
            String n2 = clean(p2Field.getText(), "Player 2");
            if (n1.equalsIgnoreCase(n2)) {
                error.setText("Names must be different");
                return;
            }
            onConfirm.accept(n1, n2);
        };

        go.setOnAction(e -> submit.run());
        back.setOnAction(e -> onBack.run());
        p1Field.setOnAction(e -> p2Field.requestFocus()); // Enter moves to the next field
        p2Field.setOnAction(e -> submit.run());           // Enter on the last field starts

        VBox card = new VBox(22, heading,
                fieldBox("PLAYER 1", "#4da3ff", p1Field),
                fieldBox("PLAYER 2", "#ff9f43", p2Field),
                error, go, back);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(40, 70, 40, 70));
        card.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE);
        card.setStyle("-fx-background-color: rgba(10, 10, 25, 0.85);"
                + "-fx-background-radius: 28; -fx-border-radius: 28;"
                + "-fx-border-color: rgba(255,255,255,0.12); -fx-border-width: 1.5;");
        card.setEffect(new DropShadow(40, Color.rgb(0, 0, 0, 0.7)));

        root.getChildren().add(card);
        scene = new Scene(root, width, height);

        // ESC goes back to the menu (filter, so the text fields don't swallow it)
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE) onBack.run();
        });

        Platform.runLater(p1Field::requestFocus);
    }

    public Scene getScene() { return scene; }

    // Trim the name, use the fallback if empty
    private static String clean(String text, String fallback) {
        String t = text == null ? "" : text.trim();
        return t.isEmpty() ? fallback : t;
    }

    private VBox fieldBox(String label, String color, TextField field) {
        Label l = new Label(label);
        l.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 18px; -fx-font-weight: bold;"
                + "-fx-text-fill: " + color + ";");
        VBox box = new VBox(8, l, field);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private TextField createNameField(String prompt, String initial, String color) {
        TextField f = new TextField(initial);
        f.setPromptText(prompt);
        f.setPrefWidth(340);
        f.setPrefHeight(50);
        // Limit the name length
        f.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().length() <= MAX_NAME_LENGTH ? change : null));

        String base = "-fx-font-family: 'Segoe UI'; -fx-font-size: 20px; -fx-text-fill: white;"
                + "-fx-prompt-text-fill: #6c7096; -fx-control-inner-background: #23252e;"
                + "-fx-background-radius: 14; -fx-border-radius: 14; -fx-border-width: 2;";
        String idle = base + "-fx-border-color: #3a3f5c;";
        String focused = base + "-fx-border-color: " + color + ";";

        f.setStyle(idle);
        f.focusedProperty().addListener((obs, was, now) -> f.setStyle(now ? focused : idle));
        return f;
    }

    private Button createButton(String text, String baseColor, String hoverColor) {
        Button b = new Button(text);
        b.setPrefWidth(340);
        b.setPrefHeight(54);

        String common = "-fx-font-family: 'Segoe UI'; -fx-font-size: 19px; -fx-font-weight: bold;"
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

        b.setOnMouseEntered(e -> { b.setStyle(hover); shrink.stop(); grow.playFromStart(); });
        b.setOnMouseExited(e -> { b.setStyle(normal); grow.stop(); shrink.playFromStart(); });
        return b;
    }
}