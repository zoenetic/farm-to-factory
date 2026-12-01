package dev.zoenetic.farmtofactory.neoforge.content.dragchain;

import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiPredicate;

final class HookTrack {

    private static final float SPACING = 1.0F;
    private static final float MAX_DRIFT = 0.5F;
    private final List<Hook> hooks = new ArrayList<>();
    private int nextId;

    static final class Hook {
        final int id;
        float position;
        float velocity;
        ItemStack load = ItemStack.EMPTY;

        Hook(int id, float position) {
            this.id = id;
            this.position = position;
        }
    }

    record Layout(float[] starts, float[] lengths, float total) {

        static Layout of(List<BlockPos> route) {
            int count = route.size();
            float[] lengths = new float[count];

            for (int i = 0; i < count; i++) {
                double in = i > 0 ? step(route, i - 1) : count > 1 ? step(route, 0) : 1.0;
                double out = i + 1 < count ? step(route, i) : in;
                lengths[i] = (float) (in + out) / 2.0F;
            }

            return of(lengths);
        }

        private static double step(List<BlockPos> route, int from) {
            return Math.sqrt(route.get(from).distSqr(route.get(from + 1)));
        }

        static Layout of(float[] lengths) {
            float[] starts = new float[lengths.length];
            float total = 0.0F;

            for (int i = 0; i < lengths.length; i++) {
                starts[i] = total;
                total += lengths[i];
            }

            return new Layout(starts, lengths, total);
        }

        int blockOf(float position, boolean forward) {
            for (int i = 0; i < starts.length; i++) {
                float end = starts[i] + lengths[i];
                boolean inside = forward
                        ? position >= starts[i] && position < end
                        : position > starts[i] && position <= end;

                if (inside) {
                    return i;
                }
            }

            return -1;
        }

        float progress(float position, int block, boolean forward) {
            float fraction = (position - starts[block]) / lengths[block];
            return forward ? fraction : 1.0F - fraction;
        }

        float entry(int block, boolean forward) {
            return forward ? starts[block] : starts[block] + lengths[block];
        }

        float centre(int block) {
            return starts[block] + lengths[block] / 2.0F;
        }
    }

    static List<ItemStack> drops(List<Hook> removed) {
        List<ItemStack> drops = new ArrayList<>();

        for (Hook hook : removed) {
            drops.add(new ItemStack(FarmToFactoryItems.HOOK.get()));

            if (!hook.load.isEmpty()) {
                drops.add(hook.load);
            }
        }

        return drops;
    }

    Hook in(int block, boolean forward, Layout layout) {
        for (Hook hook : hooks) {
            if (layout.blockOf(hook.position, forward) == block) {
                return hook;
            }
        }

        return null;
    }

    void absorb(HookTrack other, Layout from, Layout to, int shift) {
        List<Hook> moving = new ArrayList<>(other.hooks);
        other.hooks.clear();

        for (Hook hook : moving) {
            int block = Math.max(0, from.blockOf(hook.position, true));
            float fraction = (hook.position - from.starts()[block]) / from.lengths()[block];
            hook.position = to.starts()[block + shift] + fraction * to.lengths()[block + shift];
            hooks.add(hook);
        }

        nextId = Math.max(nextId, other.nextId);
    }

    boolean add(int block, boolean forward, Layout layout) {
        if (in(block, forward, layout) != null) {
            return false;
        }

        hooks.add(new Hook(nextId++, layout.entry(block, forward)));
        return true;
    }

    List<Hook> removeAll() {
        List<Hook> removed = new ArrayList<>(hooks);
        hooks.clear();
        return removed;
    }

    void move(float step, boolean forward, Layout layout, BiPredicate<Integer, ItemStack> holds) {
        for (Hook hook : hooks) {
            hook.velocity = 0.0F;
        }

        if (hooks.isEmpty() || step <= 0.0F) {
            return;
        }

        float total = layout.total();
        List<Hook> order = new ArrayList<>(hooks);
        order.sort(Comparator.comparingDouble(hook -> travelled(hook, forward, total)));
        int count = order.size();
        float[] before = new float[count];

        for (int i = 0; i < count; i++) {
            before[i] = order.get(i).position;
        }

        int leader = 0;
        float widest = -1.0F;

        for (int i = 0; i < count; i++) {
            float gap = gapAhead(order, i, forward, total);

            if (gap > widest) {
                widest = gap;
                leader = i;
            }
        }

        for (int k = 0; k < count; k++) {
            int at = Math.floorMod(leader - k, count);
            Hook hook = order.get(at);
            float advance = count > 1 ? Math.min(step, gapAhead(order, at, forward, total) - SPACING) : step;
            int block = layout.blockOf(hook.position, forward);

            if (block >= 0 && holds.test(block, hook.load)) {
                float centre = layout.centre(block);
                float toCentre = forward ? centre - hook.position : hook.position - centre;

                if (toCentre <= 0.0F) {
                    continue;
                }

                if (advance >= toCentre) {
                    hook.position = centre;
                    continue;
                }
            }

            if (advance > 0.0F) {
                hook.position = wrap(hook.position + (forward ? advance : -advance), forward, total);
            }
        }

        for (int i = 0; i < count; i++) {
            Hook hook = order.get(i);
            float moved = hook.position - before[i];

            if (moved > total / 2.0F) {
                moved -= total;
            } else if (moved < -total / 2.0F) {
                moved += total;
            }

            hook.velocity = moved;
        }
    }

    DragChainBlockEntity.RenderedHook rendered(int block, boolean forward, float partialTick, Layout layout) {
        for (Hook hook : hooks) {
            float position = wrap(hook.position + hook.velocity * partialTick, forward, layout.total());

            if (layout.blockOf(position, forward) == block) {
                return new DragChainBlockEntity.RenderedHook(layout.progress(position, block, forward), hook.load);
            }
        }

        return null;
    }

    void write(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();

        for (Hook hook : hooks) {
            CompoundTag entry = new CompoundTag();
            entry.putInt("Id", hook.id);
            entry.putFloat("Position", hook.position);

            if (!hook.load.isEmpty()) {
                entry.put("Load", hook.load.save(registries));
            }

            list.add(entry);
        }

        tag.put("Hooks", list);
        tag.putInt("NextHook", nextId);
    }

    void read(CompoundTag tag, HolderLookup.Provider registries, float mergeLength) {
        Map<Integer, Hook> known = new HashMap<>();

        for (Hook hook : hooks) {
            known.put(hook.id, hook);
        }

        hooks.clear();
        ListTag list = tag.getList("Hooks", Tag.TAG_COMPOUND);

        for (int i = 0; i < list.size(); ++i) {
            CompoundTag entry = list.getCompound(i);
            Hook hook = new Hook(entry.getInt("Id"), entry.getFloat("Position"));
            hook.load = entry.contains("Load")
                    ? ItemStack.parseOptional(registries, entry.getCompound("Load"))
                    : ItemStack.EMPTY;

            Hook previous = known.get(hook.id);

            if (mergeLength > 0.0F && previous != null && drift(previous.position, hook.position, mergeLength) < MAX_DRIFT) {
                hook.position = previous.position;
                hook.velocity = previous.velocity;
            }

            hooks.add(hook);
        }

        nextId = tag.getInt("NextHook");
    }

    private static float drift(float a, float b, float total) {
        float apart = Math.abs(a - b);
        return Math.min(apart, total - apart);
    }

    private static float travelled(Hook hook, boolean forward, float total) {
        return forward ? hook.position : total - hook.position;
    }

    private static float gapAhead(List<Hook> order, int index, boolean forward, float total) {
        Hook hook = order.get(index);
        Hook ahead = order.get((index + 1) % order.size());
        float gap = travelled(ahead, forward, total) - travelled(hook, forward, total);
        return gap <= 0.0F ? gap + total : gap;
    }

    private static float wrap(float position, boolean forward, float total) {
        if (forward && position >= total) {
            return position - total;
        }

        if (!forward && position <= 0.0F) {
            return position + total;
        }

        return position;
    }
}
