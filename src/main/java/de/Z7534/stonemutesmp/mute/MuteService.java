package de.Z7534.stonemutesmp.mute;

import de.Z7534.stonemutesmp.StonemuteSMP;
import de.Z7534.stonemutesmp.config.StonemuteConfig;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import litebans.api.Database;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

/**
 * Haelt den Mute-Status aller Online-Spieler in einem Thread-sicheren Cache (Folia 26.2).
 * Der Voicechat-Thread liest nur aus diesem Cache und fragt nie die Datenbank ab.
 */
public final class MuteService {

    private final StonemuteSMP plugin;
    private volatile StonemuteConfig settings;

    private final Map<UUID, Boolean> muted = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastNotified = new ConcurrentHashMap<>();

    private ScheduledTask refreshTask;

    public MuteService(StonemuteSMP plugin, StonemuteConfig settings) {
        this.plugin = plugin;
        this.settings = settings;
    }

    public synchronized void start() {
        long ticks = Math.max(20L, settings.refreshIntervalSeconds() * 20L);
        refreshTask = Bukkit.getGlobalRegionScheduler().runAtFixedRate(plugin, task -> refreshAll(), ticks, ticks);
        refreshAll();
    }

    public synchronized void updateSettings(StonemuteConfig newSettings) {
        this.settings = newSettings;
        if (refreshTask != null) {
            refreshTask.cancel();
            long ticks = Math.max(20L, settings.refreshIntervalSeconds() * 20L);
            refreshTask = Bukkit.getGlobalRegionScheduler().runAtFixedRate(plugin, task -> refreshAll(), ticks, ticks);
        }
    }

    public synchronized void shutdown() {
        if (refreshTask != null) {
            refreshTask.cancel();
            refreshTask = null;
        }
        muted.clear();
        lastNotified.clear();
    }

    public boolean isMuted(UUID uuid) {
        return muted.getOrDefault(uuid, false);
    }

    public boolean shouldNotify(UUID uuid) {
        long now = System.currentTimeMillis();
        long cooldownMillis = settings.notifyCooldownSeconds() * 1000L;
        Long previous = lastNotified.get(uuid);
        if (previous != null && now - previous < cooldownMillis) {
            return false;
        }
        lastNotified.put(uuid, now);
        return true;
    }

    public void forget(UUID uuid) {
        muted.remove(uuid);
        lastNotified.remove(uuid);
    }

    public void refreshAll() {
        if (!plugin.isEnabled()) {
            return;
        }
        Map<UUID, String> snapshot = new HashMap<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            snapshot.put(player.getUniqueId(), ipOf(player));
        }
        if (snapshot.isEmpty()) {
            return;
        }
        Bukkit.getAsyncScheduler().runNow(plugin, task -> snapshot.forEach(this::check));
    }

    public void refresh(Player player) {
        if (!plugin.isEnabled()) {
            return;
        }
        UUID uuid = player.getUniqueId();
        String ip = ipOf(player);
        Bukkit.getAsyncScheduler().runNow(plugin, task -> check(uuid, ip));
    }

    private void check(UUID uuid, String ip) {
        try {
            Database database = Database.get();
            boolean isMuted = settings.checkAllServerScopes()
                    ? database.isPlayerMuted(uuid, ip, Database.ANY_SERVER_SCOPE)
                    : database.isPlayerMuted(uuid, ip);
            if (Bukkit.getPlayer(uuid) != null) {
                muted.put(uuid, isMuted);
            } else {
                muted.remove(uuid);
            }
        } catch (Exception e) {
            plugin.getLogger().log(Level.WARNING, "Mute-Abfrage bei LiteBans fehlgeschlagen fuer " + uuid, e);
        }
    }

    private static String ipOf(Player player) {
        InetSocketAddress address = player.getAddress();
        if (address == null || address.getAddress() == null) {
            return null;
        }
        return address.getAddress().getHostAddress();
    }
}
