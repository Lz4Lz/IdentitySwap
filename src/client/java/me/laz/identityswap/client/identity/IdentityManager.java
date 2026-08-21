package me.laz.identityswap.client.identity;

public final class IdentityManager {
    private IdentityManager() {}

    private static volatile boolean active = false;
    private static volatile String fakeName;


    public static boolean setIdentity(String name) {
        // Something has gone very wrong if this triggers.
        if (name == null || name.isEmpty()) return false;

        fakeName = name;
        active = true;

        SkinManager.clear();
        return SkinManager.fetchSkinAsync(name);
    }

    public static void clearIdentity() {
        fakeName = null;
        active = false;

        SkinManager.clear();
    }

    public static boolean isActive() { return active; }
    public static String getName() { return fakeName; }
}
