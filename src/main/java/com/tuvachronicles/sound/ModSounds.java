package com.tuvachronicles.sound;

import com.tuvachronicles.TuvaChroniclesMod;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class ModSounds {
    public static SoundEvent MUSIC_DISKA_SHAKE;
    public static SoundEvent MUSIC_CHUREEM_TYP_AAR;
    public static SoundEvent MUSIC_KHOOMEI_BEAT;
    public static SoundEvent MUSIC_KYZYL_DRIFT;
    public static SoundEvent MUSIC_DOG_ANTHEM;
    public static SoundEvent MUSIC_SHANGHAI_RAVE;
    public static SoundEvent MUSIC_BATTLE_STEPPE;
    public static SoundEvent MUSIC_BATTLE_FRONT;
    public static SoundEvent MUSIC_BATTLE_GODS_TITAN;

    public static SoundEvent SFX_SHAMAN_DRUM;
    public static SoundEvent SFX_KHOOMEI_CHANT;
    public static SoundEvent SFX_RITUAL_BELL;
    public static SoundEvent SFX_DOG_PURR_HAPPY;

    private static SoundEvent register(String id) {
        Identifier ident = new Identifier(TuvaChroniclesMod.MOD_ID, id);
        return Registry.register(Registries.SOUND_EVENT, ident, SoundEvent.of(ident));
    }

    public static void registerAll() {
        MUSIC_DISKA_SHAKE = register("music.diska_shake");
        MUSIC_CHUREEM_TYP_AAR = register("music.chureem_typ_aar");
        MUSIC_KHOOMEI_BEAT = register("music.khoomei_beat");
        MUSIC_KYZYL_DRIFT = register("music.kyzyl_drift");
        MUSIC_DOG_ANTHEM = register("music.dog_anthem");
        MUSIC_SHANGHAI_RAVE = register("music.shanghai_rave");
        MUSIC_BATTLE_STEPPE = register("music.battle_steppe");
        MUSIC_BATTLE_FRONT = register("music.battle_front");
        MUSIC_BATTLE_GODS_TITAN = register("music.battle_gods_titan");

        SFX_SHAMAN_DRUM = register("sfx.shaman_drum");
        SFX_KHOOMEI_CHANT = register("sfx.khoomei_chant");
        SFX_RITUAL_BELL = register("sfx.ritual_bell");
        SFX_DOG_PURR_HAPPY = register("sfx.dog_purr_happy");
    }
}
