package com.sekwah.narutomod.sounds;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.sekwah.narutomod.NarutoMod.MOD_ID;

public class NarutoSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> KUNAI_THUD = register("kunai_thud");

    public static final DeferredHolder<SoundEvent, SoundEvent> NEEDLE_HIT = register("needle_hit");

    public static final DeferredHolder<SoundEvent, SoundEvent> SIZZLE = register("sizzle");

    public static final DeferredHolder<SoundEvent, SoundEvent> SEAL_A = register("seal_a");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEAL_B = register("seal_b");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEAL_C = register("seal_c");

    public static final DeferredHolder<SoundEvent, SoundEvent> JUTSU_CAST = register("jutsu_cast");

    public static final DeferredHolder<SoundEvent, SoundEvent> LEAP = register("leap");

    public static final DeferredHolder<SoundEvent, SoundEvent> LONELY_MARCH = register("lonely_march");

    public static final DeferredHolder<SoundEvent, SoundEvent> CHIDORI = register("chidori");
    public static final DeferredHolder<SoundEvent, SoundEvent> RASENGAN = register("rasengan");
    public static final DeferredHolder<SoundEvent, SoundEvent> CLONE_POOF = register("clone_poof");

    public static final DeferredHolder<SoundEvent, SoundEvent> CHIDORI_LOOP = register("jutsu.chidori.loop");
    public static final DeferredHolder<SoundEvent, SoundEvent> RASENGAN_LOOP = register("jutsu.rasengan.loop");
    public static final DeferredHolder<SoundEvent, SoundEvent> FIREBALL_CAST = register("jutsu.fireball.cast");
    public static final DeferredHolder<SoundEvent, SoundEvent> KIRIN_STRIKE = register("jutsu.kirin.strike");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHARINGAN_ACTIVATE = register("jutsu.sharingan.activate");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMATERASU_IGNITE = register("jutsu.amaterasu.ignite");
    public static final DeferredHolder<SoundEvent, SoundEvent> SUSANOO_ACTIVATE = register("jutsu.susanoo.activate");
    public static final DeferredHolder<SoundEvent, SoundEvent> WOOD_PRISON_ERUPT = register("jutsu.wood_prison.erupt");
    public static final DeferredHolder<SoundEvent, SoundEvent> BONE_DANCE_ERUPT = register("jutsu.bone_dance.erupt");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUD_WALL_RISE = register("jutsu.mud_wall.rise");
    public static final DeferredHolder<SoundEvent, SoundEvent> KAITEN_SPIN = register("jutsu.kaiten.spin");
    public static final DeferredHolder<SoundEvent, SoundEvent> WOOD_EMERGE = register("jutsu.wood_emerge");
    public static final DeferredHolder<SoundEvent, SoundEvent> BONE_SHRAPNEL = register("jutsu.bone_shrapnel");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHINRA_TENSEI = register("jutsu.shinra_tensei");
    public static final DeferredHolder<SoundEvent, SoundEvent> BYAKUGO_ACTIVATE = register("jutsu.byakugo.activate");
    public static final DeferredHolder<SoundEvent, SoundEvent> SUSANOO_ARMOR = register("jutsu.susanoo.armor");
    public static final DeferredHolder<SoundEvent, SoundEvent> SUMMON_CONTRACT = register("jutsu.summon.contract");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHADOW_STRANGLE = register("jutsu.shadow_strangle");

    public static final DeferredHolder<SoundEvent, SoundEvent> UCHIHA_BOSS_AMBIENT = register("boss.uchiha.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> UCHIHA_BOSS_HURT = register("boss.uchiha.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> UCHIHA_BOSS_DEATH = register("boss.uchiha.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> UCHIHA_BOSS_CHALLENGE = register("boss.uchiha.challenge");
    public static final DeferredHolder<SoundEvent, SoundEvent> UCHIHA_BOSS_SUSANOO = register("boss.uchiha.susanoo");

    public static final DeferredHolder<SoundEvent, SoundEvent> SAGE_BOSS_AMBIENT = register("boss.sage.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> SAGE_BOSS_HURT = register("boss.sage.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> SAGE_BOSS_DEATH = register("boss.sage.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> SAGE_BOSS_ROAR = register("boss.sage.roar");

    public static final DeferredHolder<SoundEvent, SoundEvent> AKATSUKI_BOSS_AMBIENT = register("boss.akatsuki.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> AKATSUKI_BOSS_HURT = register("boss.akatsuki.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> AKATSUKI_BOSS_DEATH = register("boss.akatsuki.death");

    public static final DeferredHolder<SoundEvent, SoundEvent> CHUNIN_BOSS_AMBIENT = register("boss.chunin.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHUNIN_BOSS_HURT = register("boss.chunin.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHUNIN_BOSS_DEATH = register("boss.chunin.death");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String key) {
        return SOUNDS.register(key, () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(MOD_ID, key)));
    }

    public static void register(IEventBus eventBus) {
        SOUNDS.register(eventBus);
    }
}
