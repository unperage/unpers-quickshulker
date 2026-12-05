# Unper's QuickShulker

[English] | [[简体中文]](README.md)

Open containers straight from your inventory

### Requirements

- Minecraft **1.20.6 – 26.3**
- Fabric Loader 0.19.3+

### Download

[**Releases**](https://github.com/unperage/unpers-quickshulker/releases) — pick the jar matching your Minecraft version.

### Supported containers (from quickshulker-multi)

Shulker box · Ender chest · Crafting table · Stonecutter · Anvil · Loom · Smithing table · Grindstone

Each one can be switched off individually

### Keys

| Action | Default | Change it |
|---|---|---|
| Open the held container | `K` | Options → Controls → Key Binds |
| Open the settings screen | `KP +` | same |
| Nested containers (hold) | `Left Shift` | settings |
| Container memory (hold) | `Left Ctrl` | settings |

### Mouse

- Right-click a container in the inventory to open it
- Right-click a container with an item to insert it
- Right-click an empty slot with a container to take an item out
- Hold and drag to move items in bulk

### Optional (off by default)

- **Nested containers** — containers outside the inventory can be opened
- **Container memory** — remembers the layers of nested containers you opened. Hold the key to not execute
- **Static cursor** — puts the cursor back where it was; the "Hold time" slider below sets how long the cursor must stay still first (1–20 ticks, default 2)

ps: Static cursor won't be effective in mobile launcher, because its cursor is drawn.

### Server control

Operators can allow or block each container:

```
/uqs list                              list every container and its state
/uqs set all <true|false>              switch everything at once
/uqs set all_anvil <true|false>        the three anvils (normal / chipped / damaged) as one group
/uqs set all_shulker_box <true|false>  every shulker box as one group
/uqs set item <item> <true|false>      switch a single item
```

Tab completion suggests subcommands, item ids and `true`/`false`. The list is saved to `config/quickshulker-server.properties`.

Both sides must allow it: the server **and** the player locally. Players do not affect each other.

### License

MIT. Based on [kyrptonaught/quickshulker](https://github.com/kyrptonaught/quickshulker), continued by [MoRanpcy/quickshulker](https://github.com/MoRanpcy/quickshulker) and [unperage/unpers-quickshulker](https://github.com/unperage/unpers-quickshulker).
