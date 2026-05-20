# UML Diagrams and Required Extensions

This section documents the UML diagrams included in the `uml/` folder and explains how to view them using PlantUML and Graphviz.

The diagrams are written in PlantUML format (`.puml`). PlantUML is used to describe UML diagrams as text, while Graphviz is used by PlantUML to render several diagram types, especially class diagrams, package diagrams, component-style diagrams, and dependency graphs.

---

## Required tools

To open and preview the diagrams locally, install the following tools:

| Tool | Purpose |
|---|---|
| Visual Studio Code | Code editor used to open the project and preview the diagrams |
| PlantUML VS Code extension | Adds PlantUML preview support for `.puml` files |
| Graphviz | Required by PlantUML to generate graph layouts |

---

## Recommended VS Code extensions

Install these extensions from the VS Code Extensions panel:

### 1. PlantUML

Extension name:

```text
PlantUML
```

Publisher:

```text
jebbs
```

This is the main extension required for previewing `.puml` files directly inside VS Code.

### 2. Graphviz Preview

Extension name:

```text
Graphviz Preview
```

This extension is optional, but useful if the project later contains `.dot` or `.gv` Graphviz files directly.

For the current project, the important part is still installing Graphviz on the system, because PlantUML uses it internally.

---

## Installing Graphviz

Graphviz is required for PlantUML diagram layout generation.

### Windows

1. Download and install Graphviz.
2. During installation, enable the option that adds Graphviz to the system `PATH`.
3. Restart VS Code after installing it.
4. Check the installation in a terminal:

```bash
dot -V
```

If the command prints a Graphviz version, the installation is correct.

### Linux

On Ubuntu/Debian:

```bash
sudo apt update
sudo apt install graphviz
dot -V
```

### macOS

Using Homebrew:

```bash
brew install graphviz
dot -V
```

---

## How to preview the diagrams in VS Code

1. Open the project folder in VS Code.
2. Open any file from the `uml/` folder, for example:

```text
uml/main_architecture.puml
```

3. Open the PlantUML preview:

```text
Alt + D
```

or open the Command Palette and run:

```text
PlantUML: Preview Current Diagram
```


---

## UML folder structure

The UML documentation is stored here:

```text
uml/
├── core_state_machine.puml
├── enemy_system.puml
├── entity_hierarchy.puml
├── level_map_tile_system.puml
├── main_architecture.puml
├── player_system.puml
├── services_assets_audio_db_input.puml
└── ui_menus.puml
```

Each file focuses on a specific part of the project, so the diagrams are easier to read than one huge diagram containing the entire codebase.

---

## Diagram overview

### `main_architecture.puml`

This is the main architecture diagram of the project.

It shows the major packages and how they depend on each other:

- `core`
- `window`
- `input`
- `level / map / tile`
- `entities`
- `ui`
- `graphics / assets`
- `audio`
- `database`

Use this diagram first when trying to understand the project structure. It gives a high-level view of how the main systems are connected without going too deep into implementation details.

---

### `core_state_machine.puml`

This diagram explains the game state system.

It shows how the game moves between screens and states such as:

- main menu
- level selection
- options
- story screen
- playing state
- pause state
- level complete state
- game over state

It also shows the relationship between `Game`, `GameState`, `State`, `AbstractState`, and the concrete state classes.

This diagram is useful for understanding how the game loop decides what should be updated and rendered at a specific moment.

---

### `entity_hierarchy.puml`

This diagram shows the inheritance structure of the game entities.

It starts from the base `Entity` class, then shows how `LivingEntity`, `Player`, `Enemy`, and enemy subclasses are connected.

Main elements shown:

- `Entity`
- `LivingEntity`
- `Player`
- `Enemy`
- `PatrolEnemy`
- `FireMonster`
- `FrozenGuardian`
- `Yeti`
- `SpiritBoss`
- `Npc`
- `NpcManager`

This diagram is useful for understanding which classes share common behavior, such as position, collision bounds, health, movement, gravity, and rendering.

---

### `player_system.puml`

This diagram focuses only on the player-related system.

It shows how `Player` is connected to helper classes such as:

- `PlayerAnimator`
- `PlayerInventory`
- `PlayerSoundController`
- `PlayerBoundaryHandler`
- `Camera`
- `HUD`

The diagram explains that the player is not just one isolated class. It depends on animation, inventory management, sound effects, camera movement, boundary handling, and HUD rendering.

This diagram is useful when working on player movement, attacks, animations, lives, resources, or camera behavior.

---

### `enemy_system.puml`

This diagram documents the enemy system.

It shows the base `Enemy` class and the specific enemy types created through `EnemyFactory` and `EnemySpawn`.

Main elements shown:

- `Enemy`
- `EnemyFactory`
- `EnemySpawn`
- `EnemyType`
- `PatrolEnemy`
- `FireMonster`
- `FrozenGuardian`
- `Yeti`
- `SpiritBoss`
- enemy animators
- enemy projectiles
- boss fight controller

This diagram is useful for understanding how enemies are spawned, how different enemy types inherit shared behavior, and how special enemies use their own animation or projectile systems.

---

### `level_map_tile_system.puml`

This diagram explains how levels, maps, layers, and tiles are organized.

It shows the connection between:

- `LevelManager`
- `LevelConfig`
- `RampConfig`
- `GameMap`
- `MapLoader`
- `ObjectLayer`
- `Tile`
- `GroundTile`
- `CollectibleTile`
- `DamageTile`
- `EnemySpawn`

This diagram is useful for understanding how CSV map files are loaded, how tile layers are separated, how collision is checked, and how collectible or damaging tiles are represented.

It is one of the most important diagrams for map loading and level logic.

---

### `ui_menus.puml`

This diagram documents the menu and HUD system.

It shows how UI classes depend on buttons, input managers, audio, the game window, and player data.

Main elements shown:

- `MenuButton`
- `PauseMenu`
- `GameOverMenu`
- `LevelCompleteMenu`
- `LevelSelectMenu`
- `OptionsMenu`
- `HUD`
- `MouseManager`
- `KeyManager`
- `AudioManager`
- `GameWindow`
- `GameState`

This diagram is useful for understanding how menus react to mouse input, how buttons are reused, and how the HUD displays gameplay information.

---

### `services_assets_audio_db_input.puml`

This diagram shows the support systems used by the game.

It groups together systems that are not gameplay entities, but are still required by the project:

- graphics loading
- sprite sheet handling
- keyboard input
- mouse input
- audio playback
- database save/load logic
- game window creation

Main elements shown:

- `Assets`
- `ImageLoader`
- `SpriteSheet`
- `KeyManager`
- `MouseManager`
- `AudioManager`
- `MusicPlayer`
- `SoundEffectPlayer`
- `DatabaseManager`
- `SaveGame`
- `SaveGameDAO`
- `GameWindow`

This diagram is useful for understanding the infrastructure behind the game: how images are loaded, how sound is played, how input is handled, and how save data is stored.

---

## Recommended order for reading the diagrams

For the clearest understanding, read the diagrams in this order:

1. `main_architecture.puml`
2. `core_state_machine.puml`
3. `entity_hierarchy.puml`
4. `player_system.puml`
5. `enemy_system.puml`
6. `level_map_tile_system.puml`
7. `ui_menus.puml`
8. `services_assets_audio_db_input.puml`

This order starts from the general architecture and then moves toward specific systems.

---