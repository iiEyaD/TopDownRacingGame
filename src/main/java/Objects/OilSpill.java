package Objects;

import Models.Vehicle;

// Bonus track object. Driving over it makes the vehicle lose steering control
// for a short time, so it keeps sliding in its current direction.
public class OilSpill extends TrackObject {
    public static final double SIZE = 54;
    private static final double SKID_SECONDS = 1.0;

    public OilSpill(double x, double y) {
        super(x, y, SIZE, SIZE);
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.startSkid(SKID_SECONDS);
    }
}