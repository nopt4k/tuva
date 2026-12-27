package com.tuvachronicles.client;

import com.tuvachronicles.world.TuvaEra;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.Random;

public class EraAtmosphereRenderer {
    private static final Random RNG = new Random();
    private static final int[] VORTEX_PALETTE = {0x00F0FF, 0xFF28B8, 0xFFD54F, 0x7C4DFF, 0x00E676, 0xFF6E40, 0x40C4FF};

    public static void render(DrawContext ctx, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;
        int w = client.getWindow().getScaledWidth(), h = client.getWindow().getScaledHeight();
        TuvaEra era = TuvaEra.byIndex(ClientAtmosphereState.eraIndex);

        if (era.overlayTintArgb != 0) ctx.fill(0, 0, w, h, era.overlayTintArgb);
        // Warm amber beer intoxication glow & sway edge vignette!
        if (ClientAtmosphereState.drunkLevel > 0.05f) {
            float d = ClientAtmosphereState.drunkLevel;
            int a = Math.min(115, (int) (d * 95)) << 24;
            ctx.fill(0, 0, w, h, a | 0xD88A18);
            int border = Math.max(8, (int) (h * 0.08 * d));
            int ba = Math.min(150, (int) (d * 130)) << 24;
            ctx.fill(0, 0, w, border, ba | 0x4A2600);
            ctx.fill(0, h - border, w, h, ba | 0x4A2600);
        }

        if (era.cyberLevel > 0.2f || ClientAtmosphereState.cyberGlitch > 0.05f) {
            float lvl = Math.max(era.cyberLevel, ClientAtmosphereState.cyberGlitch);
            int neonAlpha = (int) (45 * lvl) << 24;
            ctx.fill(0, 0, w, 4, neonAlpha | 0x00F0FF);
            ctx.fill(0, h - 4, w, h, neonAlpha | 0xFF14CC);
            int offset = (ClientAtmosphereState.clientTick * 2) % 8;
            int scanColor = ((int) (16 * lvl) << 24);
            for (int y = offset; y < h; y += 8) ctx.fill(0, y, w, y + 1, scanColor);
            if (ClientAtmosphereState.cyberGlitch > 0.05f) {
                int bars = 4 + (int) (ClientAtmosphereState.cyberGlitch * 10);
                for (int i = 0; i < bars; i++) {
                    int gy = RNG.nextInt(Math.max(1, h)), gh = 2 + RNG.nextInt(8);
                    ctx.fill(0, gy, w, Math.min(h, gy + gh), (i % 2 == 0) ? 0x6600FFFF : 0x66FF00CC);
                }
            }
        }

        // COLORFUL TEMPORAL VORTEX ANIMATION ON ERA TRANSITION!
        if (ClientAtmosphereState.timeJumpFlash > 0.01f) {
            float p = Math.min(1.0f, ClientAtmosphereState.timeJumpFlash);
            int baseAlpha = Math.min(220, (int) (p * 195)) << 24;
            ctx.fill(0, 0, w, h, baseAlpha | (era.transitionColorRgb & 0xFFFFFF));
            int tick = ClientAtmosphereState.clientTick;
            for (int i = 0; i < 16; i++) {
                int rgb = VORTEX_PALETTE[(i + tick / 2) % VORTEX_PALETTE.length];
                int bandAlpha = Math.min(230, (int) (p * 210)) << 24;
                int bh = Math.max(4, h / 16);
                int by = ((i * bh) + (tick * 9)) % Math.max(1, h);
                int bxOffset = (int) (Math.sin(tick * 0.25 + i * 0.8) * w * 0.15);
                int bw = (int) (w * (0.35 + 0.55 * p));
                int bx = Math.max(0, (w - bw) / 2 + bxOffset);
                ctx.fill(bx, by, Math.min(w, bx + bw), Math.min(h, by + Math.max(3, (int) (bh * 0.55 * p))), bandAlpha | rgb);
            }
            int cx = w / 2, cy = h / 2;
            for (int k = 0; k < 28; k++) {
                double ang = (k * 0.45) + tick * 0.18;
                double rad = (1.15 - p * 0.85) * Math.min(w, h) * (0.25 + (k % 5) * 0.14);
                int px = cx + (int) (Math.cos(ang) * rad), py = cy + (int) (Math.sin(ang) * rad), sz = 4 + (k % 4) * 3;
                ctx.fill(px - sz, py - sz, px + sz, py + sz, (Math.min(255, (int) (p * 245)) << 24) | VORTEX_PALETTE[k % VORTEX_PALETTE.length]);
            }
            if (p > 0.65f) ctx.fill(0, 0, w, h, (Math.min(235, (int) ((p - 0.65f) / 0.35f * 230)) << 24) | 0xFFFFFF);
        }

        if (ClientAtmosphereState.thunderFlash > 0.01f) ctx.fill(0, 0, w, h, (Math.min(200, (int) (ClientAtmosphereState.thunderFlash * 195)) << 24) | 0xFFE6FF);
        if (ClientAtmosphereState.victoryWhite > 0.01f) ctx.fill(0, 0, w, h, (Math.min(255, (int) (Math.min(1.0f, ClientAtmosphereState.victoryWhite) * 255)) << 24) | 0xFFFFFF);
        if (!client.options.hudHidden && era != TuvaEra.HOME) renderQuestHud(ctx, client.textRenderer, era);
    }

    private static void renderQuestHud(DrawContext ctx, TextRenderer tr, TuvaEra era) {
        int x = 8, y = 8, boxW = 290, boxH = 56;
        ctx.fill(x, y, x + boxW, y + boxH, 0xB40E1018);
        ctx.fill(x, y, x + 3, y + boxH, era.transitionColorRgb | 0xFF000000);
        ctx.drawTextWithShadow(tr, era.title, x + 8, y + 6, 0xFFFFD54F);
        String waveText = ClientAtmosphereState.eraComplete
                ? (era == TuvaEra.INTERDIMENSIONAL_VOID ? "§a✔ ЧАСЫ ПОЧИНЕНЫ! (ПКМ по Часам — ДОМОЙ!)" : "§a✔ Эпоха пройдена! (ПКМ по Часам)")
                : "Волна: " + ClientAtmosphereState.wave + "/" + ClientAtmosphereState.totalWaves + "  •  " + ClientAtmosphereState.statusLine;
        ctx.drawTextWithShadow(tr, waveText, x + 8, y + 21, 0xFFE0E0E0);
        String sideText = (era == TuvaEra.INTERDIMENSIONAL_VOID)
                ? "§d⚡ МЕЖПРОСТРАНСТВО: Выживите 10 волн всех эпох!"
                : "Доп. квесты: " + ClientAtmosphereState.sideDone + "/" + ClientAtmosphereState.sideTarget
                  + (ClientAtmosphereState.sideDone >= ClientAtmosphereState.sideTarget ? " §a(Все 5/5!)" : " §7(реликвия, ритуал, житель, кафе, засада)");
        ctx.drawTextWithShadow(tr, sideText, x + 8, y + 37, 0xFF81D4FA);
    }
}
