package com.lucasmellof.ae2filters.client;

import com.lucasmellof.ae2filters.Constants;
import com.lucasmellof.ae2filters.client.screens.AttributeCardScreen;
import com.lucasmellof.ae2filters.client.screens.ListCardScreen;
import com.lucasmellof.ae2filters.filter.GameData;
import com.lucasmellof.ae2filters.menu.AttributeCardMenu;
import com.lucasmellof.ae2filters.menu.ListCardMenu;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RecipesUpdatedEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;

import appeng.init.client.InitScreens;

@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
public final class AE2FiltersClient {

    public AE2FiltersClient(IEventBus modBus) {
        modBus.addListener(AE2FiltersClient::registerScreens);
        NeoForge.EVENT_BUS.addListener((RecipesUpdatedEvent event) -> GameData.invalidate());
    }

    private static void registerScreens(RegisterMenuScreensEvent event) {
        InitScreens.register(event, ListCardMenu.TYPE, ListCardScreen::new, "/screens/ae2filters/list_card.json");
        InitScreens.register(event, AttributeCardMenu.TYPE, AttributeCardScreen::new,
                "/screens/ae2filters/attribute_card.json");
    }
}
