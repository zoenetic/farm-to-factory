package dev.zoenetic.letsautomate.neoforge;

import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;

import dev.zoenetic.letsautomate.LetsAutomate;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * M1 spike 4: can this mod add a fan processing type to Create 6, and does it arrive before
 * the registry bakes?
 *
 * <p>Throwaway. Delete once M1 is reported; M2 replaces it with the real drying type.
 */
public final class FanProcessingSpike {

    private static final DeferredRegister<FanProcessingType> FAN_PROCESSING_TYPES =
            DeferredRegister.create(CreateRegistries.FAN_PROCESSING_TYPE, LetsAutomate.MOD_ID);

    public static final DeferredHolder<FanProcessingType, DryingType> DRYING =
            FAN_PROCESSING_TYPES.register("drying", DryingType::new);

    public static void register(IEventBus modEventBus) {
        FAN_PROCESSING_TYPES.register(modEventBus);
    }

    /**
     * A stub: the catalyst check is real, the processing is not.
     */
    public static final class DryingType implements FanProcessingType {

        @Override
        public boolean isValidAt(Level level, BlockPos pos) {
            return level.getBlockState(pos).is(Blocks.HAY_BLOCK);
        }

        @Override
        public int getPriority() {
            // Create's own are BLASTING 100, SMOKING 200, HAUNTING 300, SPLASHING 400, and
            // the list is sorted descending, so below 100 means Create's catalysts always win.
            return 50;
        }

        @Override
        public boolean canProcess(ItemStack stack, Level level) {
            return false;
        }

        @Override
        @Nullable
        public List<ItemStack> process(ItemStack stack, Level level) {
            return null;
        }

        @Override
        public void spawnProcessingParticles(Level level, Vec3 pos) {
        }

        @Override
        public void morphAirFlow(AirFlowParticleAccess particleAccess, RandomSource random) {
        }

        @Override
        public void affectEntity(Entity entity, Level level) {
        }
    }

    private FanProcessingSpike() {
    }
}
