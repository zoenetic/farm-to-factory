package dev.zoenetic.letsautomate.integration.machine;

import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.stream.IntStream;

public record MachineAccess(
        ResourceLocation blockEntityId,
        int expectedContainerSize,
        List<Integer> inputSlots,
        List<Integer> outputSlots
) {
    public MachineAccess {
        inputSlots = List.copyOf(inputSlots);
        outputSlots = List.copyOf(outputSlots);
        requireInRange(blockEntityId, expectedContainerSize, inputSlots);
        requireInRange(blockEntityId, expectedContainerSize, outputSlots);
    }

    public static List<Integer> range(int fromInclusive, int toInclusive) {
        return IntStream.rangeClosed(fromInclusive, toInclusive).boxed().toList();
    }

    private static void requireInRange(ResourceLocation id, int size, List<Integer> slots) {
        for (Integer slot : slots) {
            if (slot < 0 || slot >= size) {
                throw new IllegalArgumentException(id + " slot " + slot + " is out of range 0.." + (size - 1));
            }
        }
    }
}
