package com.vapemod;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

/** Each flavor changes what kind of "smoke" you blow. */
public enum Flavor {
    CLASSIC("Classic", ParticleTypes.CLOUD),
    SMOKY("Smoky", ParticleTypes.LARGE_SMOKE),
    CAMPFIRE("Campfire", ParticleTypes.CAMPFIRE_COSY_SMOKE),
    SOUL("Soul", ParticleTypes.SOUL),
    FROST("Frost", ParticleTypes.SNOWFLAKE),
    STARLIGHT("Starlight", ParticleTypes.END_ROD),
    LOVE("Love", ParticleTypes.HEART),
    WITCH("Witch", ParticleTypes.WITCH);

    public final String label;
    public final ParticleOptions particle;
    Flavor(String label, ParticleOptions particle) { this.label = label; this.particle = particle; }

    public static Flavor byId(int i) { Flavor[] v = values(); return v[Math.floorMod(i, v.length)]; }
}
