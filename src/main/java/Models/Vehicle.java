package Models;


public abstract class Vehicle {

    public static final double HITBOX = 30.0;

    private static final double REVERSE_SPEED_FACTOR = 0.45;
    private static final double BOOST_SPEED_FACTOR = 1.45;
    private static final double NATURAL_DRAG = 1.8;
    private static final double BRAKE_STRENGTH_FACTOR = 1.25;
    private static final double GRASS_DRAG = 3.2;
    private static final double MIN_STEERING_SPEED = 8.0;

    private final String name;
    private final double topSpeed;
    private final double acceleration;
    private final double handling;

    private double x;
    private double y;
    private double heading;
    private double speed;

    private double boostTimer;
    private double skidTimer;

    private int lap;
    private int nextCheckpoint = 1;

    protected Vehicle(
            String name,
            double topSpeed,
            double acceleration,
            double handling
    ) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Vehicle name cannot be empty.");
        }

        if (topSpeed <= 0 || acceleration <= 0) {
            throw new IllegalArgumentException(
                    "Top speed and acceleration must be positive."
            );
        }

        this.name = name;
        this.topSpeed = topSpeed;
        this.acceleration = acceleration;
        this.handling = clamp(handling, 0.1, 1.0);
    }

    /**
     * Called when this vehicle touches an obstacle.
     * Each vehicle type implements a different reaction.
     */
    public abstract void onCollision();

    /**
     * Text displayed on the vehicle selection screen.
     */
    public abstract String getSpecialEffect();

    /**
     * Advances this vehicle by one frame.
     *
     * @param dt elapsed time in seconds
     * @param input current player controls
     * @param onRoad whether the vehicle centre is on the road
     */
    public void update(double dt, PlayerInput input, boolean onRoad) {
        if (dt <= 0 || input == null) {
            return;
        }

        updateEffectTimers(dt);
        updateSpeed(dt, input, onRoad);
        updateSteering(dt, input);
        updatePosition(dt);
    }

    private void updateEffectTimers(double dt) {
        boostTimer = Math.max(0, boostTimer - dt);
        skidTimer = Math.max(0, skidTimer - dt);
    }

    private void updateSpeed(
            double dt,
            PlayerInput input,
            boolean onRoad
    ) {
        double maximumForwardSpeed = isBoosted()
                ? topSpeed * BOOST_SPEED_FACTOR
                : topSpeed;

        double maximumReverseSpeed =
                topSpeed * REVERSE_SPEED_FACTOR;

        if (input.isAccelerate()) {
            speed += acceleration * dt;
        }

        if (input.isBrake()) {
            if (speed > 0) {
                speed -= acceleration * BRAKE_STRENGTH_FACTOR * dt;
            } else {
                speed -= acceleration * 0.65 * dt;
            }
        }

        if (!input.isAccelerate() && !input.isBrake()) {
            speed = approach(speed, 0, acceleration * NATURAL_DRAG * dt);
        }

        if (!onRoad) {
            speed = approach(speed, 0, acceleration * GRASS_DRAG * dt);
        }

        speed = clamp(
                speed,
                -maximumReverseSpeed,
                maximumForwardSpeed
        );

        if (Math.abs(speed) < 0.5) {
            speed = 0;
        }
    }

    private void updateSteering(double dt, PlayerInput input) {
        if (isOutOfControl() || Math.abs(speed) < MIN_STEERING_SPEED) {
            return;
        }

        double speedRatio = Math.min(
                1.0,
                Math.abs(speed) / topSpeed
        );

        /*
         * Steering is weaker at extremely low speeds and becomes more
         * responsive as the vehicle accelerates.
         */
        double steeringInfluence = 0.35 + speedRatio * 0.65;
        double degreesPerSecond =
                190.0 * handling * steeringInfluence;

        /*
         * Steering reverses while driving backwards.
         */
        double direction = speed >= 0 ? 1.0 : -1.0;

        if (input.isLeft()) {
            heading -= degreesPerSecond * direction * dt;
        }

        if (input.isRight()) {
            heading += degreesPerSecond * direction * dt;
        }

        heading = normaliseAngle(heading);
    }

    private void updatePosition(double dt) {
        double radians = Math.toRadians(heading);

        x += Math.cos(radians) * speed * dt;
        y += Math.sin(radians) * speed * dt;
    }

    public void applyBoost(double seconds) {
        if (seconds > 0) {
            boostTimer = Math.max(boostTimer, seconds);
        }
    }

    public void startSkid(double seconds) {
        if (seconds > 0) {
            skidTimer = Math.max(skidTimer, seconds);
        }
    }

    /**
     * Keeps the given percentage of the current speed.
     *
     * For example, 0.3 keeps 30% of the current speed.
     */
    public void hitWall(double keepFactor) {
        speed *= clamp(keepFactor, 0, 1);
    }

    /**
     * Removes a percentage of the current speed.
     *
     * For example, 0.4 removes 40% of the current speed.
     */
    public void loseSpeed(double fraction) {
        speed *= 1.0 - clamp(fraction, 0, 1);
    }

    public void advanceCheckpoint() {
        nextCheckpoint++;
    }

    /**
     * Records one completed lap and resets checkpoint progress.
     *
     * Checkpoint 0 is the finish line, so the next required checkpoint
     * after finishing a lap is checkpoint 1.
     */
    public void completeLap() {
        lap++;
        nextCheckpoint = 1;
    }

    public void placeAt(
            double x,
            double y,
            double heading
    ) {
        this.x = x;
        this.y = y;
        this.heading = normaliseAngle(heading);
        this.speed = 0;

        this.lap = 0;
        this.nextCheckpoint = 1;

        this.boostTimer = 0;
        this.skidTimer = 0;
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public Rect getBounds() {
        return Rect.centered(x, y, HITBOX, HITBOX);
    }

    public String getName() {
        return name;
    }

    public double getTopSpeed() {
        return topSpeed;
    }

    public double getAcceleration() {
        return acceleration;
    }

    public double getHandling() {
        return handling;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getHeading() {
        return heading;
    }

    public double getSpeed() {
        return speed;
    }

    public int getLap() {
        return lap;
    }

    public int getNextCheckpoint() {
        return nextCheckpoint;
    }

    public boolean isBoosted() {
        return boostTimer > 0;
    }

    public boolean isOutOfControl() {
        return skidTimer > 0;
    }

    private static double approach(
            double value,
            double target,
            double amount
    ) {
        if (value < target) {
            return Math.min(value + amount, target);
        }

        if (value > target) {
            return Math.max(value - amount, target);
        }

        return target;
    }

    private static double clamp(
            double value,
            double minimum,
            double maximum
    ) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private static double normaliseAngle(double angle) {
        angle %= 360;

        if (angle < 0) {
            angle += 360;
        }

        return angle;
    }
}