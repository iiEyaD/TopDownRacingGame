package Models;


public class RaceConfig {

    private final VehicleType player1;
    private final VehicleType player2;
    private final int laps;
    private final String player1Name;
    private final String player2Name;

    public RaceConfig(VehicleType player1, VehicleType player2, int laps,
            String player1Name, String player2Name) {
        this.player1 = player1;
        this.player2 = player2;
        this.laps = laps;
        this.player1Name = nameOrDefault(player1Name, "Player 1");
        this.player2Name = nameOrDefault(player2Name, "Player 2");
    }

    // Blank or whitespace-only names fall back to the default.
    private static String nameOrDefault(String name, String fallback) {
        return (name == null || name.isBlank()) ? fallback : name.trim();
    }

    public VehicleType player1() { return player1; }
    public VehicleType player2() { return player2; }
    public int laps()            { return laps; }
    public String player1Name()  { return player1Name; }
    public String player2Name()  { return player2Name; }
}
