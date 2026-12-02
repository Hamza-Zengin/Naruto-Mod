package com.sekwah.narutomod.commands;

import com.sekwah.narutomod.NarutoMod;
import com.sekwah.narutomod.abilities.Ability;
import com.sekwah.narutomod.abilities.NarutoAbilities;
import com.sekwah.narutomod.advancements.NinjaProgressTrigger;
import com.sekwah.narutomod.capabilities.NinjaCapabilityHandler;
import com.sekwah.narutomod.capabilities.NinjaData;
import com.sekwah.narutomod.capabilities.NinjaMission;
import com.sekwah.narutomod.capabilities.NinjaRank;
import com.sekwah.narutomod.capabilities.toggleabilitydata.ToggleAbilityData;
import com.sekwah.narutomod.clans.Clan;
import com.sekwah.narutomod.clans.NarutoClans;
import com.sekwah.narutomod.network.c2s.ServerRankUpPacket;
import com.sekwah.narutomod.registries.NarutoRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Collection;
import java.util.Locale;

/**
 * Execution handlers for {@code /naruto} subcommands, extracted from {@link NarutoCommands}.
 */
final class NarutoCommandHandlers {

    private NarutoCommandHandlers() {}

    // === CHAKRA HANDLERS ===
    static int getChakra(CommandSourceStack source, Collection<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
            NinjaRank rank = NinjaRank.fromString(data.getRank());
            float bonus = rank.getChakraBonus();
            if (bonus > 0) {
                source.sendSuccess(() -> Component.translatable("narutomod.command.chakra.get_bonus",
                        player.getScoreboardName(), (int) data.getChakra(), (int) data.getMaxChakra(),
                        (int) data.getBaseMaxChakra(), (int) bonus).withStyle(ChatFormatting.AQUA), false);
            } else {
                source.sendSuccess(() -> Component.translatable("narutomod.command.chakra.get",
                        player.getScoreboardName(), (int) data.getChakra(), (int) data.getMaxChakra())
                        .withStyle(ChatFormatting.AQUA), false);
            }
        }
        return players.size();
    }

    static int setChakra(CommandSourceStack source, Collection<ServerPlayer> players, float amount) {
        for (ServerPlayer player : players) {
            var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
            data.setChakra(amount);
            source.sendSuccess(() -> Component.translatable("narutomod.command.chakra.set",
                    player.getScoreboardName(), (int) data.getChakra(), (int) data.getMaxChakra())
                    .withStyle(ChatFormatting.GREEN), true);
        }
        return players.size();
    }

    static int addChakra(CommandSourceStack source, Collection<ServerPlayer> players, float amount) {
        for (ServerPlayer player : players) {
            var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
            data.addChakra(amount);
            source.sendSuccess(() -> Component.translatable("narutomod.command.chakra.add",
                    player.getScoreboardName(), (int) amount, (int) data.getChakra(), (int) data.getMaxChakra())
                    .withStyle(ChatFormatting.GREEN), true);
        }
        return players.size();
    }

    static int setMaxChakra(CommandSourceStack source, Collection<ServerPlayer> players, float amount) {
        for (ServerPlayer player : players) {
            var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
            data.setBaseMaxChakra(amount);
            source.sendSuccess(() -> Component.translatable("narutomod.command.chakra.max",
                    player.getScoreboardName(), (int) amount, (int) data.getMaxChakra())
                    .withStyle(ChatFormatting.GREEN), true);
        }
        return players.size();
    }

    // === STAMINA HANDLERS ===
    static int getStamina(CommandSourceStack source, Collection<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
            NinjaRank rank = NinjaRank.fromString(data.getRank());
            float bonus = rank.getStaminaBonus();
            if (bonus > 0) {
                source.sendSuccess(() -> Component.translatable("narutomod.command.stamina.get_bonus",
                        player.getScoreboardName(), (int) data.getStamina(), (int) data.getMaxStamina(),
                        (int) data.getBaseMaxStamina(), (int) bonus).withStyle(ChatFormatting.YELLOW), false);
            } else {
                source.sendSuccess(() -> Component.translatable("narutomod.command.stamina.get",
                        player.getScoreboardName(), (int) data.getStamina(), (int) data.getMaxStamina())
                        .withStyle(ChatFormatting.YELLOW), false);
            }
        }
        return players.size();
    }

    static int setStamina(CommandSourceStack source, Collection<ServerPlayer> players, float amount) {
        for (ServerPlayer player : players) {
            var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
            data.setStamina(amount);
            source.sendSuccess(() -> Component.translatable("narutomod.command.stamina.set",
                    player.getScoreboardName(), (int) data.getStamina(), (int) data.getMaxStamina())
                    .withStyle(ChatFormatting.GREEN), true);
        }
        return players.size();
    }

    static int addStamina(CommandSourceStack source, Collection<ServerPlayer> players, float amount) {
        for (ServerPlayer player : players) {
            var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
            data.addStamina(amount);
            source.sendSuccess(() -> Component.translatable("narutomod.command.stamina.add",
                    player.getScoreboardName(), (int) amount, (int) data.getStamina(), (int) data.getMaxStamina())
                    .withStyle(ChatFormatting.GREEN), true);
        }
        return players.size();
    }

    static int setMaxStamina(CommandSourceStack source, Collection<ServerPlayer> players, float amount) {
        for (ServerPlayer player : players) {
            var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
            data.setBaseMaxStamina(amount);
            source.sendSuccess(() -> Component.translatable("narutomod.command.stamina.max",
                    player.getScoreboardName(), (int) amount, (int) data.getMaxStamina())
                    .withStyle(ChatFormatting.GREEN), true);
        }
        return players.size();
    }

    // === CLAN HANDLERS ===
    static int getClan(CommandSourceStack source, Collection<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
            String clan = data.getClan() != null ? data.getClan().getPath() : "shinobi";
            Component lockStatus = Component.translatable(data.isClanLocked()
                    ? "narutomod.command.clan.status.locked"
                    : "narutomod.command.clan.status.changeable")
                    .withStyle(data.isClanLocked() ? ChatFormatting.RED : ChatFormatting.GREEN);
            source.sendSuccess(() -> Component.translatable("narutomod.command.clan.get",
                    player.getScoreboardName(), clan, lockStatus).withStyle(ChatFormatting.GOLD), false);
        }
        return players.size();
    }

    public static Identifier tryParseModId(String raw) {
        if (raw == null || raw.isBlank() || raw.contains("..")) {
            return null;
        }
        return Identifier.tryBuild(NarutoMod.MOD_ID, raw);
    }

    public static boolean isValidClan(Identifier clanLoc) {
        return clanLoc != null && NarutoClans.getClan(clanLoc) != null;
    }

    public static boolean isValidJutsu(Identifier jutsuLoc) {
        return jutsuLoc != null && NarutoAbilities.getAbility(jutsuLoc) != null;
    }

    static int setClan(CommandSourceStack source, Collection<ServerPlayer> players, String clanName) {
        Identifier clanLoc = tryParseModId(clanName);
        if (clanLoc == null) {
            source.sendFailure(Component.translatable("narutomod.command.invalid_identifier", String.valueOf(clanName))
                    .withStyle(ChatFormatting.RED));
            return 0;
        }
        if (!isValidClan(clanLoc)) {
            source.sendFailure(Component.translatable("narutomod.command.clan.invalid", clanName)
                    .withStyle(ChatFormatting.RED));
            return 0;
        }
        for (ServerPlayer player : players) {
            var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
            data.forceSetClan(clanLoc);
            NarutoRegistries.NINJA_PROGRESS_TRIGGER.get()
                    .trigger(player, NinjaProgressTrigger.Action.SELECT_CLAN, clanLoc.getPath());
            source.sendSuccess(() -> Component.translatable("narutomod.command.clan.set",
                    player.getScoreboardName(), clanName).withStyle(ChatFormatting.GREEN), true);
        }
        return players.size();
    }

    static int unlockClanSelection(CommandSourceStack source, Collection<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
            data.setClanLocked(false);
            source.sendSuccess(() -> Component.translatable("narutomod.command.clan.unlock",
                    player.getScoreboardName()).withStyle(ChatFormatting.GREEN), true);
        }
        return players.size();
    }

    static int listClans(CommandSourceStack source) {
        source.sendSuccess(() -> Component.translatable("narutomod.command.clan.list.header")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);
        for (DeferredHolder<Clan, ? extends Clan> entry : NarutoClans.CLANS.getEntries()) {
            source.sendSuccess(() -> Component.literal(" - " + entry.getId().getPath()).withStyle(ChatFormatting.YELLOW), false);
        }
        return 1;
    }

    // === RANK HANDLERS ===
    static int getRank(CommandSourceStack source, Collection<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
            NinjaRank rank = NinjaRank.fromString(data.getRank());
            source.sendSuccess(() -> Component.translatable("narutomod.command.rank.get",
                    player.getScoreboardName(), Component.translatable(rank.getTranslationKey()), rank.getEnglishName())
                    .withStyle(ChatFormatting.LIGHT_PURPLE), false);
        }
        return players.size();
    }

    static int setRank(CommandSourceStack source, Collection<ServerPlayer> players, String rankName) {
        NinjaRank parsed = NinjaRank.parseExact(rankName);
        if (parsed == null) {
            source.sendFailure(Component.translatable("narutomod.command.rank.invalid", rankName));
            return 0;
        }

        for (ServerPlayer player : players) {
            var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
            data.setRank(parsed.name());
            data.setJutsusCastCount(0);
            data.setEnemiesDefeated(0);
            data.setChakra(data.getMaxChakra());
            data.setStamina(data.getMaxStamina());
            if (ServerRankUpPacket.shouldGrantWanderingClanAdvancement(parsed, data.getClan())) {
                NarutoRegistries.NINJA_PROGRESS_TRIGGER.get()
                        .trigger(player, NinjaProgressTrigger.Action.SELECT_CLAN, "shinobi");
            }
            NarutoRegistries.NINJA_PROGRESS_TRIGGER.get()
                    .trigger(player, NinjaProgressTrigger.Action.RANK_UP, parsed.name());
            source.sendSuccess(() -> Component.translatable("narutomod.command.rank.set",
                    player.getScoreboardName(), Component.translatable(parsed.getTranslationKey()))
                    .withStyle(ChatFormatting.GREEN), true);
        }
        return players.size();
    }

    static int listRanks(CommandSourceStack source) {
        source.sendSuccess(() -> Component.translatable("narutomod.command.rank.list.header")
                .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD), false);
        for (NinjaRank rank : NinjaRank.values()) {
            Component bonusTag = Component.translatable("narutomod.command.rank.list.bonus",
                    (int) rank.getChakraBonus(), (int) rank.getStaminaBonus()).withStyle(ChatFormatting.GRAY);
            source.sendSuccess(() -> Component.translatable("narutomod.command.rank.list.entry",
                    rank.name().toLowerCase(Locale.ROOT), Component.translatable(rank.getTranslationKey()), bonusTag)
                    .withStyle(ChatFormatting.AQUA), false);
        }
        return 1;
    }

    // === JUTSU HANDLERS ===
    static int castJutsu(CommandSourceStack source, Collection<ServerPlayer> players, String jutsuId) {
        Identifier loc = tryParseModId(jutsuId);
        if (loc == null) {
            source.sendFailure(Component.translatable("narutomod.command.invalid_identifier", String.valueOf(jutsuId))
                    .withStyle(ChatFormatting.RED));
            return 0;
        }
        Ability ability = NarutoAbilities.getAbility(loc);
        if (ability == null) {
            source.sendFailure(Component.translatable("narutomod.command.jutsu.unknown", jutsuId));
            return 0;
        }

        for (ServerPlayer player : players) {
            var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
            if (ability.activationType() == Ability.ActivationType.TOGGLE) {
                ToggleAbilityData tracker = data.getToggleAbilityData();
                if (tracker.hasToggleAbility(ability.getRegistryName())) {
                    tracker.removeAbilityEnded(player, data, ability);
                    source.sendSuccess(() -> Component.translatable("narutomod.command.jutsu.cast.deactivated",
                            player.getScoreboardName(), jutsuId).withStyle(ChatFormatting.YELLOW), true);
                } else {
                    tracker.addAbilityStarted(player, data, ability);
                    data.addJutsuCast();
                    source.sendSuccess(() -> Component.translatable("narutomod.command.jutsu.cast.activated",
                            player.getScoreboardName(), jutsuId).withStyle(ChatFormatting.GREEN), true);
                }
            } else {
                ability.perform(player, data, 0);
                data.addJutsuCast();
                source.sendSuccess(() -> Component.translatable("narutomod.command.jutsu.cast.performed",
                        player.getScoreboardName(), jutsuId).withStyle(ChatFormatting.GREEN), true);
            }
        }
        return players.size();
    }

    static int listJutsus(CommandSourceStack source) {
        source.sendSuccess(() -> Component.translatable("narutomod.command.jutsu.list.header")
                .withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD), false);
        for (DeferredHolder<Ability, ? extends Ability> entry : NarutoAbilities.ABILITY.getEntries()) {
            Ability a = entry.get();
            String path = entry.getId().getPath();
            boolean isScroll = NinjaData.isScrollRequiredJutsu(entry.getId());
            Component requiredTag = Component.translatable("narutomod.command.jutsu.list.required",
                    Component.translatable(a.getRequiredRank().getTranslationKey())).withStyle(ChatFormatting.GRAY);
            if (isScroll) {
                Component scrollTag = Component.translatable("narutomod.command.jutsu.list.scroll_tag")
                        .withStyle(ChatFormatting.YELLOW);
                source.sendSuccess(() -> Component.translatable("narutomod.command.jutsu.list.entry_scroll",
                        path, scrollTag, requiredTag).withStyle(ChatFormatting.WHITE), false);
            } else {
                source.sendSuccess(() -> Component.translatable("narutomod.command.jutsu.list.entry",
                        path, requiredTag).withStyle(ChatFormatting.WHITE), false);
            }
        }
        return 1;
    }

    static int unlockJutsu(CommandSourceStack source, Collection<ServerPlayer> players, String jutsuId) {
        if (jutsuId != null && jutsuId.equalsIgnoreCase("all")) {
            for (ServerPlayer player : players) {
                var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
                for (DeferredHolder<Ability, ? extends Ability> entry : NarutoAbilities.ABILITY.getEntries()) {
                    data.unlockAbility(entry.getId());
                }
                source.sendSuccess(() -> Component.translatable("narutomod.command.jutsu.unlock.all",
                        player.getScoreboardName()).withStyle(ChatFormatting.GREEN), true);
            }
            return players.size();
        }

        Identifier loc = tryParseModId(jutsuId);
        if (loc == null) {
            source.sendFailure(Component.translatable("narutomod.command.invalid_identifier", String.valueOf(jutsuId))
                    .withStyle(ChatFormatting.RED));
            return 0;
        }
        Ability ability = NarutoAbilities.getAbility(loc);
        if (ability == null) {
            source.sendFailure(Component.translatable("narutomod.command.jutsu.unknown", jutsuId));
            return 0;
        }

        for (ServerPlayer player : players) {
            var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
            data.unlockAbility(loc);
            source.sendSuccess(() -> Component.translatable("narutomod.command.jutsu.unlock.single",
                    player.getScoreboardName(), jutsuId).withStyle(ChatFormatting.GREEN), true);
        }
        return players.size();
    }

    static int lockJutsu(CommandSourceStack source, Collection<ServerPlayer> players, String jutsuId) {
        if (jutsuId != null && jutsuId.equalsIgnoreCase("all")) {
            for (ServerPlayer player : players) {
                var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
                data.setUnlockedJutsusString("");
                source.sendSuccess(() -> Component.translatable("narutomod.command.jutsu.lock.all",
                        player.getScoreboardName()).withStyle(ChatFormatting.YELLOW), true);
            }
            return players.size();
        }

        Identifier loc = tryParseModId(jutsuId);
        if (loc == null) {
            source.sendFailure(Component.translatable("narutomod.command.invalid_identifier", String.valueOf(jutsuId))
                    .withStyle(ChatFormatting.RED));
            return 0;
        }
        if (!isValidJutsu(loc)) {
            source.sendFailure(Component.translatable("narutomod.command.jutsu.unknown", jutsuId));
            return 0;
        }
        for (ServerPlayer player : players) {
            var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
            data.lockAbility(loc);
            source.sendSuccess(() -> Component.translatable("narutomod.command.jutsu.lock.single",
                    player.getScoreboardName(), jutsuId).withStyle(ChatFormatting.YELLOW), true);
        }
        return players.size();
    }

    // === FULL STATS & RESET ===
    static int getFullStats(CommandSourceStack source, Collection<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
            NinjaRank rank = NinjaRank.fromString(data.getRank());
            String clan = data.getClan() != null ? data.getClan().getPath() : "shinobi";
            Component clanLock = Component.translatable(data.isClanLocked()
                    ? "narutomod.command.clan.status.locked"
                    : "narutomod.command.stats.clan_unselected")
                    .withStyle(data.isClanLocked() ? ChatFormatting.RED : ChatFormatting.GREEN);

            float baseChakra = data.getBaseMaxChakra();
            float cExpNeeded = baseChakra < 150.0f
                    ? 30.0f + (baseChakra - 100.0f) * 0.50f
                    : 55.0f + (baseChakra - 150.0f) * 1.10f;
            float sExpNeeded = 50.0f + (data.getBaseMaxStamina() - 100.0f) * 1.10f;

            source.sendSuccess(() -> Component.translatable("narutomod.command.stats.header",
                    player.getScoreboardName()).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);

            Component rankValue = Component.translatable("narutomod.command.stats.rank_value",
                    Component.translatable(rank.getTranslationKey()), rank.getEnglishName()).withStyle(ChatFormatting.WHITE);
            source.sendSuccess(() -> Component.translatable("narutomod.command.stats.rank", rankValue)
                    .withStyle(ChatFormatting.AQUA), false);

            Component clanValue = Component.literal(clan + " ").withStyle(ChatFormatting.WHITE).append(clanLock);
            source.sendSuccess(() -> Component.translatable("narutomod.command.stats.clan", clanValue)
                    .withStyle(ChatFormatting.YELLOW), false);

            Component chakraVal = Component.literal((int) data.getChakra() + " / " + (int) data.getMaxChakra())
                    .withStyle(ChatFormatting.WHITE);
            Component chakraBonus = Component.translatable("narutomod.command.stats.bonus_detail",
                    (int) data.getBaseMaxChakra(), (int) rank.getChakraBonus()).withStyle(ChatFormatting.GRAY);
            source.sendSuccess(() -> Component.translatable("narutomod.command.stats.chakra", chakraVal, chakraBonus)
                    .withStyle(ChatFormatting.BLUE), false);

            Component staminaVal = Component.literal((int) data.getStamina() + " / " + (int) data.getMaxStamina())
                    .withStyle(ChatFormatting.WHITE);
            Component staminaBonus = Component.translatable("narutomod.command.stats.bonus_detail",
                    (int) data.getBaseMaxStamina(), (int) rank.getStaminaBonus()).withStyle(ChatFormatting.GRAY);
            source.sendSuccess(() -> Component.translatable("narutomod.command.stats.stamina", staminaVal, staminaBonus)
                    .withStyle(ChatFormatting.GREEN), false);

            Component chakraExpVal = Component.translatable("narutomod.command.stats.exp_value",
                    String.format(Locale.ROOT, "%.1f", data.getChakraExp()),
                    String.format(Locale.ROOT, "%.1f", cExpNeeded)).withStyle(ChatFormatting.WHITE);
            source.sendSuccess(() -> Component.translatable("narutomod.command.stats.chakra_exp", chakraExpVal)
                    .withStyle(ChatFormatting.LIGHT_PURPLE), false);

            Component staminaExpVal = Component.translatable("narutomod.command.stats.exp_value",
                    String.format(Locale.ROOT, "%.1f", data.getStaminaExp()),
                    String.format(Locale.ROOT, "%.1f", sExpNeeded)).withStyle(ChatFormatting.WHITE);
            source.sendSuccess(() -> Component.translatable("narutomod.command.stats.stamina_exp", staminaExpVal)
                    .withStyle(ChatFormatting.DARK_GREEN), false);

            Component castsVal = Component.translatable("narutomod.command.stats.jutsus_cast.value",
                    data.getJutsusCastCount()).withStyle(ChatFormatting.WHITE);
            source.sendSuccess(() -> Component.translatable("narutomod.command.stats.jutsus_cast", castsVal)
                    .withStyle(ChatFormatting.GRAY), false);

            Component defeatedVal = Component.literal(String.valueOf(data.getEnemiesDefeated()))
                    .withStyle(ChatFormatting.WHITE);
            source.sendSuccess(() -> Component.translatable("narutomod.command.stats.enemies_defeated", defeatedVal)
                    .withStyle(ChatFormatting.RED), false);

            Component scrollsVal = Component.translatable("narutomod.command.stats.scrolls_learned.value",
                    data.getUnlockedAbilities().size()).withStyle(ChatFormatting.WHITE);
            source.sendSuccess(() -> Component.translatable("narutomod.command.stats.scrolls_learned", scrollsVal)
                    .withStyle(ChatFormatting.DARK_AQUA), false);
        }
        return players.size();
    }

    static int resetData(CommandSourceStack source, Collection<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
            data.resetData();
            source.sendSuccess(() -> Component.translatable("narutomod.command.reset",
                    player.getScoreboardName()).withStyle(ChatFormatting.GOLD), true);
        }
        return players.size();
    }

    // === MASTERY HANDLERS ===
    static int setJutsuMastery(CommandSourceStack source, Collection<ServerPlayer> players, Identifier jutsuId, int amount) {
        if (NarutoAbilities.ABILITY.getEntries().stream().noneMatch(e -> e.getId().equals(jutsuId))) {
            source.sendFailure(Component.translatable("narutomod.command.mastery.invalid_jutsu", jutsuId.toString())
                    .withStyle(ChatFormatting.RED));
            return 0;
        }
        for (ServerPlayer player : players) {
            var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
            data.setMastery(jutsuId, amount);
            source.sendSuccess(() -> Component.translatable("narutomod.command.mastery.set",
                    player.getScoreboardName(), jutsuId.toString(), amount).withStyle(ChatFormatting.GREEN), true);
        }
        return players.size();
    }

    static int addJutsuMastery(CommandSourceStack source, Collection<ServerPlayer> players, Identifier jutsuId, int amount) {
        if (NarutoAbilities.ABILITY.getEntries().stream().noneMatch(e -> e.getId().equals(jutsuId))) {
            source.sendFailure(Component.translatable("narutomod.command.mastery.invalid_jutsu", jutsuId.toString())
                    .withStyle(ChatFormatting.RED));
            return 0;
        }
        for (ServerPlayer player : players) {
            var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
            data.addMastery(jutsuId, amount);
            int updated = data.getMastery(jutsuId);
            source.sendSuccess(() -> Component.translatable("narutomod.command.mastery.add",
                    player.getScoreboardName(), jutsuId.toString(), updated).withStyle(ChatFormatting.GREEN), true);
        }
        return players.size();
    }

    static int getJutsuMastery(CommandSourceStack source, Collection<ServerPlayer> players, Identifier jutsuId) {
        if (NarutoAbilities.ABILITY.getEntries().stream().noneMatch(e -> e.getId().equals(jutsuId))) {
            source.sendFailure(Component.translatable("narutomod.command.mastery.invalid_jutsu", jutsuId.toString())
                    .withStyle(ChatFormatting.RED));
            return 0;
        }
        for (ServerPlayer player : players) {
            var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
            int current = data.getMastery(jutsuId);
            source.sendSuccess(() -> Component.translatable("narutomod.command.mastery.get",
                    player.getScoreboardName(), jutsuId.toString(), current).withStyle(ChatFormatting.AQUA), false);
        }
        return players.size();
    }

    // === MISSION HANDLERS ===
    static int assignMission(CommandSourceStack source, ServerPlayer player, String missionId) {
        var mission = com.sekwah.narutomod.capabilities.MissionDataManager.get(missionId);
        if (mission == null) {
            source.sendFailure(Component.translatable("narutomod.command.mission.invalid", missionId)
                    .withStyle(ChatFormatting.RED));
            return 0;
        }
        var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
        com.sekwah.narutomod.capabilities.MissionLogic.acceptMission(data, mission);
        source.sendSuccess(() -> Component.translatable("narutomod.command.mission.assign",
                player.getScoreboardName(), mission.id()).withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    static int completeMission(CommandSourceStack source, ServerPlayer player) {
        var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
        var active = com.sekwah.narutomod.capabilities.MissionDataManager.get(data.getActiveMissionId());
        if (active == null) {
            source.sendFailure(Component.translatable("narutomod.command.mission.none_active",
                    player.getScoreboardName()).withStyle(ChatFormatting.RED));
            return 0;
        }
        data.setMissionProgress(active.targetCount());
        source.sendSuccess(() -> Component.translatable("narutomod.command.mission.complete",
                player.getScoreboardName(), active.id()).withStyle(ChatFormatting.GOLD), true);
        return 1;
    }

    static int resetMission(CommandSourceStack source, ServerPlayer player) {
        var data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
        data.abandonMission();
        source.sendSuccess(() -> Component.translatable("narutomod.command.mission.reset",
                player.getScoreboardName()).withStyle(ChatFormatting.YELLOW), true);
        return 1;
    }
}
