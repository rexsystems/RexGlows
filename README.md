<p align="center">
  <img src=".github/icon.png" alt="RexGlows logo" width="128">
</p>

# RexGlows

Colored player glow for Paper, Purpur, and Folia. Players pick a color in a menu or with `/glow`, and the color works together with TAB, so TAB keeps its prefixes and sorting while the glow shows in the right color.

<p>
  <img src="https://img.shields.io/badge/Minecraft-1.21%2B-62B47A?style=for-the-badge" alt="Minecraft 1.21+">
  <img src="https://img.shields.io/badge/Java-21-blue?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21">
</p>

## Features

- Menu with all 16 glow colors, a rainbow button, and an off button
- One permission per color, plus `rexglows.color.*` and `rexglows.rainbow`
- Rainbow glow that steps through a configurable list of colors
- The choice is saved in the player's own data and comes back on join
- Admins can set or remove anyone's glow with `/glow set`
- Glow can be turned off per world
- TAB integration, with a fallback to RexGlows' own teams when TAB is not installed
- PlaceholderAPI placeholders, and the same placeholders registered straight into TAB

## How the TAB integration works

Minecraft draws the glow outline in the color of the player's scoreboard team. TAB owns those teams when its nametag feature is on, and it blocks other plugins from putting players into teams. That is why most glow plugins only glow white next to TAB.

TAB takes the team color from the last color in the player's nametag prefix. RexGlows uses TAB's API to show the player's normal TAB prefix with the glow color code added at the very end. TAB keeps its own prefix, placeholders, and sorting, and the team color becomes the glow color. With `tab.color-tablist-name: true` the name in the tab list gets the same color. TAB forgets API changes when it reloads or a player reconnects, so RexGlows puts the color back on TAB's load events.

`tab.mode` in `config.yml`:

| Mode | What happens |
|---|---|
| `auto` | TAB's API when TAB is installed with nametags on. Otherwise RexGlows' own teams |
| `api` | Same as `auto` |
| `placeholder` | RexGlows does not touch the prefix. Put `%rexglows_color_code%` at the very end of `tagprefix` in TAB's `groups.yml` |
| `off` | Never use TAB |

Placeholder mode example for TAB's `groups.yml`:

```yaml
_DEFAULT_:
  tagprefix: '%vault-prefix%%rexglows_color_code%'
```

Without TAB, RexGlows keeps one team per color on the main scoreboard and on any custom scoreboard a player is looking at. Folia does not allow plugin scoreboard teams, so on Folia players glow white unless TAB is installed.

The team color also colors the player's name above their head. Minecraft uses one value for both, so the name and the glow always share a color.

## Requirements

- Java 21
- Paper, Purpur, or Folia 1.21+
- TAB 6, optional
- PlaceholderAPI, optional

## Install

1. Put the jar in `plugins/`
2. Restart
3. Edit `plugins/RexGlows/config.yml`
4. Run `/glow reload`

## Commands

| Command | Permission |
|---|---|
| `/glow` | `rexglows.use` |
| `/glow <color>` | `rexglows.use` and `rexglows.color.<color>` |
| `/glow rainbow` | `rexglows.use` and `rexglows.rainbow` |
| `/glow off` | `rexglows.use` |
| `/glow list` | `rexglows.use` |
| `/glow set <player> <color\|rainbow\|off>` | `rexglows.admin` |
| `/glow reload` | `rexglows.reload` |

Aliases: `/rexglows`, `/glows`

Colors: `black`, `dark_blue`, `dark_green`, `dark_aqua`, `dark_red`, `dark_purple`, `gold`, `gray`, `dark_gray`, `blue`, `green`, `aqua`, `red`, `light_purple`, `yellow`, `white`. Codes like `&b` and names like `pink` or `orange` work in commands too.

## Permissions

| Permission | Default |
|---|---|
| `rexglows.use` | everyone |
| `rexglows.color.<color>` | op |
| `rexglows.color.*` | op |
| `rexglows.rainbow` | op |
| `rexglows.admin` | op |
| `rexglows.reload` | op |
| `rexglows.*` | op |

## Placeholders

| Placeholder | Value |
|---|---|
| `%rexglows_color%` | Id of the color on screen, empty when not glowing |
| `%rexglows_color_code%` | Legacy code such as `&b`, empty when not glowing |
| `%rexglows_color_name%` | Configured name of the chosen color |
| `%rexglows_choice%` | Saved choice: a color, `rainbow`, or `none` |
| `%rexglows_glowing%` | `true` or `false` |

`%rexglows_color%` and `%rexglows_color_code%` also work inside TAB without PlaceholderAPI.

## License

Licensed under the [GNU Affero General Public License v3.0](LICENSE).
