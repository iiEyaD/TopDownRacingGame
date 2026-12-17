package Models;

import Objects.Obstacle;

// Low speed, low acceleration, low handling. Obstacles barely slow it down.
public class Truck extends Vehicle {

    public Truck() {
        super("Truck", 185, 90, 0.5);
    }

    @Override
    public void onCollision(Obstacle obstacle) {
        scaleSpeed(0.9);
    }

    @Override
    public String getSpecialEffect() {
        return "Heavy: obstacles barely slow it down";
    }
}
