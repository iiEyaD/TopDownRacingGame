package Models;

import Objects.Rect;


public class Checkpoint {

    private final double x, y, width, height;

    public Checkpoint(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public Rect getBounds() { return Rect.centered(x, y, width, height); }

    public boolean isOn(Vehicle v) { return getBounds().intersects(v.getBounds()); }

    public double getX()      { return x; }
    public double getY()      { return y; }
    public double getWidth()  { return width; }
    public double getHeight() { return height; }
}
