package com.tuvachronicles.client.screen;

import com.tuvachronicles.network.ModNetworking;
import com.tuvachronicles.network.ModNetworking.DialogueOption;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

import java.util.List;

/**
 * Sleek Dark-Themed RPG Dialogue Window with glowing accent bar,
 * speaker badge, wrapped Russian story text, and clickable choices!
 */
public class DialogueScreen extends Screen {
    private final String dialogueId;
    private final String speakerName;
    private final String roleTag;
    private final int accentColor;
    private final String bodyText;
    private final List<DialogueOption> options;

    private int panelX, panelY, panelW, panelH;

    public DialogueScreen(String dialogueId, String speakerName, String roleTag,
                          int accentColor, String bodyText, List<DialogueOption> options) {
        super(Text.literal(speakerName));
        this.dialogueId = dialogueId;
        this.speakerName = speakerName;
        this.roleTag = roleTag;
        this.accentColor = accentColor;
        this.bodyText = bodyText;
        this.options = options;
    }

    @Override
    protected void init() {
        this.panelW = Math.min(390, this.width - 24);
        int optHeight = options.size() * 24 + 10;
        this.panelH = 128 + optHeight;
        this.panelX = (this.width - this.panelW) / 2;
        this.panelY = Math.max(16, this.height - this.panelH - 22);

        int btnY = this.panelY + this.panelH - optHeight;
        for (DialogueOption opt : options) {
            final String act = opt.actionId();
            this.addDrawableChild(ButtonWidget.builder(Text.literal(opt.label()), button -> {
                PacketByteBuf buf = PacketByteBufs.create();
                buf.writeString(this.dialogueId);
                buf.writeString(act);
                ClientPlayNetworking.send(ModNetworking.DIALOGUE_CHOICE_PACKET_ID, buf);
                if (!"tell_dog_joke".equals(act) && !"home_lore".equals(act)) {
                    this.close();
                }
            }).dimensions(this.panelX + 16, btnY, this.panelW - 32, 20).build());
            btnY += 24;
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Soft dark backdrop
        ctx.fill(0, 0, this.width, this.height, 0x66060810);

        // Outer neon/gold border frame
        ctx.fill(panelX - 2, panelY - 2, panelX + panelW + 2, panelY + panelH + 2, (accentColor & 0x00FFFFFF) | 0xCC000000);
        // Deep dark RPG card background
        ctx.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xEE0B0E18);
        // Header strip
        ctx.fill(panelX, panelY, panelX + panelW, panelY + 32, 0xFF13182A);
        // Left glowing accent pillar
        ctx.fill(panelX, panelY, panelX + 4, panelY + panelH, accentColor | 0xFF000000);
        // Divider line
        ctx.fill(panelX + 12, panelY + 32, panelX + panelW - 12, panelY + 33, (accentColor & 0x00FFFFFF) | 0x88000000);

        // Speaker Name & Era/Role Tag
        ctx.drawTextWithShadow(this.textRenderer, speakerName, panelX + 14, panelY + 7, accentColor | 0xFF000000);
        ctx.drawTextWithShadow(this.textRenderer, roleTag, panelX + 14, panelY + 20, 0xFF90A4AE);

        // Wrapped Dialogue Body
        List<OrderedText> lines = this.textRenderer.wrapLines(Text.literal(bodyText), panelW - 28);
        int textY = panelY + 42;
        for (int i = 0; i < Math.min(lines.size(), 6); i++) {
            ctx.drawTextWithShadow(this.textRenderer, lines.get(i), panelX + 14, textY, 0xFFECEFF1);
            textY += 12;
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false; // Co-op friendly: never freezes multiplayer server!
    }
}
