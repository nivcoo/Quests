package com.leonardobishop.quests.bukkit.menu.element;

import com.leonardobishop.quests.bukkit.BukkitQuestsPlugin;
import com.leonardobishop.quests.bukkit.config.BukkitQuestsConfig;
import com.leonardobishop.quests.bukkit.menu.ClickResult;
import com.leonardobishop.quests.bukkit.menu.QMenu;
import com.leonardobishop.quests.bukkit.util.MenuUtils;
import com.leonardobishop.quests.common.player.QPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

public class AbortCancelMenuElement extends MenuElement {

    private final BukkitQuestsPlugin plugin;
    private final QPlayer owner;
    private final Runnable returnToPrevious;

    public AbortCancelMenuElement(BukkitQuestsPlugin plugin, QPlayer owner, QMenu returnMenu) {
        this(plugin, owner, returnMenu == null
                ? null
                : () -> plugin.getMenuController().openMenu(owner.getPlayerUUID(), returnMenu), true);
    }

    public static AbortCancelMenuElement withReturnAction(BukkitQuestsPlugin plugin, QPlayer owner,
                                                          Runnable returnToPrevious) {
        return new AbortCancelMenuElement(plugin, owner, returnToPrevious, true);
    }

    private AbortCancelMenuElement(BukkitQuestsPlugin plugin, QPlayer owner, Runnable returnToPrevious,
                                   boolean ignored) {
        this.plugin = plugin;
        this.owner = owner;
        this.returnToPrevious = returnToPrevious;
    }

    @Override
    public ItemStack asItemStack() {
        return MenuUtils.applyPlaceholders(plugin, owner.getPlayerUUID(), ((BukkitQuestsConfig) plugin.getQuestsConfig()).getItem("gui.quest-cancel-no"));
    }

    @Override
    public ClickResult handleClick(Player whoClicked, ClickType clickType) {
        if (clickType == ClickType.LEFT) {
            if (returnToPrevious != null) {
                returnToPrevious.run();
            } else {
                return ClickResult.CLOSE_MENU;
            }
        }
        return ClickResult.DO_NOTHING;
    }
}
