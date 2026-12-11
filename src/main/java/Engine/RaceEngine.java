import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import objects.TrackObject;

/**
 * Runs the race simulation.
 *
 * This class contains no JavaFX drawing code. It controls the countdown,
 * timer, movement, collisions, checkpoints, laps and winner.
 */
public class RaceEngine {

    public enum State {
        COUNTDOWN,
        RACING,
        FINISHED
    }

    private static final double COUNTDOWN_SECONDS = 3.0;
    private static final double WALL_SPEED_KEEP_FACTOR = 0.30;

    private final Track track = new Track();
    private final List<Player> players = new ArrayList<>();
    private final int requiredLaps;

    private State state = State.COUNTDOWN;
    private double countdownRemaining = COUNTDOWN_SECONDS;
    private double raceTime;

    private Player winner;

    public RaceEngine(RaceConfig config) {
        if (config == null) {
            throw new IllegalArgumentException(
                    "Race configuration cannot be null."
            );
        }

        if (config.laps() <= 0) {
            throw new IllegalArgumentException(
                    "The race must have at least one lap."
            );
        }

        requiredLaps = config.laps();

        addPlayer(
                "Player 1",
                config.player1().create(),
                0
        );

        addPlayer(
                "Player 2",
                config.player2().create(),
                1
        );
    }

    private void addPlayer(
            String name,
            Vehicle vehicle,
            int startingPosition
    ) {
        double[] start = track.startPosition(startingPosition);

        vehicle.placeAt(
                start[0],
                start[1],
                start[2]
        );

        players.add(new Player(name, vehicle));
    }

    public void update(double dt) {
        if (dt <= 0) {
            return;
        }

        /*
         * Prevent a long pause or breakpoint from creating one enormous
         * physics update.
         */
        dt = Math.min(dt, 0.05);

        switch (state) {
            case COUNTDOWN -> updateCountdown(dt);
            case RACING -> updateRace(dt);
            case FINISHED -> {
                // The race remains frozen while the winner popup is shown.
            }
        }
    }

    private void updateCountdown(double dt) {
        countdownRemaining -= dt;

        if (countdownRemaining <= 0) {
            countdownRemaining = 0;
            state = State.RACING;
        }
    }

    private void updateRace(double dt) {
        raceTime += dt;

        for (Player player : players) {
            updatePlayer(player, dt);

            if (state == State.FINISHED) {
                break;
            }
        }
    }

    private void updatePlayer(Player player, double dt) {
        Vehicle vehicle = player.getVehicle();

        boolean onRoad = track.isOnRoad(
                vehicle.getX(),
                vehicle.getY()
        );

        vehicle.update(
                dt,
                player.getInput(),
                onRoad
        );

        if (track.clampInside(vehicle)) {
            vehicle.hitWall(WALL_SPEED_KEEP_FACTOR);
        }

        applyTrackObjects(vehicle);
        checkRaceProgress(player);
    }

    /**
     * Demonstrates polymorphism.
     *
     * The loop does not need to know whether the object is an Obstacle,
     * Boost or OilSpill. It calls the overridden applyEffect method.
     */
    private void applyTrackObjects(Vehicle vehicle) {
        for (TrackObject object : track.getObjects()) {
            if (object.isTouching(vehicle)) {
                object.applyEffect(vehicle);
            }
        }
    }

    /**
     * A lap has two stages:
     *
     * 1. The player crosses checkpoints 1 through the final checkpoint.
     * 2. The player crosses checkpoint 0, the finish line.
     *
     * Crossing the finish line repeatedly without completing the other
     * checkpoints does not increase the lap count.
     */
    private void checkRaceProgress(Player player) {
        Vehicle vehicle = player.getVehicle();
        List<Checkpoint> checkpoints = track.getCheckpoints();

        if (checkpoints.size() < 2) {
            return;
        }

        int nextCheckpoint = vehicle.getNextCheckpoint();

        /*
         * The vehicle is still working through checkpoints 1, 2, 3...
         */
        if (nextCheckpoint >= 1
                && nextCheckpoint < checkpoints.size()) {

            Checkpoint requiredCheckpoint =
                    checkpoints.get(nextCheckpoint);

            if (requiredCheckpoint.isOn(vehicle)) {
                vehicle.advanceCheckpoint();
            }

            return;
        }

        /*
         * When nextCheckpoint equals checkpoints.size(), all ordinary
         * checkpoints have been crossed. Checkpoint 0 is now required.
         */
        boolean allCheckpointsPassed =
                nextCheckpoint >= checkpoints.size();

        Checkpoint finishLine = checkpoints.get(0);

        if (allCheckpointsPassed && finishLine.isOn(vehicle)) {
            vehicle.completeLap();
            checkForWinner(player);
        }
    }

    private void checkForWinner(Player player) {
        Vehicle vehicle = player.getVehicle();

        if (winner != null || vehicle.getLap() < requiredLaps) {
            return;
        }

        winner = player;
        player.setFinishTime(raceTime);
        state = State.FINISHED;
    }

    public String getCountdownText() {
        if (state != State.COUNTDOWN) {
            return "";
        }

        int displayedNumber =
                (int) Math.ceil(countdownRemaining);

        return displayedNumber > 0
                ? Integer.toString(displayedNumber)
                : "GO!";
    }

    public Track getTrack() {
        return track;
    }

    public List<Player> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    public State getState() {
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