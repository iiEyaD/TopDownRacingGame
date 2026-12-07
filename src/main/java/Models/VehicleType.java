package Models;
import java.util.function.Supplier;

public enum VehicleType {
    SPORTS_CAR("Sports Car", SportsCar::new),
    TRUCK("Truck", Truck::new),
    BIKE("Bike", Bike::new);

    private final String label;
    private final Supplier<Vehicle> factory;

    VehicleType(String label, Supplier<Vehicle> factory) {
        this.label = label;
        this.factory = factory;
    }

    public Vehicle create() { return factory.get(); }

    @Override
    public String toString() { return label; }

}
