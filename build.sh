#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
mkdir -p build/classes
javac --release 17 -encoding UTF-8 -d build/classes src/orbitlab/*.java tests/orbitlab/*.java
java -cp build/classes orbitlab.EngineTest
java -cp build/classes orbitlab.ParallelTest
jar cfe OrbitLab-v2.0.jar orbitlab.Main -C build/classes orbitlab
