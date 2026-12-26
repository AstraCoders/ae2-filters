package com.lucasmellof.ae2filters.menu;

import java.util.List;
import java.util.Objects;

import com.lucasmellof.ae2filters.Constants;
import com.lucasmellof.ae2filters.attribute.AttributeRule;
import com.lucasmellof.ae2filters.attribute.list.RecipeInputAttribute;
import com.lucasmellof.ae2filters.filter.GameData;
import com.lucasmellof.ae2filters.item.AttributeCardItem;
import com.lucasmellof.ae2filters.item.AttributeFilterConfig;
import com.lucasmellof.ae2filters.network.packets.SetAttributeRulesPayload;
import org.jetbrains.annotations.Nullable;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import appeng.api.stacks.AEKey;
import appeng.menu.AEBaseMenu;
import appeng.menu.SlotSemantics;
import appeng.menu.guisync.ClientActionKey;
import appeng.menu.guisync.GuiSync;
import appeng.menu.guisync.PacketWritable;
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

    private static final ClientActionKey<Void> CYCLE_MODE = new ClientActionKey<>("cycleMode");

    private final FilterCardHost host;
    private final ConfigInventory sample = ConfigInventory.configTypes(1).build();
    private @Nullable AEKey recipeSample;
    private int recipeGeneration;

    @GuiSync(1)
    public AttributeFilterConfig config = AttributeFilterConfig.DEFAULT;

    @GuiSync(2)
    public RecipeSuggestions recipeSuggestions = new RecipeSuggestions(List.of());

    public record RecipeSuggestions(List<Identifier> types) implements PacketWritable {
        private static final StreamCodec<RegistryFriendlyByteBuf, List<Identifier>> STREAM_CODEC =
                ByteBufCodecs.fromCodecWithRegistries(Identifier.CODEC.listOf());

        public RecipeSuggestions(RegistryFriendlyByteBuf buffer) {
            this(STREAM_CODEC.decode(buffer));
        }

        @Override
        public void writeToPacket(RegistryFriendlyByteBuf buffer) {
            STREAM_CODEC.encode(buffer, types);
        }
    }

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
            var key = getSample();
            var generation = GameData.generation();
            if (!Objects.equals(recipeSample, key) || recipeGeneration != generation) {
                recipeSample = key;
                recipeGeneration = generation;
                recipeSuggestions = new RecipeSuggestions(key == null ? List.of()
                        : RecipeInputAttribute.of(key).map(RecipeInputAttribute::recipeType).toList());
            }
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
            ClientPacketDistributor.sendToServer(new SetAttributeRulesPayload(containerId, rules));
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
