# Optional datapacks

These datapacks are not part of the mod jar. Add one only if you want it.

## no-waystones

Towers generate without a waystone at the top. Everything else in the tower stays the same.

Use it if you do not have the Waystones mod, or if you do have it but do not want waystones in the towers.

If you use Wraith Waystones (`fwaystones`), you do not need this: towers use its waystone when it is the only waystone mod installed. With both mods, pick one with `preferredWaystoneMod` in `config/totw_modded-common.toml`. This datapack still removes the waystone in either case.

### How to install

- New world: on the world creation screen, open More, then Data Packs, and drop the zip in.
- Existing world or server: put the zip in the `datapacks` folder inside the world folder (`<world>/datapacks`), then restart or run `/reload`.

Add it before the towers are generated. Towers that already exist in the world stay as they are. Only towers in new, unexplored chunks change.

### Write your own swap

The mod marks the tower waystones with the block tag `totw_modded:tower_waystones`. The file `data/totw_modded/worldgen/processor_list/waystone_swap.json` decides what happens to those blocks.

To put a different block there instead of air, copy this datapack and change `output_state`. For example:

```json
"output_state": {
    "Name": "minecraft:lodestone"
}
```

To match other waystone-like blocks too, add your own `data/totw_modded/tags/blocks/tower_waystones.json` with `"replace": false` and the extra block ids. Note: a waystone is two blocks tall and each half is swapped on its own, so a one-block replacement like lodestone shows up twice, stacked.
