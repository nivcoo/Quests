package com.leonardobishop.quests.bukkit.api.menu;

import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;

import java.util.Objects;

/**
 * Configured quest presentation for one player.
 *
 * @param itemStack configured native item, including progress and placeholders
 * @param state semantic state represented by the item
 * @param remainingCooldownMillis remaining cooldown, or zero when not cooling down
 */
@NullMarked
public record QuestMenuPresentation(ItemStack itemStack, QuestMenuState state, long remainingCooldownMillis) {

    public QuestMenuPresentation {
        itemStack = Objects.requireNonNull(itemStack, "itemStack cannot be null").clone();
        state = Objects.requireNonNull(state, "state cannot be null");
        remainingCooldownMillis = Math.max(0, remainingCooldownMillis);
    }

    @Override
    public ItemStack itemStack() {
        return itemStack.clone();
    }
}
