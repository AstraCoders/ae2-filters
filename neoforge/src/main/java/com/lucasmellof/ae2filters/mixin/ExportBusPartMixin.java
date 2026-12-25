package com.lucasmellof.ae2filters.mixin;

import java.util.Set;

import com.llamalad7.mixinextras.sugar.Local;

import com.lucasmellof.ae2filters.filter.FilterCards;
import com.lucasmellof.ae2filters.filter.FilteredExport;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import appeng.api.behaviors.StackExportStrategy;
import appeng.api.behaviors.StackTransferContext;
import appeng.api.networking.IGrid;
import appeng.api.parts.IPartItem;
import appeng.api.stacks.AEKeyType;
import appeng.core.settings.TickRates;
import appeng.parts.automation.ExportBusPart;
import appeng.parts.automation.IOBusPart;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
@Mixin(value = ExportBusPart.class, remap = false)
public abstract class ExportBusPartMixin extends IOBusPart {

    @Unique
    private boolean ae2filters$cardsRead;
    @Unique
    @Nullable
    private FilteredExport ae2filters$cardExport;

    private ExportBusPartMixin(TickRates tickRates, Set<AEKeyType> keyTypes, IPartItem<?> partItem) {
        super(tickRates, keyTypes, partItem);
    }

    @Shadow
    protected abstract StackExportStrategy getExportStrategy();

    // The last call is the return value, after the configured slots had their turn.
    @Inject(method = "doBusWork", at = @At(value = "INVOKE", target = "Lappeng/api/behaviors/StackTransferContext;hasDoneWork()Z", ordinal = 1))
    private void ae2filters$exportMatches(IGrid grid, CallbackInfoReturnable<Boolean> cir,
            @Local(name = "context") StackTransferContext context) {
        if (!ae2filters$cardsRead) {
            var rules = FilterCards.rulesOf(getUpgrades());
            ae2filters$cardExport = rules.isEmpty() ? null : new FilteredExport(rules);
            ae2filters$cardsRead = true;
        }
        if (ae2filters$cardExport != null && context.hasOperationsLeft()) {
            ae2filters$cardExport.run(context, getExportStrategy());
        }
    }

    @Override
    public void upgradesChanged() {
        super.upgradesChanged();
        ae2filters$cardsRead = false;
    }
}
