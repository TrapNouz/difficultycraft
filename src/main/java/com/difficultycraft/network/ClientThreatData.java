package com.difficultycraft.network;

/**
 * Last values received from the server. Holds no client-only classes so it is safe
 * to load on a dedicated server (it just never gets updated there).
 */
public final class ClientThreatData {
    private static ThreatSyncPayload latest;

    private ClientThreatData() {}

    static void update(ThreatSyncPayload payload) {
        latest = payload;
    }

    /** @return the latest sync, or null if the server hasn't sent one (e.g. mod missing on server). */
    public static ThreatSyncPayload get() {
        return latest;
    }

    public static void clear() {
        latest = null;
    }
}
