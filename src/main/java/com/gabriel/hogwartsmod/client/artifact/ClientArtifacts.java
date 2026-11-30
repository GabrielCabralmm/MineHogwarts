package com.gabriel.hogwartsmod.client.artifact;

import com.gabriel.hogwartsmod.HogwartsMod;
import com.gabriel.hogwartsmod.artifact.Cloak;
import com.gabriel.hogwartsmod.artifact.CloakTogglePacket;
import com.gabriel.hogwartsmod.client.ModKeys;
import com.gabriel.hogwartsmod.client.fx.ClientFxState;
import com.gabriel.hogwartsmod.client.gui.HiRes;
import com.gabriel.hogwartsmod.network.ModNetwork;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

@Mod.EventBusSubscriber(modid = HogwartsMod.MOD_ID, value = Dist.CLIENT)
public final class ClientArtifacts {
    public static final Overlay OVERLAY = new Overlay();

    private ClientArtifacts() {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || Minecraft.getInstance().player == null) {
            return;
        }
        while (ModKeys.CLOAK.consumeClick()) {
            ModNetwork.CHANNEL.sendToServer(new CloakTogglePacket());
        }
    }

    public static boolean hidden(Player player) {
        return player.isInvisible() && Cloak.wears(player);
    }

    @SubscribeEvent
    public static void renderPlayer(RenderPlayerEvent.Pre event) {
        if (hidden(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    // -- Sobreposições da capa e do vira-tempo

    public static final class Overlay implements IGuiOverlay {
        private final HiRes.Canvas veil = new HiRes.Canvas();
        private final HiRes.Canvas dial = new HiRes.Canvas();
        private String veilKey = "";
        private String dialKey = "";

        @Override
        public void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui) {
                return;
            }
            float turn = ClientFxState.timeTurnProgress(mc.player.getId(), partialTick);
            if (turn > 0) {
                drawTimeTurn(g, width, height, turn, mc.player.tickCount + partialTick);
            } else if (hidden(mc.player)) {
                drawVeil(g, width, height);
            }
        }

        private void drawVeil(GuiGraphics g, int width, int height) {
            String key = width + "x" + height;
            if (!key.equals(veilKey)) {
                veilKey = key;
                BufferedImage[] out = new BufferedImage[1];
                Graphics2D g2 = veil.begin(out, width, height);
                double s = veil.scale();
                g2.scale(s, s);
                float r = (float) Math.hypot(width, height) / 2f;
                g2.setPaint(new RadialGradientPaint(width / 2f, height / 2f, r, new float[]{0f, 0.62f, 1f},
                        new Color[]{new Color(200, 215, 235, 0), new Color(190, 205, 228, 18), new Color(150, 170, 200, 120)}));
                g2.fill(new Rectangle2D.Float(0, 0, width, height));
                g2.dispose();
                veil.end(out[0]);
            }
            veil.draw(g, 0, 0, width, height);
        }

        private void drawTimeTurn(GuiGraphics g, int width, int height, float strength, float t) {
            String key = width + "x" + height;
            if (!key.equals(dialKey)) {
                dialKey = key;
                paintDial(Math.min(width, height));
            }
            int a = Math.round(strength * 150);
            g.fill(0, 0, width, height, (a << 24) | 0x3A2608);
            int size = Math.min(width, height);
            g.pose().pushPose();
            g.pose().translate(width / 2f, height / 2f, 0);
            g.pose().mulPose(Axis.ZP.rotationDegrees(-t * 24f));
            float scale = 0.85f + 0.15f * strength;
            g.pose().scale(scale, scale, 1);
            com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1, 1, 1, strength);
            dial.draw(g, -size / 2, -size / 2, size, size);
            com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1, 1, 1, 1);
            g.pose().popPose();
        }

        private void paintDial(int size) {
            BufferedImage[] out = new BufferedImage[1];
            Graphics2D g2 = dial.begin(out, size, size);
            double s = dial.scale();
            g2.scale(s, s);
            float c = size / 2f;
            g2.setPaint(new RadialGradientPaint(c, c, c, new float[]{0f, 0.7f, 1f},
                    new Color[]{new Color(255, 214, 110, 0), new Color(255, 200, 90, 40), new Color(255, 190, 70, 0)}));
            g2.fill(new Ellipse2D.Float(0, 0, size, size));
            float[] rings = {0.46f, 0.40f, 0.30f};
            for (int i = 0; i < rings.length; i++) {
                float r = size * rings[i];
                g2.setColor(new Color(255, 220, 130, i == 0 ? 170 : 110));
                g2.setStroke(new BasicStroke(i == 0 ? 2.2f : 1.2f));
                g2.draw(new Ellipse2D.Float(c - r, c - r, r * 2, r * 2));
            }
            float outer = size * 0.46f;
            float inner = size * 0.40f;
            for (int k = 0; k < 60; k++) {
                double ang = Math.PI * 2 * k / 60;
                float len = k % 5 == 0 ? (outer - inner) : (outer - inner) * 0.45f;
                g2.setStroke(new BasicStroke(k % 5 == 0 ? 2f : 1f));
                g2.setColor(new Color(255, 226, 150, k % 5 == 0 ? 200 : 120));
                g2.draw(new Line2D.Float((float) (c + Math.cos(ang) * outer), (float) (c + Math.sin(ang) * outer),
                        (float) (c + Math.cos(ang) * (outer - len)), (float) (c + Math.sin(ang) * (outer - len))));
            }
            g2.setFont(HiRes.font(HiRes.Style.BOLD, size * 0.045f));
            String[] numerals = {"XII", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI"};
            for (int k = 0; k < 12; k++) {
                double ang = Math.PI * 2 * k / 12 - Math.PI / 2;
                float r = size * 0.35f;
                float w = (float) g2.getFontMetrics().getStringBounds(numerals[k], g2).getWidth();
                g2.setColor(new Color(255, 230, 160, 190));
                g2.drawString(numerals[k], (float) (c + Math.cos(ang) * r) - w / 2, (float) (c + Math.sin(ang) * r) + size * 0.016f);
            }
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(255, 226, 150, 200));
            g2.draw(new Line2D.Float(c, c, c, c - size * 0.26f));
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new Line2D.Float(c, c, c + size * 0.18f, c + size * 0.05f));
            g2.fill(new Ellipse2D.Float(c - 4, c - 4, 8, 8));
            g2.dispose();
            dial.end(out[0]);
        }
    }
}
