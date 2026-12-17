package Engine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import Models.Checkpoint;
import Models.Player;
import Models.RaceConfig;
import Models.Track;
import Models.Vehicle;
import Objects.TrackObject;

public class RaceEngine {

    private static final double COUNTDOWN_SECONDS = 3.0;
    private static final double WALL_IMPACT_FACTOR = 0.55;
    private static final double WALL_BLEED_PER_SEC = 1.5;

    private final Track track = new Track();
    private final List<Player> players = new ArrayList<>();
    private final Map<Vehicle, double[]> lastPosition = new HashMap<>();
    private final Map<Vehicle, Boolean> touchingWall = new HashMap<>();
    private final int requiredLaps;

    private RaceState state = RaceState.COUNTDOWN;
    private double countdown = COUNTDOWN_SECONDS;
    private double raceTime;
    private Player winner;

    public RaceEngine(RaceConfig config) {
        this.requiredLaps = config.laps();
        addPlayer(config.player1Name(), config.player1().create(), 0);
        addPlayer(config.player2Name(), config.player2().create(), 1);
    }

    private void addPlayer(String name, Vehicle vehicle, int index) {
        double[] s = track.startPosition(index);
        vehicle.placeAt(s[0], s[1], s[2]);
        players.add(new Player(name, vehicle));
        lastPosition.put(vehicle, new double[] { vehicle.getX(), vehicle.getY() });
    }

    public void update(double dt) {
        switch (state) {
            case COUNTDOWN -> updateCountdown(dt);
            case RACING -> updateRacing(dt);
            case FINISHED -> { }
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
            double[] prev = lastPosition.get(v);

            boolean onRoad = track.isOnRoad(v.getX(), v.getY());
            v.update(dt, p.getInput(), onRoad);
            handleWalls(v, dt);
            applyTrackObjects(v);
            checkProgress(p, prev[0], prev[1]);

            prev[0] = v.getX();
            prev[1] = v.getY();
        }
    }

    // Full hit on first contact, then the speed bleeds off while the car scrapes the wall
    private void handleWalls(Vehicle v, double dt) {
        boolean hit = track.clampInside(v);
        boolean wasTouching = touchingWall.getOrDefault(v, false);
        if (hit) {
            v.hitWall(wasTouching ? Math.max(0, 1 - WALL_BLEED_PER_SEC * dt) : WALL_IMPACT_FACTOR);
        }
        touchingWall.put(v, hit);
    }

    // Polymorphism: no checks on the exact subclass (Obstacle / Boost / OilSpill).
    // Each object decides in interact() when its effect applies.
    private void applyTrackObjects(Vehicle v) {
        for (TrackObject o : track.getObjects()) {
            o.interact(v);
        }
    }

    // Gates 1..n-1 in order, then the finish line (gate 0). Only forward crossings count.
    private void checkProgress(Player p, double fromX, double fromY) {
        Vehicle v = p.getVehicle();
        List<Checkpoint> gates = track.getCheckpoints();
        int n = gates.size();
        int step = v.getNextCheckpoint();
        Checkpoint gate = gates.get((step + 1) % n);

        if (!gate.crossed(fromX, fromY, v.getX(), v.getY())) return;

        if (step < n - 1) {
            v.advanceCheckpoint();
            return;
        }

        v.completeLap();
        if (v.getLap() >= requiredLaps && winner == null) {
            winner = p;
            p.setFinishTime(raceTime);
            state = RaceState.FINISHED;
        }
    }

    public String getCountdownText() {
        if (state != RaceState.COUNTDOWN) return "";
        int n = (int) Math.ceil(countdown);
        return n <= 0 ? "GO!" : String.valueOf(n);
    }

    public Track getTrack()          { return track; }
    public List<Player> getPlayers() { return players; }
    public RaceState getState()      { return state; }
    public double getRaceTime()      { return raceTime; }
    public int getRequiredLaps()     { return requiredLaps; }
    public Player getWinner()        { return winner; }
}
