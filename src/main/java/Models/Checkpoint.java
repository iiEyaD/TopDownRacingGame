package Models;

// A gate across the road. Only a forward crossing counts.
public class Checkpoint {

    private final double x, y;
    private final double tx, ty;
    private final double halfLength;

    public Checkpoint(double x, double y, double tx, double ty, double halfLength) {
        this.x = x;
        this.y = y;
        this.tx = tx;
        this.ty = ty;
        this.halfLength = halfLength;
    }

    public boolean crossed(double fromX, double fromY, double toX, double toY) {
        double before = (fromX - x) * tx + (fromY - y) * ty;
        double after = (toX - x) * tx + (toY - y) * ty;
        if (before >= 0 || after < 0) return false;

        double t = before / (before - after);
        double cx = fromX + t * (toX - fromX);
        double cy = fromY + t * (toY - fromY);
        double side = (cx - x) * -ty + (cy - y) * tx;
        return Math.abs(side) <= halfLength;
    }

    public double getX()           { return x; }
    public double getY()           { return y; }
    public double getTx()          { return tx; }
    public double getTy()          { return ty; }
    public double getHalfLength()  { return halfLength; }
    public double getAngleDegrees() { return Math.toDegrees(Math.atan2(ty, tx)); }
}
