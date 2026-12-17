package Models;

import Objects.Obstacle;

// High speed, high acceleration, medium handling. Loses control on obstacles.
public class SportsCar extends Vehicle {

    public SportsCar() {
        super("Sports Car", 250, 170, 0.7);
    }

    @Override
    public void onCollision(Obstacle obstacle) {
        scaleSpeed(0.7);
        loseControl(0.5);
    }

    @Override
    public String getSpecialEffect() {
        return "Fast, but slides out of control on obstacles";
    }
}
