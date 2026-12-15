package com.vapemod;

import com.vapemod.net.InhalePayload;
import com.vapemod.net.SettingsPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public class VapeMod implements ModInitializer {
    public static final String MOD_ID = "vapemod";
    public static Identifier id(String path) { return Identifier.fromNamespaceAndPath(MOD_ID, path); }

    public static final ResourceKey<Item> VAPE_KEY = ResourceKey.create(Registries.ITEM, id("vape"));
    public static Item VAPE;

    @Override
    public void onInitialize() {
        VAPE = Registry.register(BuiltInRegistries.ITEM, VAPE_KEY,
                new VapeItem(new Item.Properties().setId(VAPE_KEY).stacksTo(1)));

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(output -> output.accept(VAPE));

        PayloadTypeRegistry.serverboundPlay().register(InhalePayload.TYPE, InhalePayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SettingsPayload.TYPE, SettingsPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(InhalePayload.TYPE, (payload, ctx) -> {
            if (payload.start()) Vape.start(ctx.player()); else Vape.stop(ctx.player());
        });
        ServerPlayNetworking.registerGlobalReceiver(SettingsPayload.TYPE, (payload, ctx) ->
                Vape.setSettings(ctx.player(), Settings.of(payload.trick(), payload.flavor(), payload.intensity())));

        ServerTickEvents.END_SERVER_TICK.register(Vape::tick);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> Vape.forget(handler.getPlayer()));
    }
}
