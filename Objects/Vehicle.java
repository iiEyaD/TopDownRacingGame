package Objects;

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

     

}
