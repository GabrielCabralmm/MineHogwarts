package com.gabriel.hogwartsmod.client;

import com.gabriel.hogwartsmod.client.gui.HiRes;
import net.minecraft.resources.ResourceLocation;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public final class HudPaint {
    public static final Color INK = new Color(58, 36, 20);
    public static final Color CREAM = new Color(240, 226, 192);
    public static final Color GOLD = new Color(214, 166, 60);
    public static final Color GOLD_LIGHT = new Color(250, 222, 140);
    public static final Color GOLD_DARK = new Color(122, 82, 26);
    public static final Color LEATHER = new Color(70, 44, 26);
    public static final Color LEATHER_DARK = new Color(38, 24, 14);
    private static final Map<String, BufferedImage> ICONS = new HashMap<>();

    private HudPaint() {
    }

    // -- Peças

    public static void band(Graphics2D g, float x, float y, float w, float h, float alpha) {
        RoundRectangle2D outer = new RoundRectangle2D.Float(x, y, w, h, h * 0.55f, h * 0.55f);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g.setColor(new Color(0, 0, 0, 70));
        g.fill(new RoundRectangle2D.Float(x + 0.4f, y + 0.8f, w, h, h * 0.55f, h * 0.55f));
        g.setPaint(new GradientPaint(0, y, LEATHER, 0, y + h, LEATHER_DARK));
        g.fill(outer);
        g.setComposite(AlphaComposite.SrcOver);
        g.setStroke(new BasicStroke(0.9f));
        g.setPaint(new GradientPaint(0, y, GOLD_LIGHT, 0, y + h, GOLD_DARK));
        g.draw(new RoundRectangle2D.Float(x + 0.45f, y + 0.45f, w - 0.9f, h - 0.9f, h * 0.5f, h * 0.5f));
        g.setStroke(new BasicStroke(0.35f));
        g.setColor(new Color(214, 166, 60, 120));
        g.draw(new RoundRectangle2D.Float(x + 1.8f, y + 1.8f, w - 3.6f, h - 3.6f, h * 0.38f, h * 0.38f));
        stud(g, x + 2.4f, y + h / 2, 1.1f);
        stud(g, x + w - 2.4f, y + h / 2, 1.1f);
    }

    public static void stud(Graphics2D g, float cx, float cy, float r) {
        Path2D d = new Path2D.Float();
        d.moveTo(cx, cy - r * 1.3f);
        d.lineTo(cx + r, cy);
        d.lineTo(cx, cy + r * 1.3f);
        d.lineTo(cx - r, cy);
        d.closePath();
        g.setPaint(new GradientPaint(cx, cy - r, GOLD_LIGHT, cx, cy + r, GOLD_DARK));
        g.fill(d);
    }

    public static void socket(Graphics2D g, float cx, float cy, float r, boolean active) {
        if (active) {
            g.setPaint(new RadialGradientPaint(cx, cy, r * 1.7f, new float[]{0.55f, 1f},
                    new Color[]{new Color(255, 214, 110, 170), new Color(255, 214, 110, 0)}));
            g.fill(new Ellipse2D.Float(cx - r * 1.7f, cy - r * 1.7f, r * 3.4f, r * 3.4f));
        }
        g.setPaint(new GradientPaint(0, cy - r, new Color(20, 12, 6), 0, cy + r, new Color(64, 42, 24)));
        g.fill(new Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2));
        g.setStroke(new BasicStroke(active ? 1.1f : 0.7f));
        g.setPaint(active ? new GradientPaint(0, cy - r, GOLD_LIGHT, 0, cy + r, GOLD)
                : new GradientPaint(0, cy - r, new Color(150, 110, 56), 0, cy + r, new Color(84, 56, 26)));
        g.draw(new Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2));
    }

    public static void emptySlot(Graphics2D g, float cx, float cy, float r) {
        g.setStroke(new BasicStroke(0.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{1f, 1.2f}, 0));
        g.setColor(new Color(150, 110, 56, 150));
        g.draw(new Ellipse2D.Float(cx - r * 0.62f, cy - r * 0.62f, r * 1.24f, r * 1.24f));
        g.setStroke(new BasicStroke(0.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D plus = new Path2D.Float();
        plus.moveTo(cx - r * 0.28f, cy);
        plus.lineTo(cx + r * 0.28f, cy);
        plus.moveTo(cx, cy - r * 0.28f);
        plus.lineTo(cx, cy + r * 0.28f);
        g.draw(plus);
    }

    public static void icon(Graphics2D g, ResourceLocation texture, float cx, float cy, float r, double scale, boolean dim) {
        int px = Math.max(1, (int) Math.round(r * 2 * scale));
        BufferedImage img = ICONS.computeIfAbsent(texture + "|" + px, k -> scaled(HiRes.loadSource(texture), px));
        if (img == null) {
            return;
        }
        Graphics2D ig = (Graphics2D) g.create();
        if (dim) {
            ig.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.8f));
        }
        ig.translate(cx - r, cy - r);
        ig.scale(1 / scale, 1 / scale);
        ig.drawImage(img, 0, 0, null);
        ig.dispose();
    }

    public static void cooldown(Graphics2D g, float cx, float cy, float r, float fraction, String seconds) {
        Graphics2D cg = (Graphics2D) g.create();
        cg.setClip(new Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2));
        cg.setColor(new Color(16, 10, 6, 150));
        cg.fill(new Arc2D.Float(cx - r * 1.5f, cy - r * 1.5f, r * 3, r * 3, 90, fraction * 360f, Arc2D.PIE));
        cg.dispose();
        double a = Math.toRadians(90 + fraction * 360);
        g.setStroke(new BasicStroke(0.6f));
        g.setColor(new Color(255, 220, 140, 200));
        g.draw(new java.awt.geom.Line2D.Float(cx, cy, cx + (float) Math.cos(a) * r, cy - (float) Math.sin(a) * r));
        outlined(g, seconds, HiRes.Style.BOLD, r * 0.95f, cx, cy, Color.WHITE, true);
    }

    public static void outlined(Graphics2D g, String text, HiRes.Style style, float size, float x, float y, Color color, boolean center) {
        java.awt.Font font = HiRes.font(style, size);
        FontRenderContext frc = g.getFontRenderContext();
        GlyphVector gv = font.createGlyphVector(frc, text);
        Rectangle2D b = gv.getVisualBounds();
        float tx = center ? (float) (x - b.getCenterX()) : x;
        float ty = center ? (float) (y - b.getCenterY()) : y;
        Shape shape = gv.getOutline(tx, ty);
        g.setStroke(new BasicStroke(size * 0.22f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(20, 12, 6, 220));
        g.draw(shape);
        g.setColor(color);
        g.fill(shape);
    }

    public static float textWidth(Graphics2D g, String text, HiRes.Style style, float size) {
        return (float) HiRes.font(style, size).getStringBounds(text, g.getFontRenderContext()).getWidth();
    }

    public static void ribbon(Graphics2D g, float x, float y, float w, float h) {
        float notch = h * 0.42f;
        Path2D p = new Path2D.Float();
        p.moveTo(x, y);
        p.lineTo(x + w, y);
        p.lineTo(x + w - notch, y + h / 2);
        p.lineTo(x + w, y + h);
        p.lineTo(x, y + h);
        p.lineTo(x + notch * 0.6f, y + h / 2);
        p.closePath();
        g.setColor(new Color(0, 0, 0, 60));
        g.fill(p.createTransformedShape(java.awt.geom.AffineTransform.getTranslateInstance(0.3, 0.7)));
        g.setPaint(new GradientPaint(0, y, new Color(246, 234, 204), 0, y + h, new Color(222, 198, 150)));
        g.fill(p);
        g.setStroke(new BasicStroke(0.6f));
        g.setColor(new Color(150, 108, 46));
        g.draw(p);
        g.setStroke(new BasicStroke(0.3f));
        g.setColor(new Color(150, 108, 46, 110));
        g.draw(new java.awt.geom.Line2D.Float(x + notch, y + 1.2f, x + w - notch - 0.4f, y + 1.2f));
        g.draw(new java.awt.geom.Line2D.Float(x + notch, y + h - 1.2f, x + w - notch - 0.4f, y + h - 1.2f));
    }

    public static void bar(Graphics2D g, float x, float y, float w, float h, float fraction, Color light, Color mid, Color dark, float shimmer) {
        RoundRectangle2D track = new RoundRectangle2D.Float(x, y, w, h, h, h);
        g.setPaint(new GradientPaint(0, y, new Color(14, 8, 4), 0, y + h, new Color(44, 28, 16)));
        g.fill(track);
        float fw = Math.max(0, Math.min(1, fraction)) * w;
        if (fw > 0.3f) {
            Graphics2D fg = (Graphics2D) g.create();
            fg.setClip(track);
            RoundRectangle2D fill = new RoundRectangle2D.Float(x, y, Math.max(fw, h), h, h, h);
            fg.setPaint(new GradientPaint(0, y, light, 0, y + h, dark));
            fg.fill(fill);
            fg.setColor(new Color(255, 255, 255, 70));
            fg.fill(new RoundRectangle2D.Float(x + h * 0.3f, y + h * 0.18f, Math.max(0, fw - h * 0.6f), h * 0.28f, h * 0.28f, h * 0.28f));
            if (shimmer >= 0) {
                float sx = x + (fw + h * 3) * shimmer - h * 3;
                fg.setPaint(new GradientPaint(sx, 0, new Color(255, 255, 255, 0), sx + h * 1.5f, 0, new Color(255, 255, 255, 90), true));
                fg.setClip(fill);
                fg.fill(new Rectangle2D.Float(sx, y, h * 3, h));
            }
            fg.setColor(mid.brighter());
            fg.fill(new Rectangle2D.Float(x + fw - 0.5f, y, 0.5f, h));
            fg.dispose();
        }
        g.setStroke(new BasicStroke(0.6f));
        g.setPaint(new GradientPaint(0, y, GOLD_LIGHT, 0, y + h, GOLD_DARK));
        g.draw(new RoundRectangle2D.Float(x - 0.3f, y - 0.3f, w + 0.6f, h + 0.6f, h + 0.6f, h + 0.6f));
        for (int i = 1; i < 4; i++) {
            float tx = x + w * i / 4f;
            g.setColor(new Color(0, 0, 0, 70));
            g.fill(new Rectangle2D.Float(tx - 0.2f, y + 0.5f, 0.4f, h - 1f));
        }
    }

    public static void gem(Graphics2D g, float cx, float cy, float r, Color light, Color dark) {
        Path2D d = new Path2D.Float();
        d.moveTo(cx, cy - r * 1.25f);
        d.lineTo(cx + r, cy);
        d.lineTo(cx, cy + r * 1.25f);
        d.lineTo(cx - r, cy);
        d.closePath();
        g.setPaint(new RadialGradientPaint(cx, cy, r * 2.4f, new float[]{0.3f, 1f}, new Color[]{new Color(light.getRed(), light.getGreen(), light.getBlue(), 120), new Color(light.getRed(), light.getGreen(), light.getBlue(), 0)}));
        g.fill(new Ellipse2D.Float(cx - r * 2.4f, cy - r * 2.4f, r * 4.8f, r * 4.8f));
        g.setPaint(new GradientPaint(cx - r, cy - r, light, cx + r, cy + r, dark));
        g.fill(d);
        g.setStroke(new BasicStroke(0.6f));
        g.setColor(GOLD);
        g.draw(d);
        Path2D shine = new Path2D.Float();
        shine.moveTo(cx - r * 0.15f, cy - r * 0.9f);
        shine.lineTo(cx + r * 0.35f, cy - r * 0.2f);
        shine.lineTo(cx - r * 0.15f, cy - r * 0.05f);
        shine.closePath();
        g.setColor(new Color(255, 255, 255, 170));
        g.fill(shine);
    }

    public static void keycap(Graphics2D g, String key, float x, float y, float h) {
        float w = Math.max(h, textWidth(g, key, HiRes.Style.BOLD, h * 0.72f) + h * 0.5f);
        RoundRectangle2D cap = new RoundRectangle2D.Float(x, y, w, h, h * 0.4f, h * 0.4f);
        g.setColor(new Color(0, 0, 0, 90));
        g.fill(new RoundRectangle2D.Float(x, y + 0.6f, w, h, h * 0.4f, h * 0.4f));
        g.setPaint(new GradientPaint(0, y, new Color(250, 238, 206), 0, y + h, new Color(212, 186, 136)));
        g.fill(cap);
        g.setStroke(new BasicStroke(0.5f));
        g.setColor(GOLD_DARK);
        g.draw(cap);
        java.awt.Font font = HiRes.font(HiRes.Style.BOLD, h * 0.72f);
        GlyphVector gv = font.createGlyphVector(g.getFontRenderContext(), key);
        Rectangle2D b = gv.getVisualBounds();
        g.setColor(INK);
        g.fill(gv.getOutline((float) (x + w / 2 - b.getCenterX()), (float) (y + h / 2 - b.getCenterY())));
    }

    public static float keycapWidth(Graphics2D g, String key, float h) {
        return Math.max(h, textWidth(g, key, HiRes.Style.BOLD, h * 0.72f) + h * 0.5f);
    }

    public static void text(Graphics2D g, String text, HiRes.Style style, float size, float x, float baseline, Color color) {
        g.setFont(HiRes.font(style, size));
        g.setColor(color);
        g.drawString(text, x, baseline);
    }

    private static BufferedImage scaled(BufferedImage src, int size) {
        if (src == null) {
            return null;
        }
        BufferedImage current = src;
        while (current.getWidth() / 2 >= size) {
            current = draw(current, current.getWidth() / 2);
        }
        return draw(current, size);
    }

    private static BufferedImage draw(BufferedImage src, int size) {
        BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, size, size, null);
        g.dispose();
        return out;
    }
}
