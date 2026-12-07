package Models;

import Objects.Obstacle;

// Low speed, low acceleration, low handling. Obstacles barely slow it down.
public class Truck extends Vehicle {

    public Truck() {
        super("Truck", 240, 120, 0.35);
    }

    @Override
    public void onCollision(Obstacle obstacle) {
        scaleSpeed(0.9);     // only loses 10% speed
    }

    @Override
    public String getSpecialEffect() {
        return "Heavy: obstacles barely slow it down";
    }
}