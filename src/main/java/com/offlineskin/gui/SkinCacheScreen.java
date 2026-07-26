package com.offlineskin.gui;

import com.offlineskin.OfflineSkinCacheClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SkinCacheScreen extends Screen {
    private final Screen parent;

    public SkinCacheScreen(Screen parent) {
        super(Component.literal("⚙️ Offline Skin Cache"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = this.height / 4;
        int w = 200;
        int h = 20;
        int gap = 24;

        // Настройки YACL
        this.addRenderableWidget(Button.builder(
            Component.literal("🔧 Настройки (YACL)"),
            btn -> Minecraft.getInstance().setScreen(
                OfflineSkinCacheClient.CONFIG.createGui(this))
        ).bounds(cx - w/2, y, w, h).build());

        // Очистка кэша
        this.addRenderableWidget(Button.builder(
            Component.literal("🗑️ Очистить кэш"),
            btn -> {
                OfflineSkinCacheClient.LOGGER.info("Cache clear requested");
            }
        ).bounds(cx - w/2, y + gap, w, h).build());

        // Назад
        this.addRenderableWidget(Button.builder(
            Component.literal("⬅ Назад"),
            btn -> Minecraft.getInstance().setScreen(parent)
        ).bounds(cx - w/2, y + gap * 4, w, h).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics, mouseX, mouseY, delta);
        super.render(graphics, mouseX, mouseY, delta);

        int cx = this.width / 2;
        graphics.drawCenteredString(this.font, this.title, cx, 20, 0x00FFFF);

        int y = this.height / 4 + 80;
        var cfg = OfflineSkinCacheClient.CONFIG;
        var cache = OfflineSkinCacheClient.CACHE_MANAGER;

        // Статистика
        graphics.drawCenteredString(this.font, 
            Component.literal("📁 Скинов: " + cache.getSkinCacheCount() + 
                " | CPM моделей: " + cache.getCPMCacheCount()), 
            cx, y, 0xAAAAAA);

        graphics.drawCenteredString(this.font,
            Component.literal("💽 Размер: " + cache.getCacheSizeMB() + " MB / " + cfg.maxCacheSizeMB + " MB"),
            cx, y + 14, 0xAAAAAA);

        // Приоритеты
        graphics.drawCenteredString(this.font,
            Component.literal("🔄 Skin: " + cfg.skinLoaderPriority + "%  |  🎭 CPM: " + cfg.cpmLoaderPriority + "%"),
            cx, y + 30, 0x55FF55);

        // Статус CPM
        graphics.drawCenteredString(this.font,
            Component.literal("CPM: " + (OfflineSkinCacheClient.CPM_LOADED ? "✅ Активен" : "❌ Не установлен")),
            cx, y + 48, 0xFFAA00);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }
}
