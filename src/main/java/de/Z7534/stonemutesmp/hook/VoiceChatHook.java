package de.Z7534.stonemutesmp.hook;

import de.Z7534.stonemutesmp.StonemuteSMP;
import de.Z7534.stonemutesmp.mute.MuteService;
import de.Z7534.stonemutesmp.util.SmallCapsUtil;
import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

public final class VoiceChatHook implements VoicechatPlugin {

    private final StonemuteSMP plugin;
    private final MuteService muteService;
    private final LuckPermsHook luckPermsHook;

    public VoiceChatHook(StonemuteSMP plugin, MuteService muteService, LuckPermsHook luckPermsHook) {
        this.plugin = plugin;
        this.muteService = muteService;
        this.luckPermsHook = luckPermsHook;
    }

    @Override
    public String getPluginId() {
        return "stonemutesmp";
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(MicrophonePacketEvent.class, this::onMicrophonePacket);
    }

    // Wird auf dem Voicechat-Thread aufgerufen: nur Cache-Zugriffe, keine Datenbank!
    private void onMicrophonePacket(MicrophonePacketEvent event) {
        VoicechatConnection connection = event.getSenderConnection();
        if (connection == null) {
            return;
        }

        UUID uuid = connection.getPlayer().getUuid();
        if (!muteService.isMuted(uuid)) {
            return;
        }
        if (luckPermsHook != null && luckPermsHook.hasBypass(uuid)) {
            return;
        }

        event.cancel();
        notifyMuted(uuid);
    }

    private void notifyMuted(UUID uuid) {
        if (!muteService.shouldNotify(uuid) || !plugin.isEnabled()) {
            return;
        }
        Player player = Bukkit.getPlayer(uuid);
        if (player == null) {
            return;
        }
        String rawMsg = plugin.getSettings().mutedMessage();
        player.getScheduler().execute(plugin, () -> {
            if (player.isOnline()) {
                player.sendActionBar(MiniMessage.miniMessage().deserialize(SmallCapsUtil.toSmallCaps(rawMsg)));
            }
        }, null, 0L);
    }
}
