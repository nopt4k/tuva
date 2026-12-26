package com.tuvachronicles.client;

import com.tuvachronicles.world.TuvaEra;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.Random;

/**
 * Crash-proof Era Atmosphere & Post-FX Renderer:
 * - Era-specific color grading & edge vignettes (Scythian dust, 1941 gloom, Imperial gold, Shanghai cyberpunk!)
 * - Animated VHS scanlines + glitch bars in Shanghai-2099
 * - Time-Jump chromatic flash & Thunder Rift lightning flashes
 * - Clean dark-themed Co-op Quest HUD overlay
 */
public class EraAtmosphereRenderer {
    private static final Random RNG = new Random();

    public static void render(DrawContext ctx, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        int w = client.getWindow().getScaledWidth();
        int h = client.getWindow().getScaledHeight();
        TuvaEra era = TuvaEra.byIndex(ClientAtmosphereState.eraIndex);

        // 1. Era full-screen color atmosphere tint
        if (era.overlayTintArgb != 0) {
            ctx.fill(0, 0, w, h, era.overlayTintArgb);
        }

        // 2. Cyberpunk Neon Scanlines, Border Glow & VHS Glitches (Shanghai 2099!)
        if (era.cyberLevel > 0.2f || ClientAtmosphereState.cyberGlitch > 0.05f) {
            float lvl = Math.max(era.cyberLevel, ClientAtmosphereState.cyberGlitch);
            // Subtle neon top/bottom bars
            int neonAlpha = (int) (45 * lvl) << 24;
            ctx.fill(0, 0, w, 4, neonAlpha | 0x00F0FF);
            ctx.fill(0, h - 4, w, h, neonAlpha | 0xFF14CC);

            // Moving scanlines
            int offset = (ClientAtmosphereState.clientTick * 2) % 8;
            int scanColor = ((int) (18 * lvl) << 24) | 0x000000;
            for (int y = offset; y < h; y += 8) {
                ctx.fill(0, y, w, y + 1, scanColor);
            }

            // Glitch bars when Cyber-Dogs aggro!
            if (ClientAtmosphereState.cyberGlitch > 0.05f) {
                int bars = 4 + (int) (ClientAtmosphereState.cyberGlitch * 10);
                for (int i = 0; i < bars; i++) {
                    int gy = RNG.nextInt(Math.max(1, h));
                    int gh = 2 + RNG.nextInt(8);
                    int col = (i % 2 == 0) ? 0x6600FFFF : 0x66FF00CC;
                    ctx.fill(0, gy, w, Math.min(h, gy + gh), col);
                }
            }
        }

        // 3. Time-Jump Flash (Cyan/White burst)
        if (ClientAtmosphereState.timeJumpFlash > 0.01f) {
            int alpha = Math.min(230, (int) (ClientAtmosphereState.timeJumpFlash * 220)) << 24;
            ctx.fill(0, 0, w, h, alpha | 0xC8F6FF);
        }

        // 4. Thunder Rift Lightning Flash
        if (ClientAtmosphereState.thunderFlash > 0.01f) {
            int alpha = Math.min(200, (int) (ClientAtmosphereState.thunderFlash * 195)) << 24;
            ctx.fill(0, 0, w, h, alpha | 0xFFE6FF);
        }

        // 5. Grand Victory Whiteout on return Home
        if (ClientAtmosphereState.victoryWhite > 0.01f) {
            int alpha = Math.min(245, (int) (ClientAtmosphereState.victoryWhite * 240)) << 24;
            ctx.fill(0, 0, w, h, alpha | 0xFFFFFF);
        }

        // 6. Dark-themed Co-op Quest HUD (top-left, crisp & unobtrusive)
        if (!client.options.hudHidden && era != TuvaEra.HOME) {
            renderQuestHud(ctx, client.textRenderer, era);
        }
    }

    private static void renderQuestHud(DrawContext ctx, TextRenderer tr, TuvaEra era) {
        int x = 8;
        int y = 8;
        int boxW = 265;
        int boxH = 54;

        // Sleek dark translucent card + accent border
        int accent = switch (era) {
            case SHANGHAI_2099 -> 0xFF00E5FF;
            case THUNDER_RIFT -> 0xFFFF2244;
            case DOG_EMPIRE -> 0xFFFFC107;
            default -> 0xFF4FC3F7;
        };
        ctx.fill(x, y, x + boxW, y + boxH, 0xAA0E1018);
        ctx.fill(x, y, x + 3, y + boxH, accent);

        ctx.drawTextWithShadow(tr, era.title, x + 8, y + 6, 0xFFFFD54F);
        String waveText = ClientAtmosphereState.eraComplete
                ? "§a✔ Эпоха пройдена! (ПКМ по Часам)"
                : "Волна: " + ClientAtmosphereState.wave + "/" + ClientAtmosphereState.totalWaves
                  + "  •  " + ClientAtmosphereState.statusLine;
        ctx.drawTextWithShadow(tr, waveText, x + 8, y + 20, 0xFFE0E0E0);

        String sideText = "Доп. квест: " + ClientAtmosphereState.sideDone + "/" + ClientAtmosphereState.sideTarget
                + (ClientAtmosphereState.sideDone >= ClientAtmosphereState.sideTarget ? " §a(Готово!)" : " §7(реликвия, ритуал, поручение)");
        ctx.drawTextWithShadow(tr, sideText, x + 8, y + 36, 0xFF81D4FA);
    }
}
