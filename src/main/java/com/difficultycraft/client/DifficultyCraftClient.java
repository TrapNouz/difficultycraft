package com.difficultycraft.client;

import com.difficultycraft.DifficultyCraft;
import com.difficultycraft.network.ClientThreatData;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

/** Client entry point. Never loaded on a dedicated server. */
@Mod(value = DifficultyCraft.MODID, dist = Dist.CLIENT)
public class DifficultyCraftClient {

    public DifficultyCraftClient(IEventBus modEventBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, HudConfig.SPEC);
        // Mods menu -> DifficultyCraft -> Config
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        modEventBus.addListener(DifficultyCraftClient::onRegisterGuiLayers);
        NeoForge.EVENT_BUS.addListener(DifficultyCraftClient::onLoggingOut);
    }

    private static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(DifficultyCraft.MODID, "difficulty_hud"),
                new DifficultyHud());
    }

    private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientThreatData.clear();
    }
}
