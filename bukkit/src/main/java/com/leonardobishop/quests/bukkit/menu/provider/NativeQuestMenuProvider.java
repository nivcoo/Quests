package com.leonardobishop.quests.bukkit.menu.provider;

import com.leonardobishop.quests.bukkit.BukkitQuestsPlugin;
import com.leonardobishop.quests.bukkit.api.menu.QuestMenuProvider;
import com.leonardobishop.quests.bukkit.menu.CancelQMenu;
import com.leonardobishop.quests.bukkit.menu.CategoryQMenu;
import com.leonardobishop.quests.bukkit.menu.QuestQMenu;
import com.leonardobishop.quests.bukkit.menu.QuestSortWrapper;
import com.leonardobishop.quests.bukkit.menu.StartedQMenu;
import com.leonardobishop.quests.common.player.QPlayer;
import com.leonardobishop.quests.common.quest.Category;
import com.leonardobishop.quests.common.quest.Quest;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class NativeQuestMenuProvider implements QuestMenuProvider {

    private final BukkitQuestsPlugin plugin;

    public NativeQuestMenuProvider(BukkitQuestsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void openMain(QPlayer player) {
        Player bukkitPlayer = Bukkit.getPlayer(player.getPlayerUUID());
        if (bukkitPlayer == null) {
            return;
        }

        if (plugin.getQuestsConfig().getBoolean("options.categories-enabled")) {
            CategoryQMenu categoryMenu = new CategoryQMenu(plugin, player);
            plugin.getMenuController().openMenu(bukkitPlayer, categoryMenu);
            return;
        }

        List<Quest> quests = new ArrayList<>();
        for (Map.Entry<String, Quest> entry : plugin.getQuestManager().getQuestMap().entrySet()) {
            quests.add(entry.getValue());
        }
        Collections.sort(quests);

        QuestQMenu questMenu = QuestQMenu.withReturnAction(plugin, player, quests, null, null);
        plugin.getMenuController().openMenu(bukkitPlayer, questMenu);
    }

    @Override
    public void openCategory(QPlayer player, Category category) {
        this.openCategory(player, category, null);
    }

    @Override
    public void openCategory(QPlayer player, Category category, @Nullable Runnable returnToPrevious) {
        Player bukkitPlayer = Bukkit.getPlayer(player.getPlayerUUID());
        if (bukkitPlayer == null) {
            return;
        }

        List<Quest> quests = new ArrayList<>();
        for (String questId : category.getRegisteredQuestIds()) {
            Quest quest = plugin.getQuestManager().getQuestById(questId);
            if (quest != null) {
                quests.add(quest);
            }
        }
        Collections.sort(quests);

        QuestQMenu questMenu = QuestQMenu.withReturnAction(plugin, player, quests, category, returnToPrevious);
        plugin.getMenuController().openMenu(bukkitPlayer, questMenu);
    }

    @Override
    public void openStarted(QPlayer player) {
        Player bukkitPlayer = Bukkit.getPlayer(player.getPlayerUUID());
        if (bukkitPlayer == null) {
            return;
        }

        List<QuestSortWrapper> quests = new ArrayList<>();
        for (Map.Entry<String, Quest> entry : plugin.getQuestManager().getQuestMap().entrySet()) {
            quests.add(new QuestSortWrapper(plugin, entry.getValue()));
        }
        Collections.sort(quests);

        StartedQMenu startedMenu = new StartedQMenu(plugin, player,
                quests.stream().map(QuestSortWrapper::getQuest).collect(Collectors.toList()));
        plugin.getMenuController().openMenu(bukkitPlayer, startedMenu);
    }

    @Override
    public void openCancel(QPlayer player, Quest quest, @Nullable Runnable returnToPrevious) {
        Player bukkitPlayer = Bukkit.getPlayer(player.getPlayerUUID());
        if (bukkitPlayer == null) {
            return;
        }

        CancelQMenu cancelMenu = new CancelQMenu(plugin, player, quest, returnToPrevious);
        plugin.getMenuController().openMenu(bukkitPlayer, cancelMenu);
    }
}
