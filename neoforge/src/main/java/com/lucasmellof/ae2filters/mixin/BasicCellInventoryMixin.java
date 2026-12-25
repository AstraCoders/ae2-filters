package com.lucasmellof.ae2filters.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import com.lucasmellof.ae2filters.filter.CardPartitionList;
import com.lucasmellof.ae2filters.filter.FilterCards;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import appeng.api.upgrades.IUpgradeInventory;
import appeng.me.cells.BasicCellInventory;
import appeng.util.prioritylist.IPartitionList;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
@Mixin(value = BasicCellInventory.class, remap = false)
public abstract class BasicCellInventoryMixin {

    @Shadow
    @Final
    private IPartitionList partitionList;

    @Shadow
    public abstract IUpgradeInventory getUpgradesInventory();

    @ModifyExpressionValue(method = "<init>", at = @At(value = "INVOKE", target = "Lappeng/util/prioritylist/IPartitionList$Builder;build()Lappeng/util/prioritylist/IPartitionList;"))
    private IPartitionList ae2filters$addCards(IPartitionList filter) {
        return FilterCards.extend(filter, getUpgradesInventory());
    }

    @ModifyExpressionValue(method = "<init>", at = @At(value = "INVOKE", target = "Ljava/util/Set;isEmpty()Z"))
    private boolean ae2filters$ignoreConfiguredTypeCount(boolean configEmpty) {
        return configEmpty || partitionList instanceof CardPartitionList;
    }
}
