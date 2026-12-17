package Objects;

import Models.Vehicle;

// Base class for everything placed on the track (Obstacle, Boost, OilSpill...).
// The game loop treats all of them the same way:
//     if (obj.isTouching(car)) obj.applyEffect(car);
public abstract class TrackObject {

    private final double x, y;               // center position
    private final double width, height;
    private boolean active = true;           // false = removed from the track

    protected TrackObject(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    // Each subclass decides what happens to the vehicle
    public abstract void applyEffect(Vehicle v);

    // Called by the engine for every vehicle, every frame.
    // Default: apply the effect while the vehicle touches the object.
    public void interact(Vehicle v) {
        if (isTouching(v)) applyEffect(v);
    }

    public boolean isTouching(Vehicle v) {
        return active && getBounds().intersects(v.getBounds());
    }

    public Rect getBounds() {
        return Rect.centered(x, y, width, height);
    }

    protected void deactivate() { active = false; }

    // Put the object back (used when the race restarts)
    public void reset() { active = true; }

    public boolean isActive() { return active; }
    public double getX()      { return x; }
    public double getY()      { return y; }
    public double getWidth()  { return width; }
    public double getHeight() { return height; }
}