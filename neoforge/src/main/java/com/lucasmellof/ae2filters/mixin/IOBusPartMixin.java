package com.lucasmellof.ae2filters.mixin;

import appeng.api.upgrades.IUpgradeableObject;
import appeng.parts.automation.IOBusPart;
import appeng.util.prioritylist.IPartitionList;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.lucasmellof.ae2filters.filter.FilterCards;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
@Mixin(value = IOBusPart.class, remap = false)
public abstract class IOBusPartMixin {

    @ModifyExpressionValue(
            method = "getFilter",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lappeng/util/prioritylist/IPartitionList$Builder;build()Lappeng/util/prioritylist/IPartitionList;"))
    private IPartitionList ae2filters$addCards(IPartitionList filter) {
        return FilterCards.extend(filter, ((IUpgradeableObject) this).getUpgrades());
    }
}
