#!/usr/bin/env python3
"""
Procedural DSP synthesizer for Naruto-Mod's 15 dedicated boss sound effects.
Generates 44.1 kHz 16-bit mono PCM WAV streams in pure Python and encodes them
to Ogg Vorbis (-q 4) via /usr/bin/oggenc under:
  src/main/resources/assets/narutomod/sounds/boss/*.ogg
"""
import hashlib
import io
import math
import os
import random
import struct
import subprocess
import sys
import wave
from pathlib import Path

SAMPLE_RATE = 44100
OGGENC = "/usr/bin/oggenc"
REPO_ROOT = Path(__file__).resolve().parent.parent
OUT_DIR = REPO_ROOT / "src/main/resources/assets/narutomod/sounds/boss"


def clamp(x: float, lo: float = -1.0, hi: float = 1.0) -> float:
    return lo if x < lo else (hi if x > hi else x)


def soft_clip(samples: list[float], drive: float = 1.2) -> list[float]:
    return [math.tanh(s * drive) for s in samples]


def normalize(samples: list[float], target_peak: float = 0.88) -> list[float]:
    peak = max((abs(s) for s in samples), default=0.0)
    if peak < 1e-6:
        return samples
    gain = target_peak / peak
    return [clamp(s * gain, -0.99, 0.99) for s in samples]


def apply_fades(samples: list[float], fade_in_s: float = 0.008, fade_out_s: float = 0.05) -> list[float]:
    n = len(samples)
    fi = min(n, max(1, int(fade_in_s * SAMPLE_RATE)))
    fo = min(n, max(1, int(fade_out_s * SAMPLE_RATE)))
    out = list(samples)
    for i in range(fi):
        out[i] *= i / fi
    for i in range(fo):
        idx = n - 1 - i
        out[idx] *= i / fo
    return out


def add_reverb(samples: list[float], taps_ms: list[tuple[float, float]], feedback: float = 0.28) -> list[float]:
    n = len(samples)
    out = list(samples)
    for delay_ms, gain in taps_ms:
        d = int(delay_ms * 0.001 * SAMPLE_RATE)
        if d <= 0 or d >= n:
            continue
        prev = 0.0
        for i in range(d, n):
            wet = out[i - d] * gain + prev * feedback
            prev = wet
            out[i] += wet * 0.55
    return out


def lowpass_noise(n: int, cutoff_hz: float, seed: int) -> list[float]:
    rng = random.Random(seed)
    rc = 1.0 / (2.0 * math.pi * max(20.0, cutoff_hz))
    dt = 1.0 / SAMPLE_RATE
    alpha = dt / (rc + dt)
    y = 0.0
    out = [0.0] * n
    for i in range(n):
        x = rng.uniform(-1.0, 1.0)
        y = y + alpha * (x - y)
        out[i] = y
    return out


def bandpass_noise(n: int, center_hz: float, q: float, seed: int) -> list[float]:
    rng = random.Random(seed)
    w0 = 2.0 * math.pi * clamp(center_hz, 40.0, SAMPLE_RATE * 0.45) / SAMPLE_RATE
    alpha = math.sin(w0) / (2.0 * max(0.3, q))
    b0 = alpha
    b2 = -alpha
    a0 = 1.0 + alpha
    a1 = -2.0 * math.cos(w0)
    a2 = 1.0 - alpha

    x1 = x2 = y1 = y2 = 0.0
    out = [0.0] * n
    for i in range(n):
        x0 = rng.uniform(-1.0, 1.0)
        y0 = (b0 * x0 + b2 * x2 - a1 * y1 - a2 * y2) / a0
        x2, x1 = x1, x0
        y2, y1 = y1, y0
        out[i] = y0
    return out


def env_ar(t: float, duration: float, attack: float, release_pow: float = 1.5) -> float:
    if t < 0.0 or t > duration:
        return 0.0
    if t < attack and attack > 0.0:
        return t / attack
    rem = max(0.0, (duration - t) / max(1e-5, duration - attack))
    return rem ** release_pow


# ---------------------------------------------------------------------------
# 1. Uchiha Guardian Boss (5 sounds)
# ---------------------------------------------------------------------------

def synth_uchiha_boss_ambient() -> list[float]:
    # Deep ominous dark-chakra hum + subtle metallic Gunbai/blade resonance (~1.4s)
    dur = 1.40
    n = int(dur * SAMPLE_RATE)
    noise = bandpass_noise(n, 420.0, 3.2, seed=101)
    out = [0.0] * n
    phase_sub = phase_mod = phase_steel = 0.0
    for i in range(n):
        t = i / SAMPLE_RATE
        env = math.sin(math.pi * (t / dur)) ** 0.75
        lfo = 0.5 + 0.5 * math.sin(2.0 * math.pi * 2.2 * t)
        sub_f = 58.0 + 4.0 * math.sin(2.0 * math.pi * 0.8 * t)
        phase_sub += 2.0 * math.pi * sub_f / SAMPLE_RATE
        phase_mod += 2.0 * math.pi * (sub_f * 2.01) / SAMPLE_RATE
        phase_steel += 2.0 * math.pi * (622.0 + 6.0 * math.sin(2.0 * math.pi * 4.5 * t)) / SAMPLE_RATE

        hum = (
            0.58 * math.sin(phase_sub + 0.45 * math.sin(phase_mod))
            + 0.28 * math.sin(phase_sub * 1.5)
            + 0.14 * math.sin(phase_sub * 3.0)
        )
        steel = 0.11 * math.sin(phase_steel) * math.exp(-2.2 * abs(t - 0.55)) * (0.6 + 0.4 * lfo)
        wind = 0.22 * noise[i] * (0.5 + 0.5 * lfo)
        out[i] = env * (hum + steel + wind)
    out = add_reverb(out, [(43, 0.35), (89, 0.25), (151, 0.16)], feedback=0.30)
    return apply_fades(normalize(soft_clip(out, 1.25), 0.86), 0.03, 0.12)


def synth_uchiha_boss_hurt() -> list[float]:
    # Metallic armor clang + low sharp grunt (~0.45s)
    dur = 0.45
    n = int(dur * SAMPLE_RATE)
    clang_noise = bandpass_noise(n, 1850.0, 2.4, seed=102)
    out = [0.0] * n
    ph_grunt = 0.0
    for i in range(n):
        t = i / SAMPLE_RATE
        # Metallic Susanoo/armor partials
        clang_env = math.exp(-t * 14.0)
        clang = clang_env * (
            0.40 * math.sin(2.0 * math.pi * 740.0 * t)
            + 0.32 * math.sin(2.0 * math.pi * 1165.0 * t)
            + 0.22 * math.sin(2.0 * math.pi * 1930.0 * t)
            + 0.35 * clang_noise[i]
        )
        # Low sharp vocal/chest grunt dropping in pitch
        gf = 155.0 * math.exp(-t * 4.5) + 72.0
        ph_grunt += 2.0 * math.pi * gf / SAMPLE_RATE
        grunt_env = env_ar(t, 0.28, 0.012, 1.8)
        grunt = grunt_env * (
            0.65 * math.sin(ph_grunt + 0.8 * math.sin(ph_grunt * 0.5))
            + 0.25 * math.sin(ph_grunt * 2.0)
        )
        out[i] = clang * 0.7 + grunt * 0.85
    out = add_reverb(out, [(21, 0.24), (47, 0.14)], feedback=0.18)
    return apply_fades(normalize(soft_clip(out, 1.45), 0.90), 0.004, 0.04)


def synth_uchiha_boss_death() -> list[float]:
    # Resonant chakra shatter + fading deep boom (~1.5s)
    dur = 1.50
    n = int(dur * SAMPLE_RATE)
    shatter_hi = bandpass_noise(n, 3100.0, 1.8, seed=103)
    boom_lo = lowpass_noise(n, 160.0, seed=104)
    out = [0.0] * n
    ph_boom = 0.0
    rng = random.Random(105)
    shards = [(0.02 + k * 0.045, 1100.0 + rng.uniform(0, 2400.0)) for k in range(10)]
    for i in range(n):
        t = i / SAMPLE_RATE
        # Deep descending boom
        f_boom = 105.0 * math.exp(-t * 2.4) + 34.0
        ph_boom += 2.0 * math.pi * f_boom / SAMPLE_RATE
        boom = math.exp(-t * 2.1) * (0.75 * math.sin(ph_boom) + 0.45 * boom_lo[i])
        # Crystal/Susanoo shatter burst in first 0.6s
        shard_sum = 0.0
        for st, sf in shards:
            dt = t - st
            if 0.0 <= dt < 0.35:
                shard_sum += math.exp(-dt * 16.0) * math.sin(2.0 * math.pi * sf * dt) * 0.22
        hiss = math.exp(-t * 3.8) * shatter_hi[i] * 0.45
        out[i] = boom + shard_sum + hiss
    out = add_reverb(out, [(37, 0.36), (79, 0.28), (149, 0.20), (241, 0.12)], feedback=0.34)
    return apply_fades(normalize(soft_clip(out, 1.35), 0.90), 0.005, 0.14)


def synth_uchiha_boss_challenge() -> list[float]:
    # Crisp blade-draw shimmer + crimson chakra swell (~1.0s)
    dur = 1.00
    n = int(dur * SAMPLE_RATE)
    scrape = bandpass_noise(n, 3600.0, 4.5, seed=106)
    out = [0.0] * n
    ph_swell = 0.0
    for i in range(n):
        t = i / SAMPLE_RATE
        # Gunbai/katana ring sweep
        blade_env = env_ar(t, 0.72, 0.018, 2.6)
        blade = blade_env * (
            0.35 * math.sin(2.0 * math.pi * (1480.0 + 220.0 * math.exp(-t * 6.0)) * t)
            + 0.28 * math.sin(2.0 * math.pi * 2340.0 * t)
            + 0.18 * math.sin(2.0 * math.pi * 3510.0 * t)
            + 0.30 * scrape[i] * math.exp(-t * 7.0)
        )
        # Rising crimson chakra swell
        f_swell = 82.0 + 96.0 * min(1.0, t / 0.65) ** 1.4
        ph_swell += 2.0 * math.pi * f_swell / SAMPLE_RATE
        swell_env = env_ar(t, dur, 0.22, 1.6)
        swell = swell_env * (0.55 * math.sin(ph_swell) + 0.25 * math.sin(ph_swell * 2.0))
        out[i] = blade * 0.78 + swell * 0.75
    out = add_reverb(out, [(29, 0.30), (67, 0.20), (113, 0.14)], feedback=0.25)
    return apply_fades(normalize(soft_clip(out, 1.25), 0.89), 0.005, 0.08)


def synth_uchiha_boss_susanoo() -> list[float]:
    # Massive ghostly samurai roar + deep bass thrum (~1.6s)
    dur = 1.60
    n = int(dur * SAMPLE_RATE)
    roar_air = bandpass_noise(n, 640.0, 1.4, seed=107)
    sub_air = lowpass_noise(n, 140.0, seed=108)
    out = [0.0] * n
    ph_bass = ph_formant = 0.0
    for i in range(n):
        t = i / SAMPLE_RATE
        env = env_ar(t, dur, 0.09, 1.35)
        vib = 1.0 + 0.018 * math.sin(2.0 * math.pi * 5.8 * t)
        f_bass = (92.0 - 34.0 * (t / dur) ** 0.8) * vib
        ph_bass += 2.0 * math.pi * f_bass / SAMPLE_RATE
        ph_formant += 2.0 * math.pi * (f_bass * 3.05) / SAMPLE_RATE

        # Ghostly armor resonance + samurai bellow
        growl = (
            0.55 * math.sin(ph_bass + 1.15 * math.sin(ph_bass * 0.5))
            + 0.35 * math.sin(ph_formant + 0.6 * math.sin(ph_bass))
            + 0.22 * math.sin(ph_bass * 5.02) * math.exp(-t * 1.1)
        )
        spectral_bell = 0.16 * math.sin(2.0 * math.pi * 528.0 * t) * math.exp(-t * 2.2)
        out[i] = env * (growl + 0.45 * roar_air[i] + 0.35 * sub_air[i]) + spectral_bell
    out = add_reverb(out, [(41, 0.38), (97, 0.28), (173, 0.20), (263, 0.12)], feedback=0.35)
    return apply_fades(normalize(soft_clip(out, 1.50), 0.91), 0.01, 0.14)


# ---------------------------------------------------------------------------
# 2. Toad Sage Trial Boss (4 sounds)
# ---------------------------------------------------------------------------

def synth_sage_boss_ambient() -> list[float]:
    # Deep resonant giant-toad croak/rumble (~1.1s)
    dur = 1.10
    n = int(dur * SAMPLE_RATE)
    air = bandpass_noise(n, 320.0, 1.8, seed=201)
    out = [0.0] * n
    ph = 0.0
    for i in range(n):
        t = i / SAMPLE_RATE
        # Pulsing glottal croak rhythm (~19 Hz pulse train modulating low formant)
        pulse = max(0.0, math.sin(math.pi * (18.5 * t))) ** 1.6
        # Two-syllable croak contour
        syllable = math.exp(-((t - 0.26) / 0.18) ** 2) + 0.85 * math.exp(-((t - 0.70) / 0.22) ** 2)
        f0 = 74.0 + 18.0 * math.exp(-((t - 0.24) / 0.16) ** 2) - 12.0 * (t / dur)
        ph += 2.0 * math.pi * f0 / SAMPLE_RATE
        carrier = (
            0.55 * math.sin(ph)
            + 0.38 * math.sin(ph * 2.0)
            + 0.25 * math.sin(ph * 3.0)
            + 0.16 * math.sin(ph * 4.0)
        )
        out[i] = syllable * (carrier * (0.35 + 0.65 * pulse) + 0.18 * air[i])
    out = add_reverb(out, [(31, 0.28), (73, 0.18)], feedback=0.22)
    return apply_fades(normalize(soft_clip(out, 1.30), 0.87), 0.015, 0.09)


def synth_sage_boss_hurt() -> list[float]:
    # Heavy low-pitched amphibian impact (~0.45s)
    dur = 0.45
    n = int(dur * SAMPLE_RATE)
    thud_noise = lowpass_noise(n, 480.0, seed=202)
    out = [0.0] * n
    ph = 0.0
    for i in range(n):
        t = i / SAMPLE_RATE
        f = 135.0 * math.exp(-t * 9.0) + 52.0
        ph += 2.0 * math.pi * f / SAMPLE_RATE
        imp = math.exp(-t * 11.0) * (0.72 * math.sin(ph) + 0.45 * thud_noise[i])
        croak_tail = env_ar(t, 0.36, 0.03, 2.0) * 0.42 * math.sin(ph * 2.0) * (0.5 + 0.5 * math.sin(2.0 * math.pi * 24.0 * t))
        out[i] = imp + croak_tail
    out = add_reverb(out, [(19, 0.22), (43, 0.12)], feedback=0.15)
    return apply_fades(normalize(soft_clip(out, 1.35), 0.89), 0.004, 0.04)


def synth_sage_boss_death() -> list[float]:
    # Long descending senjutsu release + deep croak fade (~1.4s)
    dur = 1.40
    n = int(dur * SAMPLE_RATE)
    wind = bandpass_noise(n, 720.0, 2.0, seed=203)
    out = [0.0] * n
    ph_croak = ph_aura = 0.0
    for i in range(n):
        t = i / SAMPLE_RATE
        f_croak = 86.0 * math.exp(-t * 1.6) + 38.0
        ph_croak += 2.0 * math.pi * f_croak / SAMPLE_RATE
        pulse = 0.45 + 0.55 * max(0.0, math.sin(math.pi * (14.0 - 5.0 * t) * t))
        croak = math.exp(-t * 1.8) * pulse * (0.62 * math.sin(ph_croak) + 0.35 * math.sin(ph_croak * 2.0))

        # Descending pentatonic senjutsu chime release
        f_aura = 540.0 * math.exp(-t * 1.1) + 220.0
        ph_aura += 2.0 * math.pi * f_aura / SAMPLE_RATE
        aura = math.exp(-t * 1.9) * (0.24 * math.sin(ph_aura) + 0.16 * math.sin(ph_aura * 1.5))
        out[i] = croak + aura + 0.28 * wind[i] * math.exp(-t * 1.7)
    out = add_reverb(out, [(39, 0.34), (87, 0.25), (157, 0.16)], feedback=0.28)
    return apply_fades(normalize(soft_clip(out, 1.25), 0.88), 0.01, 0.12)


def synth_sage_boss_roar() -> list[float]:
    # Powerful nature-energy bellow + wind chime shimmer (~1.5s)
    dur = 1.50
    n = int(dur * SAMPLE_RATE)
    wind = bandpass_noise(n, 880.0, 1.6, seed=204)
    out = [0.0] * n
    ph_bellow = 0.0
    chimes = [587.33, 880.0, 1174.66, 1318.51]
    for i in range(n):
        t = i / SAMPLE_RATE
        env = env_ar(t, dur, 0.08, 1.3)
        f_b = 68.0 + 26.0 * math.sin(math.pi * min(1.0, t / 0.55)) - 15.0 * (t / dur)
        ph_bellow += 2.0 * math.pi * f_b / SAMPLE_RATE
        bellow = env * (
            0.58 * math.sin(ph_bellow + 0.9 * math.sin(ph_bellow * 2.0))
            + 0.34 * math.sin(ph_bellow * 3.0)
            + 0.35 * wind[i]
        )
        chime_sum = 0.0
        for idx, cf in enumerate(chimes):
            dt = t - idx * 0.07
            if dt >= 0.0:
                chime_sum += 0.14 * math.exp(-dt * 2.6) * math.sin(2.0 * math.pi * cf * dt)
        out[i] = bellow + chime_sum
    out = add_reverb(out, [(33, 0.35), (79, 0.26), (149, 0.18)], feedback=0.30)
    return apply_fades(normalize(soft_clip(out, 1.40), 0.90), 0.008, 0.12)


# ---------------------------------------------------------------------------
# 3. Akatsuki S-Rank Boss (3 sounds)
# ---------------------------------------------------------------------------

def synth_akatsuki_boss_ambient() -> list[float]:
    # Eerie dark-cloak bell/chime + sub-bass drone (~1.3s)
    dur = 1.30
    n = int(dur * SAMPLE_RATE)
    mist = bandpass_noise(n, 510.0, 2.8, seed=301)
    out = [0.0] * n
    ph_drone = 0.0
    for i in range(n):
        t = i / SAMPLE_RATE
        env = math.sin(math.pi * (t / dur)) ** 0.7
        ph_drone += 2.0 * math.pi * (52.0 + 2.5 * math.sin(2.0 * math.pi * 1.4 * t)) / SAMPLE_RATE
        drone = 0.52 * math.sin(ph_drone) + 0.24 * math.sin(ph_drone * 2.01)

        # Inharmonic bronze straw-hat / cloak bell shimmer
        bell_env = math.exp(-max(0.0, t - 0.15) * 2.8) if t >= 0.15 else (t / 0.15)
        bell = bell_env * (
            0.22 * math.sin(2.0 * math.pi * 830.0 * t)
            + 0.16 * math.sin(2.0 * math.pi * 1248.0 * t)
            + 0.11 * math.sin(2.0 * math.pi * 2095.0 * t)
        )
        out[i] = env * (drone + 0.20 * mist[i]) + bell * 0.72
    out = add_reverb(out, [(47, 0.36), (103, 0.26), (181, 0.18)], feedback=0.32)
    return apply_fades(normalize(soft_clip(out, 1.20), 0.85), 0.025, 0.12)


def synth_akatsuki_boss_hurt() -> list[float]:
    # Sharp metallic/obsidian hit + hiss (~0.4s)
    dur = 0.40
    n = int(dur * SAMPLE_RATE)
    hiss = bandpass_noise(n, 3400.0, 1.6, seed=302)
    out = [0.0] * n
    ph = 0.0
    for i in range(n):
        t = i / SAMPLE_RATE
        f = 290.0 * math.exp(-t * 14.0) + 90.0
        ph += 2.0 * math.pi * f / SAMPLE_RATE
        obsidian = math.exp(-t * 16.0) * (
            0.55 * math.sin(ph)
            + 0.35 * math.sin(2.0 * math.pi * 1420.0 * t)
            + 0.28 * math.sin(2.0 * math.pi * 2270.0 * t)
        )
        out[i] = obsidian + math.exp(-t * 9.5) * 0.42 * hiss[i]
    out = add_reverb(out, [(17, 0.22), (39, 0.13)], feedback=0.16)
    return apply_fades(normalize(soft_clip(out, 1.40), 0.89), 0.003, 0.04)


def synth_akatsuki_boss_death() -> list[float]:
    # Dissonant chakra dissolve + dark whoosh (~1.3s)
    dur = 1.30
    n = int(dur * SAMPLE_RATE)
    whoosh = bandpass_noise(n, 480.0, 1.2, seed=303)
    out = [0.0] * n
    ph1 = ph2 = 0.0
    for i in range(n):
        t = i / SAMPLE_RATE
        env = env_ar(t, dur, 0.03, 1.6)
        f1 = 220.0 * math.exp(-t * 1.4) + 55.0
        f2 = f1 * 1.414  # tritone dissonance
        ph1 += 2.0 * math.pi * f1 / SAMPLE_RATE
        ph2 += 2.0 * math.pi * f2 / SAMPLE_RATE
        dissolve = 0.46 * math.sin(ph1) + 0.34 * math.sin(ph2) + 0.20 * math.sin(ph1 * 3.0)
        sweep = math.exp(-((t - 0.32) / 0.26) ** 2) * 0.55 * whoosh[i]
        out[i] = env * dissolve + sweep
    out = add_reverb(out, [(43, 0.35), (97, 0.25), (167, 0.16)], feedback=0.30)
    return apply_fades(normalize(soft_clip(out, 1.30), 0.88), 0.008, 0.12)


# ---------------------------------------------------------------------------
# 4. Chunin Champion Boss (3 sounds)
# ---------------------------------------------------------------------------

def synth_chunin_boss_ambient() -> list[float]:
    # Crisp kunai/blade focus chime + light wind (~1.0s)
    dur = 1.00
    n = int(dur * SAMPLE_RATE)
    wind = bandpass_noise(n, 1150.0, 2.2, seed=401)
    out = [0.0] * n
    for i in range(n):
        t = i / SAMPLE_RATE
        w_env = math.sin(math.pi * (t / dur)) ** 0.8
        chime_t = max(0.0, t - 0.08)
        chime_env = math.exp(-chime_t * 5.2) if t >= 0.08 else 0.0
        chime = chime_env * (
            0.48 * math.sin(2.0 * math.pi * 1318.5 * chime_t)
            + 0.30 * math.sin(2.0 * math.pi * 1975.5 * chime_t)
            + 0.18 * math.sin(2.0 * math.pi * 2637.0 * chime_t)
        )
        focus_hum = w_env * 0.22 * math.sin(2.0 * math.pi * 196.0 * t)
        out[i] = chime + focus_hum + w_env * 0.25 * wind[i]
    out = add_reverb(out, [(23, 0.26), (59, 0.16)], feedback=0.20)
    return apply_fades(normalize(soft_clip(out, 1.15), 0.85), 0.01, 0.08)


def synth_chunin_boss_hurt() -> list[float]:
    # Solid martial guard thud + sharp exhale (~0.4s)
    dur = 0.40
    n = int(dur * SAMPLE_RATE)
    exhale = bandpass_noise(n, 1450.0, 1.8, seed=402)
    out = [0.0] * n
    ph = 0.0
    for i in range(n):
        t = i / SAMPLE_RATE
        f = 185.0 * math.exp(-t * 16.0) + 64.0
        ph += 2.0 * math.pi * f / SAMPLE_RATE
        thud = math.exp(-t * 14.0) * (0.76 * math.sin(ph) + 0.22 * math.sin(ph * 2.0))
        breath = env_ar(t, 0.25, 0.015, 2.2) * 0.42 * exhale[i]
        out[i] = thud + breath
    out = add_reverb(out, [(17, 0.18), (37, 0.10)], feedback=0.12)
    return apply_fades(normalize(soft_clip(out, 1.35), 0.89), 0.003, 0.04)


def synth_chunin_boss_death() -> list[float]:
    # Defeat arena gong/thud + fading echo (~1.2s)
    dur = 1.20
    n = int(dur * SAMPLE_RATE)
    noise = lowpass_noise(n, 380.0, seed=403)
    out = [0.0] * n
    ph_thud = 0.0
    for i in range(n):
        t = i / SAMPLE_RATE
        f = 118.0 * math.exp(-t * 7.5) + 46.0
        ph_thud += 2.0 * math.pi * f / SAMPLE_RATE
        thud = math.exp(-t * 5.0) * (0.60 * math.sin(ph_thud) + 0.35 * noise[i])

        gong_env = math.exp(-t * 2.3)
        gong = gong_env * (
            0.38 * math.sin(2.0 * math.pi * 246.94 * t)
            + 0.28 * math.sin(2.0 * math.pi * 370.0 * t)
            + 0.18 * math.sin(2.0 * math.pi * 617.0 * t)
        )
        out[i] = thud + gong
    out = add_reverb(out, [(31, 0.34), (71, 0.24), (137, 0.15)], feedback=0.28)
    return apply_fades(normalize(soft_clip(out, 1.25), 0.88), 0.005, 0.12)


# ---------------------------------------------------------------------------
# Encoding & verification
# ---------------------------------------------------------------------------

def encode_ogg(samples: list[float], out_path: Path) -> None:
    wav_buf = io.BytesIO()
    pcm = bytearray(len(samples) * 2)
    for i, s in enumerate(samples):
        val = int(clamp(s, -1.0, 1.0) * 32767.0)
        struct.pack_into("<h", pcm, i * 2, val)

    with wave.open(wav_buf, "wb") as wf:
        wf.setnchannels(1)
        wf.setsampwidth(2)
        wf.setframerate(SAMPLE_RATE)
        wf.writeframes(pcm)

    out_path.parent.mkdir(parents=True, exist_ok=True)
    proc = subprocess.run(
        [OGGENC, "-Q", "-q", "4", "-o", str(out_path), "-"],
        input=wav_buf.getvalue(),
        capture_output=True,
        check=False,
    )
    if proc.returncode != 0:
        raise RuntimeError(
            f"oggenc failed for {out_path} (code {proc.returncode}): {proc.stderr.decode('utf-8', errors='replace')}"
        )


SOUNDS = {
    "uchiha_boss_ambient.ogg": synth_uchiha_boss_ambient,
    "uchiha_boss_hurt.ogg": synth_uchiha_boss_hurt,
    "uchiha_boss_death.ogg": synth_uchiha_boss_death,
    "uchiha_boss_challenge.ogg": synth_uchiha_boss_challenge,
    "uchiha_boss_susanoo.ogg": synth_uchiha_boss_susanoo,
    "sage_boss_ambient.ogg": synth_sage_boss_ambient,
    "sage_boss_hurt.ogg": synth_sage_boss_hurt,
    "sage_boss_death.ogg": synth_sage_boss_death,
    "sage_boss_roar.ogg": synth_sage_boss_roar,
    "akatsuki_boss_ambient.ogg": synth_akatsuki_boss_ambient,
    "akatsuki_boss_hurt.ogg": synth_akatsuki_boss_hurt,
    "akatsuki_boss_death.ogg": synth_akatsuki_boss_death,
    "chunin_boss_ambient.ogg": synth_chunin_boss_ambient,
    "chunin_boss_hurt.ogg": synth_chunin_boss_hurt,
    "chunin_boss_death.ogg": synth_chunin_boss_death,
}


def main() -> int:
    if not os.path.exists(OGGENC):
        print(f"ERROR: {OGGENC} not found", file=sys.stderr)
        return 1

    hashes: dict[str, str] = {}
    for filename, fn in SOUNDS.items():
        samples = fn()
        out_path = OUT_DIR / filename
        encode_ogg(samples, out_path)
        data = out_path.read_bytes()
        if len(data) == 0 or not data.startswith(b"OggS"):
            print(f"ERROR: Invalid Ogg Vorbis file: {out_path}", file=sys.stderr)
            return 1
        digest = hashlib.sha256(data).hexdigest()
        if digest in hashes:
            print(f"ERROR: Duplicate SHA-256 hash between {filename} and {hashes[digest]}", file=sys.stderr)
            return 1
        hashes[digest] = filename
        print(f"Generated {filename:28s} ({len(data):6d} bytes, sha256={digest[:12]}...)")

    print(f"\nSuccessfully synthesized {len(SOUNDS)} unique boss .ogg sounds in {OUT_DIR}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
