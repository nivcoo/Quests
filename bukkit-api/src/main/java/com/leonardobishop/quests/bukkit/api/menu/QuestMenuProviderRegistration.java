package com.leonardobishop.quests.bukkit.api.menu;

import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.NullMarked;

/**
 * Owner-scoped installation of a quest menu provider.
 */
@NullMarked
public interface QuestMenuProviderRegistration extends AutoCloseable {

    Plugin getOwner();

    QuestMenuProvider getProvider();

    boolean isInstalled();

    @Override
    void close();
}
