package com.leonardobishop.quests.bukkit.listener;

import com.leonardobishop.quests.bukkit.api.menu.QuestMenuService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginDisableEvent;

public final class QuestMenuProviderListener implements Listener {

    private final QuestMenuService menuService;

    public QuestMenuProviderListener(QuestMenuService menuService) {
        this.menuService = menuService;
    }

    @EventHandler
    public void onPluginDisable(PluginDisableEvent event) {
        menuService.uninstallProvider(event.getPlugin());
    }
}
