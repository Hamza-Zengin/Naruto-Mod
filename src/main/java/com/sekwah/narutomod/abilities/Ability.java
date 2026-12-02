package com.sekwah.narutomod.abilities;

import com.sekwah.narutomod.NarutoMod;
import com.sekwah.narutomod.capabilities.ChakraNatureLogic;
import com.sekwah.narutomod.capabilities.CooldownTickEvent;
import com.sekwah.narutomod.capabilities.INinjaData;
import com.sekwah.narutomod.capabilities.NinjaRank;
import com.sekwah.narutomod.sounds.NarutoSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;

public abstract class Ability {

    private static final Identifier RINNEGAN_ID = Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "rinnegan");

    private Identifier registryName;

    public Ability() {
    }

    public static boolean isRinneganActive(@javax.annotation.Nullable INinjaData data) {
        return data != null
                && data.getToggleAbilityData() != null
                && data.getToggleAbilityData().hasToggleAbility(RINNEGAN_ID);
    }

    public Identifier getRegistryName() {
        if (this.registryName == null) {
            try {
                for (net.neoforged.neoforge.registries.DeferredHolder<Ability, ? extends Ability> entry : NarutoAbilities.ABILITY.getEntries()) {
                    if (entry.isBound() && entry.get() == this) {
                        this.registryName = entry.getId();
                        break;
                    }
                }
            } catch (Throwable ignored) {
                // Defensive guard for non-bootstrapped test environments
            }
        }
        return this.registryName;
    }

    public Ability setRegistryName(Identifier registryName) {
        this.registryName = registryName;
        return this;
    }

    @javax.annotation.Nullable
    private NinjaRank getDatapackRequiredRank() {
        Identifier reg = getRegistryName();
        if (reg != null) {
            JutsuDataManager.JutsuStats data = JutsuDataManager.get(reg);
            if (data != null && data.requiredRank() != null && !data.requiredRank().isBlank()) {
                return NinjaRank.parseExact(data.requiredRank());
            }
        }
        return null;
    }

    public NinjaRank getDefaultRequiredRank() {
        return NinjaRank.GENIN;
    }

    public NinjaRank getRequiredRank() {
        NinjaRank fromData = getDatapackRequiredRank();
        return fromData != null ? fromData : getDefaultRequiredRank();
    }

    public final NinjaRank getEffectiveRequiredRank() {
        NinjaRank fromData = getDatapackRequiredRank();
        return fromData != null ? fromData : getRequiredRank();
    }

    public java.util.List<Identifier> getPrerequisites() {
        return java.util.Collections.emptyList();
    }

    public int getRequiredMastery() {
        return 0;
    }

    /**
     * Whether this jutsu normally requires a scroll (or hybrid prerequisite mastery) to unlock.
     */
    public boolean requiresScroll() {
        return false;
    }

    /**
     * Clan path required to learn and use this jutsu (e.g. "uchiha", "hyuga"), or null if open to all clans.
     */
    @javax.annotation.Nullable
    public String getRequiredClanPath() {
        return null;
    }

    public boolean meetsPrerequisites(INinjaData ninjaData) {
        if (ninjaData == null) return false;
        java.util.List<Identifier> prereqs = getPrerequisites();
        if (prereqs == null || prereqs.isEmpty()) {
            return true;
        }
        int reqMastery = getRequiredMastery();
        for (Identifier prereq : prereqs) {
            boolean unlocked = (ninjaData.getUnlockedAbilities() != null && ninjaData.getUnlockedAbilities().contains(prereq))
                    || ninjaData.isAbilityUnlocked(prereq);
            if (!unlocked) {
                return false;
            }
            if (reqMastery > 0 && ninjaData.getMastery(prereq) < reqMastery) {
                return false;
            }
        }
        return true;
    }

    protected boolean isExplicitlyUnlocked(INinjaData ninjaData) {
        return ninjaData != null
                && this.getRegistryName() != null
                && ninjaData.getUnlockedAbilities().contains(this.getRegistryName());
    }

    /**
     * Determines whether this ability can currently be activated by the player.
     */
    public boolean canActivate(Player player, INinjaData ninjaData) {
        if (isExplicitlyUnlocked(ninjaData)) {
            return true;
        }
        NinjaRank required = this.getEffectiveRequiredRank();
        if (required != null && ninjaData != null) {
            NinjaRank current = NinjaRank.fromString(ninjaData.getRank());
            if (!current.isAtLeast(required)) {
                if (player != null) {
                    player.sendOverlayMessage(Component.translatable("jutsu.fail.rank",
                            Component.translatable(required.getTranslationKey()).withStyle(ChatFormatting.RED)));
                }
                return false;
            }
        }
        return true;
    }

    public enum ActivationType {
        INSTANT,
        TOGGLE,
        CHANNELED
    }

    /**
     * Whether this ability is a dedicated-keybind utility ability (Leap, Water Walk, Chakra Charge)
     * excluded from the 8-slot Jutsu Radial Wheel.
     */
    public boolean isUtilityAbility() {
        return false;
    }

    /**
     * Whether this ability is a Dōjutsu eye technique (Sharingan, Byakugan, etc.)
     * controlled via the dedicated Dōjutsu keybind and excluded from the 8-slot wheel.
     */
    public boolean isDojutsu() {
        return false;
    }

    /**
     * Whether this ability can be equipped onto the 8-slot Jutsu Radial Wheel.
     */
    public boolean isWheelEquippable() {
        return !this.isUtilityAbility() && !this.isDojutsu();
    }

    /**
     * Whether activating this ability plays the rapid 3-seal anime hand-seal sound sequence.
     */
    public boolean playsHandSealSounds() {
        return this.isWheelEquippable();
    }

    /**
     * Sorts abilities from simplest to most complex:
     * 1) Required rank level (ascending)
     * 2) Total default resource cost: chakra + stamina (ascending)
     * 3) Registry name (deterministic alphabetical order)
     */
    public static final java.util.Comparator<Ability> COMPLEXITY_COMPARATOR =
            java.util.Comparator
                    .comparingInt((Ability a) -> a.getEffectiveRequiredRank() != null ? a.getEffectiveRequiredRank().getLevel() : 0)
                    .thenComparingDouble(a -> a.getDefaultChakraCost() + a.getDefaultStaminaCost())
                    .thenComparing(a -> a.getRegistryName() != null ? a.getRegistryName().toString() : "");

    public abstract ActivationType activationType();

    public ChakraElement getChakraElement() {
        return ChakraElement.NONE;
    }

    public float getChakraCost() {
        Identifier reg = getRegistryName();
        if (reg != null) {
            JutsuDataManager.JutsuStats data = JutsuDataManager.get(reg);
            if (data != null && data.chakraCost() >= 0) {
                return data.chakraCost();
            }
        }
        return getDefaultChakraCost();
    }

    public float getStaminaCost() {
        Identifier reg = getRegistryName();
        if (reg != null) {
            JutsuDataManager.JutsuStats data = JutsuDataManager.get(reg);
            if (data != null && data.staminaCost() >= 0) {
                return data.staminaCost();
            }
        }
        return getDefaultStaminaCost();
    }

    public float getDamage() {
        Identifier reg = getRegistryName();
        if (reg != null) {
            JutsuDataManager.JutsuStats data = JutsuDataManager.get(reg);
            if (data != null && data.baseDamage() >= 0) {
                return data.baseDamage();
            }
        }
        return getDefaultDamage();
    }

    public float getDamage(INinjaData ninjaData) {
        float base = getDamage();
        if (ninjaData == null) return base;
        Identifier reg = getRegistryName();
        int mastery = reg != null ? ninjaData.getMastery(reg) : 0;
        float damage = base * getPowerMultiplier(mastery);
        if (ChakraNatureLogic.hasNatureBonus(ninjaData, this.getChakraElement())) {
            damage *= ChakraNatureLogic.NATURE_DAMAGE_MULTIPLIER;
        }
        if (isRinneganActive(ninjaData)) {
            damage *= ChakraNatureLogic.NATURE_DAMAGE_MULTIPLIER;
        }
        return damage;
    }

    public float getDamage(int mastery) {
        return getDamage() * getPowerMultiplier(mastery);
    }

    public int getCooldown() {
        Identifier reg = getRegistryName();
        if (reg != null) {
            JutsuDataManager.JutsuStats data = JutsuDataManager.get(reg);
            if (data != null && data.cooldownTicks() >= 0) {
                return data.cooldownTicks();
            }
        }
        return getDefaultCooldown();
    }

    public float getExtraParam(String key, float defaultValue) {
        Identifier reg = getRegistryName();
        if (reg != null) {
            JutsuDataManager.JutsuStats data = JutsuDataManager.get(reg);
            if (data != null) {
                return data.getExtraParam(key, defaultValue);
            }
        }
        return defaultValue;
    }

    public int getCooldown(INinjaData ninjaData) {
        int base = getCooldown();
        if (ninjaData == null) return base;
        Identifier reg = getRegistryName();
        int mastery = reg != null ? ninjaData.getMastery(reg) : 0;
        return getCooldown(mastery);
    }

    public int getCooldown(int mastery) {
        return getScaledCooldown(getCooldown(), mastery);
    }

    public float getDefaultChakraCost() {
        return 0f;
    }

    public float getDefaultStaminaCost() {
        return 0f;
    }

    public float getDefaultDamage() {
        return 0f;
    }

    public int getDefaultCooldown() {
        return 0;
    }

    public static int getMasteryTier(int mastery) {
        if (mastery < 50) return 1;
        if (mastery < 150) return 2;
        if (mastery < 350) return 3;
        if (mastery < 700) return 4;
        return 5;
    }

    public static float getChakraCostMultiplier(int mastery) {
        int tier = getMasteryTier(mastery);
        return switch (tier) {
            case 2 -> 0.90f;
            case 3 -> 0.80f;
            case 4 -> 0.70f;
            case 5 -> 0.60f;
            default -> 1.00f;
        };
    }

    public static float getPowerMultiplier(int mastery) {
        int tier = getMasteryTier(mastery);
        return switch (tier) {
            case 2 -> 1.12f;
            case 3 -> 1.25f;
            case 4 -> 1.40f;
            case 5 -> 1.60f;
            default -> 1.00f;
        };
    }

    public static float getCooldownMultiplier(int mastery) {
        int tier = getMasteryTier(mastery);
        return switch (tier) {
            case 2 -> 0.90f;
            case 3 -> 0.80f;
            case 4 -> 0.70f;
            case 5 -> 0.60f;
            default -> 1.00f;
        };
    }

    public float getScaledChakraCost(INinjaData ninjaData) {
        float baseCost = getChakraCost();
        if (baseCost <= 0f) return 0f;
        if (ninjaData == null) return baseCost;
        Identifier reg = getRegistryName();
        int mastery = reg != null ? ninjaData.getMastery(reg) : 0;
        return Math.max(1.0f, baseCost * getChakraCostMultiplier(mastery));
    }

    public boolean requiresActivationDelay() {
        return !this.isUtilityAbility() && this.getDefaultChakraCost() > 0;
    }

    public int getBaseActivationDelayTicks() {
        NinjaRank rank = this.getEffectiveRequiredRank();
        if (rank == null) return 10;
        return switch (rank) {
            case JONIN, ANBU, KAGE -> 6;
            case CHUNIN -> 8;
            default -> 10;
        };
    }

    public int getScaledActivationDelay(int mastery) {
        if (!this.requiresActivationDelay()) {
            return 0;
        }
        int baseDelayTicks = this.getBaseActivationDelayTicks();
        int periods = Math.min(10, mastery / 100);
        double multiplier = Math.max(0.0, 1.0 - (periods * 0.10));
        return (int) Math.round(baseDelayTicks * multiplier);
    }

    public int getScaledCooldown(int baseCooldown, int mastery) {
        if (baseCooldown <= 0) return 0;
        return Math.max(5, Math.round(baseCooldown * getCooldownMultiplier(mastery)));
    }

    public int getActivationDelayTicks(INinjaData ninjaData) {
        if (ninjaData == null || !this.requiresActivationDelay()) return 0;
        Identifier reg = getRegistryName();
        int mastery = reg != null ? ninjaData.getMastery(reg) : 0;
        return getScaledActivationDelay(mastery);
    }

    public static double getMasteryProgress(int mastery) {
        return Math.min(1.0D, Math.max(0, mastery) / 700.0D);
    }

    public static int getScaledDurationTicks(int baseTicks, int mastery, double maxBonusRatio) {
        return (int) Math.round(baseTicks * (1.0D + Math.max(0.0D, maxBonusRatio) * getMasteryProgress(mastery)));
    }

    public static int applyArmorDelayReduction(Player player, int baseDelayTicks) {
        if (player == null || baseDelayTicks <= 0) {
            return Math.max(0, baseDelayTicks);
        }
        boolean hasJoninVest = com.sekwah.narutomod.events.PlayerEvents.isJoninVest(
                player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).getItem());
        return applyArmorDelayReduction(hasJoninVest, baseDelayTicks);
    }

    public static int applyArmorDelayReduction(boolean hasJoninVest, int baseDelayTicks) {
        if (baseDelayTicks <= 0) {
            return 0;
        }
        return hasJoninVest ? Math.max(0, baseDelayTicks - 1) : baseDelayTicks;
    }

    public static float applyElementalHatDiscount(ChakraElement hatAffinity, ChakraElement abilityElement, float chakraCost) {
        if (chakraCost <= 0f) {
            return 0f;
        }
        if (hatAffinity != null && hatAffinity != ChakraElement.NONE && hatAffinity == abilityElement) {
            return Math.max(1.0f, chakraCost * 0.85f);
        }
        return chakraCost;
    }

    public float getFinalChakraCost(@javax.annotation.Nullable Player player, INinjaData ninjaData) {
        float scaledCost = getScaledChakraCost(ninjaData);
        if (scaledCost <= 0f) {
            return 0f;
        }
        if (ninjaData != null && ninjaData.getClan() != null && "shinobi".equals(ninjaData.getClan().getPath())) {
            scaledCost = Math.max(1.0f, scaledCost * 0.90f);
        }
        if (ChakraNatureLogic.hasNatureBonus(ninjaData, this.getChakraElement())) {
            scaledCost = Math.max(1.0f, scaledCost * ChakraNatureLogic.NATURE_COST_MULTIPLIER);
        }
        if (isRinneganActive(ninjaData) && this.getChakraElement() != ChakraElement.NONE) {
            scaledCost = Math.max(1.0f, scaledCost * ChakraNatureLogic.NATURE_COST_MULTIPLIER);
        }
        if (player != null) {
            ChakraElement hatAffinity = com.sekwah.narutomod.events.PlayerEvents.getKageHatElement(
                    player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).getItem());
            scaledCost = applyElementalHatDiscount(hatAffinity, this.getChakraElement(), scaledCost);
        }
        return scaledCost;
    }

    public float getActivationChakraRequirement(@javax.annotation.Nullable Player player, INinjaData ninjaData) {
        return getChakraCost() > 0f ? getFinalChakraCost(player, ninjaData) : 0f;
    }

    public boolean handleCost(Player player, INinjaData ninjaData, int chargeAmount) {
        float finalCost = getFinalChakraCost(player, ninjaData);
        return tryConsume(player, ninjaData, finalCost, getStaminaCost(), 30);
    }

    public boolean handleCost(Player player, INinjaData ninjaData) {
        return handleCost(player, ninjaData, 0);
    }

    /**
     * Reusable helper to check and consume chakra and stamina with standard user notifications.
     */
    public boolean tryConsume(Player player, INinjaData ninjaData, float chakraCost, float staminaCost, int regenDelay) {
        if (ninjaData == null) {
            return false;
        }
        if (ninjaData.getChakra() < chakraCost) {
            if (player != null) {
                player.sendOverlayMessage(Component.translatable("jutsu.fail.notenoughchakra",
                        Component.translatable(this.getTranslationKey()).withStyle(ChatFormatting.YELLOW)));
            }
            return false;
        }
        if (ninjaData.getStamina() < staminaCost) {
            if (player != null) {
                player.sendOverlayMessage(Component.translatable("jutsu.fail.notenoughstamina",
                        Component.translatable(this.getTranslationKey()).withStyle(ChatFormatting.YELLOW)));
            }
            return false;
        }

        if (chakraCost > 0) ninjaData.useChakra(chakraCost, regenDelay);
        if (staminaCost > 0) ninjaData.useStamina(staminaCost, regenDelay);
        return true;
    }

    public boolean logInChat() {
        return true;
    }

    public SoundEvent castingSound() {
        return NarutoSounds.JUTSU_CAST.get();
    }

    public String getTranslationKey() {
        Identifier reg = this.getRegistryName();
        return reg != null ? reg.toString() : "ability.unknown";
    }

    public abstract void performServer(Player player, INinjaData ninjaData, int ticksActive);

    public void performServer(Player player, INinjaData ninjaData) {
        this.perform(player, ninjaData, 0);
    }

    public void perform(Player player, INinjaData ninjaData, int ticksActive) {
        this.performServer(player, ninjaData, ticksActive);
        if (ninjaData != null && this.activationType() != ActivationType.TOGGLE) {
            Identifier reg = this.getRegistryName();
            if (reg != null) {
                ninjaData.incrementJutsuMastery(reg, false);
            }
        }
    }

    public void perform(Player player, INinjaData ninjaData) {
        this.perform(player, ninjaData, 0);
    }

    public interface Toggled {
        void performToggleClient(Player player, INinjaData ninjaData);
    }

    public interface Channeled {
        default boolean canActivateBelowMinCharge() {
            return true;
        }

        default boolean useChargedMessages() {
            return false;
        }

        default int getMinChannelTicks() {
            return 1;
        }

        default boolean shouldRewardChannelStop(Player player, INinjaData ninjaData, int ticksChanneled) {
            return ticksChanneled >= getMinChannelTicks();
        }

        default void handleChannelling(Player player, INinjaData ninjaData, int ticksChanneled) {}
    }

    public interface HandleEnded {
        void handleAbilityEnded(Player player, INinjaData ninjaData, int ticksActive);
    }

    public interface Cooldown {
        default int getCooldown() {
            if (this instanceof Ability ability) {
                return ability.getCooldown();
            }
            return 0;
        }

        default int getCooldown(INinjaData ninjaData) {
            if (this instanceof Ability ability) {
                return ability.getCooldown(ninjaData);
            }
            return getCooldown();
        }

        default boolean checkCooldown(Player player, INinjaData ninjaData, String translationKey) {
            if (getCooldown(ninjaData) > 0 && ninjaData.getCooldownEvents().containsKey(translationKey)) {
                player.sendOverlayMessage(Component.translatable("jutsu.fail.cooldown",
                        Component.translatable(translationKey).withStyle(ChatFormatting.YELLOW),
                        Component.literal(String.valueOf((int) Math.ceil(ninjaData.getCooldownEvents().get(translationKey).ticks / 20f))).withStyle(ChatFormatting.YELLOW)
                ));
                return true;
            }
            return false;
        }

        default void registerCooldown(INinjaData ninjaData, String translationKey) {
            int cd = getCooldown(ninjaData);
            if (cd > 0) {
                ninjaData.getCooldownEvents().put(translationKey, new CooldownTickEvent(cd));
            }
        }
    }
}
