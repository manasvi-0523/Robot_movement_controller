package robotics.model;

public class FlyingRobot extends Robot {
    public FlyingRobot(int robotId, String name) {
        super(robotId, name);
    }

    @Override
    public double calculateEnergyConsumption(double distance) {
        return distance * 1.5;
    }
}
