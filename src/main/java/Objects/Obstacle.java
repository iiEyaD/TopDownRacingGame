package Objects;

import Models.Vehicle;

// Cone, rock or barrel. Slows the vehicle down, and the amount depends on the vehicle type
// (each Vehicle subclass decides in onCollision).
// Design choice: an obstacle DISAPPEARS after it is hit, so it can't slow a car every frame.
public class Obstacle extends TrackObject {

    public enum Type {
        CONE(24), ROCK(32), BARREL(30);

        private final double size;
        Type(double size) { this.size = size; }
        public double getSize() { return size; }
    }

    private final Type type;

    public Obstacle(double x, double y, Type type) {
        super(x, y, type.getSize(), type.getSize());
        this.type = type;
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.onCollision(this);   // the vehicle reacts in its own way
        deactivate();          // obstacle is gone after one hit
    }

    // The drawing code uses this to pick the look
    public Type getType() { return type; }
}