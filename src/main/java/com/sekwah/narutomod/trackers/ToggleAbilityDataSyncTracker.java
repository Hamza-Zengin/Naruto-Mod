package com.sekwah.narutomod.trackers;

import com.sekwah.narutomod.capabilities.toggleabilitydata.ToggleAbilityData;
import com.sekwah.sekclib.capabilitysync.tracker.SyncTrackerClone;
import com.sekwah.sekclib.capabilitysync.tracker.SyncTrackerSerializer;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public class ToggleAbilityDataSyncTracker implements SyncTrackerSerializer<ToggleAbilityData>, SyncTrackerClone<ToggleAbilityData> {

    public static final int MAX_ELEMENTS = 256;

    @Override
    public void encode(ToggleAbilityData objectToSend, FriendlyByteBuf outBuffer) {
        if (objectToSend == null || objectToSend.getAbilitiesHashSet() == null) {
            outBuffer.writeInt(0);
            return;
        }
        List<Identifier> validAbilities = new ArrayList<>(Math.min(objectToSend.getAbilitiesHashSet().size(), MAX_ELEMENTS));
        for (Identifier ability : objectToSend.getAbilitiesHashSet()) {
            if (ability != null) {
                validAbilities.add(ability);
                if (validAbilities.size() >= MAX_ELEMENTS) {
                    break;
                }
            }
        }
        outBuffer.writeInt(validAbilities.size());
        for (Identifier ability : validAbilities) {
            outBuffer.writeIdentifier(ability);
        }
    }

    @Override
    public ToggleAbilityData decode(FriendlyByteBuf inBuffer) {
        final int size = inBuffer.readInt();
        if (size < 0 || size > MAX_ELEMENTS) {
            throw new DecoderException("Invalid ToggleAbilityData size: " + size);
        }
        if (size == 0) {
            return new ToggleAbilityData(0);
        }
        ToggleAbilityData data = new ToggleAbilityData(size);
        for (int i = 0; i < size; i++) {
            data.getAbilitiesHashSet().add(inBuffer.readIdentifier());
        }
        return data;
    }

    @Override
    public ToggleAbilityData clone(ToggleAbilityData data) {
        if (data == null || data.getAbilitiesHashSet() == null) {
            return new ToggleAbilityData();
        }
        ToggleAbilityData cloned = new ToggleAbilityData(data.getAbilitiesHashSet().size());
        cloned.getAbilitiesHashSet().addAll(data.getAbilitiesHashSet());
        return cloned;
    }
}
