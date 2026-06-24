package com.treeforge.modmenu;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import com.treeforge.screen.TreeForgeScreen;

public final class TreeForgeModMenuApi implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return TreeForgeScreen::new;
    }
}
