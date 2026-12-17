package com.difficultycraft;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.neoforge.common.Tags;

/** Applies the day-based stat bonuses to hostile mobs when they first enter the world. */
public final class MobScaler {
    /** Key of the compound we store in each scaled mob's persistent data. */
    public static final String DATA_KEY = DifficultyCraft.MODID;
    private static final String DAY = "day";
    private static final String DAMAGE = "damage";

    private MobScaler() {}

    public static boolean shouldScale(Entity entity) {
        if (!(entity instanceof Mob) || !(entity instanceof Enemy)) return false;
        if (entity.getPersistentData().contains(DATA_KEY)) return false; // already scaled once
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
        if (ThreatConfig.EXCLUDED_MOBS.get().contains(id)) return false; // e.g. the Ender Dragon
        return ThreatConfig.SCALE_BOSSES.get() || !entity.getType().is(Tags.EntityTypes.BOSSES);
    }

    public static void apply(Mob mob, ThreatLevel level) {
        CompoundTag data = new CompoundTag();
        data.putInt(DAY, level.day());
        data.putDouble(DAMAGE, level.damageBonus());
        // Tag even at 0% so a mob spawned during the grace period stays vanilla forever.
        mob.getPersistentData().put(DATA_KEY, data);

        if (level.progress() <= 0f) return;

        add(mob, Attributes.MAX_HEALTH, "health", level.healthBonus(), Operation.ADD_MULTIPLIED_BASE);
        add(mob, Attributes.MOVEMENT_SPEED, "speed", level.speedBonus(), Operation.ADD_MULTIPLIED_BASE);
        add(mob, Attributes.FLYING_SPEED, "flying_speed", level.speedBonus(), Operation.ADD_MULTIPLIED_BASE);
        add(mob, Attributes.FOLLOW_RANGE, "follow_range", level.followBonus(), Operation.ADD_MULTIPLIED_BASE);
        add(mob, Attributes.ARMOR, "armor", level.armorBonus(), Operation.ADD_VALUE);
        add(mob, Attributes.ARMOR_TOUGHNESS, "armor_toughness", level.toughnessBonus(), Operation.ADD_VALUE);
        add(mob, Attributes.KNOCKBACK_RESISTANCE, "knockback_resistance", level.knockbackBonus(), Operation.ADD_VALUE);

        mob.setHealth(mob.getMaxHealth());
    }

    /** Damage multiplier for hits caused by this entity (1.0 if it was never scaled). */
    public static double damageMultiplier(Entity attacker) {
        CompoundTag data = attacker.getPersistentData().getCompound(DATA_KEY);
        return 1.0 + Math.max(0.0, data.getDouble(DAMAGE));
    }

    private static void add(Mob mob, Holder<Attribute> attribute, String name, double amount, Operation op) {
        if (amount <= 0.0) return;
        AttributeInstance instance = mob.getAttribute(attribute);
        if (instance == null) return; // e.g. ground mobs have no flying speed
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(DifficultyCraft.MODID, name);
        instance.addOrReplacePermanentModifier(new AttributeModifier(id, amount, op));
    }
}
