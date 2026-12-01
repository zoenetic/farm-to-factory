package dev.zoenetic.farmtofactory.neoforge.content.carcass;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import org.joml.Vector3f;

import java.util.Map;

public record CarcassPose(
        ResourceLocation model,
        String layer,
        ResourceLocation texture,
        Vector3f offset,
        Vector3f rotation,
        Map<String, Vector3f> parts
) {

    public static final Codec<CarcassPose> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("model").forGetter(CarcassPose::model),
            Codec.STRING.optionalFieldOf("layer", "main").forGetter(CarcassPose::layer),
            ResourceLocation.CODEC.fieldOf("texture").forGetter(CarcassPose::texture),
            ExtraCodecs.VECTOR3F.optionalFieldOf("offset", new Vector3f()).forGetter(CarcassPose::offset),
            ExtraCodecs.VECTOR3F.optionalFieldOf("rotation", new Vector3f()).forGetter(CarcassPose::rotation),
            Codec.unboundedMap(Codec.STRING, ExtraCodecs.VECTOR3F).optionalFieldOf("parts", Map.of()).forGetter(CarcassPose::parts)
    ).apply(instance, CarcassPose::new));

    public ModelLayerLocation layerLocation() {
        return new ModelLayerLocation(model, layer);
    }
}
