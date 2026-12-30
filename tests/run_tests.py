import subprocess
from pathlib import Path
root = Path(__file__).resolve().parents[1]
cases = [
    ("Valid wheeled movement", "101 RoboA WHEELED 100 80", "Required Energy: 50.00 Wh\nRemaining Energy: 30.00 Wh\nMovement Status: FEASIBLE"),
    ("Invalid distance", "102 DroneA FLYING -20 100", "InvalidRobotOperationException: Distance must be positive."),
    ("Insufficient energy", "103 DroneB FLYING 100 100", "Required Energy: 150.00 Wh\nMovement Status: NOT_FEASIBLE"),
    ("Exact battery", "104 DroneC FLYING 20 30", "Required Energy: 30.00 Wh\nRemaining Energy: 0.00 Wh\nMovement Status: FEASIBLE"),
    ("Negative battery", "105 RoboB WHEELED 10 -1", "InvalidRobotOperationException: Battery energy must be non-negative."),
    ("Zero distance", "106 RoboC WHEELED 0 10", "InvalidRobotOperationException: Distance must be positive."),
    ("Zero battery", "107 RoboD WHEELED 10 0", "Required Energy: 5.00 Wh\nMovement Status: NOT_FEASIBLE"),
    ("Unknown type", "108 RoboE TRACKED 10 15", "InvalidRobotOperationException: Invalid robot type."),
    ("Nonnumeric input", "109 RoboF WHEELED abc 15", "InvalidRobotOperationException: Enter valid robot ID, name, type, distance and battery energy."),
]
classpath = root / "out"
if not (classpath / "robotics/controller/RobotController.class").exists():
    classpath = root / "RoboticsMovementController.jar"
logs=[]
for title, data, expected in cases:
    run=subprocess.run(["java", "-cp", str(classpath), "robotics.controller.RobotController"], input=data+"\n", text=True, capture_output=True, check=True)
    actual=run.stdout.strip()
    assert actual==expected, (title,actual,expected)
    logs.append(f"{title} - PASS\nInput: {data}\n{actual}")
report="\n\n".join(logs)+"\n"
(root/"tests"/"execution-results.txt").write_text(report)
print(report)
