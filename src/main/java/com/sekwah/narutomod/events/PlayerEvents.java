package com.sekwah.narutomod.events;

import com.sekwah.narutomod.NarutoMod;
import com.sekwah.narutomod.abilities.ChakraElement;
import com.sekwah.narutomod.abilities.jutsus.RinneganAbility;
import com.sekwah.narutomod.abilities.jutsus.SharinganAbility;
import com.sekwah.narutomod.capabilities.NinjaCapabilityHandler;
import com.sekwah.narutomod.capabilities.NinjaRank;
import com.sekwah.narutomod.entity.NarutoEntities;
import com.sekwah.narutomod.entity.ShadowCloneEntity;
import com.sekwah.narutomod.entity.jutsuprojectile.JutsuProjectile;
import com.sekwah.narutomod.entity.mob.AkatsukiNinjaEntity;
import com.sekwah.narutomod.entity.mob.RogueNinjaEntity;
import com.sekwah.narutomod.item.NarutoItems;
import com.sekwah.narutomod.item.armor.NarutoArmorItem;
import com.sekwah.narutomod.item.weapons.AnbuTantoItem;
import com.sekwah.narutomod.item.weapons.KubikiribochoItem;
import com.sekwah.narutomod.sounds.NarutoSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = NarutoMod.MOD_ID)
public class PlayerEvents {

    private static final int ATTRIBUTE_SYNC_INTERVAL_TICKS = 40;
    private static final int MAX_CACHED_ATTRIBUTE_PLAYERS = 500;
    private static final Map<UUID, PlayerAttributeCache> ATTRIBUTE_STATE_CACHE = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> SHARINGAN_DODGE_LAST_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> SHARINGAN_GENJUTSU_LAST_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> RINNEGAN_PRETA_LAST_TICK = new ConcurrentHashMap<>();

    public static boolean isDojutsuCooldownReady(Map<UUID, Long> map, UUID playerId, long currentTick, int cooldownTicks) {
        if (map == null || playerId == null) {
            return false;
        }
        Long lastTick = map.get(playerId);
        return lastTick == null || currentTick < lastTick || (currentTick - lastTick) >= cooldownTicks;
    }

    private static final class PlayerAttributeCache {
        NinjaRank rank;
        boolean crouching;
        Item head;
        Item chest;
        Item legs;
        Item feet;

        boolean matchesAndUpdate(NinjaRank rank, boolean crouching, Item head, Item chest, Item legs, Item feet) {
            boolean matches = this.rank == rank
                    && this.crouching == crouching
                    && this.head == head
                    && this.chest == chest
                    && this.legs == legs
                    && this.feet == feet;
            if (!matches) {
                this.rank = rank;
                this.crouching = crouching;
                this.head = head;
                this.chest = chest;
                this.legs = legs;
                this.feet = feet;
            }
            return matches;
        }
    }

    public static final float SAGE_CLOAK_DAMAGE_MULTIPLIER = 1.12F;
    public static final Identifier ARMOR_AGILITY_MODIFIER_ID =
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "armor_movement_agility");
    public static final Identifier ARMOR_STEALTH_AGILITY_MODIFIER_ID =
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "armor_stealth_agility");
    public static final Identifier RANK_MOVEMENT_SPEED_MODIFIER_ID =
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "rank_movement_speed");
    public static final Identifier RANK_JUMP_STRENGTH_MODIFIER_ID =
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "rank_jump_strength");
    public static final Identifier RANK_SAFE_FALL_MODIFIER_ID =
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "rank_safe_fall_distance");

    public static boolean isKageHat(Item item) {
        return item == NarutoItems.KAGE_HAT.get()
                || item == NarutoItems.KAZEKAGE_HAT.get()
                || item == NarutoItems.MIZUKAGE_HAT.get()
                || item == NarutoItems.RAIKAGE_HAT.get()
                || item == NarutoItems.TSUCHIKAGE_HAT.get();
    }

    public static boolean isJoninVest(Item item) {
        return item == NarutoItems.JONIN_VEST.get()
                || item == NarutoItems.SAND_JONIN_VEST.get()
                || item == NarutoItems.MIST_JONIN_VEST.get()
                || item == NarutoItems.CLOUD_JONIN_VEST.get()
                || item == NarutoItems.ROCK_JONIN_VEST.get();
    }

    public static ChakraElement getKageHatElement(Item item) {
        if (item == NarutoItems.KAGE_HAT.get()) return ChakraElement.FIRE;
        if (item == NarutoItems.KAZEKAGE_HAT.get()) return ChakraElement.WIND;
        if (item == NarutoItems.MIZUKAGE_HAT.get()) return ChakraElement.WATER;
        if (item == NarutoItems.RAIKAGE_HAT.get()) return ChakraElement.LIGHTNING;
        if (item == NarutoItems.TSUCHIKAGE_HAT.get()) return ChakraElement.EARTH;
        return ChakraElement.NONE;
    }

    public static float applySageCloakDamageMultiplier(float amount, boolean wearingSageCloak) {
        return wearingSageCloak ? amount * SAGE_CLOAK_DAMAGE_MULTIPLIER : amount;
    }

    public static float applyWarringStatesReduction(float amount, boolean wearingWarringStatesArmor, boolean isJutsuOrExplosion) {
        return (wearingWarringStatesArmor && isJutsuOrExplosion) ? amount * 0.85F : amount;
    }

    public static float applyDeclarativeJutsuDamageReduction(float amount, float reduction) {
        float clamped = Math.max(0.0F, Math.min(0.60F, reduction));
        return amount * (1.0F - clamped);
    }

    public static float applyAnbuStealthSynergyDamage(float amount, boolean hasSynergy) {
        return hasSynergy ? amount * (1.0F + NarutoArmorItem.ANBU_BOOTS_BACKSTAB_SYNERGY_BONUS) : amount;
    }

    public static float applyKnockbackResistance(float strength, float bonus) {
        float clamped = Math.max(0.0F, Math.min(0.85F, bonus));
        return strength * (1.0F - clamped);
    }

    public static double applyArmorFallReduction(double distance, float reduction) {
        double clamped = Math.max(0.0D, Math.min(0.90D, reduction));
        return distance * (1.0D - clamped);
    }

    public static double computeArmorMovementAttributeDelta(float movementSpeedBonus, float stealthSpeedBonus, boolean isCrouching) {
        double pct = Math.max(0.0F, movementSpeedBonus) + (isCrouching ? Math.max(0.0F, stealthSpeedBonus) : 0.0F);
        return pct * 0.1D;
    }

    private static void syncTransientSpeedModifier(AttributeInstance attr, Identifier id, double amount) {
        AttributeModifier existing = attr.getModifier(id);
        if (amount <= 1.0E-5D) {
            if (existing != null) {
                attr.removeModifier(id);
            }
            return;
        }
        if (existing == null || Math.abs(existing.amount() - amount) > 1.0E-5D) {
            if (existing != null) {
                attr.removeModifier(id);
            }
            attr.addTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    public static boolean isCompletelyUnarmored(Player player) {
        if (player == null) {
            return false;
        }
        return player.getItemBySlot(EquipmentSlot.HEAD).isEmpty()
                && player.getItemBySlot(EquipmentSlot.CHEST).isEmpty()
                && player.getItemBySlot(EquipmentSlot.LEGS).isEmpty()
                && player.getItemBySlot(EquipmentSlot.FEET).isEmpty();
    }

    public static float applyRankUnarmedDamageBonus(float baseDamage, NinjaRank rank, boolean isMainHandEmpty, boolean isDirectMelee) {
        if (rank == null || !isMainHandEmpty || !isDirectMelee) {
            return baseDamage;
        }
        return baseDamage + rank.getUnarmedDamageBonus();
    }

    public static float applyRankUnarmoredDamageReduction(float amount, NinjaRank rank, boolean completelyUnarmored, boolean bypassesInvulnerability) {
        if (rank == null || !completelyUnarmored || bypassesInvulnerability) {
            return amount;
        }
        float reduction = Math.max(0.0F, Math.min(0.60F, rank.getUnarmoredDamageReduction()));
        return amount * (1.0F - reduction);
    }

    public static double applyRankFallDistanceReduction(double distance, NinjaRank rank) {
        if (rank == null || distance <= 0.0D) {
            return distance;
        }
        double reduction = Math.max(0.0D, Math.min(0.85D, rank.getFallDamageReduction()));
        return distance * (1.0D - reduction);
    }

    public static float applyVillageArmorDamageReduction(
            float amount,
            ChakraElement hatAffinity,
            boolean isSandVest,
            boolean isCloudVest,
            boolean isRockVest,
            boolean isFire,
            boolean isLightning,
            boolean isExplosion,
            boolean isProjectile
    ) {
        float result = amount;
        if (hatAffinity == ChakraElement.WIND && isProjectile) {
            result *= 0.85F;
        }
        if (isSandVest && isFire) {
            result *= 0.75F;
        }
        if (isCloudVest && isLightning) {
            result *= 0.75F;
        }
        if (isRockVest && (isExplosion || isProjectile)) {
            result *= 0.80F;
        }
        return result;
    }

    public static boolean isWarringStatesReducedDamage(DamageSource source) {
        if (source == null) {
            return false;
        }
        if (source.is(DamageTypeTags.IS_EXPLOSION)
                || source.is(DamageTypeTags.WITCH_RESISTANT_TO)
                || source.is(DamageTypeTags.IS_FIRE)
                || source.is(DamageTypeTags.IS_LIGHTNING)) {
            return true;
        }
        if (source.getDirectEntity() instanceof JutsuProjectile) {
            return true;
        }
        String ns = source.typeHolder().unwrapKey()
                .map(k -> k.identifier().getNamespace())
                .orElse("");
        return NarutoMod.MOD_ID.equals(ns);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide() && player.level() instanceof ServerLevel serverLevel) {
            var handNinjaData = player.getData(NinjaCapabilityHandler.NINJA_DATA);
            NinjaRank playerRank = NinjaRank.fromString(handNinjaData.getRank());
            boolean crouching = player.isCrouching();
            Item headItem = player.getItemBySlot(EquipmentSlot.HEAD).getItem();
            Item chestItem = player.getItemBySlot(EquipmentSlot.CHEST).getItem();
            Item legsItem = player.getItemBySlot(EquipmentSlot.LEGS).getItem();
            Item feetItem = player.getItemBySlot(EquipmentSlot.FEET).getItem();

            UUID playerId = player.getUUID();
            PlayerAttributeCache attrCache = ATTRIBUTE_STATE_CACHE.get(playerId);
            boolean stateChanged;
            if (attrCache == null) {
                if (ATTRIBUTE_STATE_CACHE.size() >= MAX_CACHED_ATTRIBUTE_PLAYERS) {
                    ATTRIBUTE_STATE_CACHE.clear();
                }
                attrCache = new PlayerAttributeCache();
                attrCache.matchesAndUpdate(playerRank, crouching, headItem, chestItem, legsItem, feetItem);
                ATTRIBUTE_STATE_CACHE.put(playerId, attrCache);
                stateChanged = true;
            } else {
                stateChanged = !attrCache.matchesAndUpdate(playerRank, crouching, headItem, chestItem, legsItem, feetItem);
            }
            if (stateChanged || player.tickCount % ATTRIBUTE_SYNC_INTERVAL_TICKS == 0) {

                AttributeInstance speedAttr = player.getAttribute(Attributes.MOVEMENT_SPEED);
                if (speedAttr != null) {
                    double moveDelta = computeArmorMovementAttributeDelta(
                            NarutoArmorItem.getTotalMovementSpeedBonus(player), 0.0F, false);
                    double stealthDelta = computeArmorMovementAttributeDelta(
                            0.0F, NarutoArmorItem.getTotalStealthSpeedBonus(player), crouching);
                    double rankSpeedDelta = playerRank.getMovementSpeedBonus() * 0.1D;
                    syncTransientSpeedModifier(speedAttr, ARMOR_AGILITY_MODIFIER_ID, moveDelta);
                    syncTransientSpeedModifier(speedAttr, ARMOR_STEALTH_AGILITY_MODIFIER_ID, stealthDelta);
                    syncTransientSpeedModifier(speedAttr, RANK_MOVEMENT_SPEED_MODIFIER_ID, rankSpeedDelta);
                }
                AttributeInstance jumpAttr = player.getAttribute(Attributes.JUMP_STRENGTH);
                if (jumpAttr != null) {
                    syncTransientSpeedModifier(jumpAttr, RANK_JUMP_STRENGTH_MODIFIER_ID, playerRank.getJumpStrengthBonus());
                }
                AttributeInstance safeFallAttr = player.getAttribute(Attributes.SAFE_FALL_DISTANCE);
                if (safeFallAttr != null) {
                    syncTransientSpeedModifier(safeFallAttr, RANK_SAFE_FALL_MODIFIER_ID, playerRank.getSafeFallDistanceBonus());
                }
            }

            int handLightLevel = handNinjaData.getActiveHandJutsuTicks() > 0
                    ? JutsuLightManager.resolveLightLevelForHandJutsu(handNinjaData.getActiveHandJutsu())
                    : JutsuLightManager.LIGHT_NONE;
            if (handLightLevel > 0) {
                JutsuLightManager.updateLight(serverLevel, player, player.blockPosition().above(), handLightLevel);
            } else if (JutsuLightManager.hasActiveLights()) {
                JutsuLightManager.removeLight(serverLevel, player.getUUID());
            }

            if (player.tickCount % 100 == 0) {
                checkVisitStructureMission(serverLevel, player, handNinjaData);
            }

            // Check every 30 seconds at night in the Overworld for natural Shinobi encounters
            if (player.tickCount % 600 == 0 && serverLevel.dimension() == Level.OVERWORLD && serverLevel.isDarkOutside() && !player.isCreative() && !player.isSpectator()) {
                if (serverLevel.getRandom().nextFloat() < 0.22f) {
                    AABB checkArea = player.getBoundingBox().inflate(48.0D);
                    int nearbyNinjas = serverLevel.getEntitiesOfClass(RogueNinjaEntity.class, checkArea).size()
                            + serverLevel.getEntitiesOfClass(AkatsukiNinjaEntity.class, checkArea).size();
                    if (nearbyNinjas < 2) {
                        double angle = serverLevel.getRandom().nextDouble() * Math.PI * 2.0D;
                        double dist = 20.0D + serverLevel.getRandom().nextDouble() * 14.0D;
                        int sx = (int) (player.getX() + Math.cos(angle) * dist);
                        int sz = (int) (player.getZ() + Math.sin(angle) * dist);
                        int checkY = Math.max(serverLevel.getMinY(), Math.min((int) player.getY(), serverLevel.getMaxY() - 1));
                        BlockPos columnPos = new BlockPos(sx, checkY, sz);
                        if (serverLevel.isLoaded(columnPos)) {
                            int sy = serverLevel.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, sx, sz);
                            BlockPos spawnPos = new BlockPos(sx, sy, sz);
                            BlockPos belowPos = spawnPos.below();

                            if (sy > serverLevel.getMinY() + 5
                                    && serverLevel.isLoaded(spawnPos)
                                    && serverLevel.isLoaded(belowPos)
                                    && serverLevel.getBlockState(spawnPos).isAir()
                                    && !serverLevel.getBlockState(belowPos).liquid()) {
                                var ninjaData = player.getData(NinjaCapabilityHandler.NINJA_DATA);
                                NinjaRank rank = NinjaRank.fromString(ninjaData.getRank());
                                if (rank.getLevel() >= NinjaRank.CHUNIN.getLevel() && serverLevel.getRandom().nextFloat() < 0.18f) {
                                    AkatsukiNinjaEntity akatsuki = NarutoEntities.AKATSUKI_NINJA.get().create(serverLevel, EntitySpawnReason.NATURAL);
                                    if (akatsuki != null) {
                                        akatsuki.snapTo(sx + 0.5, sy, sz + 0.5, serverLevel.getRandom().nextFloat() * 360F, 0F);
                                        akatsuki.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(spawnPos), EntitySpawnReason.NATURAL, null);
                                        serverLevel.addFreshEntity(akatsuki);
                                    }
                                } else {
                                    RogueNinjaEntity rogue = NarutoEntities.ROGUE_NINJA.get().create(serverLevel, EntitySpawnReason.NATURAL);
                                    if (rogue != null) {
                                        rogue.snapTo(sx + 0.5, sy, sz + 0.5, serverLevel.getRandom().nextFloat() * 360F, 0F);
                                        rogue.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(spawnPos), EntitySpawnReason.NATURAL, null);
                                        serverLevel.addFreshEntity(rogue);
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                com.sekwah.narutomod.capabilities.SageModeHelper.tickServer(serverPlayer);
            }

            if (player.tickCount % 20 == 0) {
                // Kage Hat passive aura: empower nearby owned Shadow Clones and tamed Ninken wolves
                if (isKageHat(headItem)) {
                    AABB auraBox = player.getBoundingBox().inflate(16.0D);
                    for (ShadowCloneEntity clone : serverLevel.getEntitiesOfClass(
                            ShadowCloneEntity.class, auraBox,
                            c -> c.isAlive() && player.getUUID().equals(c.getOwnerUUID()))) {
                        clone.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 60, 0, true, false));
                        clone.addEffect(new MobEffectInstance(MobEffects.SPEED, 60, 0, true, false));
                    }
                    for (Wolf wolf : serverLevel.getEntitiesOfClass(
                            Wolf.class, auraBox,
                            w -> w.isAlive() && w.isTame() && w.isOwnedBy(player))) {
                        wolf.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 60, 0, true, false));
                        wolf.addEffect(new MobEffectInstance(MobEffects.SPEED, 60, 0, true, false));
                    }
                }

                // Mizukage Hat: Dolphin's Grace & Water Breathing while in water
                if (headItem == NarutoItems.MIZUKAGE_HAT.get() && player.isInWater()) {
                    player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 60, 0, true, false));
                    player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 60, 0, true, false));
                }

                // Raikage Hat: passive Speed I boost
                if (headItem == NarutoItems.RAIKAGE_HAT.get()) {
                    player.addEffect(new MobEffectInstance(MobEffects.SPEED, 60, 0, true, false));
                }

                // Mist Jonin Vest: Night Vision in water or darkness
                if (chestItem == NarutoItems.MIST_JONIN_VEST.get() && (player.isInWater() || serverLevel.isDarkOutside())) {
                    player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingIncomingDamageEvent event) {
        if (ShadowCloneEntity.areAllies(event.getEntity(), event.getSource().getEntity())) {
            event.setCanceled(true);
            return;
        }
        // Kaguya Clan Osteoblast Bone Density Passives (+20% melee damage dealt, -15% physical damage taken)
        // ANBU Tanto Backstab / Stealth (+50% direct melee damage when striking from behind, crouching, invisible, or in smoke)
        // Sage Cloak Senjutsu (+12% outgoing attack and jutsu damage)
        if (event.getSource().getEntity() instanceof Player attacker) {
            var ninjaData = attacker.getData(NinjaCapabilityHandler.NINJA_DATA);
            NinjaRank attackerRank = NinjaRank.fromString(ninjaData.getRank());
            boolean isDirectMelee = event.getSource().getDirectEntity() == attacker;
            event.setAmount(applyRankUnarmedDamageBonus(
                    event.getAmount(), attackerRank, attacker.getMainHandItem().isEmpty(), isDirectMelee));
            if (isKaguyaDamageBoosted(ninjaData.getClan(), isDirectMelee, ninjaData.getActiveHandJutsu())) {
                event.setAmount(event.getAmount() * 1.20F);
            }
            if (isDirectMelee
                    && attacker.getMainHandItem().getItem() instanceof AnbuTantoItem
                    && event.getEntity() instanceof LivingEntity livingTarget
                    && AnbuTantoItem.isStealthBackstab(attacker, livingTarget)) {
                float backstabDamage = event.getAmount() * AnbuTantoItem.BACKSTAB_MULTIPLIER;
                backstabDamage = applyAnbuStealthSynergyDamage(backstabDamage, NarutoArmorItem.hasAnbuStealthSynergy(attacker));
                event.setAmount(backstabDamage);
            }
            if (attacker.getItemBySlot(EquipmentSlot.CHEST).getItem() == NarutoItems.SAGE_CLOAK.get()) {
                event.setAmount(applySageCloakDamageMultiplier(event.getAmount(), true));
            }
            if (com.sekwah.narutomod.capabilities.SageModeHelper.isSageModeActive(attacker)) {
                event.setAmount(com.sekwah.narutomod.capabilities.SageModeHelper.applySageModeDamageMultiplier(event.getAmount(), attacker));
            }
        }
        if (event.getEntity() instanceof Player defender) {
            var ninjaData = defender.getData(NinjaCapabilityHandler.NINJA_DATA);
            if (!defender.level().isClientSide() && defender.level() instanceof ServerLevel serverLevel) {
                long currentTick = serverLevel.getGameTime();
                boolean isProjectile = event.getSource().getDirectEntity() instanceof Projectile
                        || event.getSource().is(DamageTypeTags.IS_PROJECTILE);
                boolean bypassesInvuln = event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY);
                boolean sharinganActive = ninjaData.isSharinganActive()
                        || (ninjaData.getToggleAbilityData() != null
                        && ninjaData.getToggleAbilityData().hasToggleAbility(RinneganAbility.SHARINGAN_ID));

                if (RinneganAbility.isRinneganActive(ninjaData)) {
                    if (isProjectile && !bypassesInvuln
                            && !defender.isCreative()
                            && isDojutsuCooldownReady(RINNEGAN_PRETA_LAST_TICK, defender.getUUID(), currentTick, RinneganAbility.PRETA_COOLDOWN_TICKS)) {
                        float incoming = event.getAmount();
                        if (incoming > 0.0F) {
                            RINNEGAN_PRETA_LAST_TICK.put(defender.getUUID(), currentTick);
                            float reduced = RinneganAbility.computePretaReducedDamage(incoming);
                            float absorbedChakra = RinneganAbility.computePretaAbsorbedChakra(incoming);
                            event.setAmount(reduced);
                            float before = ninjaData.getChakra();
                            ninjaData.addChakra(absorbedChakra);
                            float gained = Math.max(0.0F, ninjaData.getChakra() - before);
                            serverLevel.sendParticles(ParticleTypes.WITCH,
                                    defender.getX(), defender.getY() + defender.getBbHeight() * 0.55D, defender.getZ(),
                                    10, 0.35D, 0.45D, 0.35D, 0.04D,
                                    ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
                            serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL,
                                    defender.getX(), defender.getY() + defender.getBbHeight() * 0.55D, defender.getZ(),
                                    10, 0.35D, 0.45D, 0.35D, 0.05D,
                                    ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
                            serverLevel.playSound(null, defender.getX(), defender.getY(), defender.getZ(),
                                    SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.8f, 1.4f);
                            if (gained > 0.05F) {
                                defender.sendOverlayMessage(Component.translatable(
                                        "jutsu.rinnegan.preta_absorb",
                                        String.format(java.util.Locale.ROOT, "%.1f", gained))
                                        .withStyle(ChatFormatting.DARK_PURPLE));
                            }
                        }
                    }
                } else if (sharinganActive) {
                    SharinganAbility.SharinganStage stage = SharinganAbility.getStage(ninjaData);
                    if (isProjectile && !bypassesInvuln
                            && event.getAmount() > 0.0F
                            && isDojutsuCooldownReady(SHARINGAN_DODGE_LAST_TICK, defender.getUUID(), currentTick, SharinganAbility.SHARINGAN_DODGE_COOLDOWN_TICKS)
                            && defender.getRandom().nextFloat() < SharinganAbility.getDodgeChanceForStage(stage)) {
                        SHARINGAN_DODGE_LAST_TICK.put(defender.getUUID(), currentTick);
                        event.setCanceled(true);
                        serverLevel.sendParticles(ParticleTypes.CRIMSON_SPORE,
                                defender.getX(), defender.getY() + defender.getBbHeight() * 0.6D, defender.getZ(),
                                12, 0.35D, 0.45D, 0.35D, 0.04D,
                                ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
                        serverLevel.playSound(null, defender.getX(), defender.getY(), defender.getZ(),
                                NarutoSounds.LEAP.get(), SoundSource.PLAYERS, 0.85f, 1.25f);
                        defender.sendOverlayMessage(Component.translatable("jutsu.sharingan.dodge")
                                .withStyle(ChatFormatting.RED));
                        return;
                    }
                    if (event.getSource().isDirect()
                            && event.getSource().getDirectEntity() instanceof LivingEntity meleeAttacker
                            && meleeAttacker != defender
                            && meleeAttacker.distanceToSqr(defender) <= 25.0D
                            && !ShadowCloneEntity.areAllies(defender, meleeAttacker)
                            && SharinganAbility.supportsGenjutsuCounter(stage)
                            && isDojutsuCooldownReady(SHARINGAN_GENJUTSU_LAST_TICK, defender.getUUID(), currentTick, SharinganAbility.SHARINGAN_GENJUTSU_COOLDOWN_TICKS)) {
                        SHARINGAN_GENJUTSU_LAST_TICK.put(defender.getUUID(), currentTick);
                        meleeAttacker.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1, false, true));
                        meleeAttacker.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 0, false, true));
                        meleeAttacker.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 40, 0, false, true));
                        serverLevel.sendParticles(ParticleTypes.CRIMSON_SPORE,
                                meleeAttacker.getX(), meleeAttacker.getEyeY(), meleeAttacker.getZ(),
                                10, 0.35D, 0.35D, 0.35D, 0.03D,
                                ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
                        serverLevel.sendParticles(ParticleTypes.WITCH,
                                meleeAttacker.getX(), meleeAttacker.getEyeY(), meleeAttacker.getZ(),
                                8, 0.35D, 0.35D, 0.35D, 0.04D,
                                ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
                    }
                }
            }
            NinjaRank defenderRank = NinjaRank.fromString(ninjaData.getRank());
            event.setAmount(applyRankUnarmoredDamageReduction(
                    event.getAmount(),
                    defenderRank,
                    isCompletelyUnarmored(defender),
                    event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)));
            if (ninjaData.getClan() != null && ninjaData.getClan().getPath().equals("kaguya")) {
                event.setAmount(event.getAmount() * 0.85F);
            }
            Item headItem = defender.getItemBySlot(EquipmentSlot.HEAD).getItem();
            Item chestItem = defender.getItemBySlot(EquipmentSlot.CHEST).getItem();
            boolean wearingWarringStates = chestItem == NarutoItems.WARRING_STATES_ARMOR.get();
            if (wearingWarringStates && isWarringStatesReducedDamage(event.getSource())) {
                event.setAmount(applyWarringStatesReduction(event.getAmount(), true, true));
            }
            float declarativeJutsuReduction = NarutoArmorItem.getTotalJutsuDamageReduction(defender);
            if (declarativeJutsuReduction > 0.0F && isWarringStatesReducedDamage(event.getSource())) {
                event.setAmount(applyDeclarativeJutsuDamageReduction(event.getAmount(), declarativeJutsuReduction));
            }

            event.setAmount(applyVillageArmorDamageReduction(
                    event.getAmount(),
                    getKageHatElement(headItem),
                    chestItem == NarutoItems.SAND_JONIN_VEST.get(),
                    chestItem == NarutoItems.CLOUD_JONIN_VEST.get(),
                    chestItem == NarutoItems.ROCK_JONIN_VEST.get(),
                    event.getSource().is(DamageTypeTags.IS_FIRE),
                    event.getSource().is(DamageTypeTags.IS_LIGHTNING),
                    event.getSource().is(DamageTypeTags.IS_EXPLOSION),
                    event.getSource().is(DamageTypeTags.IS_PROJECTILE)
            ));
        }
    }

    @SubscribeEvent
    public static void onLivingKnockBack(LivingKnockBackEvent event) {
        if (event.getEntity() instanceof Player player) {
            Item headItem = player.getItemBySlot(EquipmentSlot.HEAD).getItem();
            if (headItem == NarutoItems.TSUCHIKAGE_HAT.get()) {
                event.setStrength(event.getStrength() * 0.60F);
            }
            float kbBonus = NarutoArmorItem.getTotalKnockbackResistance(player);
            if (kbBonus > 0.0F) {
                event.setStrength(applyKnockbackResistance(event.getStrength(), kbBonus));
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof Player killer && !killer.level().isClientSide()) {
            ItemStack mainHand = killer.getMainHandItem();
            if (mainHand.getItem() instanceof KubikiribochoItem) {
                KubikiribochoItem.applyBloodRepair(mainHand, true);
                killer.heal(KubikiribochoItem.KILL_HEAL_AMOUNT);
            }
        }
    }

    @SubscribeEvent
    public static void livingFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (player.getItemBySlot(EquipmentSlot.CHEST).getItem() == NarutoItems.SAGE_CLOAK.get()) {
                event.setDistance(0.0F);
                event.setDamageMultiplier(0.0F);
                return;
            }
            double distance = event.getDistance();
            if (distance < 9) {
                distance *= 0.3f;
            }
            if (distance > 3) {
                distance -= 5f;
                distance *= 0.6f;
            }
            float fallReduction = NarutoArmorItem.getTotalFallDamageReduction(player);
            if (fallReduction > 0.0F) {
                distance = applyArmorFallReduction(distance, fallReduction);
            }
            NinjaRank defenderRank = NinjaRank.fromString(
                    player.getData(NinjaCapabilityHandler.NINJA_DATA).getRank());
            distance = applyRankFallDistanceReduction(distance, defenderRank);
            event.setDistance(distance);
        }
    }

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        if (event.isCanceled()) return;
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;

        var ninjaData = player.getData(NinjaCapabilityHandler.NINJA_DATA);
        if (ninjaData.isByakuganActive() && event.getTarget() instanceof LivingEntity livingTarget
                && !ShadowCloneEntity.areAllies(player, livingTarget)) {
            com.sekwah.narutomod.abilities.jutsus.ByakuganAbility.applyChakraLockStrike(player, livingTarget);
        }
    }

    public static boolean isKaguyaDamageBoosted(Identifier clan, boolean isDirectMelee, @javax.annotation.Nullable String activeJutsuId) {
        if (clan == null || !"kaguya".equals(clan.getPath())) {
            return false;
        }
        if (isDirectMelee) {
            return true;
        }
        return "bone_dance".equals(activeJutsuId) || "digital_shrapnel".equals(activeJutsuId);
    }

    private static final net.minecraft.tags.TagKey<net.minecraft.world.level.levelgen.structure.Structure> SHINOBI_VILLAGES_TAG =
            net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.STRUCTURE,
                    Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "shinobi_villages"));
    private static final net.minecraft.tags.TagKey<net.minecraft.world.level.levelgen.structure.Structure> SHINOBI_LANDMARKS_TAG =
            net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.STRUCTURE,
                    Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "shinobi_landmarks"));
    private static final String VISITED_STRUCTURES_KEY = "narutomod_visited_structures";

    @javax.annotation.Nullable
    public static String markStructureVisited(@javax.annotation.Nullable String existingVisited,
                                              @javax.annotation.Nullable net.minecraft.world.level.ChunkPos chunkPos) {
        if (chunkPos == null) {
            return null;
        }
        return markStructureVisited(existingVisited, chunkPos.pack());
    }

    @javax.annotation.Nullable
    public static String markStructureVisited(@javax.annotation.Nullable String existingVisited, long chunkKey) {
        String token = Long.toString(chunkKey);
        if (existingVisited == null || existingVisited.isEmpty()) {
            return token;
        }
        StringBuilder validEntries = new StringBuilder();
        for (String rawEntry : existingVisited.split(",")) {
            String trimmed = rawEntry.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            try {
                long parsed = Long.parseLong(trimmed);
                if (parsed == chunkKey) {
                    return null;
                }
                if (!validEntries.isEmpty()) {
                    validEntries.append(',');
                }
                validEntries.append(parsed);
            } catch (NumberFormatException ignored) {
                // Ignore legacy malformed entries such as ChunkPos.toString() "[x, z]" fragments
            }
        }
        if (!validEntries.isEmpty()) {
            validEntries.append(',');
        }
        validEntries.append(token);
        return validEntries.toString();
    }

    private static void checkVisitStructureMission(ServerLevel serverLevel, Player player,
                                                   com.sekwah.narutomod.capabilities.NinjaData ninjaData) {
        com.sekwah.narutomod.capabilities.MissionDefinition active =
                com.sekwah.narutomod.capabilities.MissionDataManager.get(ninjaData.getActiveMissionId());
        if (active == null
                || active.targetType() != com.sekwah.narutomod.capabilities.NinjaMission.TargetType.VISIT_STRUCTURE
                || com.sekwah.narutomod.capabilities.NinjaMission.MissionStatus.fromString(ninjaData.getMissionStatus())
                != com.sekwah.narutomod.capabilities.NinjaMission.MissionStatus.IN_PROGRESS) {
            return;
        }
        net.minecraft.core.BlockPos pos = player.blockPosition();
        net.minecraft.world.level.levelgen.structure.StructureStart start =
                serverLevel.structureManager().getStructureWithPieceAt(pos, SHINOBI_VILLAGES_TAG);
        if (start == null || !start.isValid()) {
            start = serverLevel.structureManager().getStructureWithPieceAt(pos, SHINOBI_LANDMARKS_TAG);
        }
        if (start == null || !start.isValid()) {
            return;
        }
        String visited = player.getPersistentData().getStringOr(VISITED_STRUCTURES_KEY, "");
        String updated = markStructureVisited(visited, start.getChunkPos());
        if (updated == null) {
            return;
        }
        player.getPersistentData().putString(VISITED_STRUCTURES_KEY, updated);
        boolean justCompleted = ninjaData.incrementMissionProgress(1);
        if (justCompleted) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                    "naruto.mission.completed",
                    active.getTitleComponent())
                    .withStyle(net.minecraft.ChatFormatting.GOLD, net.minecraft.ChatFormatting.BOLD));
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() != null) {
            UUID playerId = event.getEntity().getUUID();
            ATTRIBUTE_STATE_CACHE.remove(playerId);
            SHARINGAN_DODGE_LAST_TICK.remove(playerId);
            SHARINGAN_GENJUTSU_LAST_TICK.remove(playerId);
            RINNEGAN_PRETA_LAST_TICK.remove(playerId);
            com.sekwah.narutomod.capabilities.HiraishinMarkerTracker.clearMarker(playerId);
        }
    }
}
