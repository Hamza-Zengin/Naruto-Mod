package com.sekwah.narutomod.capabilities.data;

import com.sekwah.narutomod.NarutoMod;
import com.sekwah.narutomod.capabilities.NinjaData;
import com.sekwah.narutomod.capabilities.NinjaMasteryHelper;
import net.minecraft.resources.Identifier;

/**
 * Manages shinobi identity (clan, rank), combat/milestone counters, and summoning contract
 * for {@link NinjaData}.
 */
public class NinjaProgressionData {

    public void initServerDefaults(NinjaData data) {
        data.clan = Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "shinobi");
        data.clanLocked = false;
        data.rank = "ACADEMY_STUDENT";
        data.chakraNature = "";
        data.chakraNatureDiscovered = false;
    }

    public void reset(NinjaData data) {
        data.rank = "ACADEMY_STUDENT";
        data.clan = Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "shinobi");
        data.clanLocked = false;
        data.enemiesDefeated = 0;
        data.rogueNinjasDefeated = 0;
        data.akatsukiNinjasDefeated = 0;
        data.jutsusCastCount = 0;
        data.chakraNature = "";
        data.chakraNatureDiscovered = false;
    }

    public void setClan(NinjaData data, Identifier clan) {
        // Clan cannot be changed once locked by player
        if (data.clanLocked) {
            return;
        }
        data.clan = clan;
    }

    public void forceSetClan(NinjaData data, Identifier clan) {
        data.clan = clan;
        data.clanLocked = true;
    }

    public String getRank(NinjaData data) {
        return data.rank != null ? data.rank : "ACADEMY_STUDENT";
    }

    public void setRank(NinjaData data, String rank, NinjaResourceData resourceData) {
        data.rank = rank;
        // Clamp current stats if rank change adjusted max caps
        resourceData.clampToMax(data);
    }

    public int getEnemiesDefeated(NinjaData data) {
        return NinjaMasteryHelper.getEnemiesDefeated(getRank(data), data.enemiesDefeated);
    }

    public int getJutsusCastCount(NinjaData data) {
        return NinjaMasteryHelper.getJutsusCastCount(getRank(data), data.jutsusCastCount);
    }

    public String getSummoningContract(NinjaData data) {
        return (data.summoningContract == null || data.summoningContract.isBlank())
                ? "ninken"
                : data.summoningContract;
    }

    public void setSummoningContract(NinjaData data, String contract) {
        data.summoningContract = (contract == null || contract.isBlank()) ? "ninken" : contract;
    }

    public void setBossesDefeated(NinjaData data, int count) {
        data.bossesDefeated = Math.max(0, count);
    }

    public void setSRankMissionsCompleted(NinjaData data, int count) {
        data.sRankMissionsCompleted = Math.max(0, count);
    }

    public String getChakraNature(NinjaData data) {
        return data.chakraNature != null ? data.chakraNature : "";
    }

    public void setChakraNature(NinjaData data, String nature) {
        data.chakraNature = nature != null ? nature : "";
    }
}
