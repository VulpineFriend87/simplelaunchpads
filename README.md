<a href="https://modrinth.com/plugin/simplelaunchpads"><img alt="Available on Modrinth" height="56" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/available/modrinth_vector.svg"></a>
<img alt="Works on Paper 1.21+" src="https://img.shields.io/badge/Paper-1.21%2B-white?style=for-the-badge">
<img alt="Requires Java 21+" src="https://img.shields.io/badge/Java-21%2B-white?style=for-the-badge">

SimpleLaunchPads turns any block into a launch pad. Players who step on it are launched in the direction they are moving, or to a fixed point. Pads are created and edited in-game with a wand, and the landing is drawn in particles while you aim.

## Features

- **In-Game Editor:** Aim with the crosshair, scroll for the height, click to save.
- **Any Block:** Pressure plates, slime, slabs, or any other block. A pad can have more than one.
- **Free Direction or Fixed Target:** Launch players where they are heading, or always to the same point.
- **Accurate Landings:** Up to 96 blocks away, without fall damage.
- **Sounds & Particles:** Any sound and particle of the game, chosen in a menu for each pad.
- **Permissions:** A pad can be public or restricted.
- **Folia Support:** Works on Paper, Purpur and Folia.

## Create your first pad

1. Run `/slp wand`.
2. Right click a block. This is the pad.
3. Look at where players land, and right click. Scroll to change the height.
4. Left click to save.

Players are launched in the direction they are moving, as far as the point you chose. To launch everyone to that exact point, press F before step 3.

Step on the pad to try it. Put the wand away first: pads do not launch players who hold it.

For a pad with more blocks, hold right click in step 2 and move the crosshair over them.

## Edit a pad

Right click a pad with the wand to open its menu.

| Button      | Description                                        |
|-------------|----------------------------------------------------|
| Editor      | Landing, height and direction                      |
| Blocks      | Add or remove blocks                               |
| Sound       | Sound, volume and pitch                            |
| Particles   | On the blocks, at the launch and in flight         |
| Permission  | Public, or only with `simplelaunchpads.pad.<id>`   |
| Delete      | Shift + click                                      |

`/slp list` opens the same menus from anywhere.

## Editor controls

| Control            | Description                     |
|--------------------|---------------------------------|
| Right click        | Moves or places the landing     |
| Scroll             | Changes the height              |
| F                  | Free direction or fixed target  |
| Left click         | Saves                           |
| Shift + left click | Cancels                         |

The path is **green** when it is clear, **yellow** when there are blocks in the way, and **red** when the landing is out of reach.

### Free direction or fixed target

- **Free direction:** Players fly in the direction they are moving, always for the same distance. The editor draws a ring where they can land. Players who stand still go straight up.
- **Fixed target:** Every player lands on the same point. The editor draws the path to it.

A free direction with distance 0 is a trampoline.

## Particles

Styles are ready-made particles, such as Electric, Flame or Rainbow. To make your own, choose the particle, color, shape and amount for the blocks, the launch and the flight.

| Shape    | Description                                |
|----------|--------------------------------------------|
| Square   | The outline of the blocks                  |
| Chase    | Lines that run along the outline           |
| Spiral   | Lines that rise around the blocks          |
| Wave     | The outline, moving up and down            |
| Circle   | A circle in each block                     |
| Fountain | Jets from the blocks                       |
| Scatter  | Random points over the blocks              |

The particles on the blocks are hidden while you hold the wand.

## Configuration

| File         | Description                                                    |
|--------------|----------------------------------------------------------------|
| `config.yml` | Messages, wand, style of new pads, fall damage, launch actions |
| `styles.yml` | Styles                                                         |
| `menus.yml`  | Menus                                                          |
| `pads.yml`   | Saved pads                                                     |

Launch actions run on every launch: messages, titles, commands and more. They are documented [here](https://github.com/VulpineFriend87/Actions).

## Commands

| Command       | Description                         |
|---------------|-------------------------------------|
| `/slp`        | Shows plugin info                   |
| `/slp wand`   | Gives the wand                      |
| `/slp list`   | Opens the list of pads              |
| `/slp reload` | Reloads all the files               |

`/simplelaunchpads` works too.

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
- [PlaceholderAPI](https://github.com/PlaceholderAPI/PlaceholderAPI) (optional, for placeholders in launch actions)

## Support & Documentation

For more details, view the source code or open an issue on [GitHub](https://github.com/VulpineFriend87/SimpleLaunchPads).

By <a href="https://vulpine.top">Vulpine</a>
