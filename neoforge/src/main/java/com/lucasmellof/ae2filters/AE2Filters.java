package com.lucasmellof.ae2filters;

import com.lucasmellof.ae2filters.filter.GameData;
import com.lucasmellof.ae2filters.network.AE2FNetwork;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import appeng.api.ids.AECreativeTabIds;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
@Mod(Constants.MOD_ID)
public class AE2Filters {

    public AE2Filters(IEventBus modBus) {
        ModContent.register(modBus);
        modBus.addListener(AE2Filters::setup);
        modBus.addListener(AE2FNetwork::registerPayloads);
        modBus.addListener(AE2Filters::fillCreativeTabs);
        NeoForge.EVENT_BUS.addListener((TagsUpdatedEvent event) -> GameData.invalidate());
    }

    private static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModContent::registerUpgrades);
    }

    private static void fillCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(AECreativeTabIds.MAIN)) {
            ModContent.cards().forEach(event::accept);
        }
    }
}
