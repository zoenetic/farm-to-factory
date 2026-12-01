package dev.zoenetic.farmtofactory.neoforge.content.carcass;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import dev.zoenetic.farmtofactory.FarmToFactory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

public final class CarcassPoses extends SimpleJsonResourceReloadListener {

    public static final CarcassPoses INSTANCE = new CarcassPoses();

    private Map<ResourceLocation, CarcassPose> poses = Map.of();
    private final Map<ModelLayerLocation, ModelPart> models = new HashMap<>();

    private CarcassPoses() {
        super(new Gson(), "carcass_poses");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> entries, ResourceManager manager, ProfilerFiller profiler) {
        Map<ResourceLocation, CarcassPose> loaded = new HashMap<>();

        entries.forEach((id, json) -> CarcassPose.CODEC.parse(JsonOps.INSTANCE, json)
                .resultOrPartial(error -> FarmToFactory.LOGGER.error("Bad carcass pose {}: {}", id, error))
                .ifPresent(pose -> loaded.put(id, pose)));

        poses = loaded;
        models.clear();
    }

    public CarcassPose pose(ItemStack stack) {
        return poses.get(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    public ModelPart model(CarcassPose pose) {
        return models.computeIfAbsent(
                pose.layerLocation(),
                layer -> Minecraft.getInstance().getEntityModels().bakeLayer(layer)
        );
    }

}
