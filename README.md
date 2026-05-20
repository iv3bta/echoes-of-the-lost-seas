# Echoes of the Lost Seas

**Echoes of the Lost Seas** is a Java 2D platformer featuring tile-based maps, sprite animations, collision detection, interactive menus, enemies, a two-phase boss fight, audio, and local save support using SQLite.

You play as **Captain Silas Thorne**, a shipwrecked sailor trapped in the Lost Seas, trying to recover his crew, gather resources, repair his ship, and escape a chain of hostile islands.

---

## Quick Info

| Category | Details |
|---|---|
| Language | Java |
| Genre | 2D Platformer / Side-scroller |
| Resolution | 1280x720 |
| Save System | SQLite local database |
| Levels | 4 |
| Main Features | Tile maps, enemies, boss fight, HUD, audio, save/load system |
| Documentation | UML diagrams included in `uml/` |

---

## Requirements

- Java JDK 15 or newer
- IntelliJ IDEA / VS Code / another Java IDE
- SQLite JDBC library included in `lib/`
- The `res/` folder must remain in the project root

The project uses Java text blocks (`""" ... """`), so older Java versions may cause compilation errors.

---

## How to Run

### Recommended: IntelliJ IDEA

1. Open the project folder in IntelliJ IDEA.
2. Make sure the Project SDK is set to JDK 15+.
3. Add the SQLite JDBC library if it is not detected automatically:

```text
lib/sqlite-jdbc-3.53.1.0.jar
```

4. Run:

```text
PaooGame.Main
```

### Run from Terminal

Linux / macOS:

```bash
mkdir out
javac -encoding UTF-8 -cp "lib/sqlite-jdbc-3.53.1.0.jar" -d out $(find src -name "*.java")
java -cp "out:lib/sqlite-jdbc-3.53.1.0.jar" PaooGame.Main
```

Windows PowerShell:

```powershell
mkdir out
javac -encoding UTF-8 -cp "lib\sqlite-jdbc-3.53.1.0.jar" -d out (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
java -cp "out;lib\sqlite-jdbc-3.53.1.0.jar" PaooGame.Main
```

---

## Controls

| Key / Input | Action |
|---|---|
| `A` or `←` | Move left |
| `D` or `→` | Move right |
| `W` or `↑` | Jump |
| `SPACE` | Attack / slash / interact by hitting |
| `ESC` | Pause / return from menus |
| `ENTER` | Continue through story screens |
| `Mouse` | Navigate menus and press buttons |

---

## Key Features

- 4 playable levels loaded from CSV tile maps
- Tile-based collision system
- Solid, collectible, and damage tiles
- Player animations: idle, run, jump, slash, hurt, die
- Camera following and camera shake
- Interactive main menu, level select, pause menu, options menu, Game Over screen
- HUD with lives, time, resources, score, and key status
- Enemies with patrol and attack behavior
- Projectile-based enemies
- Two-phase final boss fight
- Local save/load system using SQLite
- Music and sound effects
- UML diagrams for project architecture

---

## Project Structure

```text
.
├── src/                         # Java source code
├── res/                         # Graphics, audio, and CSV map resources
├── lib/                         # External libraries
│   └── sqlite-jdbc-3.53.1.0.jar
├── uml/                         # PlantUML and SVG diagrams
├── ASSET_CREDITS.md             # Credits and notes for third-party resources
├── LICENSE                      # MIT license for the source code
├── .gitignore                   # Files and folders ignored by Git
└── README.md                    # Project overview
```

---

## Overview

The project is a 2D side-scroller platformer in which the player controls a main character, explores themed levels, avoids traps, collects resources, fights enemies, and progresses through the story.

The game is implemented in Java using:

- `Java AWT` and `Swing` for the window, canvas, and rendering
- `BufferStrategy` for smooth drawing
- `.csv` files exported from Tiled for maps and layers
- PNG sprite sheets and images for characters, tiles, menus, and HUD
- `.wav` files for music and sound effects
- SQLite for saving progress
- PlantUML for architecture documentation

---

## Story

Beyond the known seas lies a place where the winds change without warning, storms appear out of nowhere, and currents seem to have a will of their own. Sailors call it the **Lost Seas**.

Captain **Silas Thorne** sails into this dangerous region with his crew, but his ship is destroyed by a violent storm. Silas wakes up on the shore of an unknown island, surrounded by wreckage from the ship. His crew is scattered, and the only chance of escape is to find his people, gather resources, and make his way back to the sea.

Each level represents a different island in the Lost Seas, with its own climate, traps, and threats.

---

## Levels

### Level 1 — First Landfall

The first island after the shipwreck. This level introduces movement, jumping, resource collection, and trap avoidance.

Important elements:

- wood
- rope
- spikes
- final flag
- carpenter NPC
- resources required to repair the ship

### Level 2 — Frostbite Isle

A frozen island with ice-specific obstacles and more aggressive enemies.

Important elements:

- ice spikes
- ice flag
- Yeti enemies
- Frozen Guardian enemy
- crew NPCs

### Level 3 — Ember Forge

A volcanic island with lava and fire enemies. The player must find the key to advance to level 4.

Important elements:

- lava
- Fire Monster
- breakable objects
- key system
- 3 urns that must be destroyed to obtain the key

### Level 4 — Ruined Castle

The final level of the game, focused on the final boss fight.

Important elements:

- spikes
- boss arena
- Spirit Boss
- two-phase boss fight
- final story sequence

---

## Enemies and Boss Fight

The game uses an enemy system created through `EnemyFactory`, based on the `EnemyType` enum.

Implemented enemy types:

- `FireMonster`
- `Yeti`
- `FrozenGuardian`
- `SpiritBoss`

The final boss appears in level 4. The fight is managed by `SpiritBossFightController` and has two phases. During the fight, the arena is locked, the boss has a health bar in the HUD, and the player must survive until the confrontation is completed.

---

## Scoring System

The score is calculated based on the time remaining at the end of the level.

| Remaining Time | Base Score | Stars |
|---|---:|---:|
| Under 30 seconds | 500 points | 1 star |
| 30-59 seconds | 1000 points | 2 stars |
| 60+ seconds | 2000 points | 3 stars |

Bonus formula:

```text
final score = base score + remaining_time * 10
```

---

## Saving and Loading Progress

The project includes local save support using SQLite.

Relevant classes:

- `DatabaseManager`
- `SaveGame`
- `SaveGameDAO`

Saved data:

- current level
- player position
- number of lives
- amount of wood
- amount of rope
- remaining time
- score

The save file is generated locally:

```text
game_save.db
```

This file should not be uploaded to the repository.

---

## Project Architecture

The project is split into packages, each with a clear responsibility.

```text
src/PaooGame/
├── audio/          # Music and sound effects
├── camera/         # Game camera and player tracking
├── core/           # Game loop, states, transitions, and core logic
├── database/       # SQLite, saving, and loading progress
├── entity/         # Entities, player, NPCs, and enemies
├── graphics/       # Assets, image loading, and sprite sheets
├── input/          # Keyboard and mouse input
├── level/          # Level configurations, spawns, and ramp config
├── map/            # Maps, CSV layers, and tile-based rendering
├── tile/           # Solid, collectible, and damage tiles
├── ui/             # Menus, buttons, HUD, Game Over, Level Complete
├── window/         # Game window
└── Main.java       # Application entry point
```

---

## Design Patterns Used

### State Pattern

Used to separate game screens and their logic.

Relevant classes:

- `GameState`
- `State`
- `AbstractState`
- `MainMenuState`
- `LevelSelectState`
- `StoryState`
- `PlayingState`
- `PauseState`
- `LevelCompleteState`
- `GameOverState`
- `OptionsState`

### Factory Pattern

`EnemyFactory` creates enemies based on values from `EnemyType`.

### Flyweight Pattern

The tile system reuses static objects instead of creating a new object for every map position.

### Centralized Resource Management

The `Assets` class manages images, sprites, tilesets, and GUI elements in one place.

---

## UML Diagrams

The `uml/` folder contains PlantUML diagrams and SVG versions for the main systems of the project.

Included diagrams:

```text
uml/
├── main_architecture.puml
├── core_state_machine.puml
├── entity_hierarchy.puml
├── player_system.puml
├── enemy_system.puml
├── level_map_tile_system.puml
├── ui_menus.puml
└── services_assets_audio_db_input.puml
```

Recommended tools:

- Visual Studio Code
- PlantUML extension
- Graphviz

---

## Authors

Project developed by:

- **[Ivența Rareș](https://github.com/iv3bta)**
- **[Găină Oana-Georgiana](https://github.com/oanageorgiana)**
- **[Ochiană Parascheva-Sabrina](https://github.com/sabrinaochiana)**

---

## License

The source code and original project documentation are distributed under the MIT License. See [`LICENSE`](LICENSE).

Third-party resources such as images, sprites, icons, sounds, fonts, and other assets remain under their original licenses and are not relicensed through this repository. See [`ASSET_CREDITS.md`](ASSET_CREDITS.md).

The `game_save.db` file is generated locally when running the game and should not be uploaded to the repository.

---

## Bibliography / Resources

Resources used for graphics, sprites, visual inspiration, and editing:

- Freepik
- Kenney
- Flaticon
- OpenGameArt
- itch.io
- Pinterest
- Photopea
- Universal LPC Spritesheet Character Generator

For details about third-party resource usage, see [`ASSET_CREDITS.md`](ASSET_CREDITS.md).