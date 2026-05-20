# Echoes of the Lost Seas

**Echoes of the Lost Seas** is a 2D platformer game developed in Java, built on a modular architecture, featuring tile-based maps, sprite animations, a collision system, interactive menus, enemies, a boss fight, audio, and local save support using SQLite.

The game follows **Captain Silas Thorne**, a shipwrecked sailor lost in the Lost Seas, who must recover his crew, repair his ship, and travel through hostile islands in order to return to the sea.

---

## Table of Contents

- [Overview](#overview)
- [Story](#story)
- [Gameplay](#gameplay)
- [Controls](#controls)
- [Implemented Features](#implemented-features)
- [Levels](#levels)
- [Enemies and Boss Fight](#enemies-and-boss-fight)
- [Scoring System](#scoring-system)
- [Saving and Loading Progress](#saving-and-loading-progress)
- [Project Architecture](#project-architecture)
- [Design Patterns Used](#design-patterns-used)
- [Project Structure](#project-structure)
- [Documentation](#documentation)
- [Requirements](#requirements)
- [Running the Project](#running-the-project)
- [UML Diagrams](#uml-diagrams)
- [Authors](#authors)
- [License](#license)
- [Bibliography / Resources](#bibliography--resources)

---

## Overview

The project is a 2D side-scroller platformer in which the player controls a main character, explores themed levels, avoids traps, collects resources, fights enemies, and progresses through the story.

The game is implemented in Java, using:

- `Java AWT` and `Swing` for the window, canvas, and rendering;
- `BufferStrategy` for smooth drawing;
- `.csv` files exported from Tiled for maps and layers;
- sprite sheets and PNG images for characters, tiles, menus, and the HUD;
- `.wav` files for music and sound effects;
- SQLite for saving progress;
- PlantUML for architecture documentation.

The game window resolution is **1280x720**, and the game loop aims to run close to **60 FPS**.

---

## Story

Beyond the known seas lies a place where the winds change without warning, storms appear out of nowhere, and currents seem to have a will of their own. Sailors call it the **Lost Seas**.

Captain **Silas Thorne** sails into this dangerous region with his crew, but his ship is destroyed by a violent storm. Silas wakes up on the shore of an unknown island, surrounded by wreckage from the ship. His crew is scattered, and the only chance of escape is to find his people, gather resources, and make his way back to the sea.

Each level represents a different island in the Lost Seas, with its own climate, traps, and threats.

---

## Gameplay

The player controls the main character in a 2D platforming environment. The objective is to cross each level and reach the final goal in order to unlock the next stage of the story.

Throughout the game, the player must:

- move and jump over obstacles;
- avoid traps such as spikes, dangerous ice, and lava;
- collect resources such as wood and rope;
- fight enemies;
- use attacks to defeat enemies or destroy objects;
- manage the remaining time in each level;
- save progress when needed;
- reach the end of each island.

---

## Controls

| Key / Input | Action |
|---|---|
| `A` or `←` | Move left |
| `D` or `→` | Move right |
| `W` or `↑` | Jump |
| `SPACE` | Attack / slash / interact by hitting |
| `ESC` | Pause / return from certain menus |
| `ENTER` | Continue through story screens |
| `Mouse` | Navigate menus and press buttons |

---

## Implemented Features

- fixed game window, `1280x720`;
- game loop with separate update and draw logic;
- rendering using `Canvas` and `BufferStrategy`;
- main menu with interactive buttons;
- level selection menu;
- story screens between levels;
- options menu for music and sound effects;
- pause menu with resume, replay, save, and home options;
- Game Over screen;
- Level Complete screen with score and stars;
- 4 levels loaded from CSV files;
- system for solid, collectible, and dangerous tiles;
- map collision system;
- ramp collision for sloped areas;
- camera that follows the player;
- camera shake effect;
- animated player with states such as idle, run, jump, slash, hurt, and die;
- life system: 3 lives for levels 1-2 and 5 lives for levels 3-4;
- temporary invulnerability after taking damage;
- knockback after being hit;
- automatic resource collection;
- HUD with time, lives, resources, and key status;
- timer for levels 1-3;
- level 4 has no timer and focuses on the boss fight;
- enemies with patrol and attack AI;
- projectiles for certain enemies;
- final boss with two phases;
- saving and loading progress using SQLite;
- audio system for menu music, level music, and sound effects;
- UML diagrams for architecture documentation.

---

## Levels

### Level 1 — First Landfall

The first island after the shipwreck. This level introduces the basic mechanics: movement, jumping, resource collection, and trap avoidance.

Important elements:

- wood;
- rope;
- spikes;
- final flag;
- carpenter NPC;
- resources required to repair the ship.

### Level 2 — Frostbite Isle

A frozen island with ice-specific obstacles and more aggressive enemies.

Important elements:

- ice spikes;
- ice flag;
- ice-themed decoration;
- Yeti enemies;
- Frozen Guardian enemy;
- NPCs representing crew members.

### Level 3 — Ember Forge

A volcanic island with lava and fire enemies. In order to advance to level 4, the player must find the key.

Important elements:

- lava;
- fire flag;
- Fire Monster;
- breakable objects;
- key system;
- 3 urns that must be destroyed to obtain the key;
- access to level 4 is blocked if the key has not been collected.

### Level 4 — Ruined Castle

The final level of the game. It has a ruined castle theme and introduces the final confrontation.

Important elements:

- spikes;
- chest layer;
- boss fight area;
- Spirit Boss;
- two-phase boss fight;
- story ending after defeating the boss.

---

## Enemies and Boss Fight

The game uses an enemy system created through `EnemyFactory`, based on the `EnemyType` enum.

Implemented enemy types:

- `FireMonster`;
- `Yeti`;
- `FrozenGuardian`;
- `SpiritBoss`.

### Fire Monster

Appears in level 3 and patrols volcanic areas. It can deal contact damage and uses dedicated animations.

### Yeti

Appears in level 2 and works as a patrol enemy in the ice area.

### Frozen Guardian

Also appears in level 2 and represents a more dangerous enemy specific to the frozen area.

### Spirit Boss

The final boss appears in level 4. The fight is managed by `SpiritBossFightController` and has two phases:

1. the appearance and initial attack phase;
2. the final phase inside the boss arena.

During the fight, the arena is locked, the boss has a health bar in the HUD, and the player must survive its attacks until the confrontation is completed.

---

## Scoring System

The score is calculated based on the time remaining at the end of the level.

| Remaining Time | Base Score | Stars |
|---|---:|---:|
| under 30 seconds | 500 points | 1 star |
| between 30 and 59 seconds | 1000 points | 2 stars |
| at least 60 seconds | 2000 points | 3 stars |

The following bonus is added to the base score:

```text
final score = base score + remaining_time * 10