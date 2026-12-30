package robotics.model;

public abstract class Robot {
    private final int robotId;
    private final String name;

    public Robot(int robotId, String name) {
        this.robotId = robotId;
        this.name = name;
    }

    public int getRobotId() { return robotId; }
    public String getName() { return name; }

    public abstract double calculateEnergyConsumption(double distance);
}
