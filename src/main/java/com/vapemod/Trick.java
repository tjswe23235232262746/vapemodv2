package com.vapemod;

public enum Trick {
    CLOUD("Big Cloud"),
    RING("Smoke Rings"),
    DOUBLE("Ring Through Ring"),
    HEART("Heart Ring"),
    JELLY("Jellyfish"),
    TORNADO("Tornado"),
    DRAGON("Dragon Jet"),
    FOG("Fog Burst");

    public final String label;
    Trick(String label) { this.label = label; }

    public static Trick byId(int i) { Trick[] v = values(); return v[Math.floorMod(i, v.length)]; }
}
