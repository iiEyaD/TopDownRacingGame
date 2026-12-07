package Models;

import Objects.Obstacle;
import Objects.Rect;
public abstract class Vehicle {
    public static final double HITBOX_SIZE = 26;

    // ---- tuning constants (pixels / second) ----
    private static final double REVERSE_RATIO = 0.4;       // max reverse speed = 40% of top speed
    private static final double BOOST_SPEED_MULT = 1.5;
    private static final double BOOST_ACCEL_MULT = 2.5;
    private static final double OFFROAD_SPEED_MULT = 0.35;
    private static final double FRICTION = 90;             // slow-down when no key is pressed
    private static final double BRAKE_MULT = 2.5;          // braking is stronger than accelerating
    private static final double REVERSE_ACCEL_MULT = 0.6;
    private static final double OVERSPEED_DECAY = 500;     // fall back to normal after boost / grass
    private static final double TURN_RATE_DEG_PER_SEC = 200; // multiplied by handling (0..1)
    private static final double FULL_STEER_SPEED = 80;     // below this speed steering is reduced

    // ---- identity / stats ----
    private final String name;
    private final double topSpeed;
    private final double acceleration;
    private final double handling;

    // ---- state ----
    private double x, y;
    private double heading;          // degrees, 0 = facing east, 90 = facing south (screen coords)
    private double speed;
    private boolean onRoad = true;
    private int lap;                 // completed laps
    private int nextCheckpoint;      // index of the checkpoint to cross next
    private double boostTimeLeft;
    private double controlLossTimeLeft;

    protected Vehicle(String name, double topSpeed, double acceleration, double handling) {
        this.name = name;
        this.topSpeed = topSpeed;
        this.acceleration = acceleration;
        this.handling = handling;
    }

    // ================= abstract behaviour =================

    /** Called when this vehicle hits an obstacle. Each vehicle type reacts differently. */
    public abstract void onCollision(Obstacle obstacle);

    /** Human readable description of this vehicle's special behaviour. */
    public abstract String getSpecialEffect();

    // ================= protected helpers for subclasses =================

    protected void scaleSpeed(double factor) {
        speed *= factor;
    }

    protected void loseControl(double seconds) {
        controlLossTimeLeft = Math.max(controlLossTimeLeft, seconds);
    }

    // ================= driving actions =================

    /** Speed grows GRADUALLY by acceleration * dt, never jumping to top speed. */
    public void accelerate(double dt) {
        double accel = acceleration * (isBoosted() ? BOOST_ACCEL_MULT : 1.0);
        double limit = currentTopSpeed();
        if (speed < limit) {
            speed = Math.min(limit, speed + accel * dt);
        }
    }

    /** Brakes while moving forward, then reverses (slowly). */
    public void brake(double dt) {
        if (speed > 0) {
            speed -= acceleration * BRAKE_MULT * dt;
        } else {
            speed = Math.max(-topSpeed * REVERSE_RATIO * surfaceFactor(),
                             speed - acceleration * REVERSE_ACCEL_MULT * dt);
        }
    }

    /** No pedal pressed: friction slowly stops the vehicle. */
    public void coast(double dt) {
        if (speed > 0) speed = Math.max(0, speed - FRICTION * dt);
        else if (speed < 0) speed = Math.min(0, speed + FRICTION * dt);
    }

    /**
     * @param direction -1 = left, +1 = right, 0 = straight
     * The handling value decides how fast the heading changes.
     * Ignored while out of control (oil / crash): the vehicle keeps sliding.
     */
    public void steer(int direction, double dt) {
        if (controlLossTimeLeft > 0 || direction == 0) return;
        double speedFactor = Math.min(1.0, Math.abs(speed) / FULL_STEER_SPEED);
        double sign = speed >= 0 ? 1 : -1;
        heading = normalize(heading + direction * handling * TURN_RATE_DEG_PER_SEC
                                      * speedFactor * sign * dt);
    }

    /** Moves in the direction the vehicle is facing. */
    private void move(double dt) {
        double rad = Math.toRadians(heading);
        x += Math.cos(rad) * speed * dt;
        y += Math.sin(rad) * speed * dt;
    }

    /** One full physics step, called by the RaceEngine every frame. */
    public void update(double dt, PlayerInput in, boolean onRoad) {
        this.onRoad = onRoad;

        if (in.isAccelerate() && !in.isBrake()) accelerate(dt);
        else if (in.isBrake() && !in.isAccelerate()) brake(dt);
        else coast(dt);

        // return smoothly to normal after a boost ends / when on grass
        double limit = currentTopSpeed();
        if (speed > limit) speed = Math.max(limit, speed - OVERSPEED_DECAY * dt);
        double minSpeed = -topSpeed * REVERSE_RATIO * surfaceFactor();
        if (speed < minSpeed) speed = minSpeed;

        steer((in.isRight() ? 1 : 0) - (in.isLeft() ? 1 : 0), dt);
        move(dt);

        boostTimeLeft = Math.max(0, boostTimeLeft - dt);
        controlLossTimeLeft = Math.max(0, controlLossTimeLeft - dt);
    }

    private double surfaceFactor() {
        return onRoad ? 1.0 : OFFROAD_SPEED_MULT;
    }

    private double currentTopSpeed() {
        return topSpeed * (isBoosted() ? BOOST_SPEED_MULT : 1.0) * surfaceFactor();
    }

    private static double normalize(double deg) {
        return ((deg % 360) + 360) % 360;
    }

    // ================= setup / actions used by the engine and track objects =================

    /** Puts the vehicle on the grid and resets all race progress. */
    public void placeAt(double x, double y, double heading) {
        this.x = x;
        this.y = y;
        this.heading = normalize(heading);
        this.speed = 0;
        this.onRoad = true;
        this.lap = 0;
        this.nextCheckpoint = 0;
        this.boostTimeLeft = 0;
        this.controlLossTimeLeft = 0;
    }

    public void applyBoost(double seconds) {
        boostTimeLeft = Math.max(boostTimeLeft, seconds);
    }

    public void startSkid(double seconds) {
        loseControl(seconds);
    }

    /** Called by the engine when a wall / island is hit. */
    public void hitWall(double speedFactor) {
        scaleSpeed(speedFactor);
    }

    public void advanceCheckpoint() {
        nextCheckpoint++;
    }

    public void completeLap() {
        lap++;
        nextCheckpoint = 0;
    }

    // ================= getters / controlled setters =================

    public String getName() { return name; }
    public double getTopSpeed() { return topSpeed; }
    public double getAcceleration() { return acceleration; }
    public double getHandling() { return handling; }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getHeading() { return heading; }
    public double getSpeed() { return speed; }
    public int getLap() { return lap; }
    public int getNextCheckpoint() { return nextCheckpoint; }

    public boolean isBoosted() { return boostTimeLeft > 0; }
    public boolean isOutOfControl() { return controlLossTimeLeft > 0; }

    public Rect getBounds() { return Rect.centered(x, y, HITBOX_SIZE, HITBOX_SIZE); }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void setSpeed(double newSpeed) {
        double limit = topSpeed * BOOST_SPEED_MULT;
        this.speed = Math.max(-limit * REVERSE_RATIO, Math.min(limit, newSpeed));
    }

}
