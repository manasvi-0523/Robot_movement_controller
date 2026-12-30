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

Use Java 8 or newer. On Windows, run `run-console.bat`, `run-gui.bat` or `run-browser.bat`. The console and Swing scripts compile the source if necessary (JDK required). The packaged Swing and browser JARs can also run directly:

```sh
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
- `docs/` — mini-project report.

## Validation

After compilation, run `python tests/run_tests.py`. The test suite covers the prescribed valid and invalid cases, insufficient battery, exact battery, negative battery, zero distance, zero battery, invalid type and nonnumeric input. The Swing screens were exercised and rendered offscreen. The browser event/data tests use a DOM stub against the real Java backend; they are not live visual browser tests.

The three primary cases are documented in the project report. No external runtime libraries or internet connection are required.
