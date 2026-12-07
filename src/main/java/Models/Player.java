package Models;


public class Player {

    private final String name;
    private final Vehicle vehicle;
    private final PlayerInput input = new PlayerInput();
    private double finishTime = -1;   

    public Player(String name, Vehicle vehicle) {
        this.name = name;
        this.vehicle = vehicle;
    }

    public String getName()          { return name; }
    public Vehicle getVehicle()      { return vehicle; }
    public PlayerInput getInput()    { return input; }

    public boolean hasFinished()     { return finishTime >= 0; }
    public double getFinishTime()    { return finishTime; }
    public void setFinishTime(double t) {
        if (finishTime < 0) finishTime = t;   
    }
}
