# SopUpgradablePickaxe

Upgradeable pickaxe plugin with per-block levels, PlaceholderAPI support, and BlockHardness integration.

## Features

- Persistent per-player upgrade levels
- Custom upgradeable pickaxe item
- Per-block speed and price configuration
- PlaceholderAPI expansion
- Optional MMOItems durability handling
- Right-click upgrade command hook

## Requirements

- Paper / Spigot `1.21.1`
- `SopLib`
- `BlockHardness`

Optional:

- `PlaceholderAPI`
- `MMOItems`

## Command

`/sopupgradablepickaxe`

Examples:

- `/sopupgradablepickaxe reload`
- `/sopupgradablepickaxe addLevel <player> <block> [level]`
- `/sopupgradablepickaxe removeLevel <player> <block> [level]`
- `/sopupgradablepickaxe setLevel <player> <block> <level>`

## Permission

- `sopupgradablepickaxe.admin`

## Notes

- The plugin currently keeps its existing NBT-based item logic.
- `SopLib` is used as a required shared dependency for common text handling.
