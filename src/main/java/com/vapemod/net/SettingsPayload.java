package com.vapemod.net;

import com.vapemod.VapeMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SettingsPayload(int trick, int flavor, int intensity) implements CustomPacketPayload {
    public static final Type<SettingsPayload> TYPE = new Type<>(VapeMod.id("settings"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SettingsPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SettingsPayload::trick,
            ByteBufCodecs.VAR_INT, SettingsPayload::flavor,
            ByteBufCodecs.VAR_INT, SettingsPayload::intensity,
            SettingsPayload::new);
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
