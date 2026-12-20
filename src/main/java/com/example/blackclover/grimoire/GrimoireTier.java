package com.example.blackclover.grimoire;

/** Immutable visual profile. Colors are packed RGB; particle keys use vanilla particles for a zero-asset bootstrap. */
public enum GrimoireTier {
    ONE(0x9B35FF, 0xD9A5FF, 1.00f, "purple_flame"),
    TWO(0x28D8FF, 0xB8F4FF, 0.82f, "cyan_arcane"),
    THREE(0x35E887, 0xC2FFD9, 0.76f, "emerald_nature"),
    FOUR(0xFFD66B, 0xB9F3FF, 0.90f, "celestial_gold"),
    FIVE(0xA10F35, 0xFF315A, 1.15f, "crimson_ruin");

    public final int primary;
    public final int secondary;
    public final float intensity;
    public final String auraId;
    GrimoireTier(int primary, int secondary, float intensity, String auraId) {
        this.primary = primary; this.secondary = secondary; this.intensity = intensity; this.auraId = auraId;
    }
    public static GrimoireTier fromOrdinal(int ordinal) {
        return values()[Math.max(0, Math.min(values().length - 1, ordinal))];
    }
}
