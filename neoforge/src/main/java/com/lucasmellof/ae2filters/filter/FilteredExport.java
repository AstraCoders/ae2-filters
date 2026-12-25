package com.lucasmellof.ae2filters.filter;

import java.util.ArrayList;
import java.util.List;

import appeng.api.behaviors.StackExportStrategy;
import appeng.api.behaviors.StackTransferContext;
import appeng.api.stacks.AEKey;
import appeng.util.prioritylist.DefaultPriorityList;

/**
 * Lets an export bus export whatever its filter cards match, on top of the keys configured in its slots.
 */
public final class FilteredExport {

    /** Bounds the work per tick if the target refuses most of what matches. */
    private static final int MAX_ATTEMPTS = 32;

    private final CardPartitionList filter;
    private int cursor;

    public FilteredExport(List<CardRule> rules) {
        this.filter = new CardPartitionList(DefaultPriorityList.INSTANCE, rules);
    }

    public void run(StackTransferContext context, StackExportStrategy target) {
        // Exporting changes the inventory, so collect first.
        var candidates = new ArrayList<AEKey>();
        for (var entry : context.getInternalStorage().getCachedInventory()) {
            if (entry.getLongValue() > 0 && filter.isListed(entry.getKey())) {
                candidates.add(entry.getKey());
            }
        }

        var attempts = Math.min(MAX_ATTEMPTS, candidates.size());
        for (var i = 0; i < attempts && context.hasOperationsLeft(); i++) {
            // Resume where the last tick stopped, so keys the target refuses don't starve the others.
            cursor = (cursor + 1) % candidates.size();
            var what = candidates.get(cursor);
            var perOperation = what.getAmountPerOperation();
            var moved = target.transfer(context, what, (long) context.getOperationsRemaining() * perOperation);
            if (moved > 0) {
                context.reduceOperationsRemaining(Math.max(1, moved / perOperation));
            }
        }
    }
}
