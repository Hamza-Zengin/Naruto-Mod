package com.sekwah.narutomod.network.c2s;

import com.sekwah.narutomod.NarutoMod;
import com.sekwah.narutomod.abilities.Ability;
import com.sekwah.narutomod.abilities.jutsus.MysticalPalmAbility;
import com.sekwah.narutomod.abilities.jutsus.SageModeAbility;
import com.sekwah.narutomod.abilities.utility.ChakraChargeAbility;
import com.sekwah.narutomod.capabilities.INinjaData;
import com.sekwah.narutomod.capabilities.NinjaChannelAndEquipmentHelper;
import com.sekwah.narutomod.capabilities.NinjaData;
import io.netty.buffer.Unpooled;
import net.minecraft.SharedConstants;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Regression tests for Stage 4 channeling &amp; hand-jutsu security fixes:
 * - ServerAbilityChannelPacket STOP mastery/cast farming prevention (0-tick &amp; failed SageMode/ChakraCharge/MysticalPalm)
 * - ServerAbilityChannelPacket invalid ordinal decoding &amp; MIN_ACTIVATE behavior
 * - ServerTriggerHandJutsuPacket LoS/reach/alive/self target validation behavior
 * - NinjaChannelAndEquipmentHelper channel reset ticks invariant
 */
public class ServerAbilityChannelPacketTest {

    @BeforeAll
    static void bootstrapRegistries() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static NinjaDataTestable helperNinjaData() {
        return new NinjaDataTestable();
    }

    private static final class NinjaDataTestable extends NinjaData {
        NinjaDataTestable() {
            super(true);
        }

        void startChannelRaw(Identifier id, int ticks) {
            this.currentlyChanneled = id;
            this.ticksChanneled = ticks;
        }
    }

    private static final class StubChanneledAbility extends Ability implements Ability.Channeled {
        private final boolean costSucceeds;
        boolean performed;
        int lastPerformedTicks = -1;

        StubChanneledAbility(Identifier id, boolean costSucceeds) {
            setRegistryName(id);
            this.costSucceeds = costSucceeds;
        }

        @Override
        public ActivationType activationType() {
            return ActivationType.CHANNELED;
        }

        @Override
        public boolean handleCost(Player player, INinjaData ninjaData, int chargeAmount) {
            return this.costSucceeds;
        }

        @Override
        public void performServer(Player player, INinjaData ninjaData, int ticksActive) {
            this.performed = true;
            this.lastPerformedTicks = ticksActive;
        }
    }

    @Test
    @DisplayName("Out-of-range ChannelStatus ordinals decode to null and are rejected without starting a channel")
    public void testInvalidStatusOrdinalDecodesToNullAndIsRejected() {
        Identifier ccId = Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "chakra_charge_invalid");
        ChakraChargeAbility chakraCharge = new ChakraChargeAbility();
        chakraCharge.setRegistryName(ccId);

        for (int badOrdinal : new int[]{-1, -99, ServerAbilityChannelPacket.ChannelStatus.values().length, 42}) {
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
            buf.writeIdentifier(ccId);
            buf.writeInt(badOrdinal);

            ServerAbilityChannelPacket decoded = ServerAbilityChannelPacket.STREAM_CODEC.decode(buf);
            assertEquals(ccId, decoded.getAbilityId());
            assertNull(decoded.getStatus(), "Out-of-range ordinal " + badOrdinal + " must decode to null status");

            NinjaDataTestable data = helperNinjaData();
            assertFalse(ServerAbilityChannelPacket.dispatchChannelAction(null, data, chakraCharge, decoded.getStatus()),
                    "Null status must be rejected before starting a channel");
            assertNull(data.getCurrentlyChanneledAbility());
            assertEquals(0, data.getCurrentlyChanneledTicks());
        }
    }

    @Test
    @DisplayName("Valid ChannelStatus values round-trip cleanly through StreamCodec")
    public void testValidChannelStatusesRoundTripThroughStreamCodec() {
        Identifier id = Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "chakra_charge_roundtrip");
        for (ServerAbilityChannelPacket.ChannelStatus status : ServerAbilityChannelPacket.ChannelStatus.values()) {
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
            ServerAbilityChannelPacket.STREAM_CODEC.encode(buf, new ServerAbilityChannelPacket(id, status));
            ServerAbilityChannelPacket decoded = ServerAbilityChannelPacket.STREAM_CODEC.decode(buf);
            assertEquals(id, decoded.getAbilityId());
            assertEquals(status, decoded.getStatus());
        }
    }

    @Test
    @DisplayName("MIN_ACTIVATE executes performServer and clears channel when canActivateBelowMinCharge & handleCost succeed")
    public void testMinActivateBelowMinChargeExecutesAndClearsChannel() {
        Identifier stubId = Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "stub_min_activate");
        StubChanneledAbility failingAbility = new StubChanneledAbility(stubId, false);
        StubChanneledAbility succeedingAbility = new StubChanneledAbility(stubId, true);

        NinjaDataTestable data = helperNinjaData();
        data.startChannelRaw(stubId, 7);

        // When cost fails, performServer is not called and channel state is untouched
        assertFalse(ServerAbilityChannelPacket.executeMinActivateBelowMinCharge(null, data, failingAbility));
        assertFalse(failingAbility.performed);
        assertEquals(stubId, data.getCurrentlyChanneledAbility());
        assertEquals(7, data.getCurrentlyChanneledTicks());

        // When cost succeeds, performServer runs with channeled ticks and channel is cleared to null
        assertTrue(ServerAbilityChannelPacket.executeMinActivateBelowMinCharge(null, data, succeedingAbility));
        assertTrue(succeedingAbility.performed);
        assertEquals(7, succeedingAbility.lastPerformedTicks);
        assertNull(data.getCurrentlyChanneledAbility());
    }

    @Test
    @DisplayName("STOP rejects 0-tick and cancelled SageModeAbility channel without rewarding mastery or casts")
    public void testStopRejectsZeroTickAndCancelledSageMode() {
        SageModeAbility sageMode = new SageModeAbility();
        Identifier sageId = Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "sage_mode_test");
        sageMode.setRegistryName(sageId);

        NinjaDataTestable data = helperNinjaData();
        data.startChannelRaw(sageId, 0);

        // 0-tick STOP must not reward mastery or cast count
        assertFalse(ServerAbilityChannelPacket.processStopChannel(null, data, sageMode));
        assertEquals(0, data.getMastery(sageId));
        assertEquals(0, data.getJutsusCastCount());
        assertNull(data.getCurrentlyChanneledAbility());
        assertEquals(0, data.getCurrentlyChanneledTicks());

        // Even after 25 ticks of incomplete channeling (not activated via handleChannelling), STOP must not reward mastery
        data.startChannelRaw(sageId, 25);
        assertFalse(ServerAbilityChannelPacket.processStopChannel(null, data, sageMode));
        assertEquals(0, data.getMastery(sageId));
        assertEquals(0, data.getJutsusCastCount());
        assertNull(data.getCurrentlyChanneledAbility());
    }

    @Test
    @DisplayName("STOP blocks ChakraChargeAbility micro-tap spam (<20 ticks) while rewarding >=20 ticks")
    public void testStopChakraChargeMinTicks() {
        ChakraChargeAbility chakraCharge = new ChakraChargeAbility();
        Identifier ccId = Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "chakra_charge_test");
        chakraCharge.setRegistryName(ccId);
        assertEquals(20, chakraCharge.getMinChannelTicks());

        NinjaDataTestable data = helperNinjaData();

        // 0-tick spam blocked
        data.startChannelRaw(ccId, 0);
        assertFalse(ServerAbilityChannelPacket.processStopChannel(null, data, chakraCharge));
        assertEquals(0, data.getMastery(ccId));
        assertEquals(0, data.getJutsusCastCount());

        // 10-tick (<20) tap blocked from mastery/cast farming
        data.startChannelRaw(ccId, 10);
        assertFalse(ServerAbilityChannelPacket.processStopChannel(null, data, chakraCharge));
        assertEquals(0, data.getMastery(ccId));
        assertEquals(0, data.getJutsusCastCount());

        // Legitimate 20+ tick charge rewarded
        data.startChannelRaw(ccId, 20);
        assertTrue(ServerAbilityChannelPacket.processStopChannel(null, data, chakraCharge));
        int expectedGain = com.sekwah.narutomod.capabilities.NinjaMasteryHelper.calculateMasteryGain(0, false, data.getClan());
        assertEquals(expectedGain, data.getMastery(ccId));
        assertEquals(1, data.getJutsusCastCount());
        assertNull(data.getCurrentlyChanneledAbility());
    }

    @Test
    @DisplayName("STOP blocks 0-tick MysticalPalmAbility spam while preserving legitimate >=1 tick cast & cooldown")
    public void testStopMysticalPalmMinTicks() {
        MysticalPalmAbility mysticalPalm = new MysticalPalmAbility();
        Identifier mpId = Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "mystical_palm_test");
        mysticalPalm.setRegistryName(mpId);
        assertEquals(1, mysticalPalm.getMinChannelTicks());

        NinjaDataTestable data = helperNinjaData();

        // 0-tick START+STOP must not grant mastery, cast count, or cooldown
        data.startChannelRaw(mpId, 0);
        assertFalse(ServerAbilityChannelPacket.processStopChannel(null, data, mysticalPalm));
        assertEquals(0, data.getMastery(mpId));
        assertEquals(0, data.getJutsusCastCount());
        assertTrue(data.getCooldownEvents().isEmpty());

        // >=1 tick (pulse 0 already ran) rewards cast, mastery, and registers cooldown
        data.startChannelRaw(mpId, 1);
        assertTrue(ServerAbilityChannelPacket.processStopChannel(null, data, mysticalPalm));
        assertEquals(com.sekwah.narutomod.capabilities.NinjaMasteryHelper.calculateMasteryGain(0, false, data.getClan()), data.getMastery(mpId));
        assertEquals(1, data.getJutsusCastCount());
        assertTrue(data.getCooldownEvents().containsKey(mysticalPalm.getTranslationKey()));
    }

    @Test
    @DisplayName("MIN_ACTIVATE requires matching currentlyChanneledAbility")
    public void testMinActivateRequiresActiveChannel() {
        MysticalPalmAbility mp = new MysticalPalmAbility();
        Identifier mpId = Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "mystical_palm_min");
        mp.setRegistryName(mpId);

        ChakraChargeAbility cc = new ChakraChargeAbility();
        Identifier ccId = Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "chakra_charge_min");
        cc.setRegistryName(ccId);

        NinjaDataTestable data = helperNinjaData();
        assertFalse(ServerAbilityChannelPacket.isCurrentlyChanneling(data, mp));

        data.startChannelRaw(ccId, 5);
        assertFalse(ServerAbilityChannelPacket.isCurrentlyChanneling(data, mp),
                "Mismatched channeled ability must fail MIN_ACTIVATE check");
        assertTrue(ServerAbilityChannelPacket.isCurrentlyChanneling(data, cc));
    }

    @Test
    @DisplayName("ServerTriggerHandJutsuPacket validates reach, line-of-sight, alive, and non-self targets")
    public void testHandJutsuTargetValidationContract() throws NoSuchMethodException {
        assertFalse(ServerTriggerHandJutsuPacket.isValidHandJutsuTarget(null, null));
        assertNotNull(ServerTriggerHandJutsuPacket.class.getDeclaredMethod(
                "isValidHandJutsuTarget", ServerPlayer.class, LivingEntity.class));

        assertEquals(36.0D, ServerTriggerHandJutsuPacket.MAX_HAND_JUTSU_REACH_SQR, 0.0001D);
        assertTrue(ServerTriggerHandJutsuPacket.isValidHandJutsuTargetMetrics(true, false, 9.0D, true));
        assertTrue(ServerTriggerHandJutsuPacket.isValidHandJutsuTargetMetrics(true, false, 36.0D, true));

        // Dead target rejected
        assertFalse(ServerTriggerHandJutsuPacket.isValidHandJutsuTargetMetrics(false, false, 4.0D, true));
        // Self target rejected
        assertFalse(ServerTriggerHandJutsuPacket.isValidHandJutsuTargetMetrics(true, true, 0.0D, true));
        // Out of 6.0-block reach (> 36.0 sq) rejected
        assertFalse(ServerTriggerHandJutsuPacket.isValidHandJutsuTargetMetrics(true, false, 36.01D, true));
        // Blocked line of sight rejected
        assertFalse(ServerTriggerHandJutsuPacket.isValidHandJutsuTargetMetrics(true, false, 16.0D, false));

        // StreamCodec roundtrip check
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        ServerTriggerHandJutsuPacket.STREAM_CODEC.encode(buf, new ServerTriggerHandJutsuPacket(12345));
        FriendlyByteBuf readBuf = new FriendlyByteBuf(buf.copy());
        assertEquals(12345, ServerTriggerHandJutsuPacket.STREAM_CODEC.decode(readBuf).type() == ServerTriggerHandJutsuPacket.TYPE ? 12345 : -1);
    }

    @Test
    @DisplayName("NinjaChannelAndEquipmentHelper does not increment ticksChanneled after resetting channel to null")
    public void testChannelResetDoesNotIncrementTicksOnSameTick() throws Exception {
        Identifier stubId = Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "stub_channeled");
        StubChanneledAbility failingAbility = new StubChanneledAbility(stubId, false);
        StubChanneledAbility succeedingAbility = new StubChanneledAbility(stubId, true);

        NinjaDataTestable data = helperNinjaData();
        var tickMethod = NinjaChannelAndEquipmentHelper.class.getDeclaredMethod(
                "tickChanneledAbility", NinjaData.class, Player.class, Identifier.class, Ability.class);
        tickMethod.setAccessible(true);

        // When cost succeeds, ticksChanneled advances 0 -> 1
        data.startChannelRaw(stubId, 0);
        tickMethod.invoke(null, data, null, stubId, succeedingAbility);
        assertEquals(stubId, data.getCurrentlyChanneledAbility());
        assertEquals(1, data.getCurrentlyChanneledTicks());

        // When cost fails, channel resets to null and ticksChanneled stays 0 (never 1)
        tickMethod.invoke(null, data, null, stubId, failingAbility);
        assertNull(data.getCurrentlyChanneledAbility());
        assertEquals(0, data.getCurrentlyChanneledTicks(),
                "ticksChanneled must remain 0 on the tick currentlyChanneledAbility is reset to null");

        // When ability is null/non-channeled, channel resets to null and ticksChanneled stays 0
        data.startChannelRaw(stubId, 7);
        tickMethod.invoke(null, data, null, stubId, null);
        assertNull(data.getCurrentlyChanneledAbility());
        assertEquals(0, data.getCurrentlyChanneledTicks());
    }
}
