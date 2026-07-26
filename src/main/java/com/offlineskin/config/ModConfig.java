package com.offlineskin.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.offlineskin.OfflineSkinCacheClient;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;

public class ModConfig {

    // === Ползунки приоритета (0-100) ===
    public int skinLoaderPriority = 70;
    public int cpmLoaderPriority = 50;

    // === Ползунки интенсивности ===
    public int cacheQuality = 100;
    public int maxCacheSizeMB = 500;
    public int cacheExpiryDays = 30;

    // === Тогглы ===
    public boolean skinLoaderEnabled = true;
    public boolean cpmLoaderEnabled = true;
    public boolean offlineMode = true;
    public boolean autoCacheOnJoin = true;
    public boolean cacheElyBy = true;
    public boolean cacheCPMModels = true;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static ModConfig load() {
        var path = OfflineSkinCacheClient.CACHE_DIR.resolve("config.json");
        if (Files.exists(path)) {
            try (var reader = Files.newBufferedReader(path)) {
                return GSON.fromJson(reader, ModConfig.class);
            } catch (IOException e) {
                OfflineSkinCacheClient.LOGGER.error("Failed to load config", e);
            }
        }
        return new ModConfig();
    }

    public void save() {
        try {
            Files.createDirectories(OfflineSkinCacheClient.CACHE_DIR);
            var path = OfflineSkinCacheClient.CACHE_DIR.resolve("config.json");
            try (var writer = Files.newBufferedWriter(path)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            OfflineSkinCacheClient.LOGGER.error("Failed to save config", e);
        }
    }

    public Screen createGui(Screen parent) {
        return YetAnotherConfigLib.createBuilder()
            .title(Component.literal("⚙️ Offline Skin Cache"))

            // === КАТЕГОРИЯ: Балансировка ===
            .category(ConfigCategory.createBuilder()
                .name(Component.literal("🎚️ Балансировка"))
                .tooltip(Component.literal("Настрой приоритеты загрузчиков"))

                .option(Option.<Integer>createBuilder()
                    .name(Component.literal("🔄 Skin Loader (Ely.By)"))
                    .description(OptionDescription.of(Component.literal(
                        "Приоритет загрузки скинов Ely.By (0 = выкл, 100 = макс)")))
                    .binding(70, () -> skinLoaderPriority, v -> skinLoaderPriority = v)
                    .controller(opt -> IntegerSliderControllerBuilder.create(opt)
                        .range(0, 100)
                        .step(1)
                        .formatValue(v -> Component.literal(v + "%")))
                    .build())

                .option(Option.<Integer>createBuilder()
                    .name(Component.literal("🎭 CPM Model Loader"))
                    .description(OptionDescription.of(Component.literal(
                        "Приоритет загрузки моделей CPM (0 = выкл, 100 = макс)")))
                    .binding(50, () -> cpmLoaderPriority, v -> cpmLoaderPriority = v)
                    .controller(opt -> IntegerSliderControllerBuilder.create(opt)
                        .range(0, 100)
                        .step(1)
                        .formatValue(v -> Component.literal(v + "%")))
                    .build())

                .option(Option.<Integer>createBuilder()
                    .name(Component.literal("📊 Качество кэша"))
                    .description(OptionDescription.of(Component.literal(
                        "Качество сохраняемых текстур (влияет на размер файлов)")))
                    .binding(100, () -> cacheQuality, v -> cacheQuality = v)
                    .controller(opt -> IntegerSliderControllerBuilder.create(opt)
                        .range(25, 100)
                        .step(5)
                        .formatValue(v -> Component.literal(v + "%")))
                    .build())

                .build())

            // === КАТЕГОРИЯ: Кэширование ===
            .category(ConfigCategory.createBuilder()
                .name(Component.literal("💾 Кэширование"))
                .tooltip(Component.literal("Настройки хранения"))

                .option(Option.<Integer>createBuilder()
                    .name(Component.literal("💽 Макс размер кэша"))
                    .description(OptionDescription.of(Component.literal(
                        "Максимальный размер папки кэша в мегабайтах")))
                    .binding(500, () -> maxCacheSizeMB, v -> maxCacheSizeMB = v)
                    .controller(opt -> IntegerSliderControllerBuilder.create(opt)
                        .range(50, 2048)
                        .step(50)
                        .formatValue(v -> Component.literal(v + " MB")))
                    .build())

                .option(Option.<Integer>createBuilder()
                    .name(Component.literal("🗓️ Срок хранения"))
                    .description(OptionDescription.of(Component.literal(
                        "Дней до автоматической очистки устаревших файлов")))
                    .binding(30, () -> cacheExpiryDays, v -> cacheExpiryDays = v)
                    .controller(opt -> IntegerSliderControllerBuilder.create(opt)
                        .range(1, 90)
                        .step(1)
                        .formatValue(v -> Component.literal(v + " дней")))
                    .build())

                .option(Option.<Boolean>createBuilder()
                    .name(Component.literal("⚡ Auto-Cache на входе"))
                    .description(OptionDescription.of(Component.literal(
                        "Автоматически кэшировать при входе на сервер")))
                    .binding(true, () -> autoCacheOnJoin, v -> autoCacheOnJoin = v)
                    .controller(TickBoxControllerBuilder::create)
                    .build())

                .option(Option.<Boolean>createBuilder()
                    .name(Component.literal("📴 Offline Mode"))
                    .description(OptionDescription.of(Component.literal(
                        "Использовать только локальный кэш без интернета")))
                    .binding(true, () -> offlineMode, v -> offlineMode = v)
                    .controller(TickBoxControllerBuilder::create)
                    .build())

                .build())

            // === КАТЕГОРИЯ: Источники ===
            .category(ConfigCategory.createBuilder()
                .name(Component.literal("🌐 Источники"))
                .tooltip(Component.literal("Какие источники кэшировать"))

                .option(Option.<Boolean>createBuilder()
                    .name(Component.literal("🟣 Ely.By скины"))
                    .description(OptionDescription.of(Component.literal(
                        "Кэшировать скины и плащи с Ely.By")))
                    .binding(true, () -> cacheElyBy, v -> cacheElyBy = v)
                    .controller(TickBoxControllerBuilder::create)
                    .build())

                .option(Option.<Boolean>createBuilder()
                    .name(Component.literal("🟢 CPM модели"))
                    .description(OptionDescription.of(Component.literal(
                        "Кэшировать модели Customizable Player Models (.cpmproject)")))
                    .binding(true, () -> cacheCPMModels, v -> cacheCPMModels = v)
                    .controller(TickBoxControllerBuilder::create)
                    .build())

                .build())

            .save(this::save)
            .build()
            .generateScreen(parent);
    }
}
