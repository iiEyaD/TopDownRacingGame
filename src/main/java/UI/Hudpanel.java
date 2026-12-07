package UI;
import java.util.Locale;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import racing.model.Player;
import racing.model.Vehicle;
public class Hudpanel extends VBox {
    public class HudPanel extends VBox {
    private final Label header = new Label();
    private final Label lapLabel = new Label();
    private final Label speedLabel = new Label();
    private final ProgressBar speedBar = new ProgressBar(0);
    private final Label statusLabel = new Label();

    public HudPanel(Player player, Color accent) {
        super(6);
        setPadding(new Insets(10));
        setPrefWidth(220);
        setStyle("-fx-background-color: rgba(0,0,0,0.55); -fx-background-radius: 10;");

        header.setText(player.getName() + " - " + player.getVehicle().getName());
        header.setTextFill(accent);
        header.setFont(Font.font("System", FontWeight.BOLD, 18));

        for (Label l : new Label[] {lapLabel, speedLabel, statusLabel}) {
            l.setTextFill(Color.WHITE);
            l.setFont(Font.font(16));
        }
        statusLabel.setTextFill(Color.GOLD);
        speedBar.setPrefWidth(200);

        getChildren().addAll(header, lapLabel, speedLabel, speedBar, statusLabel);
    }

    public void update(Player player, int totalLaps) {
        Vehicle v = player.getVehicle();
        int shownLap = Math.min(v.getLap() + 1, totalLaps);
        lapLabel.setText("Lap " + shownLap + "/" + totalLaps);
        speedLabel.setText("Speed: " + (int) Math.abs(v.getSpeed() * 0.5) + " km/h");
        speedBar.setProgress(Math.min(1.0, Math.abs(v.getSpeed()) / (v.getMaxSpeed() * 1.5)));

        if (v.isOutOfControl()) statusLabel.setText("SKIDDING!");
        else if (v.isBoosted()) statusLabel.setText("BOOST!");
        else statusLabel.setText(" ");
    }

    /** mm:ss.xx */
    public static String formatTime(double seconds) {
        int minutes = (int) (seconds / 60);
        double rest = seconds - minutes * 60;
        return String.format(Locale.ROOT, "%02d:%05.2f", minutes, rest);
    }
}


}
