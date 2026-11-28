package dev.zoenetic.letsautomate.neoforge.integration;

import dev.zoenetic.letsautomate.LetsAutomate;
import dev.zoenetic.letsautomate.integration.Integration;
import dev.zoenetic.letsautomate.integration.Integrations;
import dev.zoenetic.letsautomate.integration.machine.MachineAccess;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.ICapabilityProvider;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class MachineCapabilities {

    private static final Set<ResourceLocation> WARNED = ConcurrentHashMap.newKeySet();

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(MachineCapabilities::onRegisterCapabilities);
    }

    private static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        for (Integration integration : Integrations.all()) {
            if (!Integrations.isEnabled(integration.modId())) {
                continue;
            }
            for (MachineAccess machine : integration.machines()) {
                registerMachine(event, machine);
            }
        }
    }

    private static void registerMachine(RegisterCapabilitiesEvent event, MachineAccess machine) {
        BlockEntityType<?> type = BuiltInRegistries.BLOCK_ENTITY_TYPE.get(machine.blockEntityId());

        if (type == null) {
            LetsAutomate.LOGGER.debug("{} is not registered; not exposed to Create", machine.blockEntityId());
            return;
        }

        registerItemHandler(event, type, (blockEntity, side) -> handlerFor(blockEntity, machine));
    }

    @SuppressWarnings("unchecked")
    private static void registerItemHandler(
            RegisterCapabilitiesEvent event,
            BlockEntityType<?> type,
            ICapabilityProvider<BlockEntity, Direction, IItemHandler> provider
    ) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, (BlockEntityType<BlockEntity>) type, provider);
    }

    private static IItemHandler handlerFor(BlockEntity blockEntity, MachineAccess machine) {
        if (!(blockEntity instanceof Container container)) {
            return null;
        }

        if (container.getContainerSize() != machine.expectedContainerSize()) {
            if (WARNED.add(machine.blockEntityId())) {
                LetsAutomate.LOGGER.warn(
                        "{} has {} slots, expected {}, not exposing it to Create",
                        machine.blockEntityId(), container.getContainerSize(), machine.expectedContainerSize()
                );
            }
            return null;
        }

        Level level = blockEntity.getLevel();
        if (level == null) {
            return null;
        }

        return new SlotRoleItemHandler(new LiveContainer(level, blockEntity.getBlockPos()), machine);
    }

    private MachineCapabilities() {}
}
