package com.vapemod.net;

import com.vapemod.VapeMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record InhalePayload(boolean start) implements CustomPacketPayload {
    public static final Type<InhalePayload> TYPE = new Type<>(VapeMod.id("inhale"));
    public static final StreamCodec<RegistryFriendlyByteBuf, InhalePayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, InhalePayload::start, InhalePayload::new);
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
