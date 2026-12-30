ROBOTICS MOVEMENT CONTROLLER — INDUSTRIAL / SWISS BROWSER EDITION
Requires Java 8 or newer. No Python, Node.js or internet is required.

1. Extract the ZIP.
2. Double-click Run_Browser_Demo.bat.
3. If the browser does not automatically open, visit http://127.0.0.1:8765/
4. Enter robot details and evaluate a movement.
5. The three examples are hidden under Load example; select one and evaluate.
6. Compare robot types to evaluate the alternate robot with the same movement details.
7. Expand Java execution details to inspect or copy the precise output.
8. Close the terminal window to stop the application.

The local server calls the exact original Java MovementController.evaluate method.
The JavaScript interface only displays results and comparison visualizations; both
robot decisions are made by Java. Fonts are bundled with their OFL license and
served locally without internet. The server binds to 127.0.0.1 only.

Ten event-logic/data/asset tests passed against the actual Java HTTP service.
The test harness uses DOM stubs, not an actual visual browser. Browser visual
inspection remains pending due to the sandbox's local connection restriction.
