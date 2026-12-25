package com.lucasmellof.ae2filters.menu;

import java.util.List;

import com.lucasmellof.ae2filters.Constants;
import com.lucasmellof.ae2filters.attribute.AttributeRule;
import com.lucasmellof.ae2filters.item.AttributeCardItem;
import com.lucasmellof.ae2filters.item.AttributeFilterConfig;
import com.lucasmellof.ae2filters.network.packets.SetAttributeRulesPayload;
import org.jetbrains.annotations.Nullable;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.network.PacketDistributor;

import appeng.api.stacks.AEKey;
import appeng.menu.AEBaseMenu;
import appeng.menu.SlotSemantics;
import appeng.menu.guisync.GuiSync;
import appeng.menu.implementations.MenuTypeBuilder;
import appeng.menu.slot.FakeSlot;
import appeng.util.ConfigInventory;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public class AttributeCardMenu extends AEBaseMenu {

    public static final MenuType<AttributeCardMenu> TYPE = MenuTypeBuilder
            .create(AttributeCardMenu::new, FilterCardHost.class)
            .buildUnregistered(Constants.id("attribute_card"));

    private static final String CYCLE_MODE = "cycleMode";

    private final FilterCardHost host;
    private final ConfigInventory sample = ConfigInventory.configTypes(1).build();

    @GuiSync(1)
    public AttributeFilterConfig config = AttributeFilterConfig.DEFAULT;

    public AttributeCardMenu(int id, Inventory playerInventory, FilterCardHost host) {
        super(TYPE, id, playerInventory, host);
        this.host = host;

        addSlot(new FakeSlot(sample.createMenuWrapper(), 0), SlotSemantics.CONFIG);
        createPlayerInventorySlots(playerInventory);

        registerClientAction(CYCLE_MODE, this::cycleMode);
    }

    @Nullable
    public AEKey getSample() {
        return sample.getKey(0);
    }

    @Override
    public void broadcastChanges() {
        if (isServerSide()) {
            config = AttributeCardItem.configOf(host.getItemStack());
        }
        super.broadcastChanges();
    }

    public void cycleMode() {
        if (isClientSide()) {
            sendClientAction(CYCLE_MODE);
        } else {
            save(currentConfig().withMode(currentConfig().mode().next()));
        }
    }

    public void setRules(List<AttributeRule> rules) {
        if (rules.size() > AttributeFilterConfig.MAX_RULES) {
            return;
        }
        if (isClientSide()) {
            PacketDistributor.sendToServer(new SetAttributeRulesPayload(containerId, rules));
        } else {
            save(currentConfig().withRules(rules));
        }
    }

    private AttributeFilterConfig currentConfig() {
        return AttributeCardItem.configOf(host.getItemStack());
    }

    private void save(AttributeFilterConfig newConfig) {
        if (host.isValid()) {
            AttributeCardItem.setConfig(host.getItemStack(), newConfig);
        }
    }
}
