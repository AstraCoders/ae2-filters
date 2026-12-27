package com.lucasmellof.ae2filters.client;

import com.lucasmellof.ae2filters.Constants;
import com.lucasmellof.ae2filters.client.screens.AttributeCardScreen;
import com.lucasmellof.ae2filters.client.screens.ListCardScreen;
import com.lucasmellof.ae2filters.filter.GameData;
import com.lucasmellof.ae2filters.menu.AttributeCardMenu;
import com.lucasmellof.ae2filters.menu.ListCardMenu;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.RegisterEvent;

import appeng.client.InitScreens;

@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
public final class AE2FiltersClient {

    public AE2FiltersClient(IEventBus modBus) {
        modBus.addListener(AE2FiltersClient::registerScreens);
        NeoForge.EVENT_BUS.addListener((RecipesReceivedEvent event) -> GameData.invalidate());
    }

    private static void registerScreens(RegisterEvent event) {
        event.register(ClientRegistries.MENU_SCREEN, helper -> {
            InitScreens.ScreenRegistrar registrar =
                    (type, constructor) -> helper.register(BuiltInRegistries.MENU.getKey(type), constructor);
            InitScreens.register(registrar, ListCardMenu.TYPE, ListCardScreen::new, "/screens/ae2filters/list_card.json");
            InitScreens.register(registrar, AttributeCardMenu.TYPE, AttributeCardScreen::new,
                    "/screens/ae2filters/attribute_card.json");
        });
    }
}
