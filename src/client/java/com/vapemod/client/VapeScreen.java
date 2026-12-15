package com.vapemod.client;

import com.vapemod.Flavor;
import com.vapemod.Settings;
import com.vapemod.Trick;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class VapeScreen extends Screen {
    private final Button[] trickButtons = new Button[Trick.values().length];
    private final Button[] flavorButtons = new Button[Flavor.values().length];
    private Button intensityButton;

    public VapeScreen() { super(Component.translatable("screen.vapemod.title")); }

    @Override
    protected void init() {
        int colW = 130, gap = 10, h = 20, step = 22;
        int left = this.width / 2 - colW - gap / 2;
        int right = this.width / 2 + gap / 2;
        int top = this.height / 2 - 4 * step - 18;

        Button header = Button.builder(Component.literal("\u00a7b\u00a7lVAPE MENU"), b -> {})
                .bounds(left, top - 26, colW * 2 + gap, h).build();
        header.active = false;
        addRenderableWidget(header);

        Button th = Button.builder(Component.literal("\u00a77Tricks"), b -> {}).bounds(left, top, colW, h).build();
        th.active = false;
        addRenderableWidget(th);
        Button fh = Button.builder(Component.literal("\u00a77Flavors"), b -> {}).bounds(right, top, colW, h).build();
        fh.active = false;
        addRenderableWidget(fh);

        int y0 = top + step;
        for (Trick t : Trick.values()) {
            Button b = Button.builder(Component.empty(), btn -> { ClientSettings.trick = t; changed(); })
                    .bounds(left, y0 + t.ordinal() * step, colW, h).build();
            trickButtons[t.ordinal()] = b;
            addRenderableWidget(b);
        }
        for (Flavor f : Flavor.values()) {
            Button b = Button.builder(Component.empty(), btn -> { ClientSettings.flavor = f; changed(); })
                    .bounds(right, y0 + f.ordinal() * step, colW, h).build();
            flavorButtons[f.ordinal()] = b;
            addRenderableWidget(b);
        }

        int yb = y0 + 8 * step + 6;
        intensityButton = Button.builder(Component.empty(), btn -> {
            ClientSettings.intensity = (ClientSettings.intensity + 1) % Settings.INTENSITY_PERCENT.length;
            changed();
        }).bounds(left, yb, colW, h).build();
        addRenderableWidget(intensityButton);
        addRenderableWidget(Button.builder(Component.literal("Done"), btn -> onClose())
                .bounds(right, yb, colW, h).build());

        refresh();
    }

    private void changed() {
        ClientSettings.save();
        ClientPlayNetworking.send(ClientSettings.payload());
        refresh();
    }

    private void refresh() {
        for (Trick t : Trick.values()) {
            boolean sel = ClientSettings.trick == t;
            trickButtons[t.ordinal()].setMessage(Component.literal((sel ? "\u00a7a\u25b6 " : "\u00a7f") + t.label));
        }
        for (Flavor f : Flavor.values()) {
            boolean sel = ClientSettings.flavor == f;
            flavorButtons[f.ordinal()].setMessage(Component.literal((sel ? "\u00a7a\u25b6 " : "\u00a7f") + f.label));
        }
        intensityButton.setMessage(Component.literal("Cloud size: \u00a7e"
                + Settings.INTENSITY_PERCENT[ClientSettings.intensity] + "%"));
    }
}
