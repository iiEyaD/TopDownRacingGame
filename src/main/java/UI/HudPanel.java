package UI;

import java.util.Locale;

import Models.Player;
import Models.Vehicle;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class HudPanel extends VBox {

    private final Label header = new Label();
    private final Label lapLabel = new Label();
    private final Label speedLabel = new Label();
    private final ProgressBar speedBar = new ProgressBar(0);
    private final Label statusLabel = new Label();
    private final Label boostLabel = new Label(" ");
    private final ProgressBar boostBar = new ProgressBar(0);

    public HudPanel(Player player, Color accent) {
        super(6);
        setPadding(new Insets(10));
        setPrefWidth(220);
        setStyle("-fx-background-color: rgba(0,0,0,0.55); -fx-background-radius: 10;");

        header.setText(player.getName() + " - " + player.getVehicle().getName());
        header.setTextFill(accent);
        header.setFont(Font.font("System", FontWeight.BOLD, 18));

        for (Label l : new Label[] { lapLabel, speedLabel, statusLabel }) {
            l.setTextFill(Color.WHITE);
            l.setFont(Font.font(16));
        }
        statusLabel.setTextFill(Color.GOLD);
        speedBar.setPrefWidth(200);

        boostLabel.setTextFill(Color.ORANGE);
        boostLabel.setFont(Font.font(14));
        boostBar.setPrefWidth(200);
        boostBar.setStyle("-fx-accent: orange;");
        boostLabel.setVisible(false);
        boostBar.setVisible(false);   // stays in the layout, so the panel does not jump

        getChildren().addAll(header, lapLabel, speedLabel, speedBar, statusLabel, boostLabel, boostBar);
    }

    public void update(Player player, int totalLaps) {
        Vehicle v = player.getVehicle();
        int shownLap = Math.min(v.getLap() + 1, totalLaps);
        lapLabel.setText("Lap " + shownLap + "/" + totalLaps);
        speedLabel.setText("Speed: " + (int) Math.abs(v.getSpeed() * 0.5) + " km/h");
        speedBar.setProgress(Math.min(1.0, Math.abs(v.getSpeed()) / (v.getTopSpeed() * 1.5)));

        if (v.isOutOfControl()) statusLabel.setText("SKIDDING!");
        else if (v.isBoosted()) statusLabel.setText("BOOST!");
        else statusLabel.setText(" ");

        // Boost bar: full when the boost starts, empties as it runs out
        boolean boosted = v.isBoosted();
        boostLabel.setVisible(boosted);
        boostBar.setVisible(boosted);
        if (boosted) {
            boostLabel.setText(String.format(Locale.ROOT, "Boost: %.1fs", v.getBoostTimeLeft()));
            boostBar.setProgress(v.getBoostFraction());
        }
    }

    // mm:ss.xx
    public static String formatTime(double seconds) {
        int minutes = (int) (seconds / 60);
        double rest = seconds - minutes * 60;
        return String.format(Locale.ROOT, "%02d:%05.2f", minutes, rest);
    }
}