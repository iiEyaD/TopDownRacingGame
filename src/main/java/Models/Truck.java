package Models;

import Objects.Obstacle;

// Low speed, low acceleration, low handling. Obstacles slow it less than other vehicles.
public class Truck extends Vehicle {

    public Truck() {
        super("Truck", 185, 90, 0.5);
    }

    @Override
    public void onCollision(Obstacle obstacle) {
        scaleSpeed(0.65);
    }

    @Override
    public String getSpecialEffect() {
        return "Heavy: obstacles slow it less than other vehicles";
    }
}