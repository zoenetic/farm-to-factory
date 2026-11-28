# Create: Farm to Factory — design

A Create add-on about industrial animal agriculture. Live animals are moved, penned and sorted
with Create's own logistics; one machine converts them to items; everything downstream is
ordinary Create. The register is deadpan industrial — real terminology, brass machinery, no gore
— because the real vocabulary is unsettling enough on its own.

## Principles

**Entities upstream, items downstream, one membrane.** Everything before the stunner is live
animals handled with belts, fences and gates. Everything after is items in Create's existing
world. The stunner is the only place one becomes the other, which is also how a real plant is
laid out: the yard and the factory meet at the kill floor.

**In-world optimisation over blocks.** A race is a Create belt with walls. A crowd pen is fences
and a contraption. A holding pen is a fence. None of those need a block from us, and the player
building them well *is* the game. We only add a block where Create genuinely lacks the verb.

**Reuse Create's vocabulary rather than inventing.** The drafting gate is a brass tunnel for
entities — it sits on the belt, filters per branch, and behaves the way a player already
expects. Where a mechanic has a Create analogue, it should look and feel like that analogue.

**A fidelity budget.** Real processes have many stages and Minecraft players have patience for
three or four. A stage survives only if it earns its keep — a decision, a branch, a timing, a
byproduct. Stages that are one-in-one-out ceremony get merged.

**No animal stats, for now.** No weight, condition or real age. The drafting gate sorts on what
already exists: species, and adult versus baby. That is enough to be useful — keep the calves,
cull the rest — and needs nothing attached to entities. It also means no grading, no good beef
versus bad beef, and no weigh crate. Reversible later with NeoForge data attachments if the mod
wants depth.

## First release: cattle

Cattle first because the milking carousel is the signature machine and gives a renewable product
line that never touches the slaughter half — the mod is worth installing before a player engages
with any of it. Cattle also have the richest real handling vocabulary, and milk, leather, beef
and bone meal all already matter in vanilla.

```
       vanilla breeding
              │
         pen ─┴─ slurry floor ──▶ slurry (fluid) ──▶ crops
          │
     Create belt  (the race: built, not placed)
          │
   drafting gate ──┬──▶ keepers ──▶ milking carousel ──▶ milk
                   │
                   └──▶ culls ──▶ stunner ──▶ [dressing] ──┬──▶ raw beef ──▶ Create packager
                                                            ├──▶ leather
                                                            └──▶ offal ──▶ rendering vat ──▶ tallow + bone meal
```

### Blocks

**Milking carousel.** Rotation-driven, cows stand on it, milk out as a fluid. The on-ramp.

**Drafting gate.** The entity brass tunnel. Sits on a belt, filters animals down one branch or
another by species and adult/baby. The only logistics block, and the one that turns a yard into
a supply chain.

**Stunner.** The membrane. Entity in, carcass item out.

**Dressing** — depth still open, see below.

**Rendering vat.** Offal and bone to tallow and bone meal. Small, and it is what makes the waste
worth collecting.

**Slurry floor.** Passive, no UI. Pens standing on it emit slurry as a fluid, pipeable to crops.
One block, and it is the reason to build a barn rather than a holding pen.

### The three cattle outputs

Settled: **raw beef**, **leather**, and a new **offal** item. The open question is whether
intermediates exist between the carcass and those three.

**One stage.** Carcass goes in, three outputs come out. Simplest, but the dressing block is then
a black box with no chain in it, which is unlike the rest of Create.

**Two stages, one intermediate.** This is the shape I would propose, and it maps onto the real
division of labour rather than being invented:

- *Dressing* — carcass to hide, offal and a **dressed carcass**
- *Breaking* — dressed carcass to raw beef

Non-meat comes off first, meat is produced second, which is exactly how a plant is organised.
Two machines, one intermediate item, the same chain depth as Create's own.

**Three stages.** Carcass, side, primal, portion. Faithful, and over the fidelity budget.

The two-stage version has a second argument for it: an intermediate that can **hang** is an
intermediate worth having. Dry-aging on an overhead rail — dressed carcass hangs for a time and
becomes an aged carcass that yields more beef — gives the stage a reason to exist beyond
ceremony, costs no animal stats because an aged carcass is simply a different item, and is a
natural later tier rather than first-release work.

### Deliberately not included

A feed mill, because vanilla wheat is already what cows eat and a machine turning wheat into
cow-wheat is ceremony. A weigh crate, head bail, spray race and loading ramp, because with no
animal stats there is nothing to weigh and nothing to treat, and each is another block placed to
do one more thing.

## Later

**Pigs** are the strongest thematically — confinement, slatted floors, slurry, dehairing,
singeing, lard, nothing wasted — but it is slaughter the whole way down with no renewable
product, so there is no soft entry. Second release, where rendering and slurry get their proper
tier.

**Sheep** third: shearing is near-trivial in vanilla, so wool does not carry a release.

**Dairy processing** — separator, churn, cheese vat — is arguably its own mod rather than part of
this one. Milk as a fluid is the handoff point.

**The cold chain** is a genuine gap in Create: it has heat and no cold. A rotation-driven
compressor, a coolant fluid and a blast chiller would be a new mechanic rather than a reskin, and
refrigeration is central to how real meat logistics works.

## Compatibility

A layer, not the point. Farmer's Delight is the first target: 26.25M downloads, two machine
recipe types, and its cutting recipes carry a first-class tool *ability* so the food ones
partition cleanly from the salvaging ones — 47 knife recipes out of 106. Create: Central Kitchen,
the dominant mod in that space at 5.79M, ships three tag files and no Create recipes at all, so
recipes-into-Create-machines is empty ground.

Our machines keep their own recipe types so they work with Create alone, and additionally read a
supported mod's recipes when it is present. See [pipelines.md](pipelines.md) for the Let's Do and
Farmer's Delight recipe analysis, which stays valid as compat-layer research.
