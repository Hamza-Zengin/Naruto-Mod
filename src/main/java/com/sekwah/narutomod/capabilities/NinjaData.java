package com.sekwah.narutomod.capabilities;

import com.sekwah.narutomod.abilities.Ability;
import com.sekwah.narutomod.capabilities.data.NinjaJutsuData;
import com.sekwah.narutomod.capabilities.data.NinjaMissionData;
import com.sekwah.narutomod.capabilities.data.NinjaProgressionData;
import com.sekwah.narutomod.capabilities.data.NinjaResourceData;
import com.sekwah.narutomod.capabilities.toggleabilitydata.ToggleAbilityData;
import com.sekwah.sekclib.capabilitysync.annotation.Sync;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

public class NinjaData implements INinjaData {

    @Sync(minTicks = 2)
    public float chakra;

    @Sync(minTicks = 2)
    public float stamina;

    @Sync
    public float maxChakra;

    @Sync
    public float maxStamina;

    @Sync
    public Identifier clan;

    @Sync
    public boolean clanLocked = false;

    @Sync
    public String rank = "ACADEMY_STUDENT";

    @Sync
    public float chakraExp = 0;

    @Sync
    public float staminaExp = 0;

    @Sync
    public int enemiesDefeated = 0;

    @Sync
    public int rogueNinjasDefeated = 0;

    @Sync
    public int akatsukiNinjasDefeated = 0;

    @Sync
    public int jutsusCastCount = 0;

    @Sync
    public String unlockedJutsus = "";

    @Sync
    public Map<Identifier, Integer> jutsuMastery = new HashMap<>();

    @Sync
    public String activeMissionId = "";

    @Sync
    public int missionProgress = 0;

    @Sync
    public int completedMissionsCount = 0;

    @Sync
    public String missionStatus = "NONE";

    @Sync(minTicks = 1)
    public Identifier currentlyChanneled;

    @Sync(minTicks = 1)
    public int ticksChanneled;

    @Sync(minTicks = 1, syncGlobally = true)
    public ToggleAbilityData toggleAbilityData;

    @Sync(minTicks = 1, syncGlobally = true)
    public String activeHandJutsu = "";

    @Sync(minTicks = 5)
    public int activeHandJutsuTicks = 0;

    @Sync(minTicks = 1, syncGlobally = true)
    public int activeJutsusFlag = 0;

    @Sync
    public boolean kageHatEquipped = false;

    @Sync
    public String equippedJutsus = ";;;;;;;";

    @Sync
    public int selectedJutsuSlot = 0;

    @Sync
    public String summoningContract = "ninken";

    @Sync
    public int bossesDefeated = 0;

    @Sync
    public int sRankMissionsCompleted = 0;

    @Sync
    public String chakraNature = "";

    @Sync
    public boolean chakraNatureDiscovered = false;

    private final NinjaResourceData resourceData = new NinjaResourceData();
    private final NinjaProgressionData progressionData = new NinjaProgressionData();
    private final NinjaJutsuData jutsuData = new NinjaJutsuData();
    private final NinjaMissionData missionData = new NinjaMissionData();

    public NinjaData() {
        this(true);
    }

    public NinjaData(boolean isServer) {
        if (isServer) {
            this.progressionData.initServerDefaults(this);
            this.resourceData.initServerDefaults(this);
            this.jutsuData.initServerDefaults(this);
        }
        this.jutsuData.initToggleData(this);
    }

    // --- Resource / Chakra / Stamina ---

    @Override
    public float getChakra() {
        return this.chakra;
    }

    @Override
    public float getMaxChakra() {
        return this.resourceData.getMaxChakra(this);
    }

    @Override
    public boolean isKageHatEquipped() {
        return this.kageHatEquipped;
    }

    @Override
    public void setKageHatEquipped(boolean equipped) {
        this.resourceData.setKageHatEquipped(this, equipped);
    }

    @Override
    public float getBaseMaxChakra() {
        return this.maxChakra;
    }

    @Override
    public float getStamina() {
        return this.stamina;
    }

    @Override
    public float getMaxStamina() {
        return this.resourceData.getMaxStamina(this);
    }

    @Override
    public float getBaseMaxStamina() {
        return this.maxStamina;
    }

    @Override
    public void setChakra(float chakra) {
        this.resourceData.setChakra(this, chakra);
    }

    @Override
    public void setStamina(float stamina) {
        this.resourceData.setStamina(this, stamina);
    }

    @Override
    public void setMaxChakra(float amount) {
        setBaseMaxChakra(amount);
    }

    @Override
    public void setMaxStamina(float amount) {
        setBaseMaxStamina(amount);
    }

    @Override
    public void setBaseMaxChakra(float amount) {
        this.resourceData.setBaseMaxChakra(this, amount);
    }

    @Override
    public void setBaseMaxStamina(float amount) {
        this.resourceData.setBaseMaxStamina(this, amount);
    }

    @Override
    public float getChakraExp() {
        return this.chakraExp;
    }

    @Override
    public void setChakraExp(float amount) {
        this.resourceData.setChakraExp(this, amount);
    }

    @Override
    public void addChakraExp(float amount) {
        ChakraStaminaLogic.addChakraExp(this, amount);
    }

    @Override
    public float getStaminaExp() {
        return this.staminaExp;
    }

    @Override
    public void setStaminaExp(float amount) {
        this.resourceData.setStaminaExp(this, amount);
    }

    @Override
    public void addStaminaExp(float amount) {
        ChakraStaminaLogic.addStaminaExp(this, amount);
    }

    @Override
    public void useChakra(float amount, int cooldown) {
        this.resourceData.useChakra(this, amount, cooldown);
    }

    @Override
    public void useStamina(float amount, int cooldown) {
        this.resourceData.useStamina(this, amount, cooldown);
    }

    @Override
    public void addChakra(float amount) {
        ChakraStaminaLogic.addChakra(this, amount);
    }

    @Override
    public void addStamina(float amount) {
        ChakraStaminaLogic.addStamina(this, amount);
    }

    @Override
    public void lockChakraRegen(int ticks) {
        this.resourceData.lockChakraRegen(ticks);
    }

    @Override
    public int getChakraRegenCooldown() {
        return this.resourceData.getChakraRegenCooldown();
    }

    @Override
    public boolean isChakraRegenLocked() {
        return this.resourceData.isChakraRegenLocked();
    }

    @Override
    public boolean isCreativeMode() {
        return this.resourceData.isCreativeMode();
    }

    @Override
    public void setCreativeMode(boolean creative) {
        this.resourceData.setCreativeMode(creative);
    }

    // --- Clan, Rank, Combat Stats & Summoning ---

    @Override
    public Identifier getClan() {
        return this.clan;
    }

    @Override
    public void setClan(Identifier clan) {
        this.progressionData.setClan(this, clan);
    }

    @Override
    public void forceSetClan(Identifier clan) {
        this.progressionData.forceSetClan(this, clan);
    }

    @Override
    public boolean isClanLocked() {
        return this.clanLocked;
    }

    @Override
    public void setClanLocked(boolean locked) {
        this.clanLocked = locked;
    }

    @Override
    public String getRank() {
        return this.progressionData.getRank(this);
    }

    @Override
    public void setRank(String rank) {
        this.progressionData.setRank(this, rank, this.resourceData);
    }

    @Override
    public int getEnemiesDefeated() {
        return this.progressionData.getEnemiesDefeated(this);
    }

    @Override
    public void addEnemyDefeated() {
        NinjaMasteryHelper.addEnemyDefeated(this);
    }

    @Override
    public void setEnemiesDefeated(int count) {
        this.enemiesDefeated = count;
    }

    @Override
    public int getRogueNinjasDefeated() {
        return this.rogueNinjasDefeated;
    }

    @Override
    public void addRogueNinjaDefeated() {
        this.rogueNinjasDefeated++;
    }

    @Override
    public void setRogueNinjasDefeated(int count) {
        this.rogueNinjasDefeated = count;
    }

    @Override
    public int getAkatsukiNinjasDefeated() {
        return this.akatsukiNinjasDefeated;
    }

    @Override
    public void addAkatsukiNinjaDefeated() {
        this.akatsukiNinjasDefeated++;
    }

    @Override
    public void setAkatsukiNinjasDefeated(int count) {
        this.akatsukiNinjasDefeated = count;
    }

    @Override
    public int getJutsusCastCount() {
        return this.progressionData.getJutsusCastCount(this);
    }

    @Override
    public void addJutsuCast() {
        NinjaMasteryHelper.addJutsuCast(this);
    }

    @Override
    public void setJutsusCastCount(int count) {
        this.jutsusCastCount = count;
    }

    @Override
    public boolean canRankUp() {
        return NinjaMasteryHelper.canRankUp(this);
    }

    @Override
    public boolean rankUp() {
        return NinjaMasteryHelper.rankUp(this);
    }

    @Override
    public String getSummoningContract() {
        return this.progressionData.getSummoningContract(this);
    }

    @Override
    public void setSummoningContract(String contract) {
        this.progressionData.setSummoningContract(this, contract);
    }

    @Override
    public int getBossesDefeated() {
        return this.bossesDefeated;
    }

    @Override
    public void addBossDefeated() {
        this.bossesDefeated++;
    }

    @Override
    public void setBossesDefeated(int count) {
        this.progressionData.setBossesDefeated(this, count);
    }

    @Override
    public int getSRankMissionsCompleted() {
        return this.sRankMissionsCompleted;
    }

    @Override
    public void addSRankMissionCompleted() {
        this.sRankMissionsCompleted++;
    }

    @Override
    public void setSRankMissionsCompleted(int count) {
        this.progressionData.setSRankMissionsCompleted(this, count);
    }

    @Override
    public String getChakraNature() {
        return this.progressionData.getChakraNature(this);
    }

    @Override
    public void setChakraNature(String nature) {
        this.progressionData.setChakraNature(this, nature);
    }

    @Override
    public boolean isChakraNatureDiscovered() {
        return this.chakraNatureDiscovered;
    }

    @Override
    public void setChakraNatureDiscovered(boolean discovered) {
        this.chakraNatureDiscovered = discovered;
    }

    // --- Jutsu Unlocks, Mastery, Loadout, Channeling & Flags ---

    @Override
    public boolean isAbilityUnlocked(Ability ability) {
        return NinjaMasteryHelper.isAbilityUnlocked(this, ability);
    }

    public static boolean isScrollRequiredJutsu(Identifier id) {
        return NinjaMasteryHelper.isScrollRequiredJutsu(id);
    }

    public static boolean isClanRestrictedJutsu(Identifier id) {
        return NinjaMasteryHelper.isClanRestrictedJutsu(id);
    }

    @Override
    public boolean isAbilityUnlocked(Identifier abilityId) {
        return NinjaMasteryHelper.isAbilityUnlocked(this, abilityId);
    }

    @Override
    public void unlockAbility(Identifier abilityId) {
        this.jutsuData.unlockAbility(this, abilityId);
    }

    @Override
    public void lockAbility(Identifier abilityId) {
        this.jutsuData.lockAbility(this, abilityId);
    }

    @Override
    public Set<Identifier> getUnlockedAbilities() {
        return this.jutsuData.getUnlockedAbilities(this);
    }

    @Override
    public String getUnlockedJutsusString() {
        return this.jutsuData.getUnlockedJutsusString(this);
    }

    @Override
    public void setUnlockedJutsusString(String jutsus) {
        this.jutsuData.setUnlockedJutsusString(this, jutsus);
    }

    @Override
    public Map<Identifier, Integer> getJutsuMasteryMap() {
        return this.jutsuMastery;
    }

    @Override
    public int getMastery(Identifier jutsuId) {
        return NinjaMasteryHelper.getMastery(this.jutsuMastery, jutsuId);
    }

    @Override
    public void setMastery(Identifier jutsuId, int amount) {
        NinjaMasteryHelper.setMastery(this.jutsuMastery, jutsuId, amount);
    }

    @Override
    public void addMastery(Identifier jutsuId, int amount) {
        this.jutsuData.addMastery(this, jutsuId, amount);
    }

    @Override
    public void incrementJutsuMastery(Identifier jutsuId, boolean isToggle) {
        this.jutsuData.incrementJutsuMastery(this, jutsuId, isToggle);
    }

    @Override
    public Identifier getCurrentlyChanneledAbility() {
        return this.currentlyChanneled;
    }

    @Override
    public int getCurrentlyChanneledTicks() {
        return this.ticksChanneled;
    }

    @Override
    public void setCurrentlyChanneledAbility(Player player, Ability ability) {
        NinjaChannelAndEquipmentHelper.setCurrentlyChanneledAbility(this, player, ability);
    }

    @Override
    public ToggleAbilityData getToggleAbilityData() {
        return this.jutsuData.getToggleAbilityData(this);
    }

    @Override
    public void updateServerData(Player player) {
        this.jutsuData.updateServerData(this, player, this.resourceData);
    }

    public void updateClientData() {
        this.jutsuData.updateClientData(this);
    }

    @Override
    public void scheduleDelayedTickEvent(Consumer<Player> consumer, int tickDelay) {
        this.jutsuData.scheduleDelayedTickEvent(consumer, tickDelay);
    }

    @Override
    public boolean isShimonPenaltyActive() {
        return this.jutsuData.isShimonPenaltyActive();
    }

    @Override
    public void setShimonPenaltyActive(boolean active) {
        this.jutsuData.setShimonPenaltyActive(active);
    }

    @Override
    public String getActiveHandJutsu() {
        return this.jutsuData.getActiveHandJutsu(this);
    }

    @Override
    public int getActiveHandJutsuTicks() {
        return this.activeHandJutsuTicks;
    }

    @Override
    public void setActiveHandJutsu(String jutsu, int ticks) {
        this.jutsuData.setActiveHandJutsu(this, jutsu, ticks);
    }

    @Override
    public void clearActiveHandJutsu() {
        this.jutsuData.clearActiveHandJutsu(this);
    }

    @Override
    public int getActiveJutsusFlag() {
        return this.activeJutsusFlag;
    }

    @Override
    public void setActiveJutsusFlag(int flag) {
        this.activeJutsusFlag = flag;
    }

    @Override
    public boolean isJutsuActive(int flag) {
        return this.jutsuData.isJutsuActive(this, flag);
    }

    @Override
    public void setJutsuActive(int flag, boolean active) {
        this.jutsuData.setJutsuActive(this, flag, active);
    }

    @Override
    public boolean isSharinganActive() {
        return isJutsuActive(JUTSU_FLAG_SHARINGAN);
    }

    @Override
    public void setSharinganActive(boolean active) {
        setJutsuActive(JUTSU_FLAG_SHARINGAN, active);
    }

    @Override
    public boolean isByakuganActive() {
        return isJutsuActive(JUTSU_FLAG_BYAKUGAN);
    }

    @Override
    public void setByakuganActive(boolean active) {
        setJutsuActive(JUTSU_FLAG_BYAKUGAN, active);
    }

    @Override
    public boolean isEightGatesActive() {
        return isJutsuActive(JUTSU_FLAG_EIGHT_GATES);
    }

    @Override
    public void setEightGatesActive(boolean active) {
        setJutsuActive(JUTSU_FLAG_EIGHT_GATES, active);
    }

    @Override
    public boolean isWaterWalkActive() {
        return isJutsuActive(JUTSU_FLAG_WATER_WALK);
    }

    @Override
    public void setWaterWalkActive(boolean active) {
        setJutsuActive(JUTSU_FLAG_WATER_WALK, active);
    }

    @Override
    public boolean isEighthGateActive() {
        return isJutsuActive(JUTSU_FLAG_EIGHT_GATES_DEATH);
    }

    @Override
    public void setEighthGateActive(boolean active) {
        setJutsuActive(JUTSU_FLAG_EIGHT_GATES_DEATH, active);
    }

    @Override
    public boolean isSageModeActive() {
        return isJutsuActive(JUTSU_FLAG_SAGE_MODE);
    }

    @Override
    public void setSageModeActive(boolean active) {
        setJutsuActive(JUTSU_FLAG_SAGE_MODE, active);
    }

    @Override
    public HashMap<String, CooldownTickEvent> getCooldownEvents() {
        return this.jutsuData.getCooldownEvents();
    }

    @Override
    @javax.annotation.Nullable
    public Identifier getEquippedJutsu(int slot) {
        return this.jutsuData.getEquippedJutsu(this, slot);
    }

    @Override
    public void setEquippedJutsu(int slot, @javax.annotation.Nullable Identifier abilityId) {
        this.jutsuData.setEquippedJutsu(this, slot, abilityId);
    }

    @Override
    public List<Identifier> getEquippedJutsusList() {
        return this.jutsuData.getEquippedJutsusList(this);
    }

    @Override
    public String getEquippedJutsusString() {
        return this.jutsuData.getEquippedJutsusString(this);
    }

    @Override
    public void setEquippedJutsusString(String serialized) {
        this.jutsuData.setEquippedJutsusString(this, serialized);
    }

    @Override
    public int getSelectedJutsuSlot() {
        return this.jutsuData.getSelectedJutsuSlot(this);
    }

    @Override
    public void setSelectedJutsuSlot(int slot) {
        this.jutsuData.setSelectedJutsuSlot(this, slot);
    }

    @Override
    @javax.annotation.Nullable
    public Identifier getSelectedJutsuId() {
        return this.jutsuData.getSelectedJutsuId(this);
    }

    /**
     * Applies death penalty (-5% normally, -25% when killed by Eighth Gate / Hachimon: Shimon)
     * without re-adding clan/rank bonuses on top of existing stats.
     */
    public static void applyDeathPenalty(INinjaData original, INinjaData future, boolean hasEighthGateToggle) {
        NinjaMasteryHelper.applyDeathPenalty(original, future, hasEighthGateToggle);
    }

    // --- Missions ---

    @Override
    public String getActiveMissionId() {
        return this.missionData.getActiveMissionId(this);
    }

    @Override
    public void setActiveMissionId(String missionId) {
        this.missionData.setActiveMissionId(this, missionId);
    }

    @Override
    public int getMissionProgress() {
        return this.missionProgress;
    }

    @Override
    public void setMissionProgress(int progress) {
        this.missionData.setMissionProgress(this, progress);
    }

    @Override
    public int getCompletedMissionsCount() {
        return this.completedMissionsCount;
    }

    @Override
    public void setCompletedMissionsCount(int count) {
        this.missionData.setCompletedMissionsCount(this, count);
    }

    @Override
    public String getMissionStatus() {
        return this.missionData.getMissionStatus(this);
    }

    @Override
    public void setMissionStatus(String status) {
        this.missionData.setMissionStatus(this, status);
    }

    @Override
    public boolean acceptMission(NinjaMission mission) {
        return this.missionData.acceptMission(this, mission);
    }

    @Override
    public boolean incrementMissionProgress(int amount) {
        return this.missionData.incrementMissionProgress(this, amount);
    }

    @Override
    public void abandonMission() {
        this.missionData.abandonMission(this);
    }

    @Override
    public boolean claimMissionReward() {
        return this.missionData.claimMissionReward(this);
    }

    // --- Lifecycle & Serialization ---

    @Override
    public void resetData() {
        this.progressionData.reset(this);
        this.missionData.reset(this);
        this.jutsuData.reset(this);
        this.resourceData.reset(this);
    }

    @Override
    public void saveNBTData(CompoundTag nbt) {
        NinjaDataSerializer.serializeNBT(this, nbt);
    }

    @Override
    public void serialize(ValueOutput output) {
        NinjaDataSerializer.serialize(this, output);
    }

    @Override
    public void deserialize(ValueInput input) {
        NinjaDataSerializer.deserialize(this, input);
    }

    @Override
    public void loadNBTData(CompoundTag compoundTag) {
        NinjaDataSerializer.deserializeNBT(this, compoundTag);
    }

    // --- Package-private raw accessors used by NinjaDataSerializer (bypass clamping/side effects) ---

    void setRawRank(String rank) { this.rank = rank; }

    void setRawChakra(float value) { this.chakra = value; }

    void setRawStamina(float value) { this.stamina = value; }

    float getRawMaxChakra() { return this.maxChakra; }

    void setRawMaxChakra(float value) { this.maxChakra = value; }

    float getRawMaxStamina() { return this.maxStamina; }

    void setRawMaxStamina(float value) { this.maxStamina = value; }

    void setRawClan(Identifier clan) { this.clan = clan; }

    void setRawMissionProgress(int value) { this.missionProgress = value; }

    void setRawChakraRegenCooldown(int value) { this.resourceData.setRawChakraRegenCooldown(value); }

    void setRawChakraExp(float value) { this.chakraExp = value; }

    void setRawStaminaExp(float value) { this.staminaExp = value; }

    int getRawEnemiesDefeated() { return this.enemiesDefeated; }

    int getRawJutsusCastCount() { return this.jutsusCastCount; }

    void setRawCurrentlyChanneled(Identifier abilityId) { this.currentlyChanneled = abilityId; }

    void setRawTicksChanneled(int ticks) { this.ticksChanneled = ticks; }

    void setRawActiveHandJutsuTicks(int ticks) { this.activeHandJutsuTicks = ticks; }

    ToggleAbilityData getRawToggleAbilityData() { return this.toggleAbilityData; }
}
