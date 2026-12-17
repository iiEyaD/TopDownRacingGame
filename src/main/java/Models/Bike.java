package Models;

import Objects.Obstacle;

// Medium speed, medium acceleration, high handling. Obstacles cost a lot of speed.
public class Bike extends Vehicle {

    public Bike() {
        super("Bike", 220, 130, 0.95);
    }

    @Override
    public void onCollision(Obstacle obstacle) {
        scaleSpeed(0.5);
    }

    @Override
    public String getSpecialEffect() {
        return "Agile: great handling, but obstacles cost speed";
    }
}
