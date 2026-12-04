package com.kodari.species;

import kr.toxicity.model.api.BetterModel;
import kr.toxicity.model.api.bukkit.platform.BukkitAdapter;
import kr.toxicity.model.api.tracker.EntityHideOption;
import kr.toxicity.model.api.tracker.EntityTracker;
import kr.toxicity.model.api.tracker.TrackerModifier;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class SpeciesModels {
    private final SpeciesPlugin plugin;
    private final Storage storage;
    private final Cinematics cinematics;
    private final Map<UUID, EntityTracker> trackers = new HashMap<>();

    public SpeciesModels(SpeciesPlugin plugin, Storage storage, Cinematics cinematics) {
        this.plugin = plugin;
        this.storage = storage;
        this.cinematics = cinematics;
    }

    public void remove(Player player) {
        EntityTracker tracker = trackers.remove(player.getUniqueId());
        if (tracker != null) tracker.close();
    }

    public void refresh(Player player) {
        remove(player);
        if (!player.isOnline() || player.isDead() || cinematics.active(player)
                || !storage.completed(player.getUniqueId())) return;
        ConfigurationSection definition = plugin.species(storage.speciesOf(player));
        if (definition == null) return;
        String id = definition.getString("model", "").trim();
        if (id.isEmpty()) return;
        BetterModel.model(id).ifPresentOrElse(renderer -> {
            EntityTracker tracker = renderer.getOrCreate(BukkitAdapter.adapt(player), TrackerModifier.DEFAULT,
                    created -> created.hideOption(EntityHideOption.FALSE));
            tracker.hideOption(EntityHideOption.FALSE);
            trackers.put(player.getUniqueId(), tracker);
        }, () -> plugin.getLogger().warning("BetterModel model '" + id + "' is not loaded; no species appearance was applied to " + player.getName() + "."));
    }

    public void shutdown() {
        for (EntityTracker tracker : trackers.values()) tracker.close();
        trackers.clear();
    }
}