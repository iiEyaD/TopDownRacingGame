package Objects;

import Models.Vehicle;

// Speed pad. Driving over it gives a temporary speed boost (handled inside Vehicle).
// It stays on the track (does not deactivate), so a player can use it every lap.
public class Boost extends TrackObject {
    public static final double SIZE = 40;
    private static final double BOOST_SECONDS = 2.0;

    public Boost(double x, double y) {
        super(x, y, SIZE, SIZE);
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.applyBoost(BOOST_SECONDS);
    }
}
