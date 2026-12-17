package com.difficultycraft;

import org.slf4j.Logger;

import com.difficultycraft.network.ThreatSyncPayload;
import com.mojang.logging.LogUtils;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(DifficultyCraft.MODID)
public class DifficultyCraft {
    public static final String MODID = "difficultycraft";
    public static final Logger LOGGER = LogUtils.getLogger();

    /** How often (in ticks) the server re-checks the day. 20 ticks = 1 second. */
    private static final int CHECK_INTERVAL = 20;

    private ThreatSyncPayload lastSent;

    public DifficultyCraft(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.SERVER, ThreatConfig.SPEC);
        modEventBus.addListener(this::onRegisterPayloads);

        NeoForge.EVENT_BUS.addListener(this::onEntityJoin);
        NeoForge.EVENT_BUS.addListener(this::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(this::onServerTick);
        NeoForge.EVENT_BUS.addListener(this::onPlayerLogin);
        NeoForge.EVENT_BUS.addListener(this::onServerStopped);
    }

    private void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        // optional(): players without the mod can still join a server that has it.
        event.registrar("1").optional()
                .playToClient(ThreatSyncPayload.TYPE, ThreatSyncPayload.STREAM_CODEC, ThreatSyncPayload::handle);
    }

    /** New hostile mob in the world: give it today's bonuses. */
    private void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        Entity entity = event.getEntity();
        if (!MobScaler.shouldScale(entity)) return;
        MinecraftServer server = event.getLevel().getServer();
        if (server == null) return;
        MobScaler.apply((Mob) entity, ThreatLevel.current(server));
    }

    /** Scaled mobs hit players harder: melee, arrows, creeper blasts, fireballs, tridents... */
    private void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        Entity attacker = event.getSource().getEntity();
        if (attacker == null || attacker instanceof Player) return;
        double multiplier = MobScaler.damageMultiplier(attacker);
        if (multiplier > 1.0) {
            event.setAmount((float) (event.getAmount() * multiplier));
        }
    }

    private void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % CHECK_INTERVAL != 0) return;

        ThreatLevel level = ThreatLevel.current(server);
        ThreatSyncPayload payload = ThreatSyncPayload.of(level);
        if (payload.equals(lastSent)) return;

        boolean newDay = lastSent != null && level.day() > lastSent.day();
        lastSent = payload;

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            send(player, payload);
            if (newDay && ThreatConfig.ANNOUNCE_NEW_DAY.get()) {
                announce(player, level);
            }
        }
        if (newDay) {
            LOGGER.info("Day {} begins - threat {}% ({})", level.day(),
                    Math.round(level.progress() * 100), level.tier() + " " + ThreatLevel.Tier.rank(level.progress()));
        }
    }

    private void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            send(player, ThreatSyncPayload.of(ThreatLevel.current(player.server)));
        }
    }

    private void onServerStopped(ServerStoppedEvent event) {
        lastSent = null;
    }

    private static void send(ServerPlayer player, ThreatSyncPayload payload) {
        if (player.connection.hasChannel(ThreatSyncPayload.TYPE)) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }

    private static void announce(ServerPlayer player, ThreatLevel level) {
        ThreatLevel.Tier tier = level.tier();
        Component title = Component.translatable("difficultycraft.title.day", level.day()).withStyle(tier.format);
        Component subtitle = level.progress() <= 0f
                ? Component.translatable("difficultycraft.title.calm")
                : Component.translatable("difficultycraft.title.stronger",
                        ThreatLevel.Tier.displayName(level.progress()).copy().withStyle(tier.format),
                        Math.round(level.progress() * 100));

        player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
        player.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
        player.connection.send(new ClientboundSetTitleTextPacket(title));
        player.playNotifySound(SoundEvents.BELL_BLOCK, SoundSource.AMBIENT, 0.6f, 0.5f);
    }
}
