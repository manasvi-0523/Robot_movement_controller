# Robotics Movement Controller

**B25CS35 — Programming with Java | Problem 14 | Group 27**

The controller determines whether a wheeled or flying robot has enough battery energy to complete a requested movement. It is an energy-feasibility simulation; it does not physically control hardware.

## Business rules

| Robot type | Required energy |
|---|---|
| WHEELED | distance × 0.5 Wh/m |
| FLYING | distance × 1.5 Wh/m |

Distance must be positive and available battery must be non-negative. If required energy is at most the available battery, the movement is FEASIBLE and remaining energy is reported. Otherwise it is NOT_FEASIBLE. Invalid operations are handled by the checked InvalidRobotOperationException.

## Run the application

Use Java 8 or newer. On Windows, run `run-console.bat`, `run-gui.bat` or `run-browser.bat`. The included JARs run without a JDK; compilation is needed only when rebuilding from source. Run any of the three interfaces directly:

```sh
java -cp RoboticsMovementController.jar robotics.controller.RobotController
java -jar RoboticsMovementController.jar
java -jar browser/Robotics_Browser_Demo.jar
```

The browser application uses a loopback-only local server at http://127.0.0.1:8765/. All calculations are performed by Java.

To compile and run the console from source on macOS/Linux:

```sh
mkdir -p out
javac -d out $(find src -name '*.java')
java -cp out robotics.controller.RobotController
```

Enter the five values on one line, for example:

```text
101 RoboA WHEELED 100 80
Required Energy: 50.00 Wh
Remaining Energy: 30.00 Wh
Movement Status: FEASIBLE
```

## Source structure

- `src/robotics/model/` — abstract Robot superclass and specialised subclasses.
- `src/robotics/exception/` — custom checked exception.
- `src/robotics/controller/` — shared energy-feasibility logic and console entry point.
- `src/robotics/ui/` — Swing application.
- `browser/` — local Java HTTP adapter and browser presentation.
- `tests/` — reproducible CLI test cases and execution logs.
- `screenshots/` — actual application component renders.
- [Project report (PDF)](docs/Robotics_Movement_Controller_Report.pdf) — problem statement, workflow, class diagram, Java source and execution evidence.

## Validation

Run `python tests/run_tests.py` with Python 3; it uses compiled classes when available, otherwise the included Swing JAR. The test suite covers the prescribed valid and invalid cases, insufficient battery, exact battery, negative battery, zero distance, zero battery, invalid type and nonnumeric input. The Swing screens were exercised and rendered offscreen. The browser event/data tests use a DOM stub against the real Java backend; they are not live visual browser tests.

The three primary cases are documented in the project report. No external runtime libraries or internet connection are required.

## Execution evidence

- [Valid movement](screenshots/02_Valid_Movement.png)
- [Invalid distance](screenshots/03_Invalid_Distance.png)
- [Insufficient energy](screenshots/04_Insufficient_Energy.png)

The project has been tested with Java 21. To review the private repository, sign in with an authorised GitHub account.
