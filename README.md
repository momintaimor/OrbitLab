# OrbitLab

A desktop N-body gravitational simulator built in Java 17+ with Swing and no external dependencies. Explore orbital dynamics, compare numerical integrators, and inspect conservation of energy and angular momentum in real time.

## Quick start

Install JDK 17 or later. From this directory:

```sh
java -jar OrbitLab.jar
```

Or compile from source (PowerShell, macOS, Linux):

```sh
javac -d build/classes src/orbitlab/Body.java src/orbitlab/Engine.java src/orbitlab/Main.java
java -cp build/classes orbitlab.Main
```

In VS Code, open the entire OrbitLab folder and run `src/orbitlab/Main.java` with the Java extension pack.

## Features

- Pairwise Newtonian gravity, with moving stars and planets
- Velocity Verlet and explicit Euler integration
- Three scenarios: inner solar system, Earth–Sun, binary stars
- Custom bodies, adjustable simulation speed and zoom, pause/reset, orbital trails
- Live energy drift and angular momentum telemetry
- Inelastic collision merging and CSV snapshot export
- Automated numerical regression tests and GitHub Actions CI

## Physics and design

The engine uses astronomical units (AU), solar masses, and Julian years, with G approximated by 4π². Every pair contributes equal and opposite forces. Softening uses a length of 0.0001 AU to reduce singular behavior. Velocity Verlet evaluates acceleration twice per step; explicit Euler provides a deliberately less stable comparison. The fixed step is 0.00025 years. Collision merging conserves mass and linear momentum, but not kinetic energy or internal spin. Runtime complexity is O(N²) per step; the UI limits custom additions to 100 bodies.

`Body` represents the physical state; `Engine` handles forces, integration and diagnostics; `Main` handles desktop rendering and input. The engine can be tested independently of the UI.

## Run tests

```sh
javac -d build/classes src/orbitlab/Body.java src/orbitlab/Engine.java src/orbitlab/Main.java tests/orbitlab/EngineTest.java
java -cp build/classes orbitlab.EngineTest
```

Verified with OpenJDK 21: five checks pass. Over one simulated Earth year, measured final relative energy errors were approximately 9.15e-15 (Verlet) and 0.0190 (Euler). These are endpoint measurements for a nearly circular test orbit, not maximum error bounds or general guarantees.

## Limitations and future work

This is an educational 2D Newtonian model, not an operational mission planner. Initial planetary positions and velocities are illustrative, not ephemerides. Display radii are exaggerated. Fixed-step integration and discrete collision detection can miss fast close encounters. Energy drift includes physical changes after inelastic mergers. GUI interaction has not been verified in a graphical environment. Future work: adaptive stepping, trajectory prediction, Hohmann transfer planning, saved scenarios, and Barnes–Hut acceleration.
