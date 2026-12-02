package com.sekwah.narutomod.abilities;

import com.sekwah.narutomod.NarutoMod;
import com.sekwah.narutomod.abilities.jutsus.*;
import com.sekwah.narutomod.abilities.utility.*;
import com.sekwah.narutomod.network.c2s.ServerAbilityActivatePacket;
import com.sekwah.narutomod.network.c2s.ServerAbilityChannelPacket;
import com.sekwah.narutomod.registries.NarutoRegistries;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static com.sekwah.narutomod.NarutoMod.MOD_ID;

@EventBusSubscriber(modid = NarutoMod.MOD_ID)
public class NarutoAbilities {

    public static final DeferredRegister<Ability> ABILITY = DeferredRegister.create(NarutoRegistries.ABILITY_KEY, MOD_ID);

    private static volatile Map<Identifier, Ability> ABILITY_BY_ID = Collections.emptyMap();

    // Utility
    public static final DeferredHolder<Ability, LeapAbility> LEAP = ABILITY.register("leap", LeapAbility::new);
    public static final DeferredHolder<Ability, WaterWalkAbility> WATER_WALK = ABILITY.register("water_walk", WaterWalkAbility::new);
    public static final DeferredHolder<Ability, ChakraChargeAbility> CHAKRA_CHARGE = ABILITY.register("chakra_charge", ChakraChargeAbility::new);

    // Ninjutsu / Taijutsu
    public static final DeferredHolder<Ability, FireballJutsuAbility> FIREBALL = ABILITY.register("fireball", FireballJutsuAbility::new);
    public static final DeferredHolder<Ability, KawarimiJutsuAbility> KAWARIMI = ABILITY.register("kawarimi", KawarimiJutsuAbility::new);
    public static final DeferredHolder<Ability, RasenganAbility> RASENGAN = ABILITY.register("rasengan", RasenganAbility::new);
    public static final DeferredHolder<Ability, ChidoriAbility> CHIDORI = ABILITY.register("chidori", ChidoriAbility::new);
    public static final DeferredHolder<Ability, ShadowCloneAbility> SHADOW_CLONE = ABILITY.register("shadow_clone", ShadowCloneAbility::new);

    // Elemental
    public static final DeferredHolder<Ability, WaterBulletAbility> WATER_BULLET = ABILITY.register("water_bullet", WaterBulletAbility::new);
    public static final DeferredHolder<Ability, WindBreakerAbility> WIND_BREAKER = ABILITY.register("wind_breaker", WindBreakerAbility::new);
    public static final DeferredHolder<Ability, MudWallAbility> MUD_WALL = ABILITY.register("mud_wall", MudWallAbility::new);
    public static final DeferredHolder<Ability, EarthDragonBulletAbility> EARTH_DRAGON_BULLET = ABILITY.register("earth_dragon_bullet", EarthDragonBulletAbility::new);
    public static final DeferredHolder<Ability, VacuumSpheresAbility> VACUUM_SPHERES = ABILITY.register("vacuum_spheres", VacuumSpheresAbility::new);
    public static final DeferredHolder<Ability, StoneSpikesAbility> STONE_SPIKES = ABILITY.register("stone_spikes", StoneSpikesAbility::new);
    public static final DeferredHolder<Ability, WaterDragonAbility> WATER_DRAGON = ABILITY.register("water_dragon", WaterDragonAbility::new);
    public static final DeferredHolder<Ability, PhoenixFlowerAbility> PHOENIX_FLOWER = ABILITY.register("phoenix_flower", PhoenixFlowerAbility::new);
    public static final DeferredHolder<Ability, ChidoriStreamAbility> CHIDORI_STREAM = ABILITY.register("chidori_stream", ChidoriStreamAbility::new);
    public static final DeferredHolder<Ability, AshPileBurningAbility> ASH_PILE_BURNING = ABILITY.register("ash_pile_burning", AshPileBurningAbility::new);
    public static final DeferredHolder<Ability, WaterEncampmentWallAbility> WATER_ENCAMPMENT_WALL = ABILITY.register("water_encampment_wall", WaterEncampmentWallAbility::new);

    // Medical Ninjutsu
    public static final DeferredHolder<Ability, MysticalPalmAbility> MYSTICAL_PALM = ABILITY.register("mystical_palm", MysticalPalmAbility::new);
    public static final DeferredHolder<Ability, ChakraScalpelAbility> CHAKRA_SCALPEL = ABILITY.register("chakra_scalpel", ChakraScalpelAbility::new);

    // Dōjutsu
    public static final DeferredHolder<Ability, SharinganAbility> SHARINGAN = ABILITY.register("sharingan", SharinganAbility::new);
    public static final DeferredHolder<Ability, ByakuganAbility> BYAKUGAN = ABILITY.register("byakugan", ByakuganAbility::new);

    // Advanced & Forbidden Jutsus
    public static final DeferredHolder<Ability, AmaterasuAbility> AMATERASU = ABILITY.register("amaterasu", AmaterasuAbility::new);
    public static final DeferredHolder<Ability, SusanooRibcageAbility> SUSANOO_RIBCAGE = ABILITY.register("susanoo_ribcage", SusanooRibcageAbility::new);
    public static final DeferredHolder<Ability, EightGatesAbility> EIGHT_GATES = ABILITY.register("eight_gates", EightGatesAbility::new);
    public static final DeferredHolder<Ability, EighthGateOfDeathAbility> EIGHT_GATES_DEATH = ABILITY.register("eight_gates_death", EighthGateOfDeathAbility::new);
    public static final DeferredHolder<Ability, KirinAbility> KIRIN = ABILITY.register("kirin", KirinAbility::new);
    public static final DeferredHolder<Ability, WoodPrisonAbility> WOOD_PRISON = ABILITY.register("wood_prison", WoodPrisonAbility::new);
    public static final DeferredHolder<Ability, BoneDanceAbility> BONE_DANCE = ABILITY.register("bone_dance", BoneDanceAbility::new);
    public static final DeferredHolder<Ability, ShadowPossessionAbility> SHADOW_POSSESSION = ABILITY.register("shadow_possession", ShadowPossessionAbility::new);
    public static final DeferredHolder<Ability, RasenshurikenAbility> RASENSHURIKEN = ABILITY.register("rasenshuriken", RasenshurikenAbility::new);
    public static final DeferredHolder<Ability, TsukuyomiAbility> TSUKUYOMI = ABILITY.register("tsukuyomi", TsukuyomiAbility::new);
    public static final DeferredHolder<Ability, HakkeKushoAbility> HAKKE_KUSHO = ABILITY.register("hakke_kusho", HakkeKushoAbility::new);
    public static final DeferredHolder<Ability, AdamantineChainsAbility> ADAMANTINE_CHAINS = ABILITY.register("adamantine_chains", AdamantineChainsAbility::new);
    public static final DeferredHolder<Ability, SummoningAbility> SUMMONING = ABILITY.register("summoning", SummoningAbility::new);
    public static final DeferredHolder<Ability, HiraishinAbility> HIRAISHIN = ABILITY.register("hiraishin", HiraishinAbility::new);
    public static final DeferredHolder<Ability, SageModeAbility> SAGE_MODE = ABILITY.register("sage_mode", SageModeAbility::new);

    // v0.2.0 Clan Signature, ANBU, and Kage Jutsus
    public static final DeferredHolder<Ability, HakkeKaitenAbility> HAKKE_KAITEN = ABILITY.register("hakke_kaiten", HakkeKaitenAbility::new);
    public static final DeferredHolder<Ability, ShadowStrangleAbility> SHADOW_STRANGLE = ABILITY.register("shadow_strangle", ShadowStrangleAbility::new);
    public static final DeferredHolder<Ability, DeepForestEmergenceAbility> DEEP_FOREST_EMERGENCE = ABILITY.register("deep_forest_emergence", DeepForestEmergenceAbility::new);
    public static final DeferredHolder<Ability, ChakraTransferAbility> CHAKRA_TRANSFER = ABILITY.register("chakra_transfer", ChakraTransferAbility::new);
    public static final DeferredHolder<Ability, DigitalShrapnelAbility> DIGITAL_SHRAPNEL = ABILITY.register("digital_shrapnel", DigitalShrapnelAbility::new);
    public static final DeferredHolder<Ability, HiraishinLevelTwoAbility> HIRAISHIN_LEVEL_TWO = ABILITY.register("hiraishin_level_two", HiraishinLevelTwoAbility::new);
    public static final DeferredHolder<Ability, ByakugoSealAbility> BYAKUGO_SEAL = ABILITY.register("byakugo_seal", ByakugoSealAbility::new);
    public static final DeferredHolder<Ability, ArmoredSusanooAbility> ARMORED_SUSANOO = ABILITY.register("armored_susanoo", ArmoredSusanooAbility::new);
    public static final DeferredHolder<Ability, ShinraTenseiAbility> SHINRA_TENSEI = ABILITY.register("shinra_tensei", ShinraTenseiAbility::new);
    public static final DeferredHolder<Ability, RinneganAbility> RINNEGAN = ABILITY.register("rinnegan", RinneganAbility::new);

    public static void register(IEventBus eventBus) {
        ABILITY.register(eventBus);
    }

    public static void cacheAbilitiesById() {
        var entries = ABILITY.getEntries();
        Map<Identifier, Ability> byId = HashMap.newHashMap(entries.size());
        entries.forEach(abilityEntry -> {
            Ability ability = abilityEntry.get();
            Identifier id = abilityEntry.getId();
            ability.setRegistryName(id);
            byId.put(id, ability);
        });
        ABILITY_BY_ID = Map.copyOf(byId);
    }

    public static Ability getAbility(Identifier id) {
        if (id == null) return null;
        Map<Identifier, Ability> byId = ABILITY_BY_ID;
        if (!byId.isEmpty()) {
            return byId.get(id);
        }
        for (DeferredHolder<Ability, ? extends Ability> entry : ABILITY.getEntries()) {
            if (entry.getId().equals(id)) {
                return entry.get();
            }
        }
        return null;
    }

    public static void triggerAbility(Identifier ability) {
        if (ability != null) {
            ClientPacketDistributor.sendToServer(new ServerAbilityActivatePacket(ability));
        }
    }

    public static void handleCharging(Identifier ability, ServerAbilityChannelPacket.ChannelStatus channelStatus) {
        if (ability != null && channelStatus != null) {
            ClientPacketDistributor.sendToServer(new ServerAbilityChannelPacket(ability, channelStatus));
        }
    }

    private static java.util.Collection<Ability> getAllAvailableAbilities() {
        Map<Identifier, Ability> byId = ABILITY_BY_ID;
        if (!byId.isEmpty()) {
            return byId.values();
        }
        java.util.List<Ability> entries = new java.util.ArrayList<>();
        for (DeferredHolder<Ability, ? extends Ability> holder : ABILITY.getEntries()) {
            if (holder.isBound()) {
                Ability ability = holder.get();
                if (ability.getRegistryName() == null) {
                    ability.setRegistryName(holder.getId());
                }
                entries.add(ability);
            }
        }
        return entries;
    }

    private static int getDojutsuPriority(Identifier id) {
        if (id == null) {
            return 99;
        }
        return switch (id.getPath()) {
            case "rinnegan" -> 0;
            case "sharingan" -> 1;
            case "byakugan" -> 2;
            default -> 3;
        };
    }

    public static java.util.List<Identifier> getUnlockedDojutsusForPlayer(com.sekwah.narutomod.capabilities.INinjaData ninjaData) {
        return getUnlockedDojutsusForPlayer(getAllAvailableAbilities(), ninjaData);
    }

    public static java.util.List<Identifier> getUnlockedDojutsusForPlayer(java.util.Collection<? extends Ability> candidates,
                                                                          com.sekwah.narutomod.capabilities.INinjaData ninjaData) {
        if (candidates == null || candidates.isEmpty() || ninjaData == null) {
            return java.util.Collections.emptyList();
        }
        String playerClanPath = ninjaData.getClan() != null ? ninjaData.getClan().getPath() : null;
        java.util.List<Ability> unlocked = new java.util.ArrayList<>();
        for (Ability ability : candidates) {
            if (ability == null || !ability.isDojutsu()) {
                continue;
            }
            Identifier id = ability.getRegistryName();
            if (id == null || !ninjaData.isAbilityUnlocked(ability)) {
                continue;
            }
            unlocked.add(ability);
        }
        if (unlocked.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        unlocked.sort((a, b) -> {
            boolean aClanMatch = playerClanPath != null && playerClanPath.equalsIgnoreCase(a.getRequiredClanPath());
            boolean bClanMatch = playerClanPath != null && playerClanPath.equalsIgnoreCase(b.getRequiredClanPath());
            if (aClanMatch != bClanMatch) {
                return aClanMatch ? -1 : 1;
            }
            int prio = Integer.compare(getDojutsuPriority(a.getRegistryName()), getDojutsuPriority(b.getRegistryName()));
            if (prio != 0) {
                return prio;
            }
            return a.getRegistryName().toString().compareTo(b.getRegistryName().toString());
        });
        java.util.List<Identifier> ids = new java.util.ArrayList<>(unlocked.size());
        for (Ability ability : unlocked) {
            ids.add(ability.getRegistryName());
        }
        return java.util.Collections.unmodifiableList(ids);
    }

    @javax.annotation.Nullable
    public static Identifier resolveDojutsuForPlayer(com.sekwah.narutomod.capabilities.INinjaData ninjaData) {
        if (ninjaData == null) {
            return null;
        }
        return resolveDojutsuForPlayer(getAllAvailableAbilities(), ninjaData);
    }

    @javax.annotation.Nullable
    public static Identifier resolveDojutsuForPlayer(java.util.Collection<? extends Ability> candidates,
                                                     com.sekwah.narutomod.capabilities.INinjaData ninjaData) {
        if (candidates == null || candidates.isEmpty() || ninjaData == null) {
            return null;
        }
        java.util.List<Identifier> unlocked = getUnlockedDojutsusForPlayer(candidates, ninjaData);
        if (unlocked.isEmpty()) {
            return null;
        }
        var toggleData = ninjaData.getToggleAbilityData();
        if (toggleData != null) {
            for (Identifier id : unlocked) {
                if (toggleData.hasToggleAbility(id)) {
                    return id;
                }
            }
        }
        return unlocked.get(0);
    }

    @javax.annotation.Nullable
    public static Identifier resolveNextDojutsuForCycle(com.sekwah.narutomod.capabilities.INinjaData ninjaData) {
        if (ninjaData == null) {
            return null;
        }
        return resolveNextDojutsuForCycle(getAllAvailableAbilities(), ninjaData);
    }

    @javax.annotation.Nullable
    public static Identifier resolveNextDojutsuForCycle(java.util.Collection<? extends Ability> candidates,
                                                        com.sekwah.narutomod.capabilities.INinjaData ninjaData) {
        if (candidates == null || candidates.isEmpty() || ninjaData == null) {
            return null;
        }
        java.util.List<Identifier> unlocked = getUnlockedDojutsusForPlayer(candidates, ninjaData);
        if (unlocked.isEmpty()) {
            return null;
        }
        var toggleData = ninjaData.getToggleAbilityData();
        int activeIdx = -1;
        if (toggleData != null) {
            for (int i = 0; i < unlocked.size(); i++) {
                if (toggleData.hasToggleAbility(unlocked.get(i))) {
                    activeIdx = i;
                    break;
                }
            }
        }
        if (activeIdx == -1) {
            return unlocked.get(0);
        }
        if (activeIdx + 1 < unlocked.size()) {
            return unlocked.get(activeIdx + 1);
        }
        return unlocked.get(activeIdx);
    }

    @SubscribeEvent
    public static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(NarutoAbilities::cacheAbilitiesById);
    }
}
