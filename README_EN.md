# Unper's QuickShulker

English | [[简体中文]](README.md)

Quick container interaction

### Requirements

- Minecraft **1.21.11 – 26.4**
- Fabric Loader 0.19.3+

### Download

[**Releases**](https://github.com/unperage/unpers-quickshulker/releases) — pick the jar that matches your Minecraft version.

### Supported items

Shulker Box · Ender Chest · Bundle · Crafting Table · Stonecutter · Anvil · Loom · Smithing Table · Grindstone · Cartography Table and more

### Key bindings

| Function | Default key |
|---|---|
| Interact with held container | `K` |
| Open config screen | `Numpad +` |
| Allow nested containers | `Left Shift` |
| Allow remembered containers | `Left Ctrl` |

### Added features (compared to vanilla)

- **Allow nested containers** — containers that are not in the inventory can be opened
- **Allow remembered containers** — remember the multiple layers of nested containers you opened; holding the hotkey does not run it
- **Static cursor** — the cursor position returns to its saved position; the slider adjusts how long the cursor's resting position is remembered (default 2 ticks)

ps: the static pointer does not work on mobile launchers, because the pointer is drawn by the game

### Commands

A few operator commands were added; list them with `/uqs`. Non-ops can only use the client command (`/uqsc`).

Settings are stored in `config/quickshulker-server.properties`.

### License

MIT. Based on [kyrptonaught/quickshulker](https://github.com/kyrptonaught/quickshulker), continued by [MoRanpcy/quickshulker](https://github.com/MoRanpcy/quickshulker) and [unperage/unpers-quickshulker](https://github.com/unperage/unpers-quickshulker).
