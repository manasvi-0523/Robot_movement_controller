package robotics.model;

public class WheeledRobot extends Robot {
    public WheeledRobot(int robotId, String name) {
        super(robotId, name);
    }

    @Override
    public double calculateEnergyConsumption(double distance) {
        return distance * 0.5;
    }
}
