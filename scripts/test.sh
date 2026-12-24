#!/usr/bin/env bash
# Compiles the fixed code and runs the tests. Needs Java 17 or newer.
set -eu
cd "$(dirname "$0")/.."
rm -rf build
mkdir -p build
javac --release 17 -d build src/main/java/com/airport/gate/*.java src/test/java/com/airport/gate/*.java
java -cp build com.airport.gate.GateAssignmentChecks
