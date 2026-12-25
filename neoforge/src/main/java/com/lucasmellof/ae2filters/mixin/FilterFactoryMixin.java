package com.lucasmellof.ae2filters.mixin;

import appeng.api.upgrades.IUpgradeableObject;
import appeng.parts.automation.FormationPlanePart;
import appeng.parts.storagebus.StorageBusPart;
import appeng.util.prioritylist.IPartitionList;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.lucasmellof.ae2filters.filter.FilterCards;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
@Mixin(
        value = {StorageBusPart.class, FormationPlanePart.class},
        remap = false)
public abstract class FilterFactoryMixin {

    @ModifyReturnValue(method = "createFilter", at = @At("RETURN"))
    private IPartitionList ae2filters$addCards(IPartitionList filter) {
        return FilterCards.extend(filter, ((IUpgradeableObject) this).getUpgrades());
    }
}
