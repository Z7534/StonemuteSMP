package de.Z7534.stonemutesmp.hook;

import de.Z7534.stonemutesmp.StonemuteSMP;
import de.Z7534.stonemutesmp.mute.MuteService;
import litebans.api.Entry;
import litebans.api.Events;
import org.bukkit.Bukkit;

/**
 * Reagiert sofort auf neue bzw. aufgehobene LiteBans-Mutes (Folia 26.2).
 */
public final class LiteBansHook {

    private final StonemuteSMP plugin;
    private final MuteService muteService;

    private final Events.Listener listener = new Events.Listener() {
        @Override
        public void entryAdded(Entry entry) {
            handle(entry);
        }

        @Override
        public void entryRemoved(Entry entry) {
            handle(entry);
        }
    };

    public LiteBansHook(StonemuteSMP plugin, MuteService muteService) {
        this.plugin = plugin;
        this.muteService = muteService;
    }

    public void register() {
        Events.get().register(listener);
    }

    public void unregister() {
        try {
            Events.get().unregister(listener);
        } catch (Exception ignored) {
        }
    }

    private void handle(Entry entry) {
        if (!"mute".equals(entry.getType())) {
            return;
        }
        if (plugin.isEnabled()) {
            Bukkit.getGlobalRegionScheduler().execute(plugin, muteService::refreshAll);
        }
    }
}
