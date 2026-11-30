package com.gabriel.hogwartsmod.client;

import com.gabriel.hogwartsmod.magic.MagicData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public final class LivesHud implements IGuiOverlay {
    public static final LivesHud INSTANCE = new LivesHud();
    public static boolean enabled;
    private static final net.minecraft.resources.ResourceLocation ICONS = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecraft", "textures/gui/icons.png");

    private final com.gabriel.hogwartsmod.client.gui.HiRes.Canvas canvas = new com.gabriel.hogwartsmod.client.gui.HiRes.Canvas();
    private String drawn = "";

    private LivesHud() {
    }

    @Override
    public void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (!enabled || mc.player == null || mc.options.hideGui || mc.player.isSpectator()) {
            return;
        }
        MagicData data = MagicData.get(mc.player);
        if (data == null) {
            return;
        }
        String text = String.valueOf(data.getLives());
        boolean last = data.getLives() <= 1;
        double scale = canvas.scale();
        int w = 26 + text.length() * 5;
        int h = 13;
        String key = scale + "|" + text + "|" + last;
        if (!key.equals(drawn)) {
            drawn = key;
            java.awt.image.BufferedImage[] out = new java.awt.image.BufferedImage[1];
            java.awt.Graphics2D c = canvas.begin(out, w, h);
            c.scale(scale, scale);
            HudPaint.band(c, 0.5f, 0.5f, w - 1, h - 1, 0.88f);
            HudPaint.outlined(c, text, com.gabriel.hogwartsmod.client.gui.HiRes.Style.BOLD, 8f, 17, h / 2f + 2.9f, HudPaint.CREAM, false);
            c.dispose();
            canvas.end(out[0]);
        }
        int x = width - 4 - w;
        int y = height - 4 - h;
        canvas.draw(g, x, y, w, h);
        int v = last ? 45 : 0;
        g.blit(ICONS, x + 5, y + 2, 16, v, 9, 9);
        g.blit(ICONS, x + 5, y + 2, 52, v, 9, 9);
    }
}
