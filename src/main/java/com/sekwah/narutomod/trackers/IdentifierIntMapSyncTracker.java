package com.sekwah.narutomod.trackers;

import com.sekwah.sekclib.capabilitysync.tracker.SyncTrackerClone;
import com.sekwah.sekclib.capabilitysync.tracker.SyncTrackerSerializer;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Sync tracker serializer and cloner for Map<Identifier, Integer>,
 * used by SekCLib to synchronize jutsu mastery data to the client.
 */
public class IdentifierIntMapSyncTracker implements SyncTrackerSerializer<Map<Identifier, Integer>>, SyncTrackerClone<Map<Identifier, Integer>> {

    public static final int MAX_ENTRIES = 2048;

    @Override
    public void encode(Map<Identifier, Integer> objectToSend, FriendlyByteBuf outBuffer) {
        if (objectToSend == null) {
            outBuffer.writeInt(-1);
            return;
        }
        List<Map.Entry<Identifier, Integer>> validEntries = new ArrayList<>(Math.min(objectToSend.size(), MAX_ENTRIES));
        for (Map.Entry<Identifier, Integer> entry : objectToSend.entrySet()) {
            if (entry == null) {
                continue;
            }
            Identifier key = entry.getKey();
            if (key == null) {
                continue;
            }
            Integer val = entry.getValue();
            validEntries.add(Map.entry(key, val != null ? val : 0));
            if (validEntries.size() >= MAX_ENTRIES) {
                break;
            }
        }
        outBuffer.writeInt(validEntries.size());
        for (Map.Entry<Identifier, Integer> entry : validEntries) {
            outBuffer.writeIdentifier(entry.getKey());
            outBuffer.writeInt(entry.getValue());
        }
    }

    @Override
    public Map<Identifier, Integer> decode(FriendlyByteBuf inBuffer) {
        int size = inBuffer.readInt();
        if (size == -1 || size == 0) {
            return new HashMap<>();
        }
        if (size < -1 || size > MAX_ENTRIES) {
            throw new DecoderException("Invalid IdentifierIntMap size: " + size);
        }
        Map<Identifier, Integer> map = new HashMap<>(size);
        for (int i = 0; i < size; i++) {
            Identifier key = inBuffer.readIdentifier();
            int val = inBuffer.readInt();
            map.put(key, val);
        }
        return map;
    }

    @Override
    public Map<Identifier, Integer> clone(Map<Identifier, Integer> data) {
        return data != null ? new HashMap<>(data) : new HashMap<>();
    }
}
