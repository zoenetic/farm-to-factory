package dev.zoenetic.farmtofactory.neoforge.content.dragchain;

import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryItems;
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

    static int blockOf(float position, boolean forward) {
        return forward ? (int) Math.floor(position) : (int) Math.ceil(position) - 1;
    }

    static float progress(float position, int block, boolean forward) {
        return forward ? position - block : block + 1 - position;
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

    Hook in(int block, boolean forward) {
        for (Hook hook : hooks) {
            if (blockOf(hook.position, forward) == block) {
                return hook;
            }
        }

        return null;
    }

    boolean add(int block, boolean forward) {
        if (in(block, forward) != null) {
            return false;
        }

        hooks.add(new Hook(nextId++, forward ? block : block + 1.0F));
        return true;
    }

    List<Hook> removeIn(int block, boolean forward) {
        List<Hook> removed = new ArrayList<>();
        hooks.removeIf(hook -> blockOf(hook.position, forward) == block && removed.add(hook));
        return removed;
    }

    List<Hook> removeOutside(int length, boolean forward) {
        List<Hook> removed = new ArrayList<>();
        hooks.removeIf(hook -> {
            int block = blockOf(hook.position, forward);
            return (block < 0 || block >= length) && removed.add(hook);
        });
        return removed;
    }

    List<Hook> removeAll() {
        List<Hook> removed = new ArrayList<>(hooks);
        hooks.clear();
        return removed;
    }

    void move(float step, boolean forward, int length, BiPredicate<Integer, ItemStack> holds) {
        for (Hook hook : hooks) {
            hook.velocity = 0.0F;
        }

        if (hooks.isEmpty() || step <= 0.0F) {
            return;
        }

        List<Hook> order = new ArrayList<>(hooks);
        order.sort(Comparator.comparingDouble(hook -> travelled(hook, forward, length)));
        int count = order.size();
        float[] before = new float[count];

        for (int i = 0; i < count; i++) {
            before[i] = order.get(i).position;
        }

        int leader = 0;
        float widest = -1.0F;

        for (int i = 0; i < count; i++) {
            float gap = gapAhead(order, i, forward, length);

            if (gap > widest) {
                widest = gap;
                leader = i;
            }
        }

        for (int k = 0; k < count; k++) {
            Hook hook = order.get(Math.floorMod(leader - k, count));
            float advance = count > 1 ? Math.min(step, gapAhead(order, Math.floorMod(leader - k, count), forward,
                    length) - SPACING)
                    : step;
            int block = blockOf(hook.position, forward);

            if (holds.test(block, hook.load)) {
                float toCentre = 0.5F - progress(hook.position, block, forward);

                if (toCentre <= 0.0F) {
                    continue;
                }

                if (advance >= toCentre) {
                    hook.position = block + 0.5F;
                    continue;
                }
            }

            if (advance > 0.0F) {
                hook.position = wrap(hook.position + (forward ? advance : -advance), forward, length);
            }
        }

        for (int i = 0; i < count; i++) {
            Hook hook = order.get(i);
            float moved = hook.position - before[i];

            if (moved > length / 2.0F) {
                moved -= length;
            } else if (moved < -length / 2.0F) {
                moved += length;
            }

            hook.velocity = moved;
        }
    }

    DragChainBlockEntity.RenderedHook rendered(int block, boolean forward, float partialTick, int length) {
        for (Hook hook : hooks) {
            float position = wrap(hook.position + hook.velocity * partialTick, forward, length);

            if (blockOf(position, forward) == block) {
                return new DragChainBlockEntity.RenderedHook(progress(position, block, forward), hook.load);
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

    void read(CompoundTag tag, HolderLookup.Provider registries, int mergeLength) {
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

            if (mergeLength > 0 && previous != null && drift(previous.position, hook.position, mergeLength) < MAX_DRIFT) {
                hook.position = previous.position;
                hook.velocity = previous.velocity;
            }

            hooks.add(hook);
        }

        nextId = tag.getInt("NextHook");
    }

    private static float drift(float a, float b, int length) {
        float apart = Math.abs(a - b);
        return Math.min(apart, length - apart);
    }

    private static float travelled(Hook hook, boolean forward, int length) {
        return forward ? hook.position : length - hook.position;
    }

    private static float gapAhead(List<Hook> order, int index, boolean forward, int length) {
        Hook hook = order.get(index);
        Hook ahead = order.get((index + 1) % order.size());
        float gap = travelled(ahead, forward, length) - travelled(hook, forward, length);
        return gap <= 0.0F ? gap + length : gap;
    }

    private static float wrap(float position, boolean forward, int length) {
        if (forward && position >= length) {
            return position - length;
        }

        if (!forward && position <= 0.0F) {
            return position + length;
        }

        return position;
    }
}
