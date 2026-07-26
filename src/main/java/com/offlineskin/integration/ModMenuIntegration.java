package com.offlineskin.integration;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import com.offlineskin.OfflineSkinCacheClient;
import com.offlineskin.gui.SkinCacheScreen;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new SkinCacheScreen(parent);
    }
}
