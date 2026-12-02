package com.sekwah.narutomod.network.c2s;

import com.sekwah.narutomod.NarutoMod;
import com.sekwah.narutomod.abilities.Ability;
import com.sekwah.narutomod.abilities.NarutoAbilities;
import com.sekwah.narutomod.advancements.NinjaProgressTrigger;
import com.sekwah.narutomod.capabilities.NinjaCapabilityHandler;
import com.sekwah.narutomod.capabilities.NinjaData;
import com.sekwah.narutomod.network.ServerSecurityValidator;
import com.sekwah.narutomod.registries.NarutoRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import javax.annotation.Nullable;

/**
 * Tell the server that the user wants to cast a specific ability.
 */
public class ServerAbilityChannelPacket implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ServerAbilityChannelPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "server_ability_channel"));

    public static final StreamCodec<FriendlyByteBuf, ServerAbilityChannelPacket> STREAM_CODEC =
            StreamCodec.ofMember(ServerAbilityChannelPacket::encode, ServerAbilityChannelPacket::decode);

    private final Identifier abilityId;
    @Nullable
    private final ChannelStatus status;

    public enum ChannelStatus {
        START,
        STOP,
        MIN_ACTIVATE
    }

    public ServerAbilityChannelPacket(Identifier ability, @Nullable ChannelStatus status) {
        this.abilityId = ability;
        this.status = status;
    }

    public Identifier getAbilityId() {
        return abilityId;
    }

    @Nullable
    public ChannelStatus getStatus() {
        return status;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void encode(ServerAbilityChannelPacket msg, FriendlyByteBuf outBuffer) {
        outBuffer.writeIdentifier(msg.abilityId);
        outBuffer.writeInt(msg.status != null ? msg.status.ordinal() : -1);
    }

    public static ServerAbilityChannelPacket decode(FriendlyByteBuf inBuffer) {
        Identifier abilityId = inBuffer.readIdentifier();
        int statusIndex = inBuffer.readInt();
        ChannelStatus[] statuses = ChannelStatus.values();
        ChannelStatus status = (statusIndex >= 0 && statusIndex < statuses.length) ? statuses[statusIndex] : null;
        return new ServerAbilityChannelPacket(abilityId, status);
    }

    public static void handle(final ServerAbilityChannelPacket msg, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (msg.status == null) return;
            if (!(context.player() instanceof ServerPlayer player)) return;
            if (!ServerSecurityValidator.validateBasePacket(player, "ServerAbilityChannelPacket")) {
                return;
            }
            NinjaData ninjaData = player.getData(NinjaCapabilityHandler.NINJA_DATA);

            Ability ability = NarutoAbilities.getAbility(msg.abilityId);
            if (ability == null) return;

            dispatchChannelAction(player, ninjaData, ability, msg.status);
        });
    }

    static boolean dispatchChannelAction(ServerPlayer player,
                                         NinjaData ninjaData,
                                         Ability ability,
                                         @Nullable ChannelStatus status) {
        if (status == null || ability == null || ability.activationType() != Ability.ActivationType.CHANNELED) {
            return false;
        }
        if (status == ChannelStatus.START) {
            if (!ServerSecurityValidator.validateAbilityActivation(player, ninjaData, ability, true)) {
                return false;
            }
            if (!ability.canActivate(player, ninjaData)) {
                return false;
            }
            ninjaData.setCurrentlyChanneledAbility(player, ability);
            if (player != null && ability.getRegistryName() != null) {
                NarutoRegistries.NINJA_PROGRESS_TRIGGER.get().trigger(
                        player, NinjaProgressTrigger.Action.USE_JUTSU, ability.getRegistryName().getPath());
            }
            if (ability.playsHandSealSounds()) {
                ServerAbilityActivatePacket.playQuickHandSealSequence(player, ninjaData);
            }
            return true;
        } else if (status == ChannelStatus.STOP) {
            if (!ServerSecurityValidator.validateAbilityActivation(player, ninjaData, ability, false)) {
                return false;
            }
            return processStopChannel(player, ninjaData, ability);
        } else if (status == ChannelStatus.MIN_ACTIVATE) {
            if (!isCurrentlyChanneling(ninjaData, ability)) {
                return false;
            }
            if (ability instanceof Ability.Channeled channeled && channeled.canActivateBelowMinCharge()) {
                if (!ServerSecurityValidator.validateAbilityActivation(player, ninjaData, ability, true)) {
                    return false;
                }
                return executeMinActivateBelowMinCharge(player, ninjaData, ability);
            } else {
                if (!ServerSecurityValidator.validateAbilityActivation(player, ninjaData, ability, false)) {
                    return false;
                }
                player.sendSystemMessage(Component.translatable("jutsu.channel.needed", Component.translatable(ability.getTranslationKey()).withStyle(ChatFormatting.YELLOW)).withStyle(ChatFormatting.RED));
                return false;
            }
        }
        return false;
    }

    public static boolean executeMinActivateBelowMinCharge(net.minecraft.world.entity.player.Player player,
                                                          com.sekwah.narutomod.capabilities.INinjaData ninjaData,
                                                          Ability ability) {
        if (!isCurrentlyChanneling(ninjaData, ability)) {
            return false;
        }
        if (ability.handleCost(player, ninjaData, 0)) {
            ability.performServer(player, ninjaData, ninjaData.getCurrentlyChanneledTicks());
            ninjaData.setCurrentlyChanneledAbility(player, null);
            return true;
        }
        return false;
    }

    public static boolean isCurrentlyChanneling(com.sekwah.narutomod.capabilities.INinjaData ninjaData, Ability ability) {
        return ninjaData != null
                && ability != null
                && ninjaData.getCurrentlyChanneledAbility() != null
                && ninjaData.getCurrentlyChanneledAbility().equals(ability.getRegistryName());
    }

    public static boolean processStopChannel(net.minecraft.world.entity.player.Player player,
                                             com.sekwah.narutomod.capabilities.INinjaData ninjaData,
                                             Ability ability) {
        if (!isCurrentlyChanneling(ninjaData, ability)) {
            return false;
        }
        int channeledTicks = ninjaData.getCurrentlyChanneledTicks();
        int minTicks = ability instanceof Ability.Channeled channeled ? channeled.getMinChannelTicks() : 1;
        boolean rewarded = false;
        if (channeledTicks > 0) {
            ability.performServer(player, ninjaData, channeledTicks);
            if (channeledTicks >= minTicks) {
                boolean shouldReward = !(ability instanceof Ability.Channeled channeled)
                        || channeled.shouldRewardChannelStop(player, ninjaData, channeledTicks);
                if (shouldReward) {
                    ninjaData.incrementJutsuMastery(ability.getRegistryName(), false);
                    ninjaData.addJutsuCast();
                    rewarded = true;
                }
            }
        }
        ninjaData.setCurrentlyChanneledAbility(player, null);
        return rewarded;
    }
}
