package com.leonardobishop.quests.bukkit.api;

import com.leonardobishop.quests.bukkit.api.menu.QuestMenuPresentationService;
import com.leonardobishop.quests.bukkit.api.menu.QuestMenuService;
import com.leonardobishop.quests.common.plugin.Quests;
import org.jspecify.annotations.NullMarked;

/**
 * Public Bukkit-facing Quests API.
 *
 * <p>The active implementation is published through Bukkit's services manager.</p>
 */
@NullMarked
public interface BukkitQuests extends Quests {

    /**
     * Gets the service which owns all Quests menu entry points.
     *
     * @return quest menu service
     */
    QuestMenuService getQuestMenuService();

    /**
     * Gets the service which resolves the configured native menu presentation.
     *
     * @return quest menu presentation service
     */
    QuestMenuPresentationService getQuestMenuPresentationService();
}
