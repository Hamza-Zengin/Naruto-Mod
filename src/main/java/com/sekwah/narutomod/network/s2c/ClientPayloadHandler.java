package com.sekwah.narutomod.network.s2c;

import com.sekwah.narutomod.NarutoMod;
import com.sekwah.narutomod.abilities.JutsuDataManager;
import com.sekwah.narutomod.capabilities.MissionDataManager;
import com.sekwah.narutomod.client.events.CameraShakeManager;
import com.sekwah.narutomod.client.events.ClientEffectHandler;
import com.sekwah.narutomod.client.gui.BingoBookScreen;
import com.sekwah.narutomod.client.gui.FlashOverlayManager;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

@EventBusSubscriber(modid = NarutoMod.MOD_ID, value = Dist.CLIENT)
public class ClientPayloadHandler {

    @SubscribeEvent
    public static void registerClientPayloads(final RegisterClientPayloadHandlersEvent event) {
        event.register(ClientJutsuEffectPacket.TYPE, ClientPayloadHandler::handleJutsuEffect);
        event.register(ClientCameraShakePacket.TYPE, ClientPayloadHandler::handleCameraShake);
        event.register(ClientFlashEffectPacket.TYPE, ClientPayloadHandler::handleFlashEffect);
        event.register(ClientJutsuStatsSyncPacket.TYPE, ClientPayloadHandler::handleJutsuStatsSync);
        event.register(ClientMissionsSyncPacket.TYPE, ClientPayloadHandler::handleMissionsSync);
        event.register(ClientOpenBingoBookPacket.TYPE, ClientPayloadHandler::handleOpenBingoBook);
    }

    public static void handleJutsuEffect(final ClientJutsuEffectPacket msg, final IPayloadContext context) {
        context.enqueueWork(() -> ClientEffectHandler.handleJutsuEffect(msg));
    }

    public static void handleCameraShake(final ClientCameraShakePacket msg, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (msg.hasOrigin) {
                CameraShakeManager.triggerShakeAt(msg.intensity, msg.durationTicks, msg.origin, msg.maxRadius);
            } else {
                CameraShakeManager.triggerShake(msg.intensity, msg.durationTicks);
            }
        });
    }

    public static void handleFlashEffect(final ClientFlashEffectPacket msg, final IPayloadContext context) {
        context.enqueueWork(() -> FlashOverlayManager.triggerFlash(msg.intensity(), msg.durationTicks()));
    }

    public static void handleJutsuStatsSync(final ClientJutsuStatsSyncPacket msg, final IPayloadContext context) {
        context.enqueueWork(() -> JutsuDataManager.applySynced(msg.stats()));
    }

    public static void handleMissionsSync(final ClientMissionsSyncPacket msg, final IPayloadContext context) {
        context.enqueueWork(() -> MissionDataManager.applySynced(msg.missions()));
    }

    public static void handleOpenBingoBook(final ClientOpenBingoBookPacket msg, final IPayloadContext context) {
        context.enqueueWork(() -> Minecraft.getInstance().gui.setScreen(new BingoBookScreen(msg.targets())));
    }
}
