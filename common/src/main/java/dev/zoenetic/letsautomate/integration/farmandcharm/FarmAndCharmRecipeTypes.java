package dev.zoenetic.letsautomate.integration.farmandcharm;

import dev.zoenetic.letsautomate.integration.ModIds;

import net.minecraft.resources.ResourceLocation;

public final class FarmAndCharmRecipeTypes {

    public static final ResourceLocation MINCER = id("mincer");

    public static final ResourceLocation CUTTING_BOARD = id("cutting_board");

    public static final ResourceLocation DRYING = id("drying");

    public static final ResourceLocation POT_COOKING = id("pot_cooking");

    public static final ResourceLocation STOVE = id("stove");

    public static final ResourceLocation ROASTER = id("roaster");

    public static final ResourceLocation CUTTING_BOARD_ASSEMBLY = id("cutting_board_assembly");

    public static final ResourceLocation CRAFTING_BOWL = id("crafting_bowl");

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ModIds.FARM_AND_CHARM, path);
    }

    private FarmAndCharmRecipeTypes() {
    }
}
