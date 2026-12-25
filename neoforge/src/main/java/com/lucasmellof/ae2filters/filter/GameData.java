package com.lucasmellof.ae2filters.filter;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.fml.util.thread.EffectiveSide;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * Reloadable game data for the current logical side. AE2 asks filters about keys without passing a level along.
 */
public record GameData(RecipeManager recipes, RegistryAccess registries, FeatureFlagSet features) {

    private static final AtomicInteger GENERATION = new AtomicInteger();

    public static Optional<GameData> current() {
        if (EffectiveSide.get().isClient()) {
            return Client.current();
        }
        return Optional.ofNullable(ServerLifecycleHooks.getCurrentServer())
                .map(server -> new GameData(server.getRecipeManager(), server.registryAccess(),
                        server.getWorldData().enabledFeatures()));
    }

    /** Changes whenever tags or recipes do, so cached verdicts know when they are stale. */
    public static int generation() {
        return GENERATION.get();
    }

    public static void invalidate() {
        GENERATION.incrementAndGet();
    }

    // Separate class, so a dedicated server never loads Minecraft.
    private static final class Client {
        static Optional<GameData> current() {
            return Optional.ofNullable(Minecraft.getInstance().level)
                    .map(level -> new GameData(level.getRecipeManager(), level.registryAccess(),
                            level.enabledFeatures()));
        }
    }
}
