# Java Swing Stopwatch

A desktop stopwatch built with Java Swing. It measures elapsed time accurately and provides Start, Pause, Lap, and Reset controls.

## Features

- Live time display in `MM:SS.CS` format
- Start and pause without losing elapsed time
- Lap recording with newest laps shown first
- Reset control to clear the timer and lap history
- Smooth screen updates using `javax.swing.Timer`
- Accurate elapsed time calculated with `System.nanoTime()`

## Requirements

- Java Development Kit (JDK) 8 or newer

## Run the Project

Open a terminal in the `stopwatch-app` folder and run:

```powershell
javac -d out src\StopwatchApp.java
java -cp out StopwatchApp