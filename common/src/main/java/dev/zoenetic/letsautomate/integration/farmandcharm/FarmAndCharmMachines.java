package dev.zoenetic.letsautomate.integration.farmandcharm;

import dev.zoenetic.letsautomate.integration.ModIds;
import dev.zoenetic.letsautomate.integration.machine.MachineAccess;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public final class FarmAndCharmMachines {

    public static final MachineAccess COOKING_POT = new MachineAccess(blockEntity("cooking_pot"), 8, MachineAccess.range(0, 6), List.of(7));
    public static final MachineAccess CRAFTING_BOWL = new MachineAccess(blockEntity("crafting_bowl"), 5, MachineAccess.range(0, 3), List.of(4));
    public static final MachineAccess MINCER = new MachineAccess(blockEntity("mincer"), 2, List.of(0), List.of(1));
    public static final MachineAccess ROASTER = new MachineAccess(blockEntity("roaster"), 8, MachineAccess.range(0, 6), List.of(7) );
    public static final MachineAccess STOVE = new MachineAccess(blockEntity("stove_block"), 5, MachineAccess.range(1, 4), List.of(0));

    public static final List<MachineAccess> ALL = List.of(COOKING_POT, CRAFTING_BOWL, MINCER, ROASTER, STOVE);

    private static ResourceLocation blockEntity(String path) {
        return ResourceLocation.fromNamespaceAndPath(ModIds.FARM_AND_CHARM, path);
    }

    private FarmAndCharmMachines() {}
}
