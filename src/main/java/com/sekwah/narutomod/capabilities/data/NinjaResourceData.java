package com.sekwah.narutomod.capabilities.data;

import com.sekwah.narutomod.capabilities.ChakraStaminaLogic;
import com.sekwah.narutomod.capabilities.NinjaData;
import com.sekwah.narutomod.config.NarutoConfig;

/**
 * Manages chakra, stamina, experience, regeneration cooldowns, and creative-mode resource state
 * for {@link NinjaData}.
 */
public class NinjaResourceData {

    private boolean creativeMode = false;

    private final ChakraStaminaLogic.RegenInfo chakraRegenInfo =
            new ChakraStaminaLogic.RegenInfo(NarutoConfig.chakraRegenRate > 0 ? NarutoConfig.chakraRegenRate : 0.05f);
    private final ChakraStaminaLogic.RegenInfo staminaRegenInfo =
            new ChakraStaminaLogic.RegenInfo(NarutoConfig.staminaRegenRate > 0 ? NarutoConfig.staminaRegenRate : 0.4f);

    public void initServerDefaults(NinjaData data) {
        data.maxChakra = NarutoConfig.startingChakra > 0 ? NarutoConfig.startingChakra : 100.0f;
        data.maxStamina = NarutoConfig.startingStamina > 0 ? NarutoConfig.startingStamina : 100.0f;
        data.chakra = data.getMaxChakra();
        data.stamina = data.getMaxStamina();
        data.chakraExp = 0;
        data.staminaExp = 0;
        data.kageHatEquipped = false;
    }

    public void reset(NinjaData data) {
        data.maxChakra = NarutoConfig.startingChakra > 0 ? NarutoConfig.startingChakra : 100.0f;
        data.maxStamina = NarutoConfig.startingStamina > 0 ? NarutoConfig.startingStamina : 100.0f;
        data.chakraExp = 0;
        data.staminaExp = 0;
        data.chakra = data.getMaxChakra();
        data.stamina = data.getMaxStamina();
        this.chakraRegenInfo.cooldown = 0;
        this.staminaRegenInfo.cooldown = 0;
    }

    public ChakraStaminaLogic.RegenInfo getChakraRegenInfo() {
        return this.chakraRegenInfo;
    }

    public ChakraStaminaLogic.RegenInfo getStaminaRegenInfo() {
        return this.staminaRegenInfo;
    }

    public boolean isCreativeMode() {
        return this.creativeMode;
    }

    public void setCreativeMode(boolean creative) {
        this.creativeMode = creative;
    }

    public float getMaxChakra(NinjaData data) {
        return ChakraStaminaLogic.computeMaxChakra(data.maxChakra, data.rank, data.clan, data.kageHatEquipped);
    }

    public float getMaxStamina(NinjaData data) {
        return ChakraStaminaLogic.computeMaxStamina(data.maxStamina, data.rank, data.clan);
    }

    public void setKageHatEquipped(NinjaData data, boolean equipped) {
        data.kageHatEquipped = equipped;
        float maxC = data.getMaxChakra();
        if (data.chakra > maxC) {
            data.chakra = maxC;
        }
    }

    public void setChakra(NinjaData data, float chakra) {
        float max = data.getMaxChakra();
        data.chakra = Math.min(Math.max(chakra, 0), max);
    }

    public void setStamina(NinjaData data, float stamina) {
        float max = data.getMaxStamina();
        data.stamina = Math.min(Math.max(stamina, 0), max);
    }

    public void setBaseMaxChakra(NinjaData data, float amount) {
        data.maxChakra = Math.min(Math.max(100f, amount), 1000f);
        float max = data.getMaxChakra();
        if (data.chakra > max) {
            data.chakra = max;
        }
    }

    public void setBaseMaxStamina(NinjaData data, float amount) {
        data.maxStamina = Math.min(Math.max(100f, amount), 800f);
        float max = data.getMaxStamina();
        if (data.stamina > max) {
            data.stamina = max;
        }
    }

    public void clampToMax(NinjaData data) {
        float maxC = data.getMaxChakra();
        float maxS = data.getMaxStamina();
        if (data.chakra > maxC) {
            data.chakra = maxC;
        }
        if (data.stamina > maxS) {
            data.stamina = maxS;
        }
    }

    public void setChakraExp(NinjaData data, float amount) {
        data.chakraExp = Math.max(0f, amount);
    }

    public void setStaminaExp(NinjaData data, float amount) {
        data.staminaExp = Math.max(0f, amount);
    }

    public void useChakra(NinjaData data, float amount, int cooldown) {
        ChakraStaminaLogic.useChakra(data, amount, cooldown, this.chakraRegenInfo);
    }

    public void useStamina(NinjaData data, float amount, int cooldown) {
        ChakraStaminaLogic.useStamina(data, amount, cooldown, this.staminaRegenInfo);
    }

    public void lockChakraRegen(int ticks) {
        if (ticks > 0) {
            this.chakraRegenInfo.cooldown = Math.max(this.chakraRegenInfo.cooldown, ticks);
        }
    }

    public int getChakraRegenCooldown() {
        return this.chakraRegenInfo.cooldown;
    }

    public boolean isChakraRegenLocked() {
        return this.chakraRegenInfo.cooldown > 0;
    }

    public void setRawChakraRegenCooldown(int value) {
        this.chakraRegenInfo.cooldown = value;
    }
}
