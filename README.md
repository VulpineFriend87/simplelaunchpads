<a href="https://modrinth.com/plugin/simplelaunchpads"><img alt="Available on Modrinth" height="56" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/available/modrinth_vector.svg"></a>
<img alt="Works on Paper 1.21+" src="https://img.shields.io/badge/Paper-1.21%2B-white?style=for-the-badge">
<img alt="Requires Java 21+" src="https://img.shields.io/badge/Java-21%2B-white?style=for-the-badge">

SimpleLaunchPads adds launch pads to your Minecraft server, with a live in-game editor. Click a block, click where to land, done.

## Features

- **Live Editor:** The path and the landing in particles while you edit.
- **Two Directions:** Free, where the player is moving, or a fixed target.
- **Any Block:** Pressure plates, slime, slabs, or any other block.
- **Multi-Block Pads:** Any number of blocks side by side in one pad.
- **Velocity Based:** Vanilla physics. Players can steer in the air.
- **No Fall Damage:** Players land safely after a launch.
- **Per-Pad Settings:** Direction, blocks, sound, particles and permission for each pad, in a menu.
- **Customizable Actions:** Messages, titles, commands and more on every launch, via `config.yml`.
- **Placeholder Support:** Integrates with PlaceholderAPI.
- **Folia Support:** Works on Paper, Purpur and Folia.

## Creating a pad

1. Run `/slp wand` and hold the wand.
2. Right click the block to launch from. Hold the click and pass over more blocks for a larger pad.
3. Look where to land and right click to place it.
4. Left click to save.

| Control            | Description                                 |
|--------------------|---------------------------------------------|
| Right click        | Picks up or places the landing              |
| Scroll             | Changes the height                          |
| F                  | Free direction or fixed target              |
| Left click         | Saves and leaves the editor                 |
| Shift + left click | Cancels the changes and leaves the editor   |

Shift cancels while the right click is held.

With a free direction, players go where they were moving. The ring shows where they land, the line shows how high they go. Players who stand still are launched straight up. With distance 0 the pad is a trampoline.

## Editing a pad

Right click a pad with the wand to open its settings.

| Setting    | Description                                                                |
|------------|----------------------------------------------------------------------------|
| Editor     | Changes the direction, the distance, the height or the target              |
| Blocks     | Hold right click over blocks next to the pad to add them, right click its blocks to remove them |
| Sound      | Any sound of the game, its volume and its pitch                            |
| Particles  | On the blocks, at the launch and in flight                                 |
| Permission | Public, or restricted to `simplelaunchpads.pad.<id>`                       |
| Delete     | Shift + click to delete the pad                                            |

Each saved pad has its own color, the same for its outline, its path and its landing. The pad in the editor is drawn in these colors:

| Color     | Meaning                                    |
|-----------|--------------------------------------------|
| Green     | The landing can be placed                  |
| Yellow    | Blocks in the way                          |
| Red       | Out of reach, also for saved pads          |

Pads do not launch players who are holding the wand.

### Sounds

Sounds are grouped by category, then by block, mob or item. Left click to choose, right click to listen. Search looks for a name typed in chat.

### Particles

Each of the three places has its own particle, color, shape and amount. The particles on the blocks are hidden while the wand is in hand.

| Shape    | Particles                                          |
|----------|----------------------------------------------------|
| Square   | The line around the blocks                         |
| Chase    | One or two lines that run around the blocks        |
| Spiral   | One or two lines that rise around the blocks       |
| Wave     | The line around the blocks, moving up and down     |
| Circle   | A circle inside each block                         |
| Fountain | Jets from the blocks                               |
| Scatter  | Random points over the blocks                      |

Square, chase, spiral and wave go around the whole pad or around each block. Chase is not available in flight.

Styles set all three at once. Pads keep a copy, so changes to a pad do not change its style. More styles can be added in `styles.yml`.

## Commands

| Command        | Description                                     |
|----------------|-------------------------------------------------|
| `/slp`         | Shows plugin info                               |
| `/slp wand`    | Gives the wand to create and edit pads          |
| `/slp list`    | Opens the list of the pads                      |
| `/slp reload`  | Reloads the configuration, the menus, the styles and the pads |

`/simplelaunchpads` works too.

## Permissions

| Permission                        | Description                                         |
|-----------------------------------|-----------------------------------------------------|
| `simplelaunchpads.admin`          | Grants all SimpleLaunchPads permissions             |
| `simplelaunchpads.edit`           | Allows using the wand, `/slp wand` and `/slp list`  |
| `simplelaunchpads.command.reload` | Allows using `/slp reload`                          |
| `simplelaunchpads.pad.<id>`       | Allows using a pad that requires a permission       |
| `simplelaunchpads.notify`         | Shows available updates on join                     |

## Requirements

- [PlaceholderAPI](https://github.com/PlaceholderAPI/PlaceholderAPI) (optional for placeholder support)

## Support & Documentation

For more details, view the source code or open an issue on [GitHub](https://github.com/VulpineFriend87/SimpleLaunchPads).

By <a href="https://vulpine.top">Vulpine</a>
