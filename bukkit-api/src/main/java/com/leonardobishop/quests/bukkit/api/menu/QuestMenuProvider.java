package com.leonardobishop.quests.bukkit.api.menu;

import com.leonardobishop.quests.common.player.QPlayer;
import com.leonardobishop.quests.common.quest.Category;
import com.leonardobishop.quests.common.quest.Quest;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Opens the public Quests menu surfaces.
 */
@NullMarked
public interface QuestMenuProvider {

    /**
     * Opens the built-in main menu when used explicitly as a native fallback.
     * The menu service never delegates its main entry point to an installed provider.
     *
     * @param player player viewing the main menu
     */
    void openMain(QPlayer player);

    void openCategory(QPlayer player, Category category);

    /**
     * Opens a category while preserving an exact native return target when one exists.
     * Providers which own their own navigation can keep the two-argument implementation.
     *
     * @param player player viewing the category
     * @param category category to open
     * @param returnToPrevious exact native return action, or null for a direct opening
     */
    default void openCategory(QPlayer player, Category category, @Nullable Runnable returnToPrevious) {
        this.openCategory(player, category);
    }

    void openStarted(QPlayer player);

    /**
     * Opens the cancellation confirmation for a quest.
     *
     * @param player player viewing the confirmation
     * @param quest quest to cancel
     * @param returnToPrevious exact native return action, or null for a direct opening
     */
    void openCancel(QPlayer player, Quest quest, @Nullable Runnable returnToPrevious);
}
