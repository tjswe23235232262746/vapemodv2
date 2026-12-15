package com.vapemod;

public record Settings(Trick trick, Flavor flavor, int intensity) {
    public static final int[] INTENSITY_PERCENT = {50, 100, 150, 200};
    public static final Settings DEFAULT = new Settings(Trick.CLOUD, Flavor.CLASSIC, 1);

    public static Settings of(int trick, int flavor, int intensity) {
        return new Settings(Trick.byId(trick), Flavor.byId(flavor), Math.floorMod(intensity, INTENSITY_PERCENT.length));
    }
    public double mult() { return INTENSITY_PERCENT[intensity] / 100.0; }
}
