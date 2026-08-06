package com.leonardobishop.quests.bukkit.menu.provider;

import com.leonardobishop.quests.bukkit.api.menu.QuestMenuProvider;
import com.leonardobishop.quests.bukkit.api.menu.QuestMenuProviderRegistration;
import com.leonardobishop.quests.bukkit.api.menu.QuestMenuService;
import com.leonardobishop.quests.common.player.QPlayer;
import com.leonardobishop.quests.common.quest.Category;
import com.leonardobishop.quests.common.quest.Quest;
import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class DefaultQuestMenuService implements QuestMenuService, AutoCloseable {

    private final QuestMenuProvider nativeProvider;
    private final List<Registration> registrations = new ArrayList<>();
    private boolean closed;

    public DefaultQuestMenuService(QuestMenuProvider nativeProvider) {
        this.nativeProvider = Objects.requireNonNull(nativeProvider, "nativeProvider cannot be null");
    }

    @Override
    public void openMain(QPlayer player) {
        this.nativeProvider.openMain(Objects.requireNonNull(player, "player cannot be null"));
    }

    @Override
    public void openCategory(QPlayer player, Category category) {
        this.openCategory(player, category, null);
    }

    @Override
    public void openCategory(QPlayer player, Category category, @Nullable Runnable returnToPrevious) {
        this.currentProvider().openCategory(
                Objects.requireNonNull(player, "player cannot be null"),
                Objects.requireNonNull(category, "category cannot be null"),
                returnToPrevious
        );
    }

    @Override
    public void openStarted(QPlayer player) {
        this.currentProvider().openStarted(Objects.requireNonNull(player, "player cannot be null"));
    }

    @Override
    public void openCancel(QPlayer player, Quest quest, @Nullable Runnable returnToPrevious) {
        this.currentProvider().openCancel(
                Objects.requireNonNull(player, "player cannot be null"),
                Objects.requireNonNull(quest, "quest cannot be null"),
                returnToPrevious
        );
    }

    @Override
    public synchronized QuestMenuProviderRegistration installProvider(Plugin owner, QuestMenuProvider provider) {
        Objects.requireNonNull(owner, "owner cannot be null");
        Objects.requireNonNull(provider, "provider cannot be null");

        if (closed) {
            throw new IllegalStateException("Quest menu service is closed");
        }

        this.removeOwner(owner);

        Registration registration = new Registration(owner, provider);
        registrations.add(registration);
        return registration;
    }

    @Override
    public synchronized void uninstallProvider(Plugin owner) {
        Objects.requireNonNull(owner, "owner cannot be null");
        this.removeOwner(owner);
    }

    @Override
    public synchronized void close() {
        if (closed) {
            return;
        }

        closed = true;
        for (Registration registration : registrations) {
            registration.installed = false;
        }
        registrations.clear();
    }

    @Override
    public synchronized QuestMenuProvider getCurrentProvider() {
        if (registrations.isEmpty()) {
            return nativeProvider;
        }
        return registrations.get(registrations.size() - 1).provider;
    }

    @Override
    public QuestMenuProvider getNativeProvider() {
        return nativeProvider;
    }

    private QuestMenuProvider currentProvider() {
        return this.getCurrentProvider();
    }

    private void removeOwner(Plugin owner) {
        for (int i = registrations.size() - 1; i >= 0; i--) {
            Registration registration = registrations.get(i);
            if (registration.owner == owner) {
                registrations.remove(i);
                registration.installed = false;
            }
        }
    }

    private synchronized void close(Registration registration) {
        if (!registration.installed) {
            return;
        }

        registration.installed = false;
        registrations.remove(registration);
    }

    private final class Registration implements QuestMenuProviderRegistration {

        private final Plugin owner;
        private final QuestMenuProvider provider;
        private volatile boolean installed = true;

        private Registration(Plugin owner, QuestMenuProvider provider) {
            this.owner = owner;
            this.provider = provider;
        }

        @Override
        public Plugin getOwner() {
            return owner;
        }

        @Override
        public QuestMenuProvider getProvider() {
            return provider;
        }

        @Override
        public boolean isInstalled() {
            return installed;
        }

        @Override
        public void close() {
            DefaultQuestMenuService.this.close(this);
        }
    }
}
