package com.offlineskin.handler;

import com.offlineskin.OfflineSkinCacheClient;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

public class PlayerJoinHandler {
    public static void register() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (!OfflineSkinCacheClient.CONFIG.autoCacheOnJoin) return;

            if (client.player != null) {
                String nickname = client.player.getName().getString();

                // Кэшируем Ely.By скин
                if (OfflineSkinCacheClient.CONFIG.cacheElyBy && 
                    OfflineSkinCacheClient.CONFIG.skinLoaderPriority > 0) {

                    OfflineSkinCacheClient.CACHE_MANAGER.cacheElyBySkin(nickname)
                        .thenAccept(success -> {
                            if (success) OfflineSkinCacheClient.LOGGER.info("Cached Ely.By skin for {}", nickname);
                        });

                    OfflineSkinCacheClient.CACHE_MANAGER.cacheElyByCape(nickname);
                }
            }
        });
    }
}
