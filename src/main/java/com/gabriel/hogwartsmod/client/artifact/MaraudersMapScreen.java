package com.gabriel.hogwartsmod.client.artifact;

import com.gabriel.hogwartsmod.artifact.MapPhrasePacket;
import com.gabriel.hogwartsmod.artifact.MaraudersMapItem;
import com.gabriel.hogwartsmod.client.gui.HiRes;
import com.gabriel.hogwartsmod.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.lwjgl.glfw.GLFW;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class MaraudersMapScreen extends Screen {
    private static final int RADIUS = 24;
    private static final int INK = 0xFF3A2414;
    private static final Color INK_C = new Color(58, 36, 20);
    private static final int REVEAL = 30;
    private static final Map<UUID, Deque<Step>> TRAILS = new HashMap<>();

    private enum Cell { UNKNOWN, FLOOR, RAISED, WALL, WATER, DROP }

    private record Step(double x, double z, float yaw, boolean left) {
    }

    private final InteractionHand hand;
    private final HiRes.Canvas paper = new HiRes.Canvas();
    private final HiRes.Canvas terrain = new HiRes.Canvas();
    private final HiRes.Canvas marks = new HiRes.Canvas();
    private EditBox phrase;
    private boolean open;
    private int animTick = -1000;
    private boolean closing;
    private int ticks;
    private int terrainAt = -1000;
    private int marksAt = -1000;
    private double centerX, centerZ;
    private int insultUntil = -1;
    private int left, top, w, h, mapX, mapY, mapW, mapH;

    public MaraudersMapScreen(InteractionHand hand) {
        super(Component.translatable("item.hogwartsmod.mapa_maroto"));
        this.hand = hand;
    }

    public static void open(InteractionHand hand) {
        Minecraft.getInstance().setScreen(new MaraudersMapScreen(hand));
    }

    @Override
    protected void init() {
        h = Math.min(height - 12, 250);
        w = Math.min(width - 16, Math.round(h * 1.2f));
        left = (width - w) / 2;
        top = (height - h) / 2;
        mapX = left + 10;
        mapY = top + 36;
        mapW = w - 20;
        mapH = h - 36 - 26;
        Player player = Minecraft.getInstance().player;
        open = player != null && MaraudersMapItem.isOpen(player.getItemInHand(hand));
        if (open && animTick < 0) {
            animTick = -REVEAL;
        }
        phrase = new EditBox(font, left + 24, top + h - 18, w - 48, 10, Component.empty());
        phrase.setBordered(false);
        phrase.setMaxLength(60);
        phrase.setTextColor(INK);
        phrase.setTextColorUneditable(INK);
        addRenderableWidget(phrase);
        setInitialFocus(phrase);
        paintPaper();
        terrainAt = -1000;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        ticks++;
        phrase.tick();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !(mc.player.getItemInHand(hand).getItem() instanceof MaraudersMapItem)) {
            onClose();
            return;
        }
        if (mc.level != null) {
            for (Player p : mc.level.players()) {
                Deque<Step> trail = TRAILS.computeIfAbsent(p.getUUID(), id -> new ArrayDeque<>());
                Step last = trail.peekLast();
                if (last == null || Math.hypot(last.x() - p.getX(), last.z() - p.getZ()) > 0.75) {
                    trail.addLast(new Step(p.getX(), p.getZ(), p.getYRot(), last == null || !last.left()));
                    while (trail.size() > 6) {
                        trail.removeFirst();
                    }
                }
            }
        }
        if (closing && ticks - animTick > REVEAL) {
            closing = false;
            open = false;
        }
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if ((key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) && !phrase.getValue().isBlank()) {
            submit(phrase.getValue());
            phrase.setValue("");
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        return phrase.keyPressed(key, scan, mods) || phrase.canConsumeInput() || super.keyPressed(key, scan, mods);
    }

    private void submit(String text) {
        boolean wantsOpen = MaraudersMapItem.isOpenPhrase(text);
        boolean wantsClose = MaraudersMapItem.isClosePhrase(text);
        Minecraft mc = Minecraft.getInstance();
        if (wantsOpen && !open) {
            ModNetwork.CHANNEL.sendToServer(new MapPhrasePacket(hand, text));
            open = true;
            closing = false;
            animTick = ticks;
            terrainAt = -1000;
            insultUntil = -1;
        } else if (wantsClose && open && !closing) {
            ModNetwork.CHANNEL.sendToServer(new MapPhrasePacket(hand, text));
            closing = true;
            animTick = ticks;
        } else if (!wantsOpen && !wantsClose && !open) {
            insultUntil = ticks + 120;
            if (mc.player != null) {
                mc.player.playSound(net.minecraft.sounds.SoundEvents.BOOK_PAGE_TURN, 0.8f, 0.6f);
            }
        }
    }

    // -- Desenho

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        paper.draw(g, left, top, w, h);
        float t = ticks + partialTick;
        float reveal;
        if (!open) {
            reveal = 0;
        } else if (closing) {
            reveal = 1 - Mth.clamp((t - animTick) / REVEAL, 0, 1);
        } else {
            reveal = Mth.clamp((t - animTick) / REVEAL, 0, 1);
        }
        Minecraft mc = Minecraft.getInstance();
        if (reveal > 0 && mc.player != null) {
            if (ticks - terrainAt >= 40 || Math.hypot(mc.player.getX() - centerX, mc.player.getZ() - centerZ) > 3) {
                terrainAt = ticks;
                centerX = mc.player.getX();
                centerZ = mc.player.getZ();
                paintTerrain(mc.level, mc.player);
            }
            if (ticks - marksAt >= 2) {
                marksAt = ticks;
                paintMarks(mc.level, mc.player);
            }
            float ease = 1 - (1 - reveal) * (1 - reveal);
            int rw = Math.round(mapW * ease);
            int rh = Math.round(mapH * ease);
            int cx = mapX + mapW / 2;
            int cy = mapY + mapH / 2;
            g.enableScissor(cx - rw / 2, cy - rh / 2, cx + rw / 2 + 1, cy + rh / 2 + 1);
            terrain.draw(g, mapX, mapY, mapW, mapH);
            if (reveal > 0.55f) {
                marks.draw(g, mapX, mapY, mapW, mapH);
            }
            g.disableScissor();
            if (reveal > 0.3f) {
                int alpha = Math.round(Mth.clamp((reveal - 0.3f) / 0.7f, 0, 1) * 255);
                int ink = (alpha << 24) | (INK & 0xFFFFFF);
                HiRes.centered(g, Component.translatable("screen.hogwartsmod.mapa.header1").getString(), HiRes.Style.ITALIC, 7f, left + w / 2f, top + 8, ink);
                HiRes.centered(g, Component.translatable("screen.hogwartsmod.mapa.header2").getString(), HiRes.Style.ITALIC, 7f, left + w / 2f, top + 15.5f, ink);
                HiRes.centered(g, Component.translatable("screen.hogwartsmod.mapa.title").getString(), HiRes.Style.BOLD, 10f, left + w / 2f, top + 23, ink);
            }
        } else if (insultUntil > ticks) {
            float a = Mth.clamp(Math.min((t - (insultUntil - 120)) / 15f, (insultUntil - t) / 15f), 0, 1);
            int ink = (Math.round(a * 255) << 24) | (INK & 0xFFFFFF);
            float y = top + h / 2f - 22;
            for (String line : HiRes.wrap(Component.translatable("screen.hogwartsmod.mapa.insult").getString(), HiRes.Style.ITALIC, w - 60)) {
                HiRes.centered(g, line, HiRes.Style.ITALIC, 8.5f, left + w / 2f, y, ink);
                y += 11;
            }
        } else {
            HiRes.centered(g, Component.translatable("screen.hogwartsmod.mapa.blank").getString(), HiRes.Style.ITALIC, 7.5f,
                    left + w / 2f, top + h / 2f - 4, 0x553A2414);
        }
        String hint = Component.translatable(open && !closing ? "screen.hogwartsmod.mapa.hint_close" : "screen.hogwartsmod.mapa.hint_open").getString();
        if (phrase.getValue().isEmpty()) {
            HiRes.text(g, hint, HiRes.Style.ITALIC, 7f, left + 24, top + h - 18.5f, 0x803A2414);
        }
        g.fill(left + 22, top + h - 8, left + w - 22, top + h - 7, 0x663A2414);
        super.render(g, mouseX, mouseY, partialTick);
    }

    private void paintPaper() {
        BufferedImage[] out = new BufferedImage[1];
        Graphics2D g = paper.begin(out, w, h);
        double s = paper.scale();
        g.scale(s, s);
        Random random = new Random(7);
        g.setPaint(new GradientPaint(0, 0, new Color(236, 220, 178), w, h, new Color(214, 190, 140)));
        g.fill(new Rectangle2D.Float(0, 0, w, h));
        for (int i = 0; i < 9; i++) {
            float x = random.nextFloat() * w;
            float y = random.nextFloat() * h;
            float r = 10 + random.nextFloat() * 26;
            for (int k = 0; k < 5; k++) {
                float rr = r * (0.5f + random.nextFloat() * 0.6f);
                float ox = (random.nextFloat() - 0.5f) * r;
                float oy = (random.nextFloat() - 0.5f) * r;
                g.setColor(new Color(150, 110, 60, 4 + random.nextInt(6)));
                g.fill(new Ellipse2D.Float(x + ox - rr, y + oy - rr * 0.8f, rr * 2, rr * 1.6f));
            }
        }
        for (int i = 1; i < 3; i++) {
            float x = w * i / 3f;
            g.setPaint(new GradientPaint(x - 3, 0, new Color(120, 86, 40, 0), x, 0, new Color(120, 86, 40, 50), true));
            g.fill(new Rectangle2D.Float(x - 3, 0, 6, h));
            g.setColor(new Color(255, 248, 226, 70));
            g.fill(new Rectangle2D.Float(x + 0.3f, 0, 0.6f, h));
        }
        g.setColor(new Color(120, 86, 40, 50));
        g.fill(new Rectangle2D.Float(0, h / 2f - 0.4f, w, 0.8f));
        g.setPaint(new GradientPaint(0, 0, new Color(90, 60, 25, 70), 14, 0, new Color(90, 60, 25, 0)));
        g.fill(new Rectangle2D.Float(0, 0, 14, h));
        g.setPaint(new GradientPaint(w, 0, new Color(90, 60, 25, 70), w - 14, 0, new Color(90, 60, 25, 0)));
        g.fill(new Rectangle2D.Float(w - 14, 0, 14, h));
        g.setColor(new Color(58, 36, 20, 170));
        g.setStroke(new BasicStroke(0.8f));
        g.draw(new Rectangle2D.Float(4, 4, w - 8, h - 8));
        g.setStroke(new BasicStroke(0.35f));
        g.draw(new Rectangle2D.Float(6, 6, w - 12, h - 12));
        g.setColor(new Color(110, 76, 40));
        g.setStroke(new BasicStroke(0.6f));
        g.draw(new Rectangle2D.Float(0.3f, 0.3f, w - 0.6f, h - 0.6f));
        g.dispose();
        paper.end(out[0]);
    }

    private Cell classify(ClientLevel level, int x, int fy, int z) {
        BlockPos base = new BlockPos(x, fy, z);
        if (!level.hasChunkAt(base)) {
            return Cell.UNKNOWN;
        }
        boolean feet = solid(level, base);
        boolean head = solid(level, base.above());
        if (head && (feet || solid(level, base.above(2)))) {
            return Cell.WALL;
        }
        if (level.getFluidState(base).is(FluidTags.WATER) || level.getFluidState(base.below()).is(FluidTags.WATER)) {
            return Cell.WATER;
        }
        if (feet || head) {
            return Cell.RAISED;
        }
        for (int d = 1; d <= 3; d++) {
            if (solid(level, base.below(d))) {
                return Cell.FLOOR;
            }
            if (level.getFluidState(base.below(d)).is(FluidTags.WATER)) {
                return Cell.WATER;
            }
        }
        return Cell.DROP;
    }

    private static boolean solid(ClientLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.blocksMotion();
    }

    private void paintTerrain(ClientLevel level, Player player) {
        int n = RADIUS * 2 + 1;
        int px = Mth.floor(player.getX());
        int pz = Mth.floor(player.getZ());
        int fy = Mth.floor(player.getY() + 0.1);
        Cell[][] grid = new Cell[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                grid[i][j] = classify(level, px - RADIUS + i, fy, pz - RADIUS + j);
            }
        }
        BufferedImage[] out = new BufferedImage[1];
        Graphics2D g = terrain.begin(out, mapW, mapH);
        double s = terrain.scale();
        g.scale(s, s);
        float cell = Math.min(mapW, mapH) / (float) (n - 8);
        float ox = mapW / 2f - (float) (player.getX() - (px - RADIUS)) * cell;
        float oz = mapH / 2f - (float) (player.getZ() - (pz - RADIUS)) * cell;
        Random random = new Random(px * 31L + pz);
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                float x = ox + i * cell;
                float y = oz + j * cell;
                if (x < -cell || y < -cell || x > mapW || y > mapH) {
                    continue;
                }
                switch (grid[i][j]) {
                    case WALL -> {
                        g.setColor(new Color(58, 36, 20, 40));
                        g.fill(new Rectangle2D.Float(x, y, cell, cell));
                        g.setColor(new Color(58, 36, 20, 90));
                        g.setStroke(new BasicStroke(cell * 0.12f));
                        g.draw(new Line2D.Float(x, y + cell, x + cell, y));
                    }
                    case WATER -> {
                        if ((i + j) % 2 == 0) {
                            g.setColor(new Color(58, 36, 20, 85));
                            g.setStroke(new BasicStroke(cell * 0.12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                            Path2D wave = new Path2D.Float();
                            wave.moveTo(x, y + cell * 0.55f);
                            wave.quadTo(x + cell * 0.5f, y + cell * 0.25f, x + cell, y + cell * 0.55f);
                            g.draw(wave);
                        }
                    }
                    case DROP -> {
                        g.setColor(new Color(58, 36, 20, 130));
                        float r = cell * 0.14f;
                        for (int k = 0; k < 3; k++) {
                            g.fill(new Ellipse2D.Float(x + random.nextFloat() * (cell - r), y + random.nextFloat() * (cell - r), r, r));
                        }
                    }
                    case RAISED -> {
                        g.setColor(new Color(58, 36, 20, 55));
                        g.fill(new Ellipse2D.Float(x + cell * 0.35f, y + cell * 0.35f, cell * 0.3f, cell * 0.3f));
                    }
                    default -> {
                    }
                }
            }
        }
        g.setColor(new Color(58, 36, 20, 210));
        g.setStroke(new BasicStroke(Math.max(0.5f, cell * 0.22f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (grid[i][j] != Cell.WALL) {
                    continue;
                }
                float x = ox + i * cell;
                float y = oz + j * cell;
                if (i + 1 < n && edge(grid[i + 1][j])) {
                    g.draw(new Line2D.Float(x + cell, y, x + cell, y + cell));
                }
                if (i > 0 && edge(grid[i - 1][j])) {
                    g.draw(new Line2D.Float(x, y, x, y + cell));
                }
                if (j + 1 < n && edge(grid[i][j + 1])) {
                    g.draw(new Line2D.Float(x, y + cell, x + cell, y + cell));
                }
                if (j > 0 && edge(grid[i][j - 1])) {
                    g.draw(new Line2D.Float(x, y, x + cell, y));
                }
            }
        }
        g.dispose();
        terrain.end(out[0]);
    }

    private static boolean edge(Cell c) {
        return c != Cell.WALL && c != Cell.UNKNOWN;
    }

    private void paintMarks(ClientLevel level, Player self) {
        BufferedImage[] out = new BufferedImage[1];
        Graphics2D g = marks.begin(out, mapW, mapH);
        double s = marks.scale();
        g.scale(s, s);
        int n = RADIUS * 2 + 1;
        float cell = Math.min(mapW, mapH) / (float) (n - 8);
        for (Player p : level.players()) {
            double dx = p.getX() - self.getX();
            double dz = p.getZ() - self.getZ();
            if (Math.abs(dx) > RADIUS || Math.abs(dz) > RADIUS) {
                continue;
            }
            Deque<Step> trail = TRAILS.get(p.getUUID());
            if (trail != null) {
                int k = 0;
                int size = trail.size();
                for (Step step : trail) {
                    k++;
                    float alpha = k / (float) size;
                    foot(g, step, self, cell, alpha * 0.9f);
                }
            }
            float x = mapW / 2f + (float) dx * cell;
            float y = mapH / 2f + (float) dz * cell;
            String name = p.getName().getString();
            float size = 6.2f;
            float tw = (float) HiRes.font(HiRes.Style.ITALIC, size).getStringBounds(name, g.getFontRenderContext()).getWidth();
            float bw = tw + 8;
            float bx = x - bw / 2;
            float by = y + cell * 1.2f;
            Path2D ribbon = new Path2D.Float();
            ribbon.moveTo(bx, by);
            ribbon.lineTo(bx + bw, by);
            ribbon.lineTo(bx + bw - 2, by + 3.5f);
            ribbon.lineTo(bx + bw, by + 7);
            ribbon.lineTo(bx, by + 7);
            ribbon.lineTo(bx + 2, by + 3.5f);
            ribbon.closePath();
            g.setColor(new Color(244, 232, 200, 235));
            g.fill(ribbon);
            g.setColor(new Color(58, 36, 20, 200));
            g.setStroke(new BasicStroke(0.45f));
            g.draw(ribbon);
            g.setFont(HiRes.font(HiRes.Style.ITALIC, size));
            g.drawString(name, bx + 4, by + 5.4f);
        }
        g.dispose();
        marks.end(out[0]);
    }

    private void foot(Graphics2D g, Step step, Player self, float cell, float alpha) {
        double yaw = Math.toRadians(step.yaw());
        double side = step.left() ? -0.16 : 0.16;
        double wx = step.x() + Math.cos(yaw) * side;
        double wz = step.z() + Math.sin(yaw) * side;
        float x = mapW / 2f + (float) (wx - self.getX()) * cell;
        float y = mapH / 2f + (float) (wz - self.getZ()) * cell;
        AffineTransform old = g.getTransform();
        g.translate(x, y);
        g.rotate(yaw);
        float u = cell * 0.32f;
        g.setColor(new Color(58, 36, 20, Math.round(alpha * 230)));
        g.fill(new Ellipse2D.Float(-u * 0.45f, -u * 0.2f, u * 0.9f, u * 1.15f));
        g.fill(new Ellipse2D.Float(-u * 0.35f, -u * 1.2f, u * 0.7f, u * 0.75f));
        for (int t = 0; t < 3; t++) {
            float tx = -u * 0.38f + t * u * 0.34f;
            g.fill(new Ellipse2D.Float(tx, u * 1.05f, u * 0.26f, u * 0.26f));
        }
        g.setTransform(old);
    }

    @Override
    public void removed() {
        paper.close();
        terrain.close();
        marks.close();
        super.removed();
    }
}
