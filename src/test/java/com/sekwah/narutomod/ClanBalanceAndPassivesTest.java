package com.sekwah.narutomod;

import com.sekwah.narutomod.abilities.Ability;
import com.sekwah.narutomod.capabilities.ChakraStaminaLogic;
import com.sekwah.narutomod.capabilities.INinjaData;
import com.sekwah.narutomod.capabilities.NinjaData;
import com.sekwah.narutomod.capabilities.NinjaMasteryHelper;
import com.sekwah.narutomod.events.PlayerEvents;
import com.sekwah.narutomod.item.ClanRebirthScrollItem;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClanBalanceAndPassivesTest {

    private static final Identifier SENJU = Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "senju");
    private static final Identifier UCHIHA = Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "uchiha");
    private static final Identifier KAGUYA = Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "kaguya");
    private static final Identifier SHINOBI = Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "shinobi");

    private static final class DummyAbility extends Ability {
        @Override
        public ActivationType activationType() {
            return ActivationType.INSTANT;
        }

        @Override
        public float getDefaultChakraCost() {
            return 50.0f;
        }

        @Override
        public void performServer(Player player, INinjaData ninjaData, int ticksActive) {
        }
    }

    @Test
    void senjuGetsPlus30MaxChakraAndStamina() {
        float baseChakra = ChakraStaminaLogic.computeMaxChakra(100.0f, "ACADEMY_STUDENT", UCHIHA);
        float senjuChakra = ChakraStaminaLogic.computeMaxChakra(100.0f, "ACADEMY_STUDENT", SENJU);
        assertEquals(baseChakra + 30.0f, senjuChakra, 0.001f);

        float baseStamina = ChakraStaminaLogic.computeMaxStamina(100.0f, "ACADEMY_STUDENT", UCHIHA);
        float senjuStamina = ChakraStaminaLogic.computeMaxStamina(100.0f, "ACADEMY_STUDENT", SENJU);
        assertEquals(baseStamina + 30.0f, senjuStamina, 0.001f);

        NinjaData data = new NinjaData(true);
        data.forceSetClan(SENJU);
        assertEquals(130.0f, data.getMaxChakra(), 0.001f);
        assertEquals(130.0f, data.getMaxStamina(), 0.001f);
    }

    @Test
    void kaguyaDamageBoostIsScopedToMeleeAndKaguyaJutsus() {
        assertTrue(PlayerEvents.isKaguyaDamageBoosted(KAGUYA, true, ""));
        assertTrue(PlayerEvents.isKaguyaDamageBoosted(KAGUYA, false, "bone_dance"));
        assertTrue(PlayerEvents.isKaguyaDamageBoosted(KAGUYA, false, "digital_shrapnel"));
        assertFalse(PlayerEvents.isKaguyaDamageBoosted(KAGUYA, false, "fireball"));
        assertFalse(PlayerEvents.isKaguyaDamageBoosted(KAGUYA, false, ""));
        assertFalse(PlayerEvents.isKaguyaDamageBoosted(UCHIHA, true, "bone_dance"));
        assertFalse(PlayerEvents.isKaguyaDamageBoosted(null, true, "bone_dance"));
    }

    @Test
    void wanderingShinobiGetsMasteryBonusAndChakraCostDiscount() {
        assertEquals(5, NinjaMasteryHelper.calculateMasteryGain(0, false, UCHIHA));
        assertEquals(6, NinjaMasteryHelper.calculateMasteryGain(0, false, SHINOBI));
        assertEquals(2, NinjaMasteryHelper.calculateMasteryGain(0, true, UCHIHA));
        assertEquals(3, NinjaMasteryHelper.calculateMasteryGain(0, true, SHINOBI));

        NinjaData shinobiData = new NinjaData(true);
        shinobiData.forceSetClan(SHINOBI);
        Identifier fireballId = Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "fireball");
        shinobiData.incrementJutsuMastery(fireballId, false);
        assertEquals(6, shinobiData.getMastery(fireballId));

        NinjaData uchihaData = new NinjaData(true);
        uchihaData.forceSetClan(UCHIHA);

        Ability dummy = new DummyAbility();
        float uchihaCost = dummy.getFinalChakraCost(null, uchihaData);
        float shinobiCost = dummy.getFinalChakraCost(null, shinobiData);
        assertEquals(uchihaCost * 0.90f, shinobiCost, 0.001f);
    }

    @Test
    void clanRebirthScrollUnlocksAndResetsClanToShinobi() {
        NinjaData data = new NinjaData(true);
        data.forceSetClan(UCHIHA);
        assertTrue(data.isClanLocked());
        assertEquals(UCHIHA, data.getClan());

        ClanRebirthScrollItem.resetClan(data);
        assertFalse(data.isClanLocked());
        assertEquals(SHINOBI, data.getClan());

        // Player can now choose a new clan
        data.setClan(SENJU);
        assertEquals(SENJU, data.getClan());
    }
}
