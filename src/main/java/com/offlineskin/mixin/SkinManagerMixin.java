package com.offlineskin.mixin;

import com.offlineskin.OfflineSkinCacheClient;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.minecraft.client.resources.SkinManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Перехватывает загрузку скинов.
 * Если offline mode включен и есть локальный кэш Ely.By — 
 * подменяет удалённые скины на локальные файлы.
 * 
 * CPM автоматически извлечёт модель из PNG-скина,
 * поэтому нам достаточно подменить сам скин.
 */
@Mixin(SkinManager.class)
public class SkinManagerMixin {

    @Inject(
        method = "registerSkins",
        at = @At("HEAD"),
        cancellable = true
    )
    private void onRegisterSkins(
        com.mojang.authlib.GameProfile profile,
        SkinManager.SkinTextureCallback callback,
        boolean requireSecure,
        CallbackInfoReturnable<CompletableFuture<Map<MinecraftProfileTexture.Type, MinecraftProfileTexture>>> cir
    ) {
        if (!OfflineSkinCacheClient.CONFIG.skinLoaderEnabled) return;
        if (OfflineSkinCacheClient.CONFIG.skinLoaderPriority <= 0) return;

        String nickname = profile.getName();

        // Проверяем локальный кэш Ely.By
        var localSkin = OfflineSkinCacheClient.CACHE_MANAGER.getLocalSkin(nickname, "ely");

        if (localSkin != null && OfflineSkinCacheClient.CONFIG.offlineMode) {
            OfflineSkinCacheClient.LOGGER.info("[Offline] Using cached Ely.By skin for {}", nickname);
            // TODO: Загрузить localSkin как ResourceLocation через DynamicTexture
            // CPM сам извлечёт модель из этого PNG
        }
    }
}
