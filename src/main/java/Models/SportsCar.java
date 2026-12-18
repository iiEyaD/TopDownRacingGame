package Models;

import Objects.Obstacle;

// High speed, high acceleration, medium handling. Obstacles slow it down noticeably.
public class SportsCar extends Vehicle {

    public SportsCar() {
        super("Sports Car", 250, 170, 0.7);
    }

    @Override
    public void onCollision(Obstacle obstacle) {
        scaleSpeed(0.55);   // slows the car; steering stays under the player's control
    }

    @Override
    public String getSpecialEffect() {
        return "Fast, but obstacles cost a lot of speed";
    }
}