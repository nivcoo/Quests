package com.leonardobishop.quests.bukkit.util;

import com.leonardobishop.quests.bukkit.BukkitQuestsPlugin;
import com.leonardobishop.quests.bukkit.config.BukkitQuestsConfig;
import com.leonardobishop.quests.bukkit.menu.CategoryQMenu;
import com.leonardobishop.quests.common.player.QPlayer;
import com.leonardobishop.quests.common.quest.Category;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class MenuUtils {

    public static ItemStack applyPlaceholders(@Nullable BukkitQuestsPlugin plugin, @Nullable UUID owner, ItemStack is) {
        return applyPlaceholders(plugin, owner, is, Collections.emptyMap());
    }

    public static ItemStack applyPlaceholders(@Nullable BukkitQuestsPlugin plugin, @Nullable UUID owner, ItemStack is, Map<String, String> placeholders) {
        ItemStack newItemStack = is.clone();
        List<String> lore = newItemStack.getItemMeta().getLore();
        List<String> newLore = new ArrayList<>();
        ItemMeta ism = newItemStack.getItemMeta();
        Player player = owner == null ? null : Bukkit.getPlayer(owner);
        boolean usePAPI = player != null && plugin != null && plugin.getQuestsConfig().getBoolean("options.gui-use-placeholderapi");
        if (lore != null) {
            for (String s : lore) {
                for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                    s = s.replace(entry.getKey(), entry.getValue());
                }
                if (usePAPI) {
                    s = plugin.getPlaceholderAPIProcessor().apply(player, s);
                }
                newLore.add(s);
            }
        }
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            ism.setDisplayName(ism.getDisplayName().replace(entry.getKey(), entry.getValue()));
        }
        if (usePAPI) {
            ism.setDisplayName(plugin.getPlaceholderAPIProcessor().apply(player, ism.getDisplayName()));
        }
        ism.setLore(newLore);
        newItemStack.setItemMeta(ism);
        return newItemStack;
    }

    /**
     * Open the main menu for the player
     *
     * @param qPlayer player
     */
    public static void openMainMenu(BukkitQuestsPlugin plugin, QPlayer qPlayer) {
        plugin.getQuestMenuService().openMain(qPlayer);
    }

    public static void openQuestCategory(BukkitQuestsPlugin plugin, QPlayer qPlayer, Category category) {
        plugin.getQuestMenuService().openCategory(qPlayer, category);
    }

    /**
     * @deprecated the native parent menu is now represented by an owner-safe return action
     */
    @Deprecated
    public static void openQuestCategory(BukkitQuestsPlugin plugin, QPlayer qPlayer, Category category,
                                         @Nullable CategoryQMenu superMenu) {
        Runnable returnToPrevious = superMenu == null
                ? null
                : () -> plugin.getMenuController().openMenu(qPlayer.getPlayerUUID(), superMenu);
        plugin.getQuestMenuService().openCategory(qPlayer, category, returnToPrevious);
    }

    /**
     * Open the started menu for the player
     *
     * @param qPlayer player
     */
    public static void openStartedQuests(BukkitQuestsPlugin plugin, QPlayer qPlayer) {
        plugin.getQuestMenuService().openStarted(qPlayer);
    }

    public static ClickType getClickType(BukkitQuestsConfig config, String path, String def) {
        String value = config.getString(path, def);
        try {
            return ClickType.valueOf(value);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }


    public static Map<String, String> fillPagePlaceholders(int page) {
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("{prevpage}", String.valueOf(page - 1));
        placeholders.put("{nextpage}", String.valueOf(page + 1));
        placeholders.put("{page}", String.valueOf(page));

        return placeholders;
    }

    public static int getHigherOrEqualMultiple(int num, int base) {
        int r = num % base;
        return r == 0 ? num : num + base - r;
    }

}
