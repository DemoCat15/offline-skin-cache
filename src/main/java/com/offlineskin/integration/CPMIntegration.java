package com.offlineskin.integration;

import com.offlineskin.OfflineSkinCacheClient;

/**
 * Интеграция с Customizable Player Models (CPM) by tom5454.
 * 
 * CPM работает на Fabric 26.1.2 и хранит модели:
 * 1. В PNG-скинах (встроенные данные в неиспользуемых пикселях)
 * 2. В отдельных .cpmproject файлах
 * 3. На сервере через CPM Bukkit plugin
 * 
 * Наш мод кэширует:
 * - Скины Ely.By (которые могут содержать CPM-данные)
 * - Отдельные .cpmproject файлы
 * 
 * При offline mode подменяем скины на закэшированные —
 * CPM сам извлечёт модель из PNG.
 */
public class CPMIntegration {

    /**
     * Сохраняет .cpmproject файл в кэш.
     */
    public static void cacheModel(String modelId, byte[] data) {
        if (!OfflineSkinCacheClient.CONFIG.cacheCPMModels) return;
        if (OfflineSkinCacheClient.CONFIG.cpmLoaderPriority <= 0) return;
        OfflineSkinCacheClient.CACHE_MANAGER.saveCPMModel(modelId, data);
    }

    /**
     * Получает .cpmproject из кэша.
     */
    public static byte[] getModel(String modelId) {
        if (!OfflineSkinCacheClient.CONFIG.cacheCPMModels) return null;
        return OfflineSkinCacheClient.CACHE_MANAGER.getCPMModel(modelId);
    }

    /**
     * Проверяет наличие модели в кэше.
     */
    public static boolean hasModelOffline(String modelId) {
        return OfflineSkinCacheClient.CACHE_MANAGER.hasCPMModel(modelId);
    }

    /**
     * Кэширует модель по URL (например, с GitHub Gist).
     */
    public static void cacheModelFromURL(String modelId, String url) {
        if (!OfflineSkinCacheClient.CONFIG.cacheCPMModels) return;
        OfflineSkinCacheClient.CACHE_MANAGER.cacheCPMModelFromURL(modelId, url)
            .thenAccept(success -> {
                if (success) {
                    OfflineSkinCacheClient.LOGGER.info("Cached CPM model {} from URL", modelId);
                }
            });
    }

    /**
     * Проверяет, загружен ли CPM.
     */
    public static boolean isCPMAvailable() {
        return OfflineSkinCacheClient.CPM_LOADED;
    }

    /**
     * При входе на сервер с CPM plugin — модели синхронизируются.
     * Мы перехватываем их через mixin и сохраняем здесь.
     */
    public static void onCPMSync(String playerName, byte[] modelData) {
        if (!OfflineSkinCacheClient.CONFIG.cacheCPMModels) return;
        cacheModel(playerName, modelData);
    }
}
