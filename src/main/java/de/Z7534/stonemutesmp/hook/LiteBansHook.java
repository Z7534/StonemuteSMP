package de.Z7534.stonemutesmp.hook;

import de.Z7534.stonemutesmp.StonemuteSMP;
import de.Z7534.stonemutesmp.mute.MuteService;
import litebans.api.Entry;
import litebans.api.Events;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

/**
 * Reagiert sofort auf neue bzw. aufgehobene LiteBans-Mutes (Folia 26.2).
 * Refresht gezielt nur den betroffenen Spieler (bzw. bei IP-Mutes Spieler mit gleicher IP).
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
        if (entry == null || !"mute".equals(entry.getType()) || !plugin.isEnabled()) {
            return;
        }
        UUID targetUuid = parseUuid(entry.getUuid());
        String targetIp = entry.getIp();
        boolean ipMute = entry.isIpban() || targetUuid == null;

        Bukkit.getGlobalRegionScheduler().execute(plugin, () -> {
            if (!plugin.isEnabled()) {
                return;
            }
            if (targetUuid != null) {
                Player target = Bukkit.getPlayer(targetUuid);
                if (target != null) {
                    muteService.refresh(target);
                }
            }
            if (ipMute && targetIp != null && !targetIp.isBlank()) {
                muteService.refreshByIp(targetIp.trim(), targetUuid);
            }
        });
    }

    private static UUID parseUuid(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(raw.trim());
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }
}
