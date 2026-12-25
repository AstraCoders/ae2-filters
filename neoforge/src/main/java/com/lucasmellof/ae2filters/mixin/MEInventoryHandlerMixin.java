package com.lucasmellof.ae2filters.mixin;

import appeng.me.storage.MEInventoryHandler;
import appeng.util.prioritylist.IPartitionList;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.lucasmellof.ae2filters.filter.CardPartitionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
@Mixin(value = MEInventoryHandler.class, remap = false)
public abstract class MEInventoryHandlerMixin {

    @Shadow
    private IPartitionList partitionList;

    @ModifyExpressionValue(method = "isPreferredStorageFor", at = @At(value = "INVOKE", target = "Lappeng/util/prioritylist/IPartitionList;isListed(Lappeng/api/stacks/AEKey;)Z"))
    private boolean ae2filters$ignoreDenyOnly(boolean listed) {
        return listed && !(partitionList instanceof CardPartitionList cards && cards.onlyDenies());
    }
}
