# Create: Farm to Factory — design

A Create add-on about industrial animal agriculture. Live animals are penned and sorted upstream;
one machine converts an animal into an object; everything downstream is items moving through
machines. The register is deadpan industrial — real trade terminology throughout, brass and steel
machinery — while the visuals stay cartoony, because a legible joke reads better on a moving line
than a faithful carcass does, and because the real vocabulary is unsettling enough on its own
without the models helping.

Cattle first. Pigs and sheep later.

## Principles

**Entities upstream, items downstream, one membrane.** Everything before the knocking box is live
animals. Everything after is items in Create's world. The knocking box is the only place one
becomes the other, which is also how a real plant is laid out: the yard and the factory meet at
the kill floor.

**Three layers, because of drainage.** The chain runs overhead, stations and belts sit at floor
level, fluids run below. This is not decoration — it is why real kill floors are shaped the way
they are, and it is the one arrangement that lets a carcass drain while it travels. It also makes
a cross-section of the line readable at a glance, which is unusual for a Create factory.

**Only add a block where Create lacks the verb.** Create's saw already cuts, its basin and mixer
already render, its belts already index, its funnels and tunnels already sort. Where a stage maps
onto one of those, it is a recipe and not a block. See [pipelines.md](pipelines.md) for the fuller
form of this argument.

**In-world optimisation over blocks.** Lining stations up under the chain, spacing them for
throughput, routing three output streams away from one station — that is the game. None of it
needs a block from us.

**Interop is built, not inherited.** A bespoke conveyor is a closed world unless the bridges are
designed deliberately: funnels must reach it, belts must feed and drain it, and a player must be
able to pull a half-dressed carcass off the line for something we never thought of.

**A fidelity budget.** A stage survives only if it earns a decision, a branch, a timing or a
byproduct. One-in-one-out ceremony gets merged.

**Blocks do not dictate the factory's shape.** A machine may render larger than the block it
occupies — Create does this freely — and a multiblock is fine where it fits Create's idiom. What
is ruled out is a machine whose footprint forces the layout around it, a rotating carousel being
the example, because the point of a line is that the player chooses its shape.

**We bulk-process; we don't cook.** Our recipes are the ones a factory runs in bulk: killing,
dressing, breaking, rendering, curing, pressing, canning. Culinary end products belong to the food
mods, Farmer's Delight above all, which we assume a player of this mod also has. Where one of them
already has an item, ours is the same item, not a duplicate, and where one has the better recipe,
we use theirs. Ingredients we need but don't make ourselves yet, salt for now, arrive through
those mods.

**Corpses carry stats.** A corpse knows its condition (clean, or damaged by whatever killed or
mishandled it), when it died, and how much blood is left in it. Those decide its yields, the mess
it makes and when it spoils, so a well-run plant pays and a careless one rots.

## The cattle line

A cross-section of the line, which is the clearest way to see it:

```
  c c c c c c c c c c c c c      chain, overhead; hooks dip half a block below it
  : : : : : : : : : : : : :      the gap: carcasses hang through it
  B B         s   s   s          knocking box (one block, drawn two tall) │ stages
  B B         f   f   f          funnel (routes output) or tunnel (conceals)
  ▲   d d d d d d d d d d d      drain, catching fluids along the floor
  b   └ bleed rail ┘             belt feeding live animals in
```

A hanging carcass fills a column three blocks tall below the chain, so machines along the line sit
**one block below the chain**, not directly under it, and reach the middle of the carcass rather
than its feet. The knocking box is a single block drawn two blocks tall, sitting half a block proud
above and below its own space, so that its top meets the bottom of a hook.

Everything is suspended from the chain except the drain and the feed belt, so the floor stays
clear. A stage hangs from a chain block and reaches down over the carcass; beneath each stage is
one slot that takes either a **funnel**, which routes and filters the solid output, or a
**tunnel**, which merely closes the underside. That is Create's own belt-attachment pattern,
inverted. The drain is a contiguous floor run rather than one block per stage, so it catches
whatever falls anywhere — fluids do not have to line up with stations the way solids do.

| stage | block | takes | product | leaves |
|---|---|---|---|---|
| stunning | **knocking box** (ours) | live animal | — | beef carcass |
| hide | **hide puller** (ours) | beef carcass | leather | skinned carcass |
| evisceration | **eviscerator** (ours) | skinned carcass | offal | dressed carcass |
| breaking | Mechanical Saw, `create:cutting` | dressed carcass | raw beef | frame |
| boning | Mechanical Saw, `create:cutting` | frame | bones | — |
| rendering | Basin + Mixer + heat, `create:mixing` | bones + offal | tallow, bone meal | — |

Blood is not a stage. It belongs to the **dead cow**: the box sticks the animal off-screen, and the
carcass bleeds as it rides the chain, as it does in a real plant, where a stuck animal hangs on a
**bleed rail** for several minutes before anything else is done to it. A drain under that stretch
collects the blood. Players choose how long the bleed rail is, and the choice has teeth: whatever
the carcass has not bled by the time it reaches a stage is **spilled as mess at that stage**. A
short bleed rail works, but it makes for a dirty plant. Skinned and dressed carcasses only drip, for
looks. The knocking box stays a **black box** — animal in, carcass out, nothing visible and nothing
messy. That keeps the killing off-screen, which is
what the no-gore line means in practice, and it dissolves the geometry problem that an animal is
1.5 blocks long and a block is not, because the animal is simply inside an opaque model.

Every name here is the trade's own. A *dressed carcass* is specifically one with hide, head and
offal removed. *Breaking* is reducing a carcass to primals. A *frame* is the skeleton left after
boning. The stunning pen really is called a knocking box, and the worker really is the knocker.

The wet half hangs and the dry half rides belts, which is both how a real plant divides (rail over
the kill floor, conveyors in the cutting room) and where the mechanics divide: drainage needs the
floor clear, and item handling wants Create's whole toolbox.

### Two paths, and why the line pays

The knocking box works on its own. It kills any roughly livestock-shaped mob — membership by a
`farm_to_factory:knockable` tag rather than a class check, so packs can decide and `Animal` does
not drag in bees and foxes — and drops that mob's ordinary loot at ordinary rates, with **no XP**,
since the animal is discarded rather than killed and no death event fires.

Attach a chain above it and it does something else: the hook drags out an intact carcass for
dressing, at much better rates, and unlocks the outputs vanilla has no concept of — offal, bones,
tallow, bone meal, blood.

This is Create's own economy, not a compromise: you can smelt an ore for one ingot or crush and
wash it for more. The factory path pays better; it is not a gate. The numbers make it easy, too,
because vanilla is the anomaly — an entire cow drops 1–3 beef and 0–2 leather, so a dressed
carcass yielding several times that is simultaneously the balance fix and the realistic one. And
it states the mod's theme in mechanics rather than flavour text: *nothing wasted* is the
industry's proudest claim, and the quick path wastes nearly everything.

One edge to get right: if a chain is above but cannot take the carcass, the box **stalls** rather
than falling back to drops. Otherwise jamming the line becomes a way to farm loot from a chained
box.

### What we build

The **knocking box**, the **chain** with its hook, the **stage** attachment in its two forms
(**hide puller** and **eviscerator**), the **tunnel** and **funnel** that go beneath a stage, and
the **drain**. Everything else on the line is a Create recipe.

It is worth stating the tension that creates: a dressing line assembled partly from vanilla Create
blocks may not feel like *this mod* when a player is standing in front of it. Revisit once the line
can be built and looked at.

## The chain

The one new mechanic, and the most expensive thing in the mod.

Spatially it is a Create belt mounted overhead. Short chains with hooks hang beneath it; a hook
dips half a block below it and the carcass hangs three blocks deep, so a station sitting one block
below the run gets its carcass taken or delivered as a hook passes. Cargo hangs *below* the chain, which is what keeps the floor
clear for the trough.

**It carries `ItemStack`s on hooks, not entities.** You do not hook a live cow. This is an
overhead belt, not the entity-mover that earlier drafts of this design reached for — better for
interop, far cheaper to build, and it leaves live-animal handling as a separate problem.

**One rule covers every stage:** a stage is an attachment that hangs from a chain block and
reaches down over the carcass, so it cannot exist without a chain above it. A hook waits in place
while the stage works on it. That gives the beat-at-a-time queue a belt gets for free — cargo
behind a busy stage backs up and advances a step at a time — with the floor still open underneath.
Stages therefore need no input slot at all: they never hold the carcass, they work on it where it
hangs. **Stages need no spacing**; adjacent is fine.

Each stage has exactly three outlets, and all three are geometric rather than configured: the
carcass continues on the hook, the solid product drops into the funnel slot beneath, and fluid
falls to the drain on the floor. The slot beneath a stage takes a **funnel**, which routes and
filters, or a **tunnel**, which only conceals the underside — the tunnel is purely cosmetic, and
an untunnelled run just looks grim rather than costing anything.

**Implementation:** built like a belt, by running chains between two shafts, and owned like one:
the run's back block is its controller and holds every hook, at positions measured along the whole
run. Per-block segments that handed hooks to their neighbours were tried first and dropped,
because every hand-off was a moment the server had to correct the client, and the hooks visibly
slipped at block boundaries. With one owner, the client predicts motion on its own and only takes a
correction when it has drifted by half a block.

Hooks are added one at a time and **cycle**: one reaching the end of the run returns over the top,
out of sight, and reappears at the start. A hook keeps **a block's distance** from the hook ahead,
which is the queue; a hook under a stage that wants it stops at the block centre. The links are
drawn as discrete moving links, and they wrap round a sprocket on each end shaft.

**Interop falls out:** a funnel against a chain block inserts and extracts as it would on a belt,
and the end of a run drops its cargo — so the wet-to-dry handoff needs no block of its own, and a
player wanting a skinned carcass for something unplanned can simply take one off the line.

The real-world object is a **power-and-free conveyor**: a powered chain with **pusher dogs** that
engages free-running trolleys, so a carcass is dragged to a station, held there while the chain
keeps moving, then picked up again. The stepping is called **indexing**.

## The carcass

A carcass is an item, not an entity, because belts, funnels, saws, packagers and vaults all move
`ItemStack`s and the whole point of the membrane is that everything past it is ordinary Create.

It is a `PackageItem` subclass. That looks odd and earns its place twice: `PackageItem` already
has a custom entity — `PackageEntity`, which extends `LivingEntity` — so a dropped carcass is
already a collidable, pushable 3D body lying on the floor rather than a spinning sprite; and
anything a Create package can do, a carcass can do, which is most of Create's logistics for free.
Each species and each stage gets its own `PackageStyle`, so hook height can shrink as the carcass
does.

Carcasses are named for the animal and its state, not for the meat: `dead_cow`, `skinned_cow`,
`dressed_cow`, `cow_skeleton`. The trade would say beef carcass, and "cow carcass" to a butcher
means specifically a mature female that has been in production — but the plainer names read better
in an inventory, match the cartoony models, and extend to pigs and sheep without a vocabulary
lesson. The trade terms stay in the stage names, which is where they do the tonal work.

Two consequences of subclassing `PackageItem` to keep in mind. `getDescriptionId` has to be
overridden back to the vanilla derivation, because `PackageItem` returns one shared `.package` key
for every package in the game. And a carcass's package **contents stay empty**: a carcass could
literally contain its own outputs and dressing could be "unpacking", which is neat and free, but
Create's own Unpackager would then dress cows for nothing and our machines would have no job.

Also accept: a Packager will happily box up a carcass. Harmless, faintly absurd.

## Look

Cartoony, and that is a budget decision as much as a tonal one.

A carcass on a hook is **the cow, hung head down by its hind legs**, which meet at the hook — how
a real carcass hangs on a gambrel through the whole dressing line. It is drawn with the game's own
cow model at render time, posed by a small data file per carcass item
(`assets/<ns>/carcass_poses/<item>.json`: model layer, texture, a whole-body rotation and offset,
and per-part rotations added to the rest pose), so nothing of Mojang's is copied: the dead cow uses
the vanilla texture by reference, and *skinned* and *dressed* are our own textures on that same
silhouette. Resource packs can repose or retexture them, and F3+T reloads a pose in place, which is
how poses are tuned.

No gore. The vocabulary does the work.

## Settled, and paths closed

Recorded so they are not re-argued.

- **Create's chain conveyors are not the transport.** They drag addresses, routing tables and
  frogports along with them, only a frogport can load one, and that is a closed world. Our own
  overhead chain replaces them.
- **No hoist.** It existed only to lift carcasses onto a chain conveyor rail.
- **No Deployers holding knives.** Rejected on taste, and it is what freed dressing from Create's
  belt-only sequenced assembly.
- **Belts are not the whole line.** A belt is a floor, and the wet half needs the floor clear.
  Belts keep the dry half, where they also hand us indexing for free.
- **The chain carries items, not entities.** Live-animal transport is a separate, later problem.
- **The carcass is not a custom entity.** `PackageEntity` already gives the 3D body.
- **A carcass does not contain its outputs.** Create's Unpackager would dress it.
- **Create's sequenced assembly is not used.**
- **Four dressing stages, one output each**, with three intermediates, visibly diminishing.
- **The knocking box is a black box** — animal in, carcass out, nothing visible inside. Bleeding
  is not a stage either: the dead cow bleeds as it rides the chain, and the drain is the only
  fluid collector, under the bleed rail as well as the dressing run.
- **Unbled blood becomes mess at the stages**, so the length of the bleed rail is a real choice.
- **Machines sit one block below the chain**, because a hanging carcass is three blocks deep. The
  knocking box is drawn two blocks tall, offset half a block, so its top meets a hook.
- **Stages need no spacing**, and **the tunnel is purely cosmetic**; an open run only looks grim.
- **Stages hang from the chain**, as attachments, rather than standing on the floor.
- **Valid targets come from a tag**, not a class check.
- **A chained box stalls rather than falling back to drops** when it cannot deliver.

## Open

- **What the machines look like.** Being slept on.
- **Live-animal handling upstream** — race, crowd pen, drafting gate. Deliberately deferred, but
  it now gates milking as well as the route to the knocking box. The race was once going to be a
  Create belt; a restrainer conveyor is the real object, and the overhead chain is not it, because
  you do not hook a live animal. The gotcha: Create belts *shove* entities rather than carrying
  them in slots, so there is no indexing or queueing for live animals — a station over a belt has
  to detect what is in its block space the way the knocking box does, which is at least the same
  mechanic reused.
- **Whether the vanilla-Create-heavy line feels like this mod.** See above.
- **A parallel viscera belt.** In a real plant the offal conveyor runs alongside the rail, in step
  with its own carcass, so an inspector can match them — the viscera table. Two lines moving
  together, one hanging, one flat, is a nicer shape than a crosswise take-off. Flavour, not
  mechanism.
- **Which mobs go in the `knockable` tag.** "Roughly livestock shaped" is the intent — cow,
  mooshroom, pig, sheep, goat and the like. Horses, llamas and chickens are judgement calls.
- **Yield numbers for the two paths.** The quick path is vanilla's own loot table, so only the
  dressed figures need choosing, and they want to be several times vanilla rather than marginally
  better, or the line will not be worth building.
- **Numbers**: stress impacts, work durations, chain speed, hook position along a segment.
- **How the knocking box signals that it is working.** Being a black box, its only feedback is an
  animal going in and a carcass coming out, so it has to look and sound busy or it reads as
  decoration. This matters more for the box than for a stage, where the carcass is visible in it.

## Later

**Milking** is still intended and still the best argument for cattle first: a renewable product
line that never touches the slaughter half, so the mod is worth installing before a player engages
with any of this.

Not a rotary carousel, though. It was the only multiblock in this design, and a rotating one fixes
the factory's footprint around it. More likely a station a live cow passes through, which is also
the commoner real design — rotary parlours are the showy minority, while herringbone and parallel
parlours are rows of stalls a cow walks into, and a modern robotic milker is a single box the cow
enters voluntarily. Shape still open.

Note what it depends on: milking handles *live* animals, so it sits upstream of the knocking box
and cannot be built before the entity half is. That makes entity handling serve two features
rather than one, and it means the live half ends up mirroring the dead half — cows on belts past
stations, carcasses on chains past stations, the same grammar one layer apart.

**The slurry floor** — pens standing on it emit slurry as a fluid, pipeable to crops. Passive, no
UI, and the reason to build a barn rather than a holding pen.

**Blood meal** from the drained blood, closing a fertiliser loop back to the crops.

**Pigs** second. Thematically the strongest — confinement, slatted floors, slurry, dehairing,
singeing, lard, nothing wasted — and in reality far more automated than cattle, so the machines
are better. But it is slaughter the whole way down with no renewable product, so there is no soft
entry.

**Sheep** third; shearing is near-trivial in vanilla, so wool cannot carry a release.

**Dairy processing** — separator, churn, cheese vat — is arguably its own mod. Milk as a fluid is
the handoff.

**The cold chain** is a real gap in Create: it has heat and no cold at all. A rotation-driven
compressor, a coolant fluid and a blast chiller would be a new mechanic rather than a reskin, and
refrigeration is central to how meat logistics actually works.

**Hanging to age.** An intermediate that can hang is an intermediate worth having: a dressed
carcass left on an overhead rail for a time becomes an aged carcass that yields more beef. Costs
no animal stats, because an aged carcass is simply a different item, and the chain already exists
to hold it.

## Compatibility

A layer, not the point. Farmer's Delight first: 26.25M downloads, two machine recipe types, and
its cutting recipes carry a first-class tool *ability*, so the food ones partition cleanly from
the salvaging ones — 47 knife recipes out of 106. Create: Central Kitchen, the dominant mod in
that space at 5.79M, ships three tag files and no Create recipes at all, so recipes-into-Create-
machines is empty ground.

Our machines keep their own recipe types so they work with Create alone, and additionally read a
supported mod's recipes when it is present.

## Reference

[industrial-food-reference.md](industrial-food-reference.md) is the wider domain written down by
stage, as a quarry for later machines. [pipelines.md](pipelines.md) is the Let's Do and Farmer's
Delight recipe analysis, which survives as compat research from an earlier shape of this project.
