package Engine;

import java.util.ArrayList;
import java.util.List;
import Models.Checkpoint;
import Models.Player;
import Models.RaceConfig;
import Models.Track;
import Models.Vehicle;
import Objects.TrackObject;

public class RaceEngine {
    private static final double COUNTDOWN_SECONDS = 3.0;
    private static final double WALL_SPEED_FACTOR = 0.3; // hitting a wall cuts speed to 30%
    private final Track track = new Track();
    private final List<Player> players = new ArrayList<>();
    private final int requiredLaps;
    private RaceState state = RaceState.COUNTDOWN;
    private double countdown = COUNTDOWN_SECONDS;
    private double raceTime;
    private Player winner;

    public RaceEngine(RaceConfig config) {
        this.requiredLaps = config.laps();
        addPlayer("Player 1", config.player1().create(), 0);
        addPlayer("Player 2", config.player2().create(), 1);
    }

    private void addPlayer(String name, Vehicle vehicle, int index) {
        double[] s = track.startPosition(index);
        vehicle.placeAt(s[0], s[1], s[2]);
        players.add(new Player(name, vehicle));
    }

    // ================= one simulation step =================
    public void update(double dt) {
        switch (state) {
            case COUNTDOWN -> updateCountdown(dt);
            case RACING -> updateRacing(dt);
            case FINISHED -> {
                /* nothing moves */ }
        }
    }

    private void updateCountdown(double dt) {
        countdown -= dt;
        if (countdown <= 0) {
            countdown = 0;
            state = RaceState.RACING;
        }
    }

    private void updateRacing(double dt) {
        raceTime += dt;
        for (Player p : players) {
            Vehicle v = p.getVehicle();
            boolean onRoad = track.isOnRoad(v.getX(), v.getY());
            v.update(dt, p.getInput(), onRoad);
            if (track.clampInside(v)) {
                v.hitWall(WALL_SPEED_FACTOR);
            }
            applyTrackObjects(v);
            checkProgress(p);
        }
    }

    // Polymorphism: the loop calls applyEffect on whatever the car touches,
    // without checking the exact subclass (Obstacle / Boost / OilSpill).
    private void applyTrackObjects(Vehicle v) {
        for (TrackObject o : track.getObjects()) {
            if (o.isTouching(v)) {
                o.applyEffect(v);
            }
        }
    }

    // In-order checkpoints: a lap counts only after all are crossed in sequence
    // and the vehicle crosses the finish line (checkpoint 0) again.
    private void checkProgress(Player p) {
        Vehicle v = p.getVehicle();
        List<Checkpoint> cps = track.getCheckpoints();
        int next = v.getNextCheckpoint();
        if (next < cps.size() && cps.get(next).isOn(v)) {
            if (next == cps.size() - 1) {
                // crossed the last gate: finished a lap, reset to checkpoint 0
                v.completeLap();
                if (v.getLap() >= requiredLaps && winner == null) {
                    winner = p;
                    p.setFinishTime(raceTime);
                    state = RaceState.FINISHED;
                }
            } else {
                v.advanceCheckpoint();
            }
        }
    }

    // ================= info for the UI =================
    public String getCountdownText() {
        if (state != RaceState.COUNTDOWN)
            return "";
        int n = (int) Math.ceil(countdown);
        return n <= 0 ? "GO!" : String.valueOf(n);
    }

    public Track getTrack() {
        return track;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public RaceState getState() {
        return state;
    }

    public double getRaceTime() {
        return raceTime;
    }

    public int getRequiredLaps() {
        return requiredLaps;
    }

    public Player getWinner() {
        return winner;
    }

}
