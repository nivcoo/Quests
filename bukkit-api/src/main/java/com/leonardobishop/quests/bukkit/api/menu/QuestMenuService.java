package com.leonardobishop.quests.bukkit.api.menu;

import com.leonardobishop.quests.common.player.QPlayer;
import com.leonardobishop.quests.common.quest.Category;
import com.leonardobishop.quests.common.quest.Quest;
import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Owns the Quests menu entry points and routes replaceable native submenus to the active provider.
 */
@NullMarked
public interface QuestMenuService {

    /**
     * Opens the built-in Quests main menu.
     *
     * <p>The main entry point is intentionally never delegated to an installed provider; providers
     * only replace native submenus such as categories, started quests and cancellation.</p>
     *
     * @param player player viewing the main menu
     */
    void openMain(QPlayer player);

    void openCategory(QPlayer player, Category category);

    default void openCategory(QPlayer player, Category category, @Nullable Runnable returnToPrevious) {
        this.openCategory(player, category);
    }

    void openStarted(QPlayer player);

    default void openCancel(QPlayer player, Quest quest) {
        this.openCancel(player, quest, null);
    }

    void openCancel(QPlayer player, Quest quest, @Nullable Runnable returnToPrevious);

    /**
     * Gets the provider which currently receives menu openings.
     *
     * @return current override, or the native provider when no override is installed
     */
    QuestMenuProvider getCurrentProvider();

    /**
     * Gets the built-in Quests menu provider.
     *
     * <p>This provider is stable for the lifetime of the service and is not affected by installed
     * overrides. Integrations can use it as a fallback without capturing another plugin's provider.</p>
     *
     * @return native Quests menu provider
     */
    QuestMenuProvider getNativeProvider();

    /**
     * Installs an override owned by a Bukkit plugin.
     *
     * <p>Installing again for the same owner supersedes its previous registration. Closing a stale
     * registration never removes a newer provider. If several owners install providers, closing the
     * newest provider restores the most recently installed provider which is still registered.</p>
     *
     * @param owner provider owner
     * @param provider provider to install
     * @return lifecycle registration
     */
    QuestMenuProviderRegistration installProvider(Plugin owner, QuestMenuProvider provider);

    /**
     * Removes the provider currently registered by an owner, if any.
     *
     * @param owner provider owner
     */
    void uninstallProvider(Plugin owner);
}
