# Requirements — working list

A first pass to react to. Three questions per block: what it does today, what Create's own
blocks would make us expect, and what else it could do besides its one stage.

## What exists

| Block / item | Works today | Missing outright |
|---|---|---|
| Knocking box | kills tagged mobs; loot to its inventory, or carcass onto a hook above | texture, sounds, crafting recipe, loot table |
| Drag chain | built shaft to shaft, 45° slopes, bends, extend by one, hooks cycle, moving links and sprockets | placement preview, crafting/cost rules, loot table, casing |
| Hook | added by hand to a chain block | texture, any way to add or remove hooks automatically |
| Hide puller | dead cow → leather + skinned cow, holds the hook | model, texture, recipe, loot table |
| Eviscerator | skinned cow → offal + dressed cow | model, texture, recipe, loot table |
| Carcasses | four items, posed vanilla cow on a hook, F3+T pose tuning | dressed cow and skeleton poses, a look when dropped |
| Saw stages | breaking and boning via `create:cutting` | yield numbers |
| Drain, blood, mess | designed only | everything |

None of our blocks has a loot table, so all of them currently drop nothing when broken.

## Create parity

What a player expects of any Create block, against ours. ✓ done, – not needed, blank to do.

| | Knocking box | Drag chain | Hide puller | Eviscerator |
|---|---|---|---|---|
| Crafting recipe | | | | |
| Loot table (drops itself) | | | | |
| Goggle tooltip (speed, stress, contents) | | | | |
| Wrench: rotate / sneak-dismantle | | | | |
| Ponder scene | | | | |
| Sounds | | | | |
| Stress impact and min speed in config | | | | |
| Item description tooltip | | | | |
| JEI category for its process | | – | | |
| Schematicannon can place it | | | | |
| Comparator output | | | | |
| Display Link source | | | | |
| Moves on a contraption, or refuses cleanly | | | | |
| Flywheel instance rather than a renderer | – | | – | – |

### Drag chain against the belt

The belt is the nearest Create equivalent, so the closest bar to measure against.

- Placement preview line while connecting. *Planned.*
- Casing: right-click a section with andesite or brass casing to enclose it; wrench removes it.
- Dyeing the chain.
- Hand interaction: right-click a hook with an item to hang it, empty hand to take it.
- Funnels and chutes insert onto and take off hooks (a funnel against a chain block works for the
  hook in that block today, unverified in play).
- Processing on the line: an encased fan blowing across hooks smokes, washes or blasts what hangs
  there — smoked carcasses for free; a deployer reaching a hook.
- Speed-dependent behaviour: belts have a top speed; a chain run probably wants a cap too.
- Breaking any block takes down the whole route and returns chains, hooks, loads and shafts. ✓

## Gaps in the line

- **A hanger.** Sits on top of an inventory and loads its contents onto passing empty hooks. The
  knocking box then only needs an inventory, and anything with an inventory can feed the chain.
- **An unhooker.** The reverse: takes the load off a passing hook into the inventory beneath, so a
  run can end in a vault rather than dropping its cargo.
- **Hook supply.** A way to add and remove hooks without a player: a block that dispenses hooks
  onto an empty stretch, and one that collects them.
- **Hook spacing.** A scroll value on the controller, like a belt's or a mechanical arm's
  settings, so hooks can be spaced to match stations.

## Off-label behaviour

Every block should do something sensible, or at least funny, with input it was not built for.
Seeds:

| Block | Off-label input | Result |
|---|---|---|
| Hide puller | live mob | it dies, mess everywhere, poor yield |
| Hide puller | live sheep | shorn rather than skinned |
| Hide puller | player beneath | pulls off their chestplate |
| Eviscerator | unbled carcass | far more mess than usual |
| Eviscerator | pumpkin | carved, seeds out |
| Eviscerator | fish | gutted: bone meal and the fish |
| Knocking box | untagged mob | refuses it and pushes it back out |
| Knocking box | baby animal | refuses it |
| Drag chain | any item | carries it — lanterns, banners, Create packages |
| Hook | used on a fence or chain block | hangs something for show, or for ageing |

There is a tension to settle with the design's *no gore* line. "Dies horribly" can be all sound,
particles and blood in the drain, or it can be visible. The box keeps its killing off-screen;
the stages may not need to.

## Open

- How carcasses are handled in general — Zoe has thoughts.
- What *mess* is mechanically: a fluid, a block, a decal, a debuff on the room?
- Whether the bleed rail is a passive property of the dead cow or a block the cow hangs over.
