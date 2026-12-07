package Models;

import Objects.Obstacle;

// High speed, high acceleration, medium handling. Loses control on obstacles.
public class SportsCar extends Vehicle {

    public SportsCar() {
        super("Sports Car", 420, 260, 0.6);
    }

    @Override
    public void onCollision(Obstacle obstacle) {
        scaleSpeed(0.7);     // loses 30% speed
        loseControl(1.0);    // and can't steer for 1 second
    }

    @Override
    public String getSpecialEffect() {
        return "Fast, but slides out of control on obstacles";
    }
}