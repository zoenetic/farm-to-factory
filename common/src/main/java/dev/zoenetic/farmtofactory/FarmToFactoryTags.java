package dev.zoenetic.farmtofactory;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

public final class FarmToFactoryTags {

    public static final TagKey<EntityType<?>> KNOCKABLE = TagKey.create(
            Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath(FarmToFactory.MOD_ID, "knockable")
    );

    private FarmToFactoryTags() {
    }
}
