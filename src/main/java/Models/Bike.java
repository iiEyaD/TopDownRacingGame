package Models;

import Objects.Obstacle;

// Medium speed, medium acceleration, high handling. Obstacles cost a lot of speed.
public class Bike extends Vehicle {

    public Bike() {
        super("Bike", 330, 200, 0.85);
    }

    @Override
    public void onCollision(Obstacle obstacle) {
        scaleSpeed(0.4);     // loses 60% speed
    }

    @Override
    public String getSpecialEffect() {
        return "Agile: great handling, but obstacles cost speed";
    }
}