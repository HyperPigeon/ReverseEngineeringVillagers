package net.hyper_pigeon.reverseengineeringvillagers.register;

import net.minecraft.core.Registry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.item.ItemStack;
import java.util.Optional;
import java.util.UUID;

public class ReverseEngineeringMemories {
    public static final MemoryModuleType<ItemStack> REVERSE_ENGINEER_ITEM = Registry.register(
            BuiltInRegistries.MEMORY_MODULE_TYPE,
            Identifier.fromNamespaceAndPath("reverseengineeringvillagers", "reverse_engineer_item"),
            new MemoryModuleType<>(Optional.of(ItemStack.CODEC)));
    public static final MemoryModuleType<UUID> REVERSE_ENGINEER_ITEM_OWNER = Registry.register(
            BuiltInRegistries.MEMORY_MODULE_TYPE,
            Identifier.fromNamespaceAndPath("reverseengineeringvillagers", "reverse_engineer_item_owner"),
            new MemoryModuleType<>(Optional.of(UUIDUtil.CODEC)));

    public static void init() {
    }
}
