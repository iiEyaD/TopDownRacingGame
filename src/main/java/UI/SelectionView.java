package UI;

import java.util.Arrays;
import java.util.function.Consumer;

import Models.RaceConfig;
import Models.Track;
import Models.Vehicle;
import Models.VehicleType;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

/** Premium garage-style vehicle and race configuration screen. */
public class SelectionView {
    private static final Color PLAYER_ONE = Color.web("#ff4968");
    private static final Color PLAYER_TWO = Color.web("#40a5ff");

    private final Consumer<RaceConfig> onStart;
    private Timeline ambientMotion;

    public SelectionView(Consumer<RaceConfig> onStart) {
        this.onStart = onStart;
    }

    public Scene createScene() {
        StackPane screen = new StackPane();
        screen.setPrefSize(Track.WIDTH, Track.HEIGHT);
        screen.getChildren().add(createBackdrop());

        Label kicker = new Label("RACE DIVISION  /  DRIVER CONFIGURATION");
        kicker.setTextFill(Color.web("#87a8c7"));
        kicker.setFont(Font.font("System", FontWeight.BOLD, 11));
        kicker.setStyle("-fx-letter-spacing: 2px;");

        Label title = new Label("CHOOSE YOUR MACHINE");
        title.setTextFill(Color.WHITE);
        title.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 34));

        Label subtitle = new Label("Two drivers. Two builds. One starting grid.");
        subtitle.setTextFill(Color.web("#a9b9c9"));
        subtitle.setFont(Font.font("System", 14));

        VBox heading = new VBox(5, kicker, title, subtitle);
        heading.setAlignment(Pos.CENTER_LEFT);

        PlayerCard playerOne = new PlayerCard("01", "PLAYER 1", "W  /  A  /  S  /  D",
                PLAYER_ONE, VehicleType.SPORTS_CAR);
        PlayerCard playerTwo = new PlayerCard("02", "PLAYER 2", "ARROW KEYS",
                PLAYER_TWO, VehicleType.BIKE);
        HBox garages = new HBox(18, playerOne, playerTwo);
        garages.setAlignment(Pos.CENTER);

        Label lapsTitle = new Label("RACE DISTANCE");
        lapsTitle.setTextFill(Color.web("#94a9bc"));
        lapsTitle.setFont(Font.font("System", FontWeight.BOLD, 10));
        lapsTitle.setStyle("-fx-letter-spacing: 1px;");

        ComboBox<Integer> laps = new ComboBox<>();
        laps.getItems().setAll(1, 3, 5);
        laps.setValue(3);
        laps.setPrefWidth(100);
        laps.setPrefHeight(42);
        laps.setStyle("-fx-background-color: #172738; -fx-border-color: #38516a;"
                + "-fx-border-radius: 8; -fx-background-radius: 8; -fx-text-fill: white;");
        laps.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toString());
                setTextFill(Color.WHITE);
                setStyle("-fx-background-color: transparent; -fx-text-fill: white;");
            }
        });
        laps.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toString());
                setTextFill(Color.WHITE);
                setStyle("-fx-background-color: #172738; -fx-text-fill: white;");
            }
        });

        VBox lapPicker = new VBox(5, lapsTitle, laps);
        lapPicker.setAlignment(Pos.CENTER_LEFT);

        Button start = new Button("START RACE   ›");
        start.setMinWidth(220);
        start.setPrefHeight(52);
        start.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 15));
        start.setTextFill(Color.web("#07130f"));
        start.setStyle("-fx-background-color: linear-gradient(to right, #48e19a, #a5ff70);"
                + "-fx-background-radius: 10; -fx-padding: 0 24 0 24; -fx-cursor: hand;");
        start.setEffect(new DropShadow(22, Color.rgb(55, 233, 151, 0.28)));
        start.setOnMouseEntered(e -> start.setScaleX(1.035));
        start.setOnMouseExited(e -> start.setScaleX(1.0));
        start.setOnMousePressed(e -> start.setScaleY(0.97));
        start.setOnMouseReleased(e -> start.setScaleY(1.0));
        start.setOnAction(e -> onStart.accept(new RaceConfig(
                playerOne.getSelectedType(), playerTwo.getSelectedType(), laps.getValue(),
                playerOne.getPlayerName(), playerTwo.getPlayerName())));

        HBox footer = new HBox(24, lapPicker, start);
        footer.setAlignment(Pos.CENTER);

        VBox content = new VBox(18, heading, garages, footer);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(26, 32, 26, 32));
        content.setMaxWidth(1000);
        content.setMaxHeight(700);
        screen.getChildren().add(content);

        Scene scene = new Scene(screen, Track.WIDTH, Track.HEIGHT);
        attachAmbientMotion(scene);
        return scene;
    }

    private Pane createBackdrop() {
        Pane backdrop = new Pane();
        backdrop.setPrefSize(Track.WIDTH, Track.HEIGHT);
        backdrop.setMouseTransparent(true);

        Rectangle base = new Rectangle(Track.WIDTH, Track.HEIGHT);
        base.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#081421")),
                new Stop(0.55, Color.web("#101f30")),
                new Stop(1, Color.web("#172b3d"))));

        Rectangle circuit = new Rectangle(70, 95, Track.WIDTH - 140, Track.HEIGHT - 190);
        circuit.setArcWidth(120);
        circuit.setArcHeight(120);
        circuit.setFill(Color.TRANSPARENT);
        circuit.setStroke(Color.rgb(126, 164, 196, 0.09));
        circuit.setStrokeWidth(20);
        circuit.getStrokeDashArray().setAll(24.0, 18.0);

        Rectangle innerCircuit = new Rectangle(95, 120, Track.WIDTH - 190, Track.HEIGHT - 240);
        innerCircuit.setArcWidth(100);
        innerCircuit.setArcHeight(100);
        innerCircuit.setFill(Color.TRANSPARENT);
        innerCircuit.setStroke(Color.rgb(126, 164, 196, 0.055));
        innerCircuit.setStrokeWidth(1.2);
        innerCircuit.getStrokeDashArray().setAll(5.0, 12.0);

        Circle glowTwo = new Circle(4, Color.web("#ff4968"));
        glowTwo.setLayoutX(105);
        glowTwo.setLayoutY(Track.HEIGHT - 120);
        glowTwo.setEffect(new DropShadow(18, Color.web("#ff4968")));

        backdrop.getChildren().addAll(base, circuit, innerCircuit, glowTwo);
        return backdrop;
    }

    private void attachAmbientMotion(Scene scene) {
        if (ambientMotion != null)
            ambientMotion.stop();
        Rectangle circuit = (Rectangle) ((Pane) ((StackPane) scene.getRoot())
                .getChildren().get(0)).getChildren().get(1);
        ambientMotion = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(circuit.strokeDashOffsetProperty(), 0)),
                new KeyFrame(Duration.seconds(24), new KeyValue(circuit.strokeDashOffsetProperty(), -120)));
        ambientMotion.setCycleCount(Animation.INDEFINITE);
        scene.windowProperty().addListener((obs, oldWindow, window) -> {
            if (window != null) {
                window.showingProperty().addListener((o, wasShowing, isShowing) -> {
                    if (isShowing)
                        ambientMotion.play();
                    else
                        ambientMotion.stop();
                });
                if (window.isShowing())
                    ambientMotion.play();
            }
        });
    }

    private static final class PlayerCard extends VBox {
        private static final VehicleType[] TYPES = VehicleType.values();
        private static final double MAX_SPEED = Arrays.stream(TYPES)
                .map(VehicleType::create).mapToDouble(Vehicle::getTopSpeed).max().orElse(1);
        private static final double MAX_ACCELERATION = Arrays.stream(TYPES)
                .map(VehicleType::create).mapToDouble(Vehicle::getAcceleration).max().orElse(1);

        private static final int MAX_NAME_LENGTH = 14;

        private final Color accent;
        private final TextField nameField = new TextField();
        private final Label vehicleName = new Label();
        private final Label special = new Label();
        private final StatMeter speedStat;
        private final StatMeter accelerationStat;
        private final StatMeter handlingStat;
        private final StackPane artworkSlot = new StackPane();
        private final Button previous;
        private final Button next;
        private int typeIndex;
        private ParallelTransition transition;

        PlayerCard(String number, String playerName, String controls, Color accent,
                VehicleType initialType) {
            super(11);
            this.accent = accent;
            this.typeIndex = indexOf(initialType);
            speedStat = new StatMeter("TOP SPEED", accent);
            accelerationStat = new StatMeter("ACCELERATION", accent);
            handlingStat = new StatMeter("HANDLING", accent);
            setAlignment(Pos.TOP_CENTER);
            setPadding(new Insets(17, 20, 16, 20));
            setPrefWidth(452);
            setMinWidth(0);
            setPrefHeight(430);
            setStyle("-fx-background-color: linear-gradient(to bottom right, #1a2938, #111d2a);"
                    + "-fx-background-radius: 18; -fx-border-color: " + colorHex(accent)
                    + "55; -fx-border-width: 1.2; -fx-border-radius: 18;");
            setEffect(new DropShadow(22, Color.rgb(0, 0, 0, 0.28)));

            Label index = new Label("DRIVER " + number);
            index.setFont(Font.font("System", FontWeight.BOLD, 10));
            index.setTextFill(Color.web("#8ea5b9"));
            // Editable name; left empty, the prompt text (e.g. "Player 1") is used.
            nameField.setPromptText(playerName);
            nameField.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 20));
            nameField.setPrefWidth(190);
            nameField.setStyle("-fx-background-color: transparent; -fx-text-fill: " + colorHex(accent)
                    + "; -fx-prompt-text-fill: " + colorHex(accent) + "88;"
                    + "-fx-highlight-fill: " + colorHex(accent) + "55; -fx-padding: 0 0 2 0;"
                    + "-fx-border-color: transparent transparent " + colorHex(accent)
                    + "66 transparent; -fx-border-width: 0 0 1.5 0;");
            nameField.textProperty().addListener((obs, old, text) -> {
                if (text.length() > MAX_NAME_LENGTH) nameField.setText(old);
            });
            VBox identity = new VBox(3, index, nameField);

            Label controlBadge = new Label(controls);
            controlBadge.setFont(Font.font("System", FontWeight.BOLD, 10));
            controlBadge.setTextFill(Color.web("#d5e0ea"));
            controlBadge.setPadding(new Insets(7, 10, 7, 10));
            controlBadge.setStyle("-fx-background-color: rgba(255,255,255,0.07);"
                    + "-fx-background-radius: 999;");
            HBox cardHeader = new HBox(identity, spacer(), controlBadge);
            cardHeader.setAlignment(Pos.CENTER_LEFT);

            vehicleName.setFont(Font.font("System", FontWeight.BOLD, 17));
            vehicleName.setTextFill(Color.WHITE);

            previous = arrowButton("‹", "Previous vehicle");
            next = arrowButton("›", "Next vehicle");
            previous.setOnAction(e -> changeVehicle(-1));
            next.setOnAction(e -> changeVehicle(1));

            artworkSlot.setMinHeight(150);
            artworkSlot.setPrefHeight(150);
            artworkSlot.setMaxHeight(150);
            artworkSlot.setMinWidth(250);
            artworkSlot.getChildren().setAll(VehicleArtwork.create(TYPES[typeIndex], accent));
            HBox carousel = new HBox(8, previous, artworkSlot, next);
            carousel.setAlignment(Pos.CENTER);

            VBox stats = new VBox(8, speedStat, accelerationStat, handlingStat);
            VBox.setVgrow(stats, javafx.scene.layout.Priority.NEVER);

            special.setWrapText(true);
            special.setMinHeight(34);
            special.setMaxWidth(Double.MAX_VALUE);
            special.setFont(Font.font("System", 11));
            special.setTextFill(Color.web("#bdcbd8"));
            special.setPadding(new Insets(8, 10, 8, 10));
            special.setStyle("-fx-background-color: rgba(255,255,255,0.045);"
                    + "-fx-background-radius: 7; -fx-border-color: rgba(255,255,255,0.06);"
                    + "-fx-border-radius: 7;");

            getChildren().addAll(cardHeader, vehicleName, carousel, stats, special);
            showType(TYPES[typeIndex]);
        }

        VehicleType getSelectedType() {
            return TYPES[typeIndex];
        }

        /** Typed name, or "" if left empty (RaceConfig then applies the default). */
        String getPlayerName() {
            return nameField.getText();
        }

        private void changeVehicle(int direction) {
            if (transition != null && transition.getStatus() == Animation.Status.RUNNING)
                return;

            GroupHolder oldArtwork = new GroupHolder((javafx.scene.Group) artworkSlot.getChildren().get(0));
            typeIndex = (typeIndex + direction + TYPES.length) % TYPES.length;
            javafx.scene.Group incoming = VehicleArtwork.create(TYPES[typeIndex], accent);

            incoming.setOpacity(0);
            incoming.setTranslateX(direction * 64);
            artworkSlot.getChildren().add(incoming);
            showType(TYPES[typeIndex]);

            Duration duration = Duration.millis(280);
            previous.setDisable(true);
            next.setDisable(true);
            TranslateTransition moveOut = new TranslateTransition(duration, oldArtwork.node);
            moveOut.setToX(-direction * 64);
            FadeTransition fadeOut = new FadeTransition(duration, oldArtwork.node);
            fadeOut.setToValue(0);
            TranslateTransition moveIn = new TranslateTransition(duration, incoming);
            moveIn.setToX(0);
            FadeTransition fadeIn = new FadeTransition(duration, incoming);
            fadeIn.setToValue(1);
            transition = new ParallelTransition(moveOut, fadeOut, moveIn, fadeIn);
            transition.setOnFinished(e -> {
                artworkSlot.getChildren().setAll(incoming);
                incoming.setTranslateX(0);
                transition = null;
                previous.setDisable(false);
                next.setDisable(false);
            });
            transition.play();
        }

        private void showType(VehicleType type) {
            Vehicle vehicle = type.create();
            vehicleName.setText(type.toString());
            speedStat.update(vehicle.getTopSpeed() / (MAX_SPEED * 1.15),
                    String.format(java.util.Locale.ROOT, "%.0f", vehicle.getTopSpeed()));
            accelerationStat.update(vehicle.getAcceleration() / (MAX_ACCELERATION * 1.15),
                    String.format(java.util.Locale.ROOT, "%.0f", vehicle.getAcceleration()));
            handlingStat.update(vehicle.getHandling(),
                    String.format(java.util.Locale.ROOT, "%.0f%%", vehicle.getHandling() * 100));
            special.setText("SPECIAL  /  " + vehicle.getSpecialEffect());
        }

        private Button arrowButton(String symbol, String accessibleText) {
            Button button = new Button(symbol);
            button.setAccessibleText(accessibleText);
            button.setFont(Font.font("System", FontWeight.LIGHT, 34));
            button.setTextFill(Color.web("#eaf2f8"));
            button.setMinSize(38, 54);
            button.setPrefSize(38, 54);
            button.setStyle("-fx-background-color: rgba(255,255,255,0.055);"
                    + "-fx-background-radius: 10; -fx-border-color: rgba(255,255,255,0.08);"
                    + "-fx-border-radius: 10; -fx-cursor: hand; -fx-padding: 0;");
            button.setOnMouseEntered(e -> button.setStyle("-fx-background-color: "
                    + colorHex(accent) + "33; -fx-background-radius: 10; -fx-border-color: "
                    + colorHex(accent) + "; -fx-border-radius: 10; -fx-cursor: hand; -fx-padding: 0;"));
            button.setOnMouseExited(e -> button.setStyle("-fx-background-color: rgba(255,255,255,0.055);"
                    + "-fx-background-radius: 10; -fx-border-color: rgba(255,255,255,0.08);"
                    + "-fx-border-radius: 10; -fx-cursor: hand; -fx-padding: 0;"));
            return button;
        }

        private int indexOf(VehicleType type) {
            for (int i = 0; i < TYPES.length; i++)
                if (TYPES[i] == type)
                    return i;
            return 0;
        }

        private static double clamp(double value) {
            return Math.max(0, Math.min(1, value));
        }

        private static Region spacer() {
            Region region = new Region();
            HBox.setHgrow(region, javafx.scene.layout.Priority.ALWAYS);
            return region;
        }

        private static String colorHex(Color color) {
            return String.format("#%02x%02x%02x",
                    (int) (color.getRed() * 255), (int) (color.getGreen() * 255),
                    (int) (color.getBlue() * 255));
        }

        private static final class GroupHolder {
            final javafx.scene.Group node;

            GroupHolder(javafx.scene.Group node) {
                this.node = node;
            }
        }

        /** Compact two-line metric with a custom accent-filled track and live value. */
        private static final class StatMeter extends VBox {
            private final DoubleProperty progress = new SimpleDoubleProperty();
            private final Label value = new Label();

            StatMeter(String title, Color accent) {
                super(5);
                Label name = new Label(title);
                name.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10));
                name.setTextFill(Color.web("#c3d2df"));
                name.setStyle("-fx-letter-spacing: 1px;");

                value.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
                value.setTextFill(Color.web("#f4f8fc"));
                HBox header = new HBox(name, spacer(), value);
                header.setAlignment(Pos.CENTER_LEFT);

                Pane track = new Pane();
                track.setMinHeight(8);
                track.setPrefHeight(8);
                track.setMaxHeight(8);
                track.setMaxWidth(Double.MAX_VALUE);
                track.setStyle("-fx-background-color: rgba(3, 9, 16, 0.82);"
                        + "-fx-background-radius: 99; -fx-border-color: rgba(255,255,255,0.10);"
                        + "-fx-border-radius: 99;");

                Rectangle fill = new Rectangle(0, 2, 0, 4);
                fill.setArcWidth(4);
                fill.setArcHeight(4);
                fill.widthProperty().bind(track.widthProperty().multiply(progress));
                fill.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                        new Stop(0, accent.darker()), new Stop(1, accent.brighter())));
                fill.setEffect(new DropShadow(7, accent.deriveColor(0, 1, 1, 0.55)));
                track.getChildren().add(fill);
                getChildren().addAll(header, track);
            }

            void update(double fraction, String displayValue) {
                progress.set(clamp(fraction));
                value.setText(displayValue);
            }
        }
    }
}
