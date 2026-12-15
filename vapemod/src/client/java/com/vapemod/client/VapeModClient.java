package com.vapemod.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.vapemod.Vape;
import com.vapemod.VapeItem;
import com.vapemod.VapeMod;
import com.vapemod.net.InhalePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

public class VapeModClient implements ClientModInitializer {
    private static KeyMapping inhaleKey;
    private static KeyMapping menuKey;
    private static boolean wasDown = false;
    private static int heldTicks = 0;

    @Override
    public void onInitializeClient() {
        ClientSettings.load();

        KeyMapping.Category category = KeyMapping.Category.register(VapeMod.id("main"));
        inhaleKey = new KeyMapping("key.vapemod.inhale", InputConstants.Type.KEYSYM, InputConstants.KEY_U, category);
        menuKey = new KeyMapping("key.vapemod.menu", InputConstants.Type.KEYSYM, InputConstants.KEY_V, category);
        KeyMappingHelper.registerKeyMapping(inhaleKey);
        KeyMappingHelper.registerKeyMapping(menuKey);

        VapeItem.OPEN_GUI = () -> Minecraft.getInstance().setScreen(new VapeScreen());

        // Tell the server our saved settings as soon as we join.
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) ->
                ClientPlayNetworking.send(ClientSettings.payload()));

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null) { wasDown = false; heldTicks = 0; return; }

        boolean holding = p.getMainHandItem().is(VapeMod.VAPE) || p.getOffhandItem().is(VapeMod.VAPE);

        while (menuKey.consumeClick()) {
            if (holding && mc.screen == null) mc.setScreen(new VapeScreen());
        }

        boolean down = holding && mc.screen == null && inhaleKey.isDown();
        if (down && !wasDown) ClientPlayNetworking.send(new InhalePayload(true));
        if (!down && wasDown) ClientPlayNetworking.send(new InhalePayload(false));
        wasDown = down;

        int ticks = -1;
        if (down) { heldTicks++; ticks = heldTicks; }
        else {
            heldTicks = 0;
            if (p.isUsingItem() && p.getUseItem().is(VapeMod.VAPE)) ticks = p.getTicksUsingItem();
        }
        if (ticks >= 0) {
            int filled = Math.min(10, ticks * 10 / Vape.MAX_TICKS);
            String bar = "\u2588".repeat(filled) + "\u2591".repeat(10 - filled);
            p.sendOverlayMessage(Component.literal("\u00a7b" + ClientSettings.trick.label
                    + " \u00a77\u00b7 \u00a7d" + ClientSettings.flavor.label + " \u00a77" + bar));
        }
    }
}
