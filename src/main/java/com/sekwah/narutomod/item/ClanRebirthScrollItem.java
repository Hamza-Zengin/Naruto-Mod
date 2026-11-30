package com.sekwah.narutomod.item;

import com.sekwah.narutomod.NarutoMod;
import com.sekwah.narutomod.capabilities.INinjaData;
import com.sekwah.narutomod.capabilities.NinjaCapabilityHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * Clan Rebirth Scroll (Ketsueki Tensei no Makimono).
 * Unlocks the player's locked clan and resets their clan back to default shinobi,
 * allowing them to choose a new clan.
 */
public class ClanRebirthScrollItem extends Item {

    private static final Identifier DEFAULT_CLAN = Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "shinobi");

    public ClanRebirthScrollItem(Properties properties) {
        super(properties);
    }

    public static void resetClan(INinjaData ninjaData) {
        if (ninjaData == null) {
            return;
        }
        ninjaData.setClanLocked(false);
        ninjaData.setClan(DEFAULT_CLAN);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            INinjaData ninjaData = player.getData(NinjaCapabilityHandler.NINJA_DATA);
            resetClan(ninjaData);
            ninjaData.updateServerData(player);

            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }

            serverLevel.playSound(null, player.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE,
                    SoundSource.PLAYERS, 1.0F, 1.1F);
            player.sendOverlayMessage(Component.translatable("item.narutomod.clan_rebirth_scroll.used")
                    .withStyle(ChatFormatting.GOLD));
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipAdder, TooltipFlag flag) {
        tooltipAdder.accept(Component.translatable("item.narutomod.clan_rebirth_scroll.desc")
                .withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, display, tooltipAdder, flag);
    }
}
