package net.hyper_pigeon.reverseengineeringvillagers.register;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;

import java.util.Map;

public class ReverseEngineeringTagKeys {
    public static final TagKey<Item> LIBRARIAN_REVERSE_ENGINEERABLE = TagKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath("reverseengineeringvillagers", "librarian_reverse_engineerable"));

    public static final TagKey<Item> TOOLSMITH_REVERSE_ENGINEERABLE = TagKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath("reverseengineeringvillagers", "tool_smith_reverse_engineerable"));

    public static final TagKey<Item> WEAPONSMITH_REVERSE_ENGINEERABLE = TagKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath("reverseengineeringvillagers", "weapon_smith_reverse_engineerable"));

    public static final TagKey<Item> ARMORSMITH_REVERSE_ENGINEERABLE = TagKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath("reverseengineeringvillagers", "armor_smith_reverse_engineerable"));

    public static final TagKey<Item> FARMER_REVERSE_ENGINEERABLE = TagKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath("reverseengineeringvillagers", "farmer_reverse_engineerable"));

    public static final TagKey<Item> CLERIC_REVERSE_ENGINEERABLE = TagKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath("reverseengineeringvillagers", "cleric_reverse_engineerable"));

    private static final Map<ResourceKey<VillagerProfession>, TagKey<Item>> BY_PROFESSION = Map.of(
            VillagerProfession.LIBRARIAN, LIBRARIAN_REVERSE_ENGINEERABLE,
            VillagerProfession.TOOLSMITH, TOOLSMITH_REVERSE_ENGINEERABLE,
            VillagerProfession.WEAPONSMITH, WEAPONSMITH_REVERSE_ENGINEERABLE,
            VillagerProfession.ARMORER, ARMORSMITH_REVERSE_ENGINEERABLE,
            VillagerProfession.FARMER, FARMER_REVERSE_ENGINEERABLE,
            VillagerProfession.CLERIC, CLERIC_REVERSE_ENGINEERABLE);


    public static boolean canReverseEngineer(Villager villager, ItemStack stack) {
        PotionContents potion = stack.get(DataComponents.POTION_CONTENTS);
        if (potion != null && !potion.hasEffects()) {
            return false;
        }
        return villager.getVillagerData().profession().unwrapKey()
                .map(BY_PROFESSION::get)
                .map(stack::is)
                .orElse(false);
    }
}
