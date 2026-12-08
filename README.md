# GEM BREAKERS: THE ENCANTADIA QUEST

A 2D brick-breaker adventure game inspired by the elemental world of *Encantadia*, built with **Java Swing and AWT**.
Guide the Brilyante (the gem orb) with the Sang'gre Paddle, shatter cursed elemental bricks, defeat the four Elemental
Guardians, and restore the balance of Encantadia.

> OOP 101 Final Project

## Team

| Member | Role |
|---|---|
| Grace C. Revadenera | Project Leader / Game Designer |
| Reggie B. Magbuhos | Java, OOP Account Management Developer |
| Angelica D. Bergado |  QA Tester / Documentation Lead |
| Rob Joseph B. Javier | Grapic Developer / UI/UX Designer |
| Khent Azlee H. Capuno | Gameplay Developer |
| Adrian B. Coredero | Testing and Debugging Assistant |

Repository link: [https://github.com/Rykoshay/GemBrickBreakers]

## Game modes

- **Story Mode**: 12 levels across four realms (Lireo, Adamya, Hatoria, Sapiro). A Guardian boss waits at levels 3, 6, 9
  and 12. Includes a full storyline with character dialogue, gems to restore, and a victory ending.
- **Endless Mode**: waves that never stop. The 12 levels repeat but every round is harder (faster Brilyante, more brick
  rows, tougher Guardians). You gain an extra life every 4th wave. Your best wave and score are saved separately.

## Features

- Four elemental bricks with different effects: **Fire** (burns one random neighboring brick), **Wind** (slows the
  Brilyante), **Water** (bonus energy and a chance of chain reaction), **Earth** (needs three hits and cracks).
- Power Crystals: **Three Gems** (Multi-Ball) and **Sang'gre Shield**.
- Combo multiplier (x1 to x4), moving obstacles, and falling dark orbs.
- Four monster bosses with health bars: **Bathalumang Ether** (black serpent, Lireo), **Mitena** (Adamya), **Hagorn** (king of Hatoria)
  and **Gargan** (Sapiro).
- Each realm has its own color and detailed scenery: Lireo (blue, floating islands), Adamya (green, ancient forest),
  Hatoria (red, volcano and lava), Sapiro (yellow, golden canyon and temple ruins), with animated effects.
- Player accounts with **Create, Read, Update, Delete, Login and Logout**, saved to a local file. Guest mode is available.
- **Heroes and Paddles**: each Sang'gre (Amihan, Pirena, Alena, Danaya) comes with her own paddle and passive ability. Amihan is
  free; the others are unlocked with gems. Selecting a hero equips her paddle (for example, Pirena's Brilyante of Fire Paddle
  is faster and her Fire bricks burn two neighbors).
- Magical Upgrades (six upgrades) bought with coins.
- Story and Endless leaderboards, world map, achievements on the victory screen.
- Background music, a different sound effect for each action, volume sliders, fullscreen (F11), and a layout that adapts
  to wide screens.

## Requirements

- **JDK 11 or newer** (developed and tested on JDK 21). No external libraries or dependencies.
- The file `background_song.wav` must stay next to the `.java` files (the game still runs without it, just silently).

## How to run

**Command line** (inside the project folder):

```
javac -encoding UTF-8 *.java
java GemBreakersMain
```

**IntelliJ IDEA / Eclipse / VS Code**: create a new Java project, copy all `.java` files and `background_song.wav` into
the source folder (default package), then run `GemBreakersMain`.

## Controls

| Key / input | Action |
|---|---|
| A / D or Left / Right | Move the paddle |
| Mouse or touch drag | Move the paddle |
| SPACE, ENTER or click | Release the Brilyante, continue story |
| ESC | Pause / go back / skip story |
| R | Retry after Game Over |
| F11 or Alt+Enter | Toggle fullscreen |

## Project structure

| File | Purpose |
|---|---|
| `GemBreakersMain.java` | Program entry point, creates the window |
| `GamePanel.java` | Game loop, input, collisions, game logic, states |
| `Ui.java`, `Screens.java`, `Scenes.java`, `Hud.java` | All drawing: menus, HUD, story scenes, overlays |
| `Bricks.java` | `Brick` and the elemental brick subclasses, `BossBrick` |
| `Entities.java` | `Ball`, `Paddle`, `PowerUp`, `Hazard`, `Particle`, `MovingObstacle`, ... |
| `Levels.java` | `LevelManager` (level layouts), `Story` (storyline), `Msg` (messages) |
| `Accounts.java` | `Account` and `AccountManager` (CRUD, login, file storage) |
| `Heroes.java` | The four Sang'gre and the queen, drawn in code; champion data and perks |
| `Meta.java` | Upgrade data |
| `Audio.java` | Audio mixer, music and generated sound effects |
| `Core.java` | Enums (`GameState`, `Element`), `Settings`, `Config` |
| `Cache.java` | Image cache that keeps rendering fast |

## OOP concepts applied

| Concept | Where in the code |
|---|---|
| Classes and objects | `Ball`, `Paddle`, `PowerUp`, `Hazard`, `Account`, `Card`, ... |
| Constructors | `Paddle(widthMul, speedMul, skin)`, `BossBrick(realm, hpScale)`, `Account(...)` |
| Encapsulation | Private fields with getters/setters in `Account`, `Paddle` and `Brick` (`damage()` controls `hp`) |
| Inheritance | `FireBrick`, `IceWindBrick`, `WaterBrick`, `EarthBrick`, `BossBrick` extend the abstract `Brick` |
| Polymorphism | Each brick overrides `onDestroyed()` / `onDamaged()`; `GamePanel` calls them through the `Brick` type |
| Methods and object interactions | `GamePanel` coordinates balls, paddle, bricks, power-ups and accounts |

## Data files

The game creates `gembreakers_players.txt` (accounts; passwords are stored as SHA-256 hashes) and
`gembreakers_settings.txt` (volume, difficulty, effects) in the folder where it is run. They are listed in `.gitignore`.

## Acknowledgments

- Music: "Encantadia: Opening Theme Song" by Jason Sumalinog.
- Encantadia is the property of its respective owners. This is a fan-inspired school project that uses original code-drawn visuals.
- AI assistance: the project was developed with the help of Claude (Anthropic). The team is responsible for understanding
  and being able to explain the code.
