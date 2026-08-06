package com.leonardobishop.quests.bukkit.menu.element;

import com.leonardobishop.quests.bukkit.BukkitQuestsPlugin;
import com.leonardobishop.quests.bukkit.menu.ClickResult;
import com.leonardobishop.quests.bukkit.menu.QMenu;
import com.leonardobishop.quests.bukkit.menu.QuestQMenu;
import com.leonardobishop.quests.bukkit.util.Messages;
import com.leonardobishop.quests.common.player.QPlayer;
import com.leonardobishop.quests.common.quest.Category;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class CategoryMenuElement extends MenuElement {

    private final BukkitQuestsPlugin plugin;
    private final UUID owner;
    private final QPlayer qPlayer;
    private final Category category;
    private final QuestQMenu questMenu;
    private final QMenu returnMenu;
    private final boolean legacyDirect;

    public CategoryMenuElement(BukkitQuestsPlugin plugin, UUID owner, Category category, QuestQMenu questMenu) {
        this(plugin, owner, questMenu.getOwner(), category, questMenu, null, true);
    }

    public static CategoryMenuElement withReturnMenu(BukkitQuestsPlugin plugin, QPlayer owner, Category category,
                                                     QuestQMenu questMenu, QMenu returnMenu) {
        return new CategoryMenuElement(plugin, owner.getPlayerUUID(), owner, category, questMenu, returnMenu, false);
    }

    private CategoryMenuElement(BukkitQuestsPlugin plugin, UUID owner, QPlayer qPlayer, Category category,
                                QuestQMenu questMenu, QMenu returnMenu, boolean legacyDirect) {
        this.plugin = plugin;
        this.owner = owner;
        this.qPlayer = qPlayer;
        this.category = category;
        this.questMenu = questMenu;
        this.returnMenu = returnMenu;
        this.legacyDirect = legacyDirect;
    }

    public UUID getOwner() {
        return owner;
    }

    public QuestQMenu getQuestMenu() {
        return questMenu;
    }

    @Override
    public ItemStack asItemStack() {
        return plugin.getQuestMenuPresentationService()
                .getCategoryPresentation(qPlayer, category)
                .itemStack();
    }

    @Override
    public ClickResult handleClick(Player whoClicked, ClickType clickType) {
        Player player = Bukkit.getPlayer(owner);
        if (player == null) {
            return ClickResult.DO_NOTHING;
        }

        if (category.isPermissionRequired() && !player.hasPermission("quests.category." + category.getId())) {
            Messages.QUEST_CATEGORY_QUEST_PERMISSION.send(player);
            return ClickResult.DO_NOTHING;
        }

        if (legacyDirect) {
            plugin.getMenuController().openMenu(owner, questMenu);
        } else {
            plugin.getQuestMenuService().openCategory(qPlayer, category,
                    () -> plugin.getMenuController().openMenu(owner, returnMenu));
        }
        return ClickResult.DO_NOTHING;
    }
}
