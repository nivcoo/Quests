package com.leonardobishop.quests.bukkit.api.menu;

import com.leonardobishop.quests.common.player.QPlayer;
import com.leonardobishop.quests.common.quest.Category;
import com.leonardobishop.quests.common.quest.Quest;
import org.jspecify.annotations.NullMarked;

/**
 * Resolves the player-specific ItemStacks and semantic states used by native Quests menus.
 */
@NullMarked
public interface QuestMenuPresentationService {

    QuestCategoryMenuPresentation getCategoryPresentation(QPlayer player, Category category);

    QuestMenuPresentation getQuestPresentation(QPlayer player, Quest quest);

    /**
     * Gets the effective configured started-quest limit, including rank permissions.
     * Offline players receive the configured default limit.
     *
     * @param player quest player
     * @return effective quest limit
     */
    int getQuestLimit(QPlayer player);
}
