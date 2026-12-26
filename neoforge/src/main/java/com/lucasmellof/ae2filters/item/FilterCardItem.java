package com.lucasmellof.ae2filters.item;

import appeng.api.implementations.menuobjects.IMenuItem;
import appeng.items.materials.UpgradeCardItem;
import appeng.menu.MenuOpener;
import appeng.menu.locator.ItemMenuHostLocator;
import appeng.menu.locator.MenuLocators;
import com.lucasmellof.ae2filters.filter.CardRule;
import com.lucasmellof.ae2filters.menu.FilterCardHost;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;

/**
 * An upgrade card that carries its own filter. It is configured in hand and then installed like any other card.
 */
public abstract class FilterCardItem extends UpgradeCardItem implements IMenuItem {

    private static final int MAX_TOOLTIP_LINES = 8;

    protected FilterCardItem(Properties properties) {
        super(properties);
    }

    /** The rule this card describes, or empty if it wasn't configured. */
    public abstract Optional<CardRule> compile(ItemStack stack);

    protected abstract MenuType<?> menuType();

    /** Tooltip lines describing the configuration. Empty if it wasn't configured. */
    protected abstract List<Component> describe(ItemStack stack);

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            MenuOpener.open(menuType(), player, MenuLocators.forHand(player, hand));
        }
        return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
    }

    @Override
    public FilterCardHost getMenuHost(Player player, ItemMenuHostLocator locator, @Nullable BlockHitResult hitResult) {
        return new FilterCardHost(this, player, locator);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        var description = describe(stack);
        description.stream()
                .limit(MAX_TOOLTIP_LINES)
                .map(line -> line.copy().withStyle(ChatFormatting.AQUA))
                .forEach(lines);
        if (description.size() > MAX_TOOLTIP_LINES) {
            lines.accept(Component.literal("…").withStyle(ChatFormatting.AQUA));
        }
        super.appendHoverText(stack, context, display, lines, flag);
    }
}
