package com.leonardobishop.quests.bukkit.api.menu;

/**
 * Player-specific semantic state of a quest menu entry.
 */
public enum QuestMenuState {
    AVAILABLE,
    STARTED,
    TRACKED,
    COMPLETED,
    COOLDOWN,
    LOCKED,
    NO_PERMISSION,
    LIMIT_REACHED
}
