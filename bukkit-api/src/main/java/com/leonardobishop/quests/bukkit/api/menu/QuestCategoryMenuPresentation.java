package com.leonardobishop.quests.bukkit.api.menu;

import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;

import java.util.Objects;

/**
 * Configured category presentation for one player.
 *
 * @param itemStack configured native item
 * @param accessible whether the player can open the category
 */
@NullMarked
public record QuestCategoryMenuPresentation(ItemStack itemStack, boolean accessible) {

    public QuestCategoryMenuPresentation {
        itemStack = Objects.requireNonNull(itemStack, "itemStack cannot be null").clone();
    }

    @Override
    public ItemStack itemStack() {
        return itemStack.clone();
    }
}
