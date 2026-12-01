
# OrbitLab

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![Version](https://img.shields.io/badge/version-1.1-blue)
![Dependencies](https://img.shields.io/badge/dependencies-zero-brightgreen)
![CI](https://github.com/momintaimor/OrbitLab/actions/workflows/ci.yml/badge.svg)

**Interactive N-Body Gravitational Simulation Engine**

OrbitLab is a desktop gravitational simulation engine built in Java, designed to explore orbital mechanics, numerical integration, and computational physics through an interactive visualization environment.

![OrbitLab Simulation](orbitlab-preview.png)

## Overview

OrbitLab simulates gravitational interactions between celestial bodies using Newtonian mechanics. Users can explore orbital dynamics, create custom celestial bodies, compare numerical integration algorithms, and monitor physical quantities in real time.

The application is built with Java Swing and requires no external dependencies.

## Key Features

- Real-time N-body gravitational simulation
- Velocity Verlet and explicit Euler integration
- Interactive orbital trajectory visualization
- Inner solar system, Earth-Sun, and binary star scenarios
- Custom celestial body creation
- Adjustable simulation speed and zoom
- Pause, resume, and reset controls
- Real-time energy and angular momentum telemetry
- Inelastic collision detection and merging
- CSV simulation data export
- Automated numerical regression tests
- GitHub Actions continuous integration

## Technology Stack

| Technology | Application |
|---|---|
| Java 17+ | Core application |
| Java Swing | Graphical user interface |
| Object-Oriented Programming | Software architecture |
| Newtonian Mechanics | Physical simulation |
| Numerical Integration | Motion calculations |
| GitHub Actions | Continuous integration |
| CSV | Scientific data export |

## Mathematical Foundation

The gravitational interaction between celestial bodies follows Newton's law of universal gravitation:

$$
F = G\frac{m_1m_2}{r^2}
$$

The simulation calculates the acceleration of each body based on the gravitational influence of all other bodies.

The engine uses astronomical units, solar masses, and Julian years, with the gravitational constant approximated by:

$$
G = 4\pi^2
$$

A gravitational softening length of 0.0001 AU reduces singular behavior during close encounters.

The simulation uses a fixed timestep of 0.00025 years.

## Numerical Integration

OrbitLab implements two numerical integration methods.

### Explicit Euler

A first-order numerical integration method that provides a baseline for comparing computational accuracy and stability.

### Velocity Verlet

A second-order integration method that provides improved long-term energy conservation for orbital simulations.

## Numerical Performance

The following results were measured after one simulated Earth year for a nearly circular Earth-Sun orbit.

| Integration Method | Relative Energy Error |
|---|---:|
| Explicit Euler | 1.90% |
| Velocity Verlet | 9.15 × 10⁻¹³% |

These measurements represent final energy errors for the specific test scenario, rather than universal accuracy guarantees.

## Software Architecture

```mermaid
flowchart TD
    A[User Interface] --> B[Simulation Engine]
    B --> C[Celestial Bodies]
    B --> D[Gravitational Calculations]
    D --> E[Numerical Integration]
    E --> F[Updated Physical State]
    F --> A
    B --> G[Collision Detection]
    B --> H[Scientific Telemetry]
    H --> I[CSV Export]
```

The application separates physical state, numerical computation, and graphical rendering.

| Class | Responsibility |
|---|---|
| Body.java | Celestial body properties and physical state |
| Engine.java | Gravity, numerical integration, collisions, and diagnostics |
| Main.java | Graphical rendering, user interaction, and simulation controls |
| EngineTest.java | Automated numerical regression tests |

## Project Structure

```text
OrbitLab/
├── .github/
│   └── workflows/
│       └── ci.yml
├── src/
│   └── orbitlab/
│       ├── Body.java
│       ├── Engine.java
│       └── Main.java
├── tests/
│   └── orbitlab/
│       └── EngineTest.java
├── .gitignore
├── OrbitLab.jar
├── orbitlab-preview.png
└── README.md
```

## Getting Started

### Requirements

- Java Development Kit 17 or later
- Windows, macOS, or Linux

### Run the Application

Clone the repository:

```sh
git clone https://github.com/momintaimor/OrbitLab.git
cd OrbitLab
```

Launch the application:

```sh
java -jar OrbitLab.jar
```

### Build from Source

```sh
javac -d build/classes src/orbitlab/Body.java src/orbitlab/Engine.java src/orbitlab/Main.java
```

Run the compiled application:

```sh
java -cp build/classes orbitlab.Main
```

## Automated Testing

The physics engine includes five automated regression checks:

- Energy conservation
- Angular momentum conservation
- Earth orbital accuracy
- Numerical integration comparison
- Collision mass and momentum conservation

Run the tests using:

```sh
javac -d build/classes src/orbitlab/Body.java src/orbitlab/Engine.java src/orbitlab/Main.java tests/orbitlab/EngineTest.java
java -cp build/classes orbitlab.EngineTest
```

All five checks passed during verification with OpenJDK 21.

The desktop application has also been manually tested on Windows, including simulation rendering and the v1.1 interface stability improvements.

## Computational Complexity

The current implementation evaluates pairwise gravitational interactions with a time complexity of:

$$
O(N^2)
$$

The graphical interface limits custom additions to 100 bodies.

Future versions aim to improve scalability through spatial partitioning and more efficient gravitational approximation algorithms.

## Limitations

- The current simulation operates in two dimensions.
- Initial planetary positions and velocities are illustrative, not astronomical ephemerides.
- Celestial body display sizes are exaggerated.
- Fixed-step integration may miss extremely fast close encounters.
- Inelastic collision merging conserves mass and linear momentum but not kinetic energy or internal spin.
- OrbitLab is an educational scientific computing application, not an operational spacecraft mission planner.

## Development Roadmap

### Version 1.1 — Current Release

- [x] Newtonian gravity engine
- [x] Interactive desktop visualization
- [x] Multiple numerical integrators
- [x] Collision detection
- [x] Scientific telemetry
- [x] Automated regression tests
- [x] Interface stability improvements

### Future Development

- [ ] Hohmann transfer calculations
- [ ] Spacecraft trajectory prediction
- [ ] Adaptive numerical integration
- [ ] Saved simulation scenarios
- [ ] Barnes-Hut gravitational approximation
- [ ] Three-dimensional visualization
- [ ] NASA astronomical data integration
- [ ] Parallel computation

## Project Motivation

OrbitLab combines my interests in physics, computational mathematics, and software engineering. The project explores how fundamental physical laws can be translated into numerical algorithms and interactive software.

It reflects my background in competitive physics and my ongoing computer science education at DePauw University.

## Author

**Momin Taimoor**

Computer Science | DePauw University

GitHub: [momintaimor](https://github.com/momintaimor)
