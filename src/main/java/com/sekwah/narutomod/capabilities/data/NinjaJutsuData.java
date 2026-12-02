package com.sekwah.narutomod.capabilities.data;

import com.sekwah.narutomod.abilities.Ability;
import com.sekwah.narutomod.abilities.NarutoAbilities;
import com.sekwah.narutomod.capabilities.ChakraNatureLogic;
import com.sekwah.narutomod.capabilities.CooldownTickEvent;
import com.sekwah.narutomod.capabilities.MissionDataManager;
import com.sekwah.narutomod.capabilities.MissionDefinition;
import com.sekwah.narutomod.capabilities.NinjaChannelAndEquipmentHelper;
import com.sekwah.narutomod.capabilities.NinjaData;
import com.sekwah.narutomod.capabilities.NinjaMasteryHelper;
import com.sekwah.narutomod.capabilities.NinjaMission;
import com.sekwah.narutomod.capabilities.NinjaTickScheduler;
import com.sekwah.narutomod.capabilities.toggleabilitydata.ToggleAbilityData;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Manages jutsu unlocks (with parsed cache), mastery progression, equipped loadout slots,
 * active hand/toggle/channeled jutsu state, and delayed tick/cooldown scheduling for {@link NinjaData}.
 */
public class NinjaJutsuData {

    private final NinjaTickScheduler tickScheduler = new NinjaTickScheduler();

    private transient Set<Identifier> cachedUnlockedAbilities;
    private transient String cachedUnlockedJutsusSource;

    private boolean shimonPenaltyActive = false;

    public void initServerDefaults(NinjaData data) {
        data.unlockedJutsus = "";
        data.equippedJutsus = ";;;;;;;";
        data.selectedJutsuSlot = 0;
        data.activeJutsusFlag = 0;
    }

    public void initToggleData(NinjaData data) {
        data.toggleAbilityData = new ToggleAbilityData();
    }

    public void reset(NinjaData data) {
        data.unlockedJutsus = "";
        data.equippedJutsus = ";;;;;;;";
        data.selectedJutsuSlot = 0;
        data.jutsuMastery.clear();
        data.activeJutsusFlag = 0;
        if (data.toggleAbilityData != null) {
            data.toggleAbilityData.clear();
        }
    }

    public void unlockAbility(NinjaData data, Identifier abilityId) {
        data.unlockedJutsus = NinjaMasteryHelper.unlockAbility(data.unlockedJutsus, abilityId);
    }

    public void lockAbility(NinjaData data, Identifier abilityId) {
        data.unlockedJutsus = NinjaMasteryHelper.lockAbility(data, data.unlockedJutsus, abilityId);
    }

    public Set<Identifier> getUnlockedAbilities(NinjaData data) {
        String source = data.unlockedJutsus != null ? data.unlockedJutsus : "";
        if (this.cachedUnlockedAbilities == null || !source.equals(this.cachedUnlockedJutsusSource)) {
            this.cachedUnlockedAbilities = NinjaMasteryHelper.parseUnlockedAbilities(source);
            this.cachedUnlockedJutsusSource = source;
        }
        return this.cachedUnlockedAbilities;
    }

    public String getUnlockedJutsusString(NinjaData data) {
        return data.unlockedJutsus != null ? data.unlockedJutsus : "";
    }

    public void setUnlockedJutsusString(NinjaData data, String jutsus) {
        data.unlockedJutsus = jutsus != null ? jutsus : "";
    }

    public void addMastery(NinjaData data, Identifier jutsuId, int amount) {
        int before = data.getMastery(jutsuId);
        NinjaMasteryHelper.addMastery(data.jutsuMastery, jutsuId, amount);
        checkMasterJutsuMissionProgress(data, before, data.getMastery(jutsuId));
    }

    public void incrementJutsuMastery(NinjaData data, Identifier jutsuId, boolean isToggle) {
        int before = data.getMastery(jutsuId);
        boolean affinity = false;
        if (jutsuId != null) {
            try {
                Ability ability = NarutoAbilities.getAbility(jutsuId);
                if (ability != null) {
                    affinity = ChakraNatureLogic.hasNatureBonus(data, ability.getChakraElement());
                }
            } catch (Throwable ignored) {
                // NarutoAbilities or registry may not be initialized in standalone unit tests
            }
        }
        NinjaMasteryHelper.incrementJutsuMastery(data.jutsuMastery, jutsuId, isToggle, data.clan, affinity);
        checkMasterJutsuMissionProgress(data, before, data.getMastery(jutsuId));
    }

    private void checkMasterJutsuMissionProgress(NinjaData data, int beforeMastery, int afterMastery) {
        if (afterMastery <= beforeMastery) {
            return;
        }
        int tierBefore = NinjaMasteryHelper.getMasteryTier(beforeMastery);
        int tierAfter = NinjaMasteryHelper.getMasteryTier(afterMastery);
        if (tierAfter > tierBefore) {
            MissionDefinition active = MissionDataManager.get(data.getActiveMissionId());
            if (active != null
                    && active.targetType() == NinjaMission.TargetType.MASTER_JUTSU
                    && NinjaMission.MissionStatus.fromString(data.getMissionStatus()) == NinjaMission.MissionStatus.IN_PROGRESS) {
                data.incrementMissionProgress(1);
            }
        }
    }

    public ToggleAbilityData getToggleAbilityData(NinjaData data) {
        if (data.toggleAbilityData == null) {
            data.toggleAbilityData = new ToggleAbilityData();
        }
        return data.toggleAbilityData;
    }

    public void updateServerData(NinjaData data, Player player, NinjaResourceData resourceData) {
        NinjaChannelAndEquipmentHelper.updateServerData(
                data, player, this.tickScheduler, resourceData.getStaminaRegenInfo(), resourceData.getChakraRegenInfo());
    }

    public void updateClientData(NinjaData data) {
        if (data.activeHandJutsuTicks > 0) {
            data.activeHandJutsuTicks--;
        }
    }

    public void scheduleDelayedTickEvent(Consumer<Player> consumer, int tickDelay) {
        this.tickScheduler.scheduleDelayedTickEvent(consumer, tickDelay);
    }

    public HashMap<String, CooldownTickEvent> getCooldownEvents() {
        return this.tickScheduler.getCooldownEvents();
    }

    public boolean isShimonPenaltyActive() {
        return this.shimonPenaltyActive;
    }

    public void setShimonPenaltyActive(boolean active) {
        this.shimonPenaltyActive = active;
    }

    public String getActiveHandJutsu(NinjaData data) {
        return data.activeHandJutsu != null ? data.activeHandJutsu : "";
    }

    public void setActiveHandJutsu(NinjaData data, String jutsu, int ticks) {
        data.activeHandJutsu = jutsu != null ? jutsu : "";
        data.activeHandJutsuTicks = ticks;
    }

    public void clearActiveHandJutsu(NinjaData data) {
        data.activeHandJutsu = "";
        data.activeHandJutsuTicks = 0;
    }

    public boolean isJutsuActive(NinjaData data, int flag) {
        return (data.activeJutsusFlag & flag) != 0;
    }

    public void setJutsuActive(NinjaData data, int flag, boolean active) {
        data.activeJutsusFlag = NinjaChannelAndEquipmentHelper.setJutsuActiveFlag(data.activeJutsusFlag, flag, active);
    }

    @Nullable
    public Identifier getEquippedJutsu(NinjaData data, int slot) {
        return NinjaChannelAndEquipmentHelper.getEquippedJutsu(data.equippedJutsus, slot);
    }

    public void setEquippedJutsu(NinjaData data, int slot, @Nullable Identifier abilityId) {
        data.equippedJutsus = NinjaChannelAndEquipmentHelper.setEquippedJutsu(data.equippedJutsus, slot, abilityId);
    }

    public List<Identifier> getEquippedJutsusList(NinjaData data) {
        return NinjaChannelAndEquipmentHelper.getEquippedJutsusList(data.equippedJutsus);
    }

    public String getEquippedJutsusString(NinjaData data) {
        return data.equippedJutsus != null ? data.equippedJutsus : ";;;;;;;";
    }

    public void setEquippedJutsusString(NinjaData data, String serialized) {
        data.equippedJutsus = NinjaChannelAndEquipmentHelper.normalizeEquippedJutsusString(serialized);
    }

    public int getSelectedJutsuSlot(NinjaData data) {
        return NinjaChannelAndEquipmentHelper.clampSelectedJutsuSlot(data.selectedJutsuSlot);
    }

    public void setSelectedJutsuSlot(NinjaData data, int slot) {
        data.selectedJutsuSlot = NinjaChannelAndEquipmentHelper.clampSelectedJutsuSlot(slot);
    }

    @Nullable
    public Identifier getSelectedJutsuId(NinjaData data) {
        return getEquippedJutsu(data, getSelectedJutsuSlot(data));
    }
}
