package net.hyper_pigeon.reverseengineeringvillagers.entity.ai.brain.task;

import com.google.common.collect.ImmutableMap;
import net.hyper_pigeon.reverseengineeringvillagers.register.ReverseEngineeringMemories;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import java.util.Optional;

public class ReverseEngineerItemTask extends Behavior<Villager> {
    private static final int TICKS_UNTIL_TIMEOUT = 1200;
    private static final int RE_TICKS = 100;
    private final float speedModifier;
    private int reTicks;

    public ReverseEngineerItemTask(float speedModifier) {
        super(ImmutableMap.of(
                ReverseEngineeringMemories.REVERSE_ENGINEER_ITEM, MemoryStatus.VALUE_PRESENT,
                ReverseEngineeringMemories.REVERSE_ENGINEER_ITEM_OWNER, MemoryStatus.REGISTERED,
                MemoryModuleType.JOB_SITE, MemoryStatus.VALUE_PRESENT), TICKS_UNTIL_TIMEOUT);
        this.speedModifier = speedModifier;
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, Villager villager) {
        return canWork(level, villager);
    }

    @Override
    protected boolean canStillUse(ServerLevel level, Villager villager, long timestamp) {
        return this.hasRequiredMemories(villager) && canWork(level, villager);
    }

    private static boolean canWork(ServerLevel level, Villager villager) {
        return !villager.isSleeping() && !villager.isTrading() && !villager.getBrain().isActive(Activity.PANIC)
                && villager.getBrain().getMemory(MemoryModuleType.JOB_SITE)
                        .filter(site -> site.dimension() == level.dimension()).isPresent();
    }

    @Override
    protected void start(ServerLevel level, Villager villager, long timestamp) {
        this.reTicks = 0;

    }

    @Override
    protected void tick(ServerLevel level, Villager villager, long timestamp) {
        Brain<Villager> brain = villager.getBrain();
        GlobalPos site = brain.getMemory(MemoryModuleType.JOB_SITE).get();

        ItemStack itemStack = villager.getBrain().getMemory(ReverseEngineeringMemories.REVERSE_ENGINEER_ITEM).get();

        villager.setItemSlot(EquipmentSlot.MAINHAND,itemStack);
//        villager.setDropChance(EquipmentSlot.MAINHAND, 100.0F);

        if (!site.pos().closerToCenterThan(villager.position(), 1.73)) {
            BehaviorUtils.setWalkAndLookTargetMemories(villager, site.pos(), this.speedModifier, 1);
            return;
        }

        this.reTicks++;
        if (this.reTicks % 25 == 0) {
            villager.playWorkSound();
            level.broadcastEntityEvent(villager, (byte) 14);
        }
        if (this.reTicks >= RE_TICKS) {
            brain.getMemory(ReverseEngineeringMemories.REVERSE_ENGINEER_ITEM)
                    .ifPresent(item -> villager.getOffers().add(createOffer(villager, item)));
            brain.eraseMemory(ReverseEngineeringMemories.REVERSE_ENGINEER_ITEM);
            brain.eraseMemory(ReverseEngineeringMemories.REVERSE_ENGINEER_ITEM_OWNER);
            villager.playCelebrateSound();
        }
    }

    @Override
    protected void stop(ServerLevel level, Villager villager, long timestamp) {
        villager.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
//        villager.setDropChance(EquipmentSlot.MAINHAND, 0F);

        Brain<Villager> brain =  villager.getBrain();
        boolean memoriesPresent = brain.hasMemoryValue(ReverseEngineeringMemories.REVERSE_ENGINEER_ITEM)
                && brain.hasMemoryValue(ReverseEngineeringMemories.REVERSE_ENGINEER_ITEM_OWNER);

        if(memoriesPresent) {
            brain.getMemory(ReverseEngineeringMemories.REVERSE_ENGINEER_ITEM_OWNER).map(level::getPlayerByUUID).ifPresent(player -> {
                if(villager.distanceToSqr(player.position()) < 9) {
                    ItemStack itemStack = brain.getMemory(ReverseEngineeringMemories.REVERSE_ENGINEER_ITEM).get();
                    BehaviorUtils.throwItem(villager, itemStack, player.position());
                    brain.eraseMemory(ReverseEngineeringMemories.REVERSE_ENGINEER_ITEM);
                    brain.eraseMemory(ReverseEngineeringMemories.REVERSE_ENGINEER_ITEM_OWNER);
                }
            });
        }

    }

    private static MerchantOffer createOffer(Villager villager, ItemStack item) {
        if (villager.getVillagerData().profession().is(VillagerProfession.LIBRARIAN)) {
            return new MerchantOffer(new ItemCost(Items.EMERALD, 10), Optional.of(new ItemCost(Items.BOOK)), item.copy(), 12, 10, 0.2f);
        }
        return new MerchantOffer(new ItemCost(Items.EMERALD, 10), item.copy(), 12, 10, 0.2f);
    }
}
