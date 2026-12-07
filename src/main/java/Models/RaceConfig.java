package Models;


public class RaceConfig {

    private final VehicleType player1;
    private final VehicleType player2;
    private final int laps;

    public RaceConfig(VehicleType player1, VehicleType player2, int laps) {
        this.player1 = player1;
        this.player2 = player2;
        this.laps = laps;
    }

    public VehicleType player1() { return player1; }
    public VehicleType player2() { return player2; }
    public int laps()            { return laps; }
}
