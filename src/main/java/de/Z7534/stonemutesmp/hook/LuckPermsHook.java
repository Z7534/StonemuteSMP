package de.Z7534.stonemutesmp.hook;

import de.Z7534.stonemutesmp.StonemuteSMP;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;

import java.util.UUID;

public final class LuckPermsHook {

    private final LuckPerms luckPerms;
    private final StonemuteSMP plugin;

    public LuckPermsHook(StonemuteSMP plugin) {
        this.luckPerms = LuckPermsProvider.get();
        this.plugin = plugin;
    }

    /** Thread-sicher: liest nur bereits geladene LuckPerms-Daten, blockiert nie. */
    public boolean hasBypass(UUID uuid) {
        if (luckPerms == null) {
            return false;
        }
        User user = luckPerms.getUserManager().getUser(uuid);
        if (user == null) {
            return false;
        }
        return user.getCachedData()
                .getPermissionData()
                .checkPermission(plugin.getSettings().bypassPermission())
                .asBoolean();
    }
}
