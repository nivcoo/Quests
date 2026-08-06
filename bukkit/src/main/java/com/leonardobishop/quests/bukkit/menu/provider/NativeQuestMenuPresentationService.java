package com.leonardobishop.quests.bukkit.menu.provider;

import com.leonardobishop.quests.bukkit.BukkitQuestsPlugin;
import com.leonardobishop.quests.bukkit.api.menu.QuestCategoryMenuPresentation;
import com.leonardobishop.quests.bukkit.api.menu.QuestMenuPresentation;
import com.leonardobishop.quests.bukkit.api.menu.QuestMenuPresentationService;
import com.leonardobishop.quests.bukkit.api.menu.QuestMenuState;
import com.leonardobishop.quests.bukkit.config.BukkitQuestsConfig;
import com.leonardobishop.quests.bukkit.menu.itemstack.QItemStack;
import com.leonardobishop.quests.bukkit.util.FormatUtils;
import com.leonardobishop.quests.bukkit.util.MenuUtils;
import com.leonardobishop.quests.bukkit.util.Messages;
import com.leonardobishop.quests.bukkit.util.chat.Chat;
import com.leonardobishop.quests.common.enums.QuestStartResult;
import com.leonardobishop.quests.common.player.QPlayer;
import com.leonardobishop.quests.common.player.questprogressfile.QuestProgress;
import com.leonardobishop.quests.common.quest.Category;
import com.leonardobishop.quests.common.quest.Quest;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

public final class NativeQuestMenuPresentationService implements QuestMenuPresentationService {

    private final BukkitQuestsPlugin plugin;

    public NativeQuestMenuPresentationService(BukkitQuestsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public QuestCategoryMenuPresentation getCategoryPresentation(QPlayer player, Category category) {
        ItemStack configuredItem = Objects.requireNonNull(
                plugin.getQItemStackRegistry().getCategoryItemStack(category),
                "No menu item is registered for category " + category.getId()
        );
        ItemStack item = MenuUtils.applyPlaceholders(plugin, player.getPlayerUUID(), configuredItem);

        Player bukkitPlayer = Bukkit.getPlayer(player.getPlayerUUID());
        boolean accessible = !category.isPermissionRequired()
                || bukkitPlayer != null && bukkitPlayer.hasPermission(category.getPermission());
        return new QuestCategoryMenuPresentation(item, accessible);
    }

    @Override
    public QuestMenuPresentation getQuestPresentation(QPlayer player, Quest quest) {
        QuestProgress questProgress = player.getQuestProgressFile().getQuestProgress(quest);
        QuestStartResult startResult = player.canStartQuest(quest);
        long cooldown = player.getQuestProgressFile().getCooldownFor(quest);
        QItemStack questItem = Objects.requireNonNull(
                plugin.getQItemStackRegistry().getQuestItemStack(quest),
                "No menu item is registered for quest " + quest.getId()
        );

        Map<String, String> placeholders = new HashMap<>();
        ItemStack display;
        QuestMenuState state;

        if (startResult == QuestStartResult.QUEST_LOCKED) {
            List<String> requirements = new ArrayList<>();
            for (String requirement : quest.getRequirements()) {
                Quest requiredQuest = plugin.getQuestManager().getQuestById(requirement);
                if (requiredQuest == null) {
                    continue;
                }
                if (!player.getQuestProgressFile().hasQuestProgress(requiredQuest)
                        || !player.getQuestProgressFile().getQuestProgress(requiredQuest).isCompletedBefore()) {
                    QItemStack requiredItem = plugin.getQItemStackRegistry().getQuestItemStack(requiredQuest);
                    requirements.add(Chat.legacyStrip(requiredItem.getName()));
                }
            }
            this.fillQuestPlaceholders(placeholders, quest, questItem);
            if (requirements.size() > 1 && plugin.getConfig().getBoolean("options.gui-truncate-requirements", true)) {
                placeholders.put("{requirements}", requirements.get(0)
                        + Messages.UI_PLACEHOLDERS_TRUNCATED.getMessageLegacyColor()
                        .replace("{amount}", String.valueOf(requirements.size() - 1)));
            } else {
                placeholders.put("{requirements}", String.join(", ", requirements));
            }
            display = plugin.getQItemStackRegistry().hasQuestLockedItemStack(quest)
                    ? plugin.getQItemStackRegistry().getQuestLockedItemStack(quest)
                    : this.config().getItem("gui.quest-locked-display");
            state = QuestMenuState.LOCKED;
        } else if (startResult == QuestStartResult.QUEST_ALREADY_COMPLETED) {
            this.fillQuestPlaceholders(placeholders, quest, questItem);
            display = plugin.getQItemStackRegistry().hasQuestCompletedItemStack(quest)
                    ? plugin.getQItemStackRegistry().getQuestCompletedItemStack(quest)
                    : this.config().getItem("gui.quest-completed-display");
            state = QuestMenuState.COMPLETED;
        } else if (startResult == QuestStartResult.QUEST_NO_PERMISSION) {
            this.fillQuestPlaceholders(placeholders, quest, questItem);
            display = plugin.getQItemStackRegistry().hasQuestPermissionItemStack(quest)
                    ? plugin.getQItemStackRegistry().getQuestPermissionItemStack(quest)
                    : this.config().getItem("gui.quest-permission-display");
            state = QuestMenuState.NO_PERMISSION;
        } else if (cooldown > 0) {
            this.fillQuestPlaceholders(placeholders, quest, questItem);
            placeholders.put("{time}", FormatUtils.time(TimeUnit.SECONDS.convert(cooldown, TimeUnit.MILLISECONDS)));
            display = plugin.getQItemStackRegistry().hasQuestCooldownItemStack(quest)
                    ? plugin.getQItemStackRegistry().getQuestCooldownItemStack(quest)
                    : this.config().getItem("gui.quest-cooldown-display");
            state = QuestMenuState.COOLDOWN;
        } else {
            display = questItem.toItemStack(quest, player, questProgress);
            if (player.hasStartedQuest(quest)) {
                state = quest.getId().equals(player.getPlayerPreferences().getTrackedQuestId())
                        ? QuestMenuState.TRACKED
                        : QuestMenuState.STARTED;
            } else if (startResult == QuestStartResult.NO_PERMISSION_FOR_CATEGORY) {
                state = QuestMenuState.NO_PERMISSION;
            } else if (startResult == QuestStartResult.QUEST_LIMIT_REACHED) {
                state = QuestMenuState.LIMIT_REACHED;
            } else {
                state = QuestMenuState.AVAILABLE;
            }
        }

        ItemStack item = MenuUtils.applyPlaceholders(plugin, player.getPlayerUUID(), display, placeholders);
        return new QuestMenuPresentation(item, state, cooldown);
    }

    @Override
    public int getQuestLimit(QPlayer player) {
        return this.config().getQuestLimit(Bukkit.getPlayer(player.getPlayerUUID()));
    }

    private BukkitQuestsConfig config() {
        return (BukkitQuestsConfig) plugin.getQuestsConfig();
    }

    private void fillQuestPlaceholders(Map<String, String> placeholders, Quest quest, QItemStack item) {
        placeholders.put("{quest}", Chat.legacyStrip(item.getName()));
        placeholders.put("{questcolored}", item.getName());
        placeholders.put("{questid}", quest.getId());
    }
}
