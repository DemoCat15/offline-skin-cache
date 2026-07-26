package com.offlineskin;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.offlineskin.cache.SkinCacheManager;
import com.offlineskin.config.ModConfig;
import com.offlineskin.gui.SkinCacheScreen;
import com.offlineskin.handler.PlayerJoinHandler;

import java.nio.file.Path;

public class OfflineSkinCacheClient implements ClientModInitializer {
    public static final String MOD_ID = "offline-skin-cache";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Path CACHE_DIR = FabricLoader.getInstance()
        .getGameDir().resolve("offline-skin-cache");

    public static ModConfig CONFIG;
    public static SkinCacheManager CACHE_MANAGER;

    // Обнаруженные моды
    public static boolean CPM_LOADED = false;

    private static KeyMapping openGuiKey;

    @Override
    public void onInitializeClient() {
        CONFIG = ModConfig.load();
        CACHE_MANAGER = new SkinCacheManager(CACHE_DIR);

        // Проверяем CPM
        CPM_LOADED = FabricLoader.getInstance().isModLoaded("customizableplayermodels");

        LOGGER.info("[OfflineSkinCache] Initialized!");
        LOGGER.info("  Ely.By: ✅ Кэширование скинов");
        LOGGER.info("  CPM (Customizable Player Models): {}", CPM_LOADED ? "✅ Обнаружен" : "❌ Не найден");

        // Регистрация keybind (клавиша K)
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.offlineskin.open_gui",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_K,
            "category.offlineskin.general"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openGuiKey.consumeClick() && client.screen == null) {
                Minecraft.getInstance().setScreen(new SkinCacheScreen(null));
            }
        });

        PlayerJoinHandler.register();

        if (CPM_LOADED) {
            LOGGER.info("[OfflineSkinCache] CPM интеграция активна! Модели будут кэшироваться.");
        }
    }
}
