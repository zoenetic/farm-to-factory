# Let's Do processes as Create pipelines

One entry per Let's Do process. Each says what the manual process is, what Create verb it
corresponds to, what the automated pipeline looks like, what feeds it and what it feeds, and
which of three tools we reach for. The point is that the tool is chosen per process, with the
reason written down, so it isn't re-argued every time.

## The three tools

**Enable** — their block, Create's logistics. Register an item handler for their block entity,
add their heat source to the right tag, and Create's funnels, belts, arms and burners do the
rest. No new content, their recipes, their timings. This is what Create: Central Kitchen does
for Farmer's Delight, and it's the largest mod in the space.

**Create recipe** — their recipe, Create's machine. Where Create already has the verb, emit a
Create recipe so the existing machine does the job. Honest only when the verb genuinely
matches: an item plus a held tool really is `create:deploying`; three items in a bowl really is
`create:mixing`.

**New block** — ours, in Create's idiom. Only where Create has no equivalent verb *and* their
block isn't worth driving. Costs a block, a block entity, a model, textures, a recipe type, a
JEI category and a Ponder scene, and it only exists on NeoForge, so it has to be rewritten for
the Fabric port.

### Choosing

1. Does Create already have this verb, with matching shape? → **Create recipe**.
2. Does their block have state or a timer that carries the mod's flavour? → **Enable**.
3. Neither? → **New block**.

Where 1 and 2 both apply there are two routes to the same item. That is sometimes fine — Create
itself offers several routes to crushed ore — and sometimes clutter. Each entry below states
which, and why.

---

## Farm & Charm

139 recipes across eight processes. Slot tables and timings are in the project memory; this file
is about shape and intent.

### Mincing — `farm_and_charm:mincer`, 52 recipes

**Manual:** a hand-cranked block. `CRANKS_NEEDED` 20, `CRANK_TICKS_PER_CLICK` 10, so roughly 200
ticks of right-clicking per item, one item at a time.

**Recipe shape:** one ingredient (item or tag) → one result, plus a `recipe_type` string that
nothing in their code reads.

**What the 52 actually are:** 23 wood (21 of them log-stripping), 17 metal (ore → raw ore at
×3 to ×6), 5 stone, 7 meat. Only about nine are Let's Do food that Create can't already make.

**Create verb:** milling and crushing exist but neither is mincing — grinding a log into a
stripped log isn't either. The verb is genuinely theirs.

**Pipeline:** belt in → Mechanical Mincer → belt out.

**Upstream:** cow and chicken farms for beef, chicken and mutton; crop farms for the seed
recipes. Create's harvester handles the crops if it works on their custom blocks, which is
unverified.

**Downstream:** `minced_beef` into pot cooking and the roaster; `chicken_parts` into several
recipes; seeds back into the farm.

**Tool: new block.** The one place a Create-native machine earns its keep in this mod.

**Open:** the 17 metal recipes are ore multiplication and must not be mirrored — a Mechanical
Mincer running all 52 is strictly better than Create's crushing wheels. The allow-list is a
precondition of the block being shippable, not a later refinement.

### Cutting — `farm_and_charm:cutting_board`, 36 recipes

**Manual:** place a knife or cleaver on the board, then right-click with an ingredient. The
block entity is a plain `BlockEntity` with no inventory at all, and the result drops as an item.

**Recipe shape:** one ingredient → one result, plus `byproducts` on one recipe (chicken → parts
plus a feather).

**Create verb:** `create:deploying` — an item on a depot plus an item held by a Deployer — is
the same sentence. The tool-holding is the whole character of the process and Create expresses
it natively.

**Pipeline:** depot or belt carrying the ingredient, Deployer above holding the cleaver.

**Upstream:** animal farms, crop farms. **Downstream:** the parts feed assembly and pot recipes.

**Tool: Create recipe.** `create:deploying`, with the cleaver as the held item so the tool
requirement survives the translation.

**Open:** which cleaver tier the recipe demands — theirs come in iron, diamond and netherite,
and a tag (`farm_and_charm:cleavers`) already exists. Byproducts become a second
`ProcessingOutput`, which Create supports.

### Assembly — `farm_and_charm:cutting_board_assembly`, 9 recipes

**Manual:** several ingredients added to the board in turn, one recipe with `ordered: true`,
four with a `finisher` item.

**Create verb:** `create:sequenced_assembly` is this exactly — a sequence of deploying steps on
a belt with a finishing step.

**Pipeline:** belt loop with a Deployer per step and the finisher at the end.

**Tool: Create recipe.**

**Open:** sequenced assembly needs a transitional item, and items register at mod construction
while recipes load later, so per-recipe intermediates are impossible. One generic
`incomplete_dish` serves all nine. Eight of the nine recipes don't care about order, so they get
an arbitrary one.

### Bowl mixing — `farm_and_charm:crafting_bowl`, 4 recipes

**Manual:** a 5-slot container, four ingredient slots and an output. No heat, no fuel.

**Recipe shape:** several ingredients → one result.

**Create verb:** `create:mixing` in a basin, unheated. Several items into a vessel, one out — the
same sentence.

**Pipeline:** funnels into a basin, Mechanical Mixer above, funnel out.

**Tool: Create recipe**, plus **enable** for free since the capability is already registered.
Two routes to the same four items, which is harmless at this scale.

### Pot cooking — `farm_and_charm:pot_cooking`, 10 recipes

**Manual:** 8 slots — six ingredients, a container slot for the bowl, an output.
`MAX_COOKING_TIME` 900 ticks. Requires a block in `farm_and_charm:allows_cooking` below it.

**Recipe shape:** ingredients, a `container` item, `requireContainer` (false on one of the ten),
a result, and an unused `requiresLearning` flag.

**Create verb:** heated `create:mixing` with the bowl as an ingredient.

**Pipeline, enable route:** belt → funnel into their pot, Blaze Burner beneath, funnel out.
Works today; one tag entry was the whole cost.

**Pipeline, recipe route:** basin with a Blaze Burner, Mechanical Mixer, bowl supplied by a
filtered funnel.

**Tool: enable, and leave the recipes alone.** The pot's own 900-tick timer and its heat
requirement are the mod's flavour, and a basin reproduces neither. This is the clearest case
where tool two would be technically honest and still the wrong answer.

### Roasting — `farm_and_charm:roaster`, 9 recipes

Identical in shape to pot cooking — same slot layout, `MAX_ROASTING_TIME` 900, container
required with no flag to disable it. **Tool: enable**, for the same reasons.

### Stove cooking — `farm_and_charm:stove`, 9 recipes

**Manual:** 5 slots — output at 0, ingredients 1–3, fuel at 4. `TOTAL_COOKING_TIME` 240. Burns
fuel, so it is itself a heat source and sits in `create:fan_heaters` and
`create:passive_boiler_heaters` already, by Satisfy's own hand.

**Separately:** a second 4-slot `grillItems` inventory with a flip timer, not exposed through
`Container`, so Create can never reach the grill half however we proceed.

**Recipe shape:** three ingredients → one result. No container.

**Create verb:** fans can't do it — `FanProcessingType.canProcess` takes a single `ItemStack` and
these have three ingredients. So heated `create:mixing` is the only honest match.

**Tool: enable.** It is the most automatable machine they have, because Create can feed it fuel
as well as ingredients, and because it already heats Create's own fans and boilers.

**Open:** fuel sharing the input set with ingredients means an unfiltered funnel can put coal in
an ingredient slot. Filtered funnels are the player's answer.

### Drying — `farm_and_charm:silo`, 19 recipes

**Manual:** a 3×9 multiblock. `DRY_TIME` 200 ticks per item, capacity `width² × height` up to 81,
and a 162-slot inventory in two banks — drying then dried. Output stays banked until the silo's
`OPEN` state is set, then it spits into the world from a mouth whose position depends on facing.

**Recipe shape:** one ingredient → one result. All 19 are `recipe_type: MEAT`.

**Create verb:** a drying fan type is a natural fit for Create's vocabulary and real-world
parallel — grain bins and biltong boxes are both fan-driven. But fan processing has no
per-recipe duration: everything uses the global `fanProcessingTime`, default 150 ticks, shared
with washing, smoking and blasting.

**Pipeline:** belt into the silo, funnel out. **Works today with no code from us** — Farm & Charm
registers the silo's item handler itself, controller-aware, which is more than we could do from
outside.

**Tool: already enabled, by them.** A fan type remains available as an optional faster tier with
Silos as its catalyst, which is the real-world progression: bin, bin with aeration, dedicated
dryer.

---

## Chains that cross processes

These are where the mod becomes more than a list of machines.

**Grain.** Create's harvester over Farm & Charm's wheat → millstone or mincer → `flour` → dough
→ pasta via mincing, or bread via baking. Flour is the single most-connected item in the family
and the one hand-written Create recipe with the clearest case: `#farm_and_charm:wheat → flour` on
a millstone, balanced by hand.

**Meat.** Animal farm → cutting board, by Deployer, for parts → mincer for minced beef → pot or
roaster for finished dishes → silo for jerky. Four processes in a line, three different tools.

**Fertiliser.** `rotten_flesh` or `bone_meal` → silo → `fertilizer` → back to the crop farm. A
closed loop, and the only Let's Do process that feeds its own upstream.

**Bowls.** Pot cooking and roasting both consume a `minecraft:bowl` per dish, so an automated
kitchen needs a bowl supply — Create makes those from wood on a saw without any help from us.
Worth a Ponder scene because it's the step a player forgets.

---

## Not yet researched

Each needs the same treatment: read the recipe types from the jar, read the block entities for
timings and slot layouts, then decide the tool per process.

- **Bakery** — stove 18, `blank_cake_interaction` 13, `jam_cooking` 5, plus Farm & Charm types
- **Candlelight** — Farm & Charm types only
- **Meadow** — woodcutting 116, cooking 19, cheese 7, felting 7; wooden milk and water buckets
- **HerbalBrews** — `kettle_brewing` 9 with fluid and heat amounts, `cauldron_brewing` 1; tea
  leaves dry as a block rather than in a machine
- **Brewery** — brewing 16 at a brewstation with timers, whistles and a material tier
- **Vinery** — `wine_fermentation` 26 with juice types and amounts, `apple_mashing` 2,
  `apple_fermenting` 2; the `wine_year` component is stamped at craft time from world time
- **Lili's Pottery** — pottering 54 and firing 54, all from one clay ball, which is the clearest
  case in the family for a new block with a filter slot
- **Beachparty** — `palm_bar_mixing` 6, `mini_fridge_freezing` 4
- **Wok & Bowl** — wok 9, steaming 6, plus 15 recipes of Farm & Charm types already covered

Only Farm & Charm, Vinery and Beachparty ship any first-party Create data, and only Farm & Charm
registers a capability. Everything else is untouched ground.
