package com.leonardobishop.quests.bukkit.menu.element;

import com.leonardobishop.quests.bukkit.BukkitQuestsPlugin;
import com.leonardobishop.quests.bukkit.config.BukkitQuestsConfig;
import com.leonardobishop.quests.bukkit.menu.ClickResult;
import com.leonardobishop.quests.bukkit.menu.QMenu;
import com.leonardobishop.quests.bukkit.util.MenuUtils;
import com.leonardobishop.quests.common.enums.QuestStartResult;
import com.leonardobishop.quests.common.player.QPlayer;
import com.leonardobishop.quests.common.quest.Quest;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

public class QuestMenuElement extends MenuElement {

    private final BukkitQuestsPlugin plugin;
    private final BukkitQuestsConfig config;
    private final QPlayer owner;
    private final Quest quest;
    private final QMenu menu;
    private final boolean dummy;

    private final ClickType startClickType;
    private final ClickType trackClickType;
    private final ClickType cancelClickType;

    public QuestMenuElement(BukkitQuestsPlugin plugin, Quest quest, QMenu menu) {
        this(plugin, quest, menu, false);
    }

    public QuestMenuElement(BukkitQuestsPlugin plugin, Quest quest, QMenu menu, boolean dummy) {
        this.plugin = plugin;
        this.config = (BukkitQuestsConfig) plugin.getQuestsConfig();
        this.menu = menu;
        this.owner = menu.getOwner();
        this.quest = quest;
        this.dummy = dummy;

        this.startClickType = MenuUtils.getClickType(config, "options.gui-actions.start-quest", "LEFT");
        this.trackClickType = MenuUtils.getClickType(config, "options.gui-actions.track-quest", "DROP");
        this.cancelClickType = MenuUtils.getClickType(config, "options.gui-actions.cancel-quest", "RIGHT");
    }

    public QPlayer getOwner() {
        return owner;
    }

    public String getQuestId() {
        return quest.getId();
    }

    public Quest getQuest() {
        return quest;
    }

    @Override
    public ItemStack asItemStack() {
        return plugin.getQuestMenuPresentationService().getQuestPresentation(owner, quest).itemStack();
    }

    @Override
    public ClickResult handleClick(Player whoClicked, ClickType clickType) {
        if (dummy) {
            return ClickResult.DO_NOTHING;
        }

        boolean close = config.getBoolean("options.gui-close-after-accept", true);
        if (!owner.hasStartedQuest(quest) && clickType == startClickType) {
            if (owner.startQuest(quest) == QuestStartResult.QUEST_SUCCESS) {
                return close ? ClickResult.CLOSE_MENU : ClickResult.REFRESH_PANE;
            }

        } else if (clickType == trackClickType) {
            if (owner.hasStartedQuest(quest)) {
                if (!plugin.getQuestsConfig().getBoolean("options.allow-quest-track")) {
                    return ClickResult.DO_NOTHING;
                }

                String tracked = owner.getPlayerPreferences().getTrackedQuestId();

                if (quest.getId().equals(tracked)) {
                    owner.trackQuest(null);
                } else {
                    owner.trackQuest(quest);
                }
                return close ? ClickResult.CLOSE_MENU : ClickResult.REFRESH_PANE;
            }

        } else if (clickType == cancelClickType) {
            if (owner.hasStartedQuest(quest)) {
                if (!plugin.getQuestsConfig().getBoolean("options.allow-quest-cancel")
                        || plugin.getConfig().getBoolean("options.quest-autostart")
                        || quest.isAutoStartEnabled()
                        || !quest.isCancellable()) {
                    return ClickResult.DO_NOTHING;
                }

                if (plugin.getQuestsConfig().getBoolean("options.gui-confirm-cancel", true)) {
                    plugin.getQuestMenuService().openCancel(owner, quest,
                            () -> plugin.getMenuController().openMenu(owner.getPlayerUUID(), menu));
                } else {
                    if (menu.getOwner().cancelQuest(quest)) {
                        return close ? ClickResult.CLOSE_MENU : ClickResult.REFRESH_PANE;
                    }
                }
            }
        }

        return ClickResult.DO_NOTHING;
    }
}
