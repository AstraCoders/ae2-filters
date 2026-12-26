package com.lucasmellof.ae2filters.menu;

import com.lucasmellof.ae2filters.Constants;
import com.lucasmellof.ae2filters.item.ListCardItem;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

import appeng.menu.AEBaseMenu;
import appeng.menu.SlotSemantics;
import appeng.menu.guisync.GuiSync;
import appeng.menu.guisync.ClientActionKey;
import appeng.menu.implementations.MenuTypeBuilder;
import appeng.menu.slot.FakeSlot;
import appeng.util.ConfigInventory;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public class ListCardMenu extends AEBaseMenu {

    public static final MenuType<ListCardMenu> TYPE = MenuTypeBuilder
            .create(ListCardMenu::new, FilterCardHost.class)
            .buildUnregistered(Constants.id("list_card"));

    private static final ClientActionKey<Void> TOGGLE_DENY = new ClientActionKey<>("toggleDeny");
    private static final ClientActionKey<Void> TOGGLE_MATCH_COMPONENTS = new ClientActionKey<>("toggleMatchComponents");
    private static final ClientActionKey<Void> CLEAR = new ClientActionKey<>("clear");

    private final FilterCardHost host;
    private final ConfigInventory entries;

    @GuiSync(1)
    public boolean deny;
    @GuiSync(2)
    public boolean matchComponents;

    public ListCardMenu(int id, Inventory playerInventory, FilterCardHost host) {
        super(TYPE, id, playerInventory, host);
        this.host = host;
        this.entries = ConfigInventory.configTypes(ListCardItem.SLOTS)
                .slotFilter(ListCardItem::isAllowedEntry)
                .changeListener(this::saveEntries)
                .build();
        entries.beginBatch();
        entries.readFromList(ListCardItem.configOf(host.getItemStack()).entries());
        entries.endBatchSuppressed();

        var slots = entries.createMenuWrapper();
        for (var i = 0; i < slots.size(); i++) {
            addSlot(new FakeSlot(slots, i), SlotSemantics.CONFIG);
        }
        createPlayerInventorySlots(playerInventory);

        registerClientAction(TOGGLE_DENY, this::toggleDeny);
        registerClientAction(TOGGLE_MATCH_COMPONENTS, this::toggleMatchComponents);
        registerClientAction(CLEAR, this::clear);
    }

    private void saveEntries() {
        if (isServerSide() && host.isValid()) {
            var card = host.getItemStack();
            ListCardItem.setConfig(card, ListCardItem.configOf(card).withEntries(entries.toList()));
        }
    }

    @Override
    public void broadcastChanges() {
        if (isServerSide()) {
            var config = ListCardItem.configOf(host.getItemStack());
            deny = config.deny();
            matchComponents = config.matchComponents();
        }
        super.broadcastChanges();
    }

    public void toggleDeny() {
        if (isClientSide()) {
            sendClientAction(TOGGLE_DENY);
        } else if (host.isValid()) {
            var card = host.getItemStack();
            ListCardItem.setConfig(card, ListCardItem.configOf(card).toggleDeny());
        }
    }

    public void toggleMatchComponents() {
        if (isClientSide()) {
            sendClientAction(TOGGLE_MATCH_COMPONENTS);
        } else if (host.isValid()) {
            var card = host.getItemStack();
            ListCardItem.setConfig(card, ListCardItem.configOf(card).toggleMatchComponents());
        }
    }

    public void clear() {
        if (isClientSide()) {
            sendClientAction(CLEAR);
        } else {
            entries.clear();
        }
    }
}
