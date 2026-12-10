# OrbitLab v2.0

A desktop gravity simulator that makes the **accuracy and performance trade-offs** visible. OrbitLab v2 keeps the original scenarios, Euler and Velocity Verlet, trails, zoom, collisions, custom bodies, and CSV snapshots. It adds a deterministic parallel force solver, a seeded 256-body swarm, a visible physics-time readout, and a reproducible benchmark.

[Benchmark showcase and desktop download](https://orbitlab-v2-benchmarks.mattekiwi5.chatgpt.site)

## Open it on Windows

1. Extract this folder. Keep `Start-OrbitLab.cmd` beside `OrbitLab-v2.0.jar`.
2. Double-click **Start-OrbitLab.cmd**. It uses Java 17 or newer; Java 21 works. If Windows reports that Java is missing, open a PowerShell window where `java -version` works and use the command below.
3. Try **Earth–Sun** with *Verlet* and then *Euler*, resetting the scenario before each. Watch energy drift. Then try **Performance swarm** and **Run solver benchmark**. The benchmark runs on a separate seeded scene without modifying your current scene.

```powershell
java -jar .\OrbitLab-v2.0.jar
java -jar .\OrbitLab-v2.0.jar --benchmark 768 21
java -jar .\OrbitLab-v2.0.jar --benchmark 768 21 --csv > my-orbitlab-benchmark.csv
```

On macOS/Linux use `java -jar OrbitLab-v2.0.jar`; running the Swing UI needs a desktop. The benchmark also runs in headless environments. `showcase.html` opens in an ordinary browser without Java and shows recorded data, **not a browser simulation**. For a local-only sharing option, this archive needs no account or service.

## What each solver does

| Solver | Method |
| --- | --- |
| **Pairwise (classic)** | Evaluate each unordered pair once and apply its contributions to both bodies. This is the solver from v1 and remains the default for small scenes. |
| **Row kernel (serial)** | Each target body accumulates every other source in a fixed order, in a single thread. |
| **Row kernel (parallel)** | Snapshot coordinates and masses. A bounded Fork/Join pool (up to eight workers) divides targets into disjoint ranges. Each target sums sources in exactly the same order as serial, so scheduling does not change arithmetic order. Tiny workloads fall back to serial rows. |

All three methods are still **O(N²)**. Row kernels compute both directions instead of reusing a pair; the serial-vs-parallel row comparison isolates scheduling and concurrency, while classic pairwise is included as a separate baseline. Units are astronomical units, solar masses, and Julian years. The physics is a softened 2D Newtonian model, not an astronomical ephemeris.

## Measured here

Recorded on Linux x86-64, OpenJDK 21, in a shared compute environment, with an eight-worker cap and synthetic seed 42. The benchmark warms the kernels, rotates execution order, and records median wall time per **force evaluation**, including snapshot/task overhead but excluding UI, collision handling, and integration. Each row below used 21 timed samples. These are measured examples, not claims about your laptop.

| Bodies | Classic ms | Serial rows ms | Parallel rows ms | Row speedup |
| ---: | ---: | ---: | ---: | ---: |
| 64 | 0.0166 | 0.0233 | 0.0654 | 0.36× |
| 256 | 0.3427 | 0.2680 | 0.2991 | 0.90× |
| 768 | 1.4362 | 2.3888 | 0.7678 | 3.11× |
| 1536 | 5.7158 | 9.5724 | 2.6263 | 3.64× |

The two row solvers were bitwise identical on every measured workload; maximum absolute force difference was **0 AU/yr²**. A test also compared the exact positions, velocities, energy, and angular momentum after 45 Velocity Verlet steps for a 96-body scene. At small N, scheduling costs more than it saves. At large N the same independent work can be shared effectively.

## Build and test

You need a Java **17+ JDK** (not only a runtime) for building source. On Windows run `Build-OrbitLab.cmd`; on macOS/Linux run `sh build.sh`. Both compile in Java 17 mode, run the original five checks plus three new checks, and produce the executable JAR. The packaged JAR was compiled to Java 17 class-file format and verified on OpenJDK 21 through the real command-line entry point. The verification environment did not provide a usable display for launching Swing, so the graphical window itself has not been launch-tested here.

Built on the existing OrbitLab v1.1.0 source (commit `12c416e`). MIT license.
