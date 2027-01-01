<a href="https://modrinth.com/plugin/simplelaunchpads"><img alt="Available on Modrinth" height="56" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/available/modrinth_vector.svg"></a>
<img alt="Works on Paper 1.21+" src="https://img.shields.io/badge/Paper-1.21%2B-white?style=for-the-badge">
<img alt="Requires Java 21+" src="https://img.shields.io/badge/Java-21%2B-white?style=for-the-badge">

SimpleLaunchPads turns any block into a launch pad. Players who step on it are launched in the direction they are moving, or to a fixed point. Pads are created and edited in-game with a custom editor.

## Features

- **In-Game Editor:** See where players will land while you build a pad.
- **Any Block:** Pressure plates, slime, slabs, or any other block. A pad can have more than one.
- **Free Direction or Fixed Target:** Launch players where they are heading, or always to the same point independently of where they are heading.
- **Accurate Landings:** Reach any point up to 96 blocks away.
- **No Fall Damage:** Players land safely after every launch.
- **Sounds & Particles:** Any sound and particle of the game.
- **Permissions:** A pad can be usable without permissions or restricted.
- **Folia Support:** Works on Paper, Purpur and Folia.

## Create a pad

1. Run `/slp wand`.
2. Right click a block (or hold right click to select more than one block).
3. Aim at the landing point and right click to place it. Scroll to change the height.
4. Left click to save.
5. Put the wand away and step on the pad.

## Edit a pad

Right click a pad with the wand to open its menu, or open it from anywhere with `/slp list`. You can change landing, height and direction in the editor, add or remove blocks, change the sound with its volume and pitch, change the particles of the blocks, the launch and the flight, delete the pad, or restrict it to players with the `simplelaunchpads.pad.<id>` permission.

## Editor

Right click to move the landing with your crosshair and right click again to place it. Scroll to change the height of the launch, and press F (offhand key) to switch between free direction and fixed target. Use left click to save the pad and shift + left click to cancel.

The path is **green** when it is clear, **yellow** when there are blocks in the way, and **red** when the landing is out of reach.

### Free direction or fixed target

- **Free direction:** Players fly in the direction they are moving, always for the same distance. The editor draws a ring where they can land. Players who stand still go straight up.
- **Fixed target:** Every player lands on the same point. The editor draws the path to it.

🤸 A free direction with distance 0 is a trampoline.

## Particles

Styles are ready-made particles, such as Electric, Flame or Rainbow. To make your own, choose the particle, color, shape and amount for the blocks, the launch and the flight.

The available shapes are square, chase, spiral, wave, circle, fountain and scatter.

## Configuration

| File         | Description                                    |
|--------------|------------------------------------------------|
| `config.yml` | Messages, wand, style of new pads, fall damage |
| `styles.yml` | Styles                                         |
| `pads.yml`   | Saved pads                                     |

## Commands

| Command       | Description                         |
|---------------|-------------------------------------|
| `/slp`        | Shows plugin info                   |
| `/slp wand`   | Gives the wand                      |
| `/slp list`   | Opens the list of pads              |
| `/slp reload` | Reloads all the files               |

Every command is also available as `/simplelaunchpads`.

## Permissions

| Permission                        | Description                                  |
|-----------------------------------|----------------------------------------------|
| `simplelaunchpads.admin`          | Grants all SimpleLaunchPads permissions      |
| `simplelaunchpads.edit`           | Allows creating and editing pads             |
| `simplelaunchpads.command.reload` | Allows using `/slp reload`                   |
| `simplelaunchpads.pad.<id>`       | Allows using a restricted pad                |
| `simplelaunchpads.notify`         | Shows available updates on join              |

## Requirements

- Paper 1.21 or newer, Purpur or Folia
- Java 21 or newer

## Support & Documentation

For more details, view the source code or open an issue on [GitHub](https://github.com/VulpineFriend87/SimpleLaunchPads).

By <a href="https://vulpine.top">Vulpine</a>
