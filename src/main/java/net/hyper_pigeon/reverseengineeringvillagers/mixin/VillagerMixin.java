package net.hyper_pigeon.reverseengineeringvillagers.mixin;

import net.hyper_pigeon.reverseengineeringvillagers.register.ReverseEngineeringMemories;
import net.hyper_pigeon.reverseengineeringvillagers.register.ReverseEngineeringTagKeys;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Villager.class)
public abstract class VillagerMixin extends AbstractVillager {

    @Shadow
    public abstract Brain<Villager> getBrain();

    private int numReverseEngineersLeft = 0;

    public VillagerMixin(EntityType<? extends AbstractVillager> type, Level level) {
        super(type, level);
    }

    @Inject(method = "mobInteract", at = @At(value = "INVOKE", target = "net/minecraft/world/entity/npc/villager/Villager.startTrading (Lnet/minecraft/world/entity/player/Player;)V"), cancellable = true)
    public void giveItemToReverseEngineer(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (!this.level().isClientSide() && player.isShiftKeyDown()) {
            Villager villager = (Villager) (Object) this;
            ItemStack itemStack = player.hasItemInSlot(EquipmentSlot.MAINHAND) ? player.getMainHandItem() : ItemStack.EMPTY;
            boolean isDamaged = itemStack.isDamageableItem() && itemStack.isDamaged();
            boolean noDupe = this.getOffers().stream().noneMatch(offer -> ItemStack.isSameItemSameComponents(offer.getResult(), itemStack));
            boolean isBusy = villager.getBrain().hasMemoryValue(ReverseEngineeringMemories.REVERSE_ENGINEER_ITEM);
            boolean isValidREItem = ReverseEngineeringTagKeys.canReverseEngineer((Villager) (Object) this, itemStack) && !isDamaged && noDupe && !isBusy;
            if(isValidREItem) {
                if(this.numReverseEngineersLeft <= 0) {
                    int currentLevel = villager.getVillagerData().level();
                    if(VillagerData.canLevelUp(currentLevel)) {
                        player.sendOverlayMessage(Component.translatable("reverseengineeringvillagers.cannot_currently_reverse_engineer_more_items"));
                    }
                    else {
                        player.sendOverlayMessage(Component.translatable("reverseengineeringvillagers.cannot_reverse_engineer_anymore_items"));
                    }
                    cir.setReturnValue(InteractionResult.SUCCESS);
                }
                else {
                    this.numReverseEngineersLeft -= 1;
                    villager.getBrain().setMemory(ReverseEngineeringMemories.REVERSE_ENGINEER_ITEM, itemStack.copyWithCount(1));
                    villager.getBrain().setMemory(ReverseEngineeringMemories.REVERSE_ENGINEER_ITEM_OWNER, player.getUUID());
                    itemStack.consume(1, player);
                    cir.setReturnValue(InteractionResult.SUCCESS);
                }
            }
            else {
                if(!noDupe) {
                    player.sendOverlayMessage(Component.translatable("reverseengineeringvillagers.has_already_reverse_engineered_this_item"));
                }
                if(isBusy) {
                    player.sendOverlayMessage(Component.translatable("reverseengineeringvillagers.busy"));
                }
                cir.setReturnValue(InteractionResult.SUCCESS);
            }
        }
    }

    @Inject(method = "rewardTradeXp", at = @At(value = "INVOKE", target = "net/minecraft/world/entity/npc/villager/Villager.increaseMerchantCareer (Lnet/minecraft/server/level/ServerLevel;)V"))
    public void increaseNumofReverseEngineers(MerchantOffer offer, CallbackInfo ci){
        this.numReverseEngineersLeft += 1;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    public void saveNumReverseEngineersLeft(ValueOutput output, CallbackInfo ci) {
        output.putInt("NumReverseEngineersLeft", this.numReverseEngineersLeft);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    public void readNumReverseEngineersLeft(ValueInput input, CallbackInfo ci) {
        this.numReverseEngineersLeft = input.getIntOr("NumReverseEngineersLeft", 0);
    }

    @Inject(method = "die", at = @At("HEAD"))
    public void dropREItemOnDeath(DamageSource source, CallbackInfo ci){
        if(!this.level().isClientSide()) {
            this.getBrain().getMemory(ReverseEngineeringMemories.REVERSE_ENGINEER_ITEM).ifPresent(itemStack -> this.spawnAtLocation((ServerLevel) level(), itemStack));
        }
    }
}
