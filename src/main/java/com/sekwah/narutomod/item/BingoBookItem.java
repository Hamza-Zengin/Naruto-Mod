package com.sekwah.narutomod.item;

import com.sekwah.narutomod.entity.mob.BingoBookProfile;
import com.sekwah.narutomod.entity.mob.RogueNinjaEntity;
import com.sekwah.narutomod.network.PacketHandler;
import com.sekwah.narutomod.network.s2c.ClientOpenBingoBookPacket;
import com.sekwah.narutomod.network.s2c.ClientOpenBingoBookPacket.NearbyTargetEntry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

/**
 * Bingo Book item. Right-clicking scans a 192-block radius for active Bingo Book wanted
 * rogue ninjas and opens the client Bingo Book dossier screen.
 */
public class BingoBookItem extends Item {

    public static final double SCAN_RADIUS = 192.0D;

    public BingoBookItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            List<NearbyTargetEntry> targets = scanNearbyBingoTargets(serverLevel, player);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN,
                    SoundSource.PLAYERS, 0.9F, 1.0F);
            PacketHandler.sendToPlayer(new ClientOpenBingoBookPacket(targets), serverPlayer);
        }
        return InteractionResult.SUCCESS;
    }

    public static List<NearbyTargetEntry> scanNearbyBingoTargets(ServerLevel serverLevel, Player player) {
        AABB scanBox = player.getBoundingBox().inflate(SCAN_RADIUS);
        List<RogueNinjaEntity> found = serverLevel.getEntitiesOfClass(
                RogueNinjaEntity.class,
                scanBox,
                rogue -> rogue.isAlive() && rogue.isBingoTarget()
        );
        found.sort(Comparator.comparingDouble(rogue -> rogue.distanceToSqr(player)));

        int limit = Math.min(ClientOpenBingoBookPacket.MAX_TARGETS, found.size());
        List<NearbyTargetEntry> entries = new ArrayList<>(limit);
        for (int i = 0; i < limit; i++) {
            RogueNinjaEntity rogue = found.get(i);
            String rawName = rogue.hasCustomName() && rogue.getCustomName() != null
                    ? rogue.getCustomName().getString()
                    : rogue.getDisplayName().getString();
            String cleanName = stripRankPrefix(rawName);
            BingoBookProfile.RankTier tier = BingoBookProfile.RankTier.fromString(rogue.getBingoRank());
            String rawBingoElement = rogue.getBingoElement();
            String element = !rawBingoElement.isBlank()
                    ? BingoBookProfile.ElementTheme
                            .fromNameOrSeed(rawBingoElement, rogue.getUUID().getLeastSignificantBits())
                            .name()
                    : BingoBookProfile.findCatalogEntry(cleanName)
                            .map(entry -> entry.elementTheme().name())
                            .orElseGet(() -> BingoBookProfile.ElementTheme
                                    .fromNameOrSeed(null, rogue.getUUID().getLeastSignificantBits())
                                    .name());
            double dx = rogue.getX() - player.getX();
            double dz = rogue.getZ() - player.getZ();
            int distanceMeters = (int) Math.round(rogue.distanceTo(player));
            entries.add(new NearbyTargetEntry(cleanName, tier.getPrefix(), element, distanceMeters, dx, dz));
        }
        return entries;
    }

    public static String stripRankPrefix(String rawName) {
        if (rawName == null) {
            return "";
        }
        String trimmed = rawName.trim();
        if (trimmed.startsWith("[S-Rank] ")) {
            return trimmed.substring("[S-Rank] ".length()).trim();
        }
        if (trimmed.startsWith("[A-Rank] ")) {
            return trimmed.substring("[A-Rank] ".length()).trim();
        }
        return trimmed;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipAdder, TooltipFlag flag) {
        tooltipAdder.accept(Component.translatable("item.narutomod.bingo_book.desc")
                .withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, display, tooltipAdder, flag);
    }
}
