package com.offlineskin.mixin;

import com.offlineskin.OfflineSkinCacheClient;
import net.minecraft.client.renderer.texture.HttpTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Перехватывает загрузку текстур по HTTP.
 * Сохраняет скины Ely.By в кэш при скачивании.
 * 
 * Если скин содержит CPM-данные — они тоже сохранятся в PNG,
 * и CPM сможет их извлечь при offline mode.
 */
@Mixin(HttpTexture.class)
public class HttpTextureMixin {

    @Inject(method = "load", at = @At("TAIL"))
    private void onLoad(CallbackInfo ci) {
        if (!OfflineSkinCacheClient.CONFIG.skinLoaderEnabled) return;
        // TODO: Перехватить URL и сохранить в кэш
        // URL содержит skinsystem.ely.by — сохраняем как ely_*.png
    }
}
