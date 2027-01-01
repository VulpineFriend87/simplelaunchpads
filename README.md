<a href="https://modrinth.com/plugin/simplelaunchpads"><img alt="Available on Modrinth" height="56" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/available/modrinth_vector.svg"></a>
<img alt="Works on Paper 1.21+" height="56" src="https://m.v87.eu/u/ZivLkc.svg">
<img alt="Requires Java 21+" height="56" src="https://m.v87.eu/u/WqRMO8.svg">

SimpleLaunchPads will turn any block into a launch pad. Anyone stepping on it will be launched in the direction they're moving (or to a fixed point). They're created and edited in-game via a custom editor.

![Launch](https://github.com/VulpineFriend87/simplelaunchpads/raw/main/images/launch.gif)

## Features

- **In-Game Editor:** see where the players will end up as you're building the pad.
- **Any Block:** pressure plates, slime, slabs or any other block. A pad can have more than one.
- **Free Direction or Fixed Target:** SLP can launch the players in the direction that they are heading or can launch them to a fixed target independently of where they are heading.
- **Accurate Landings:** can get to any point up to 96 blocks away.<br>![Accurate landings](https://github.com/VulpineFriend87/simplelaunchpads/raw/main/images/precision.webp)
- **No Fall Damage:** you land just fine after every launch.
- **Sounds & Particles:** all the sounds and particles in the game are usable.
- **Permissions:** a pad can be used without permissions or be restricted.
- **Folia Support:** works on Paper, Purpur and Folia.

## Create a pad

1. Run `/slp wand`.
2. Right click on a block (or hold right click to select more than one block).
3. Aim at the landing point and right click to place it. Scroll to change the height of the trajectory.
4. Left click to save.
5. Put the wand away and step on the pad.

![Creating a pad](https://github.com/VulpineFriend87/simplelaunchpads/raw/main/images/create.webp)

![Selecting more than one block](https://github.com/VulpineFriend87/simplelaunchpads/raw/main/images/blocks.webp)

## Edit a pad

Right click a pad with the wand to bring up its menu, or use `/slp list` from anywhere to bring up the list.

You can change landing, the height and the direction in the editor, add or remove blocks, change the sound with its volume and pitch, change the particles on the blocks, the launch and the flight, delete the pad or restrict it to players with the `simplelaunchpads.pad.<id>` permission.

![Editing a pad](https://github.com/VulpineFriend87/simplelaunchpads/raw/main/images/edit.webp)

## Editor

Right click to move the landing with your crosshair and right click again to place it. Scroll to change the height of the launch and press F (offhand key) to toggle between free direction and fixed target. Left click to save the pad, shift + left click to cancel.

The path is **green** when it is clear, **yellow** when there are blocks in the way and **red** when the landing is out of reach.

![Editor](https://github.com/VulpineFriend87/simplelaunchpads/raw/main/images/editor.webp)

### Free direction or fixed target

- **Free direction:** players fly in the direction they're moving (always for the same distance). The editor draws a ring where they can land.
- **Fixed target:** Every player ends up on the same spot. The editor draws the path to that spot.

![Free direction](https://github.com/VulpineFriend87/simplelaunchpads/raw/main/images/free.gif)

![Fixed target](https://github.com/VulpineFriend87/simplelaunchpads/raw/main/images/target.gif)

🤸 A free direction with distance 0 is a trampoline.

![Trampoline](https://github.com/VulpineFriend87/simplelaunchpads/raw/main/images/trampoline.gif)

## Particles

Styles are pre-made particles (Electric, Flame or Rainbow). To create your own you select the particle, the colour, the shape and amount for the blocks, the launch and the flight.

The available shapes are square, chase, spiral, wave, circle, fountain and scatter.

![Shapes](https://github.com/VulpineFriend87/simplelaunchpads/raw/main/images/shapes.gif)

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

- Paper 1.21 or newer or forks, like Purpur and Folia
- Java 21 or newer

## Support & Documentation

For more details, view the source code or open an issue on [GitHub](https://github.com/VulpineFriend87/SimpleLaunchPads).

By <a href="https://vulpine.top">Vulpine</a>
