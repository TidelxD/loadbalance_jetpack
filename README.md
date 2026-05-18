# Cloud Load Balancing Simulation

Graduation project:

**Etude et simulation de l'equilibrage dynamique de charge dans les centres de donnees cloud a l'aide de CloudSim Plus**

This project is implemented inside the existing `composeApp` module. It uses Kotlin, CloudSim Plus, and Jetpack Compose Desktop to simulate dynamic load balancing in cloud data centers.

## Implemented algorithms

- Threshold-Based Dynamic Algorithm
- Weighted Resource Allocation

## Features

- Console simulation output at startup
- Jetpack Compose Desktop dashboard
- Configurable hosts, VMs, cloudlets, thresholds, and resource weights
- CloudSim Plus datacenter, hosts, VMs, cloudlets, and broker
- Academic load metrics for CPU, RAM, bandwidth, overload detection, and load balance comparison

## Run from IntelliJ

1. Open this folder in IntelliJ IDEA.
2. Wait for Gradle sync to finish.
3. Run `com.example.loadbalancing.MainKt`.

You can also run from the terminal:

```shell
.\gradlew.bat :composeApp:run
```

To run only the console simulation without opening the desktop window:

```shell
.\gradlew.bat :composeApp:run --args="--console-only"
```

## Build

```shell
.\gradlew.bat :composeApp:build
```

## Project structure

The main project code is under:

```text
composeApp/src/jvmMain/kotlin/com/example/loadbalancing
```

CloudSim Plus executes the real cloudlets and provides simulation timing. The load-balancing algorithms also use a simplified academic metric model for CPU, RAM, and bandwidth pressure because not every thesis-level load-index variable maps directly to a single CloudSim Plus runtime value.
