package com.gabriel.hogwartsmod.client;

import com.gabriel.hogwartsmod.client.gui.SpellIcons;
import com.gabriel.hogwartsmod.magic.MagicData;
import com.gabriel.hogwartsmod.spell.Spell;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public final class MagicHud implements IGuiOverlay {
    public static final MagicHud INSTANCE = new MagicHud();

    private static final int MARGIN = 4;

    private MagicHud() {
    }

    private static final int W = 116;
    private static final int BAND_H = 30;
    private static final int TOP = 15;
    private final com.gabriel.hogwartsmod.client.gui.HiRes.Canvas canvas = new com.gabriel.hogwartsmod.client.gui.HiRes.Canvas();
    private String drawn = "";

    @Override
    public void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui || player.isSpectator()) {
            return;
        }
        MagicData data = MagicData.get(player);
        if (data == null) {
            return;
        }
        int ch = BAND_H + TOP + 22;
        int x = MARGIN - 1;
        int y = height - MARGIN + 1 - ch;
        if (player.getVehicle() instanceof com.gabriel.hogwartsmod.entity.FlyingMount broom) {
            renderBroom(mc, g, broom, x, height);
            return;
        }
        long now = player.level().getGameTime();
        double scale = canvas.scale();
        StringBuilder key = new StringBuilder().append(scale).append('|').append(data.getActiveSlot());
        for (int i = 0; i < MagicData.SLOT_COUNT; i++) {
            Spell spell = data.getSlot(i);
            key.append('|').append(spell == null ? "-" : spell.getId());
            if (spell != null) {
                key.append(':').append(cooldownStep(data, spell, now));
            }
        }
        for (Spell ability : abilities(data)) {
            key.append('|').append(ability.getId()).append(':').append(cooldownStep(data, ability, now)).append(keyFor(ability));
        }
        Spell active = data.getActiveSpell();
        float max = data.getMaxReserve();
        float ratio = max <= 0 ? 0 : Math.max(0, Math.min(1, data.getReserve() / max));
        key.append('|').append(Math.round(ratio * W * scale)).append('|').append(active == null ? "-" : active.getId() + data.getMastery(active));
        if (!key.toString().equals(drawn)) {
            drawn = key.toString();
            paint(data, now, ratio, ch);
        }
        canvas.draw(g, x, y, W + 4, ch);
    }

    private static String cooldownStep(MagicData data, Spell spell, long now) {
        int remaining = data.getCooldownRemaining(spell, now);
        int total = data.getCooldownTotal(spell);
        if (remaining <= 0 || total <= 0) {
            return "0";
        }
        return Math.round(remaining * 60f / total) + "/" + (int) Math.ceil(remaining / 20.0);
    }

    private void paint(MagicData data, long now, float ratio, int ch) {
        java.awt.image.BufferedImage[] out = new java.awt.image.BufferedImage[1];
        java.awt.Graphics2D g = canvas.begin(out, W + 4, ch);
        double scale = canvas.scale();
        g.scale(scale, scale);
        float bx = 1, by = ch - BAND_H - 1;
        HudPaint.band(g, bx, by, W, BAND_H, 0.88f);
        for (int i = 0; i < MagicData.SLOT_COUNT; i++) {
            float cx = bx + 13 + i * 18;
            float cy = by + 11.5f;
            boolean activeSlot = i == data.getActiveSlot();
            float r = activeSlot ? 8.4f : 7.6f;
            HudPaint.socket(g, cx, cy, r, activeSlot);
            Spell spell = data.getSlot(i);
            if (spell == null) {
                HudPaint.emptySlot(g, cx, cy, r);
                continue;
            }
            int remaining = data.getCooldownRemaining(spell, now);
            int total = data.getCooldownTotal(spell);
            HudPaint.icon(g, SpellIcons.texture(spell), cx, cy, r - 0.6f, scale, false);
            if (remaining > 0 && total > 0) {
                HudPaint.cooldown(g, cx, cy, r - 0.6f, remaining / (float) total, String.valueOf((int) Math.ceil(remaining / 20.0)));
            }
            if (activeSlot) {
                java.awt.geom.Path2D tri = new java.awt.geom.Path2D.Float();
                tri.moveTo(cx - 2f, by - 0.2f);
                tri.lineTo(cx + 2f, by - 0.2f);
                tri.lineTo(cx, by + 2.2f);
                tri.closePath();
                g.setColor(HudPaint.GOLD_LIGHT);
                g.fill(tri);
            }
        }
        HudPaint.gem(g, bx + 7, by + 24.5f, 3f, new java.awt.Color(150, 210, 255), new java.awt.Color(30, 70, 170));
        HudPaint.bar(g, bx + 12, by + 22.5f, W - 17, 4, ratio, new java.awt.Color(140, 200, 255), new java.awt.Color(80, 140, 230), new java.awt.Color(36, 76, 170), -1);

        float rowY = by - 12.5f;
        float right = bx + W - 1;
        java.util.List<Spell> abilities = abilities(data);
        for (int k = 0; k < abilities.size(); k++) {
            Spell ability = abilities.get(k);
            float cx = right - 6 - k * 15;
            float cy = rowY + 5.5f;
            int remaining = data.getCooldownRemaining(ability, now);
            int total = data.getCooldownTotal(ability);
            HudPaint.socket(g, cx, cy, 5.6f, false);
            HudPaint.icon(g, SpellIcons.texture(ability), cx, cy, 5.1f, scale, remaining > 0);
            if (remaining > 0 && total > 0) {
                HudPaint.cooldown(g, cx, cy, 5.1f, remaining / (float) total, String.valueOf((int) Math.ceil(remaining / 20.0)));
            }
            HudPaint.keycap(g, keyFor(ability), cx - 7.6f, cy + 1.4f, 5f);
        }
        float nameRight = right - abilities.size() * 15 - 2;
        Spell active = data.getActiveSpell();
        if (active != null) {
            String name = active.getDisplayName().getString();
            float size = 7f;
            int pips = active.getMaxMastery();
            float pipsW = pips * 3.2f;
            float maxText = nameRight - bx - 2 - 12 - pipsW;
            while (HudPaint.textWidth(g, name, com.gabriel.hogwartsmod.client.gui.HiRes.Style.BOLD, size) > maxText && name.length() > 3) {
                name = name.substring(0, name.length() - 2) + "…";
                name = name.replace("……", "…");
            }
            float tw = HudPaint.textWidth(g, name, com.gabriel.hogwartsmod.client.gui.HiRes.Style.BOLD, size);
            float rw = tw + 12 + pipsW;
            HudPaint.ribbon(g, bx + 1, rowY, rw, 11);
            HudPaint.text(g, name, com.gabriel.hogwartsmod.client.gui.HiRes.Style.BOLD, size, bx + 5, rowY + 8f, HudPaint.INK);
            int mastery = data.getMastery(active);
            for (int p = 0; p < pips; p++) {
                float px = bx + 6 + tw + 2 + p * 3.2f;
                java.awt.geom.Path2D d = new java.awt.geom.Path2D.Float();
                d.moveTo(px, rowY + 3.6f);
                d.lineTo(px + 1.2f, rowY + 5.5f);
                d.lineTo(px, rowY + 7.4f);
                d.lineTo(px - 1.2f, rowY + 5.5f);
                d.closePath();
                g.setColor(p < mastery ? HudPaint.GOLD : new java.awt.Color(150, 108, 46, 90));
                g.fill(d);
            }
        }
        g.dispose();
        canvas.end(out[0]);
    }

    // -- Vassoura

    private final com.gabriel.hogwartsmod.client.gui.HiRes.Canvas broomCanvas = new com.gabriel.hogwartsmod.client.gui.HiRes.Canvas();
    private String broomDrawn = "";

    private void renderBroom(Minecraft mc, GuiGraphics gg, com.gabriel.hogwartsmod.entity.FlyingMount broom, int x, int height) {
        boolean pilot = broom.getControllingPassenger() == mc.player;
        java.util.List<String[]> rows = new java.util.ArrayList<>();
        if (pilot) {
            rows.add(new String[]{ModKeys.SPELL_MODIFIER.getTranslatedKeyMessage().getString(), "hud.hogwartsmod.broom_boost"});
            rows.add(new String[]{mc.options.keyShift.getTranslatedKeyMessage().getString(), "hud.hogwartsmod.broom_down"});
            rows.add(new String[]{mc.options.keyJump.getTranslatedKeyMessage().getString(), broom.upKey()});
            if (broom.showsTurnKeys()) {
                rows.add(new String[]{mc.options.keyLeft.getTranslatedKeyMessage().getString() + "/" + mc.options.keyRight.getTranslatedKeyMessage().getString(), "hud.hogwartsmod.broom_turn"});
            }
        }
        rows.add(new String[]{ModKeys.BROOM_DISMOUNT.getTranslatedKeyMessage().getString(), broom.dismountKey()});
        float ratio = Math.max(0, Math.min(1, broom.getStamina() / broom.getMaxStamina()));
        boolean boosting = broom.isBoostPose();
        int ch = 20 + 12 + rows.size() * 11 + 2;
        double scale = broomCanvas.scale();
        StringBuilder key = new StringBuilder().append(scale).append(boosting).append(Math.round(ratio * W * scale));
        for (String[] row : rows) {
            key.append('|').append(row[0]).append(row[1]);
        }
        if (!key.toString().equals(broomDrawn)) {
            broomDrawn = key.toString();
            java.awt.image.BufferedImage[] out = new java.awt.image.BufferedImage[1];
            java.awt.Graphics2D g = broomCanvas.begin(out, W + 4, ch);
            g.scale(scale, scale);
            float bx = 1, by = ch - 13;
            HudPaint.band(g, bx, by, W, 12, 0.88f);
            HudPaint.gem(g, bx + 7, by + 6, 2.6f, new java.awt.Color(255, 226, 130), new java.awt.Color(176, 110, 20));
            HudPaint.bar(g, bx + 12, by + 4, W - 17, 4, ratio, new java.awt.Color(255, 226, 120), new java.awt.Color(230, 180, 60), new java.awt.Color(170, 110, 24), -1);
            float rowY = by - 12;
            String title = net.minecraft.network.chat.Component.translatable("hud.hogwartsmod.broom_stamina").getString();
            float tw = HudPaint.textWidth(g, title, com.gabriel.hogwartsmod.client.gui.HiRes.Style.BOLD, 7f);
            HudPaint.ribbon(g, bx + 1, rowY, tw + 12, 11);
            HudPaint.text(g, title, com.gabriel.hogwartsmod.client.gui.HiRes.Style.BOLD, 7f, bx + 5, rowY + 8f, HudPaint.INK);
            float y = rowY - 11;
            for (String[] row : rows) {
                String label = net.minecraft.network.chat.Component.translatable(row[1]).getString();
                String k = row[0].replace(" esquerdo", " esq.").replace(" direito", " dir.");
                boolean lit = row[1].endsWith("boost") && boosting;
                float kw = HudPaint.keycapWidth(g, k, 7f);
                float lw = HudPaint.textWidth(g, label, com.gabriel.hogwartsmod.client.gui.HiRes.Style.REGULAR, 6.6f);
                java.awt.geom.RoundRectangle2D pill = new java.awt.geom.RoundRectangle2D.Float(bx + 1, y, kw + lw + 8, 9, 6, 6);
                g.setColor(new java.awt.Color(38, 24, 14, 190));
                g.fill(pill);
                g.setStroke(new java.awt.BasicStroke(0.5f));
                g.setColor(lit ? HudPaint.GOLD_LIGHT : new java.awt.Color(150, 108, 46, 170));
                g.draw(pill);
                HudPaint.keycap(g, k, bx + 2, y + 1, 7f);
                HudPaint.text(g, label, com.gabriel.hogwartsmod.client.gui.HiRes.Style.REGULAR, 6.6f, bx + 5 + kw, y + 6.8f,
                        lit ? HudPaint.GOLD_LIGHT : HudPaint.CREAM);
                y -= 11;
            }
            g.dispose();
            broomCanvas.end(out[0]);
        }
        broomCanvas.draw(gg, x, height - MARGIN + 1 - ch, W + 4, ch);
    }

    private static java.util.List<Spell> abilities(MagicData data) {
        java.util.List<Spell> list = new java.util.ArrayList<>();
        for (Spell spell : com.gabriel.hogwartsmod.spell.Spells.all()) {
            if (spell.isAbility() && data.knows(spell)) {
                list.add(spell);
            }
        }
        return list;
    }

    private static String keyFor(Spell ability) {
        return (ability == com.gabriel.hogwartsmod.spell.Spells.APARATACAO ? ModKeys.APPARATE : ModKeys.DODGE)
                .getTranslatedKeyMessage().getString();
    }
}
