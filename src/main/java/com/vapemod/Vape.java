package com.vapemod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import java.util.*;

/** Server-side vape logic. Hold time = lung capacity = how much smoke comes out. */
public final class Vape {
    public static final int MAX_TICKS = 100; // 5 s = full lungs
    private static final int MIN_TICKS = 4;

    private static final Map<UUID, Long> INHALING = new HashMap<>();
    private static final Map<UUID, Settings> SETTINGS = new HashMap<>();
    private static final List<Task> TASKS = new ArrayList<>();

    private static final class Task {
        int delay; final Runnable run;
        Task(int d, Runnable r) { delay = d; run = r; }
    }

    /** Everything one exhale needs. */
    private record Ctx(ServerPlayer p, ServerLevel l, Settings s, double power, double m) {}

    private Vape() {}

    public static boolean holdsVape(ServerPlayer p) {
        return p.getMainHandItem().is(VapeMod.VAPE) || p.getOffhandItem().is(VapeMod.VAPE);
    }
    public static void setSettings(ServerPlayer p, Settings s) { SETTINGS.put(p.getUUID(), s); }
    public static Settings settings(ServerPlayer p) { return SETTINGS.getOrDefault(p.getUUID(), Settings.DEFAULT); }
    public static void forget(ServerPlayer p) { INHALING.remove(p.getUUID()); SETTINGS.remove(p.getUUID()); }

    public static void start(ServerPlayer p) {
        if (!holdsVape(p)) return;
        INHALING.putIfAbsent(p.getUUID(), p.level().getGameTime());
    }

    public static void stop(ServerPlayer p) {
        Long since = INHALING.remove(p.getUUID());
        if (since == null) return;
        exhale(p, (int) (p.level().getGameTime() - since));
    }

    public static void tick(MinecraftServer server) {
        long now = server.overworld().getGameTime();
        Iterator<Map.Entry<UUID, Long>> it = INHALING.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Long> e = it.next();
            ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
            if (p == null || !holdsVape(p)) { it.remove(); continue; }
            long held = now - e.getValue();
            if (held >= MAX_TICKS) { it.remove(); exhale(p, MAX_TICKS); continue; }
            inhaleEffects(p, held);
        }
        List<Task> snapshot = new ArrayList<>(TASKS);
        TASKS.clear();
        for (Task t : snapshot) { if (--t.delay <= 0) t.run.run(); else TASKS.add(t); }
    }

    private static void later(int delay, Runnable r) { TASKS.add(new Task(delay, r)); }

    /** Glowing coil + crackle while you pull. */
    private static void inhaleEffects(ServerPlayer p, long held) {
        ServerLevel l = (ServerLevel) p.level();
        if (held % 3 == 0) {
            Vec3 look = p.getLookAngle();
            Vec3 right = new Vec3(-look.z, 0, look.x).normalize();
            Vec3 pos = p.getEyePosition().add(look.scale(0.55)).add(right.scale(0.25)).add(0, -0.28, 0);
            l.sendParticles(ParticleTypes.SMALL_FLAME, pos.x, pos.y, pos.z, 1, 0.01, 0.01, 0.01, 0.0);
        }
        if (held % 6 == 0) {
            float pitch = 1.2f + (float) held / MAX_TICKS;
            l.playSound(null, p.blockPosition(), SoundEvents.CAMPFIRE_CRACKLE, SoundSource.PLAYERS, 0.25f, pitch);
        }
    }

    // ------------------------------------------------------------------ exhale

    private static void exhale(ServerPlayer p, int held) {
        if (held < MIN_TICKS) return;
        Settings s = settings(p);
        double power = Math.min(held, MAX_TICKS) / (double) MAX_TICKS;
        Ctx c = new Ctx(p, (ServerLevel) p.level(), s, power, s.mult());
        c.l.playSound(null, p.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS,
                0.2f + 0.4f * (float) power, 1.8f);
        switch (s.trick()) {
            case CLOUD -> cloud(c);
            case RING -> rings(c);
            case DOUBLE -> doubleRing(c);
            case HEART -> heart(c);
            case JELLY -> jelly(c);
            case TORNADO -> tornado(c);
            case DRAGON -> dragon(c);
            case FOG -> fog(c);
        }
    }

    private static int n(double base, Ctx c) { return Math.max(1, (int) Math.round(base * c.m)); }
    private static boolean gone(Ctx c) { return !c.p.isAlive() || c.p.isRemoved(); }
    private static Vec3 look(Ctx c) { return c.p.getLookAngle(); }
    private static Vec3 mouth(Ctx c) { return c.p.getEyePosition().add(look(c).scale(0.4)).add(0, -0.12, 0); }

    /** count = 0 turns the "spread" args into the particle's velocity. */
    private static void puff(Ctx c, Vec3 pos, Vec3 vel) {
        c.l.sendParticles(c.s.flavor().particle, pos.x, pos.y, pos.z, 0, vel.x, vel.y, vel.z, 1.0);
    }

    /** A ring of particles in the plane facing where you look. */
    private static void ringNow(Ctx c, double radius, double speed, double rise, double expand, int points) {
        Vec3 look = look(c);
        Vec3 up = Math.abs(look.y) > 0.95 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 u = look.cross(up).normalize();
        Vec3 v = look.cross(u).normalize();
        Vec3 m = mouth(c);
        for (int k = 0; k < points; k++) {
            double a = 2 * Math.PI * k / points;
            Vec3 radial = u.scale(Math.cos(a)).add(v.scale(Math.sin(a)));
            puff(c, m.add(radial.scale(radius)), look.scale(speed).add(radial.scale(expand)).add(0, rise, 0));
        }
    }

    private static void cloud(Ctx c) {
        int waves = 2 + (int) (c.power * 8);
        int per = n(8 + c.power * 18, c);
        for (int w = 0; w < waves; w++) later(w * 2, () -> {
            if (gone(c)) return;
            RandomSource r = c.l.getRandom();
            Vec3 m = mouth(c), look = look(c);
            for (int i = 0; i < per; i++) {
                puff(c, m, look.scale(0.06 + r.nextDouble() * 0.12).add(
                        (r.nextDouble() - 0.5) * 0.08, 0.01 + r.nextDouble() * 0.03, (r.nextDouble() - 0.5) * 0.08));
            }
        });
    }

    private static void rings(Ctx c) {
        int count = 1 + (int) (c.power * 4);
        double radius = (0.12 + 0.08 * c.power) * Math.sqrt(c.m);
        for (int i = 0; i < count; i++) later(i * 7, () -> { if (!gone(c)) ringNow(c, radius, 0.12, 0, 0.012, 28); });
    }

    /** Big slow ring, then a small fast one that shoots through it. */
    private static void doubleRing(Ctx c) {
        int pairs = 1 + (int) (c.power * 2.5);
        for (int i = 0; i < pairs; i++) {
            later(i * 22, () -> { if (!gone(c)) ringNow(c, 0.30 * Math.sqrt(c.m), 0.07, 0, 0.004, 32); });
            later(i * 22 + 7, () -> { if (!gone(c)) ringNow(c, 0.09 * Math.sqrt(c.m), 0.20, 0, 0.0, 20); });
        }
    }

    /** Upright heart outline floating in front of you. */
    private static void heart(Ctx c) {
        int count = 1 + (int) (c.power * 2.5);
        double size = (0.30 + 0.12 * c.power) * Math.sqrt(c.m);
        for (int i = 0; i < count; i++) later(i * 14, () -> {
            if (gone(c)) return;
            Vec3 look = look(c);
            Vec3 right = new Vec3(-look.z, 0, look.x);
            if (right.lengthSqr() < 1.0e-4) right = new Vec3(1, 0, 0);
            right = right.normalize();
            Vec3 center = mouth(c).add(look.scale(0.35)).add(0, 0.15, 0);
            int points = 44;
            for (int k = 0; k < points; k++) {
                double t = 2 * Math.PI * k / points;
                double hx = 16 * Math.pow(Math.sin(t), 3) / 16.0;
                double hy = (13 * Math.cos(t) - 5 * Math.cos(2 * t) - 2 * Math.cos(3 * t) - Math.cos(4 * t)) / 16.0;
                puff(c, center.add(right.scale(hx * size)).add(0, hy * size, 0), look.scale(0.07).add(0, 0.004, 0));
            }
            c.l.playSound(null, c.p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.35f, 1.6f);
        });
    }

    /** Rings that float upward and swell like a jellyfish. */
    private static void jelly(Ctx c) {
        int count = 2 + (int) (c.power * 3);
        for (int i = 0; i < count; i++) {
            final int idx = i;
            later(i * 6, () -> {
                if (gone(c)) return;
                double r = (0.10 + 0.03 * idx) * Math.sqrt(c.m);
                ringNow(c, r, 0.06, 0.035, 0.02, 26);
            });
        }
    }

    private static void tornado(Ctx c) {
        int ticks = 8 + (int) (c.power * 30);
        for (int i = 0; i < ticks; i++) {
            final int step = i;
            later(i, () -> {
                if (gone(c)) return;
                Vec3 m = mouth(c), look = look(c);
                int arms = n(3, c);
                for (int k = 0; k < arms; k++) {
                    double a = step * 0.7 + k * (2 * Math.PI / arms);
                    Vec3 radial = new Vec3(Math.cos(a), 0, Math.sin(a));
                    Vec3 tangent = new Vec3(-Math.sin(a), 0, Math.cos(a));
                    puff(c, m.add(radial.scale(0.15)), tangent.scale(0.05).add(0, 0.07, 0).add(look.scale(0.02)));
                }
            });
        }
    }

    private static void dragon(Ctx c) {
        int ticks = 6 + (int) (c.power * 20);
        int per = n(5, c);
        for (int i = 0; i < ticks; i++) later(i, () -> {
            if (gone(c)) return;
            RandomSource r = c.l.getRandom();
            Vec3 m = mouth(c), look = look(c);
            for (int k = 0; k < per; k++) {
                puff(c, m, look.scale(0.45 + r.nextDouble() * 0.1).add(
                        (r.nextDouble() - 0.5) * 0.02, (r.nextDouble() - 0.5) * 0.02, (r.nextDouble() - 0.5) * 0.02));
            }
        });
    }

    /** Expanding smoke ring on the ground around your feet. */
    private static void fog(Ctx c) {
        int waves = 2 + (int) (c.power * 4);
        for (int w = 0; w < waves; w++) later(w * 3, () -> {
            if (gone(c)) return;
            Vec3 f = c.p.position().add(0, 0.1, 0);
            int points = n(30, c);
            for (int k = 0; k < points; k++) {
                double a = 2 * Math.PI * k / points;
                Vec3 radial = new Vec3(Math.cos(a), 0, Math.sin(a));
                puff(c, f.add(radial.scale(0.4)), radial.scale(0.10 + 0.08 * c.power).add(0, 0.004, 0));
            }
        });
    }
}
