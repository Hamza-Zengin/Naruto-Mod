package com.sekwah.narutomod.network.s2c;

import com.sekwah.narutomod.NarutoMod;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

/**
 * S2C packet opening the Bingo Book UI with a bounded snapshot of nearby active wanted targets
 * (distance and relative horizontal offset only, capped within scan radius).
 */
public record ClientOpenBingoBookPacket(List<NearbyTargetEntry> targets) implements CustomPacketPayload {

    public static final int MAX_TARGETS = 32;
    public static final int MAX_NAME_LENGTH = 64;
    public static final int MAX_RANK_LENGTH = 16;
    public static final int MAX_ELEMENT_LENGTH = 32;
    public static final int MAX_DISTANCE_METERS = 512;

    public static final CustomPacketPayload.Type<ClientOpenBingoBookPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "client_open_bingo_book"));

    public static final StreamCodec<FriendlyByteBuf, ClientOpenBingoBookPacket> STREAM_CODEC =
            StreamCodec.ofMember(ClientOpenBingoBookPacket::encode, ClientOpenBingoBookPacket::decode);

    public record NearbyTargetEntry(
            String name,
            String rank,
            String element,
            int distanceMeters,
            double dx,
            double dz
    ) {
        public NearbyTargetEntry {
            name = clampString(name, MAX_NAME_LENGTH, "");
            rank = clampString(rank, MAX_RANK_LENGTH, "A-Rank");
            element = clampString(element, MAX_ELEMENT_LENGTH, "FIRE");
            distanceMeters = Math.max(0, Math.min(MAX_DISTANCE_METERS, distanceMeters));
            dx = clampFiniteOffset(dx);
            dz = clampFiniteOffset(dz);
        }

        private static String clampString(String value, int maxLen, String fallback) {
            if (value == null) {
                return fallback;
            }
            return value.length() > maxLen ? value.substring(0, maxLen) : value;
        }

        private static double clampFiniteOffset(double value) {
            if (!Double.isFinite(value)) {
                return 0.0D;
            }
            return Math.max(-MAX_DISTANCE_METERS, Math.min(MAX_DISTANCE_METERS, value));
        }
    }

    public ClientOpenBingoBookPacket {
        if (targets == null) {
            targets = List.of();
        } else if (targets.size() > MAX_TARGETS) {
            targets = List.copyOf(targets.subList(0, MAX_TARGETS));
        } else {
            targets = List.copyOf(targets);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void encode(ClientOpenBingoBookPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.targets.size());
        for (NearbyTargetEntry entry : msg.targets) {
            buf.writeUtf(entry.name(), MAX_NAME_LENGTH);
            buf.writeUtf(entry.rank(), MAX_RANK_LENGTH);
            buf.writeUtf(entry.element(), MAX_ELEMENT_LENGTH);
            buf.writeVarInt(entry.distanceMeters());
            buf.writeDouble(entry.dx());
            buf.writeDouble(entry.dz());
        }
    }

    public static ClientOpenBingoBookPacket decode(FriendlyByteBuf buf) {
        int count = buf.readVarInt();
        if (count < 0 || count > MAX_TARGETS) {
            throw new DecoderException("Invalid Bingo Book target count: " + count);
        }
        List<NearbyTargetEntry> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            String name = buf.readUtf(MAX_NAME_LENGTH);
            String rank = buf.readUtf(MAX_RANK_LENGTH);
            String element = buf.readUtf(MAX_ELEMENT_LENGTH);
            int distanceMeters = buf.readVarInt();
            if (distanceMeters < 0 || distanceMeters > MAX_DISTANCE_METERS) {
                throw new DecoderException("Invalid Bingo Book distanceMeters: " + distanceMeters);
            }
            double dx = buf.readDouble();
            double dz = buf.readDouble();
            if (!Double.isFinite(dx) || !Double.isFinite(dz)
                    || Math.abs(dx) > MAX_DISTANCE_METERS || Math.abs(dz) > MAX_DISTANCE_METERS) {
                throw new DecoderException("Invalid Bingo Book target offset: (" + dx + ", " + dz + ")");
            }
            list.add(new NearbyTargetEntry(name, rank, element, distanceMeters, dx, dz));
        }
        return new ClientOpenBingoBookPacket(list);
    }
}
