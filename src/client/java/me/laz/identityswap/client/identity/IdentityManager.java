package me.laz.identityswap.client.identity;

import com.mojang.authlib.GameProfile;
//import me.laz.identityswap.client.IdentityswapClient;


public final class IdentityManager {
    private IdentityManager() {}

    private static volatile boolean active = false;
    private static volatile String fakeName;


    public static void setIdentity(String name) {
        if (name == null || name.isEmpty()) return;
        fakeName = name;
        active = true;
        SkinManager.clearCache();
        SkinManager.fetchSkinAsync(name);
    }

    public static void clearIdentity() {
        fakeName = null;
        SkinManager.clearCache();
        active = false;
    }

    public static boolean isActive() { return active; }
    public static String getName() { return fakeName; }
}
