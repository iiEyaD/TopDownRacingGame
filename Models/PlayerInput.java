package Models;

// Which controls one player is pressing right now.
// The input handler fills it in, and Vehicle.update(...) reads it.
public class PlayerInput {

    private boolean accelerate;
    private boolean brake;
    private boolean left;
    private boolean right;

    public PlayerInput() {
    }

    public PlayerInput(boolean accelerate, boolean brake, boolean left, boolean right) {
        this.accelerate = accelerate;
        this.brake = brake;
        this.left = left;
        this.right = right;
    }

    public boolean isAccelerate() { return accelerate; }
    public boolean isBrake()      { return brake; }
    public boolean isLeft()       { return left; }
    public boolean isRight()      { return right; }

    public void setAccelerate(boolean value) { accelerate = value; }
    public void setBrake(boolean value)      { brake = value; }
    public void setLeft(boolean value)       { left = value; }
    public void setRight(boolean value)      { right = value; }

    // Release all controls
    public void clear() {
        accelerate = false;
        brake = false;
        left = false;
        right = false;
    }
}