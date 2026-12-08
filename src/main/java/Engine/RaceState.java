package Engine;

// The three phases of a race.
public enum RaceState {
    COUNTDOWN, // 3-2-1-GO, nobody can move
    RACING, // normal play
    FINISHED // someone won, show the popup
}
