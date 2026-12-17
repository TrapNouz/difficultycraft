package com.difficultycraft.network;

import com.difficultycraft.DifficultyCraft;
import com.difficultycraft.ThreatLevel;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Server -> client: the current day and the bonuses mobs spawn with, for the HUD. */
public record ThreatSyncPayload(int day, float progress, float health, float damage, float speed, float armor)
        implements CustomPacketPayload {

    public static final Type<ThreatSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(DifficultyCraft.MODID, "threat_sync"));

    public static final StreamCodec<ByteBuf, ThreatSyncPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ThreatSyncPayload::day,
            ByteBufCodecs.FLOAT, ThreatSyncPayload::progress,
            ByteBufCodecs.FLOAT, ThreatSyncPayload::health,
            ByteBufCodecs.FLOAT, ThreatSyncPayload::damage,
            ByteBufCodecs.FLOAT, ThreatSyncPayload::speed,
            ByteBufCodecs.FLOAT, ThreatSyncPayload::armor,
            ThreatSyncPayload::new);

    public static ThreatSyncPayload of(ThreatLevel level) {
        return new ThreatSyncPayload(level.day(), level.progress(),
                (float) level.healthBonus(), (float) level.damageBonus(),
                (float) level.speedBonus(), (float) level.armorBonus());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /** Runs on the client. Only touches plain fields, so it is safe to reference from common code. */
    public static void handle(ThreatSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientThreatData.update(payload));
    }
}
