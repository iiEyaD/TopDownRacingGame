package Objects;

import java.util.HashSet;
import java.util.Set;

import Models.Vehicle;

// Cone, rock or barrel. Slows the vehicle down, and the amount depends on the vehicle type
// (each Vehicle subclass decides in onCollision).
// Design choice: an obstacle STAYS on the track after it is hit. To avoid slowing a car
// every frame, each vehicle is hit only once per contact: it has to drive off the obstacle
// before it can be hit by it again.
public class Obstacle extends TrackObject {

    public enum Type {
        CONE(24), ROCK(32), BARREL(30);

        private final double size;
        Type(double size) { this.size = size; }
        public double getSize() { return size; }
    }

    private final Type type;
    private final Set<Vehicle> inContact = new HashSet<>();   // vehicles currently overlapping

    public Obstacle(double x, double y, Type type) {
        super(x, y, type.getSize(), type.getSize());
        this.type = type;
    }

    @Override
    public void interact(Vehicle v) {
        if (isTouching(v)) {
            if (inContact.add(v)) applyEffect(v);   // add() is true only on first frame of contact
        } else {
            inContact.remove(v);
        }
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.onCollision(this);   // the vehicle reacts in its own way
    }

    @Override
    public void reset() {
        super.reset();
        inContact.clear();
    }

    // The drawing code uses this to pick the look
    public Type getType() { return type; }
}
