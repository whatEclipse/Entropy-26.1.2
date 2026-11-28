# Entropy

A Fabric mod for Minecraft **26.1.2** that adds new weapons, a player-to-player contract system, a few foods and sweets, custom music discs, redstone oddities and a large set of building and decoration blocks.

> **Status:** early development (`0.9.4`). Some content is unfinished and may change or be removed between versions.

## Features

### Weapons

| Item | Notes |
|------|-------|
| **Scythe** | Iron-tier weapon with extended reach, sweep attacks and a hoe-style mining ability. Has two exclusive enchantments (see below). |
| **Atlan Trident** | A golden trident that can be thrown and supports Riptide. |
| **Shark Tooth Cleaver** | Short-reach, fast iron-tier blade. Currently marked in-game as not fully implemented. |

#### Scythe

- Netherite level hoe, 10 attack damage, 1782 durability, Epic rarity, repairable with iron.
- 3.5 block attack range, with a sweep attack on full-strength hits.
- Mines blocks in the `mineable/hoe` tag as fast as netherite hoes.
- Can be enchanted with **Beheading** when the [Enchancement](https://modrinth.com/mod/enchancement) mod is installed (the Scythe is included in the `enchancements:beheading_items` tag alongside axes).
  **Enchantments** (Scythe only, max level 1)

- **Spewing**: right-click to launch a blood projectile that deals 12 damage to everything it passes through. It costs you 3 self damage, has a 1 second cooldown, and transfers half the remaining duration of your active potion effects onto the projectile, which applies them to whatever it hits.
- **Reeling**: critical hits pull the target toward you and briefly apply the **Stunned** effect.
#### Stunned effect

A custom status effect applied by Reeling. Stunned mobs drop their target and stop navigating; stunned entities cannot attack or deal damage.

#### Atlan Trident

- Gold material, 10 attack damage, Epic rarity, enchantable like a normal trident.
- Throwable (spawns a `Thrown Atlan Trident` entity) and works with Riptide in water or rain.
- Found in **buried treasure** chests with a 30% chance per chest (**Might change in the future!!**).
### Contracts

Contracts let two players put an agreement in writing.

1. Craft an **Open Contract**: feather + ink sac + paper (shapeless).
2. Write in it and **Bind** it. This records you as the first signer.
3. Another player uses the **Add Witness** button, which turns it into a **Closed Contract** that is read-only and lists both names.
#### Hidden Advancement: *Et tu, Brute?*

### Food

| Item | Shaped / Shapeless | How to get it | Output |
|------|---------------|---------------|--------------|
| **Dripstone Salt** | Shapeless | 2 dripstone blocks | 1 | 
| **Butter** | Shapeless | Milk bucket + salt, or [Farmer's Delight](https://modrinth.com/mod/farmers-delight)  milk bottle + salt | 3 / 1 | 
| **Buttered Bread** | Shapeless | Bread + butter | 2 | 

### Sweets

| Item | Recipe | Output |
|------|--------|--------|
| **Chocolate Egg** | Shapeless: 2 cocoa beans + milk bucket + 2 sugar + egg | 4 |

The mod also adds a **Chiseled Chocolate Egg** and decorative **Chocolate Frog**, **Rat**, **Raven**, **Squirrel** and **Crewmate** blocks (all in the `entropy:chocolate` item tag).

### Music discs

Both discs are crafted by combining any existing music disc with a flower and phantom membrane:

| Disc | Artist | Recipe (shaped) |
|------|--------|-----------------|
| **Delirio** | Gianni Morandi | Rose bush above a music disc above a phantom membrane |
| **Perfect Funeral** | StarbornNebula | Lilac above a music disc (amethyst shards on both sides) above a phantom membrane |

### Mugs

The **Mug** (2 planks over 2 iron nuggets over 2 planks, i.e. `##` / `..` / `##`) is a placeable drinkware block. Right-click it with a bucket or bottle to fill it, and right-click it empty-handed to drink; each fill has up to 3 levels and gives a comparator signal equal to its level.

- Fills: **Lava**, **Milk**, **Water**, **Powder Snow**, **Honey**, **Potion** (keeps the potion's effects) and **Pilk** (milk and a potion).
- Mugs are covered by the `entropy:mugs` block tag.
### Redstone and utility blocks

| Block | Recipe | Notes |
|-------|--------|-------|
| **Stickshift** | Stick above cobbled deepslate | A lever-like gear stick with 7 power levels (0-6, outputting double that as redstone strength). Right-click to shift up, sneak + right-click to shift down. Wall, floor or ceiling mounted. Use a **Skeleton Skull** on it for a surprise. |
| **Equivalence Detector** | `#R#` / `AQA` / `#R#` with cobblestone, redstone, amethyst shards and quartz | Emits a redstone signal while the two blocks at the ends of its axis are the exact same block state. |
| **Brazier** | Iron ingots + coal or charcoal | Light source (level 15) that starts lit. Can hang from a chain/steel bar above it or stand on legs. Extinguish with a shovel, relight with flint and steel, a fire charge or a Fire Aspect item. Waterloggable. |
| **Soul Brazier** | Iron ingots + a soul fire base block | Same as the Brazier but with soul fire. |

### Building blocks

The mod includes a lot of building and decoration blocks, and more are coming in the future!

- **Amethyst Block Set**: Amethyst Bricks (stairs, slab, wall), Amethyst Pillar and Chiseled Amethyst.
- **Cast Iron / Industrial Block Set**: Cast Iron Sheet (stairs, slab, wall), Hull, Support Beam, Crate, Grate (and stairs), Lantern, Door, Porthole Door, **Steel Bar**, **Iron Scaffolding** and the **Verdigris Hull** (made from oxidized copper). Most have stonecutting recipes from iron ingots and from each other.
- **Smooth Stone Sets**: Smooth Calcite and Smooth Tuff (plus bricks, stairs, slabs and walls), Smooth Basalt stairs, slabs and walls, and extra walls for sandstone, red sandstone, andesite, diorite, granite and quartz.
- **Branches**: a branch block for every wood type (oak, spruce, birch, jungle, acacia, dark oak, mangrove, crimson, warped), plus stripped versions. Craft 3 logs in a column into 6 branches. Crimson and warped branches are not flammable.
- **Aquarium Glass**: a thin, waterloggable glass pane that can be placed on any face (2 glass panes + 2 copper ingots, diagonally, makes 3).
- **Layers**: **Moss Layer** and **Snow Layer** (made from moss carpet / snow blocks), thin carpet-like blocks that hug the shape of the block below them.
- **Decoration**: **Giant Acorn Block** and the **Rat Maid Plushie** (purple, white and black wool + string; it honks).
## Requirements

| Dependency | Version |
|------------|---------|
| Minecraft | 26.1.2 |
| Java | 25 or newer |
| Fabric Loader | 0.19.3 or newer |
| Fabric API | required |

**Optional integrations:** [Enchancement](https://modrinth.com/mod/enchancement) ; [Farmer's Delight](https://modrinth.com/mod/farmers-delight) ; [Combat Amenities](https://modrinth.com/mod/combat-amenities)

## Credits

- Author: whatEclipse
- Music: Gianni Morandi ("Delirio"), StarbornNebula ("perfect funeral"). **Music is the property of its respective artists.**
## License

Released under [CC0 1.0 Universal](LICENSE).
 
