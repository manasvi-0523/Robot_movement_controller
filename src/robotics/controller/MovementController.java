package robotics.controller;

import robotics.exception.InvalidRobotOperationException;
import robotics.model.*;
import java.util.Locale;

public class MovementController {
    public static String evaluate(int id, String name, String type,
                                  double distance, double battery)
            throws InvalidRobotOperationException {
        if (!Double.isFinite(distance) || distance <= 0)
            throw new InvalidRobotOperationException("Distance must be positive.");
        if (!Double.isFinite(battery) || battery < 0)
            throw new InvalidRobotOperationException("Battery energy must be non-negative.");

        Robot robot;
        if (type.equalsIgnoreCase("WHEELED"))
            robot = new WheeledRobot(id, name);
        else if (type.equalsIgnoreCase("FLYING"))
            robot = new FlyingRobot(id, name);
        else
            throw new InvalidRobotOperationException("Invalid robot type.");

        double required = robot.calculateEnergyConsumption(distance);
        if (!Double.isFinite(required))
            throw new InvalidRobotOperationException("Required energy exceeds numeric range.");

        String result = String.format(Locale.ROOT, "Required Energy: %.2f Wh%n", required);
        if (required <= battery)
            return result + String.format(Locale.ROOT,
                "Remaining Energy: %.2f Wh%nMovement Status: FEASIBLE", battery - required);
        return result + "Movement Status: NOT_FEASIBLE";
    }
}
