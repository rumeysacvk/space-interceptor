# 2042: Interceptor

An arcade space shooter written in Java, inspired by the classic 1942. Defend Earth against an alien fleet, collect drops and survive.

Built in Spring 2026 for CMPE 160 (Object-Oriented Programming) at Boğaziçi University.

| Menu | Gameplay | Bonus version |
|---|---|---|
| ![Menu](screenshots/menu.png) | ![Gameplay](screenshots/gameplay.png) | ![Bonus version](screenshots/bonus.png) |

## Features

- Two versions of the game:
  - `Main`: the enemy fleet moves together and changes direction at the walls.
  - `Bonus`: every alien has its own random speed and zig-zags down the screen, with sound effects and fuel drops.
- Collision detection with axis-aligned bounding boxes (AABB)
- Destroyed enemies have a 40% chance to drop an extra life
- Menu, pause, game over and victory screens
- Adjustable ship speed and frame delay in the menu

## Controls

| Key | Action |
|---|---|
| Arrow keys | Move |
| Space | Shoot |
| P | Pause / resume |
| Q / E | Increase / decrease ship speed (menu) |
| D / A | Increase / decrease frame delay (menu) |
| Enter | Start / confirm |

## Run

1. Install a JDK.
2. Download `StdDraw.java` and `StdAudio.java` from the [Princeton standard libraries](https://introcs.cs.princeton.edu/java/stdlib/) into `src/`.
3. From the project folder:

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out Main     # or: java -cp out Bonus
```

## Credits

Graphics and audio use StdDraw and StdAudio from Princeton. Sound effects were generated with Bfxr.
