package com.lucasmellof.ae2filters.mixin;

import appeng.api.storage.cells.ICellWorkbenchItem;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.items.storage.ViewCellItem;
import appeng.util.prioritylist.IPartitionList;
import appeng.util.prioritylist.MergedPriorityList;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.lucasmellof.ae2filters.filter.FilterCards;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
@Mixin(value = ViewCellItem.class, remap = false)
public abstract class ViewCellItemMixin {

    // AE2 skips view cells without configured keys, but the cards alone are a filter too
    @ModifyExpressionValue(
            method = "createFilter",
            at = @At(value = "INVOKE", target = "Lappeng/api/stacks/KeyCounter;isEmpty()Z"))
    private static boolean ae2filters$keepCellsWithCards(
            boolean empty, @Local(name = "currentViewCell") ItemStack viewCell) {
        return empty && FilterCards.rulesOf(ae2filters$upgradesOf(viewCell)).isEmpty();
    }

    @WrapOperation(
            method = "createFilter",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lappeng/util/prioritylist/MergedPriorityList;addNewList(Lappeng/util/prioritylist/IPartitionList;Z)V"))
    private static void ae2filters$addCards(
            MergedPriorityList merged,
            IPartitionList list,
            boolean isWhitelist,
            Operation<Void> original,
            @Local(name = "currentViewCell") ItemStack viewCell) {
        original.call(merged, FilterCards.extend(list, ae2filters$upgradesOf(viewCell)), isWhitelist);
    }

    @Unique
    private static IUpgradeInventory ae2filters$upgradesOf(ItemStack viewCell) {
        return ((ICellWorkbenchItem) viewCell.getItem()).getUpgrades(viewCell);
    }
}
