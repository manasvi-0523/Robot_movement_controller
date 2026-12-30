package robotics.controller;

import java.util.Scanner;
import java.util.Locale;
import java.util.NoSuchElementException;
import robotics.exception.InvalidRobotOperationException;

public class RobotController {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            sc.useLocale(Locale.ROOT);
            int id = sc.nextInt();
            String name = sc.next();
            String type = sc.next();
            double distance = sc.nextDouble();
            double battery = sc.nextDouble();

            System.out.println(MovementController.evaluate(id, name, type, distance, battery));
        } catch (InvalidRobotOperationException e) {
            System.out.println("InvalidRobotOperationException: " + e.getMessage());
        } catch (NoSuchElementException e) {
            System.out.println("InvalidRobotOperationException: Enter valid robot ID, name, type, distance and battery energy.");
        }
    }
}
