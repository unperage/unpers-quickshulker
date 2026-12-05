// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.kyrptconfig.config.screen;

//#if MC >= 1.21.11
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.Identifier;
//#elseif MC >= 1.21.6
//$$ import net.minecraft.util.ARGB;
//$$ import net.minecraft.client.renderer.RenderPipelines;
//#elseif MC >= 1.21.2
//$$ import net.minecraft.util.ARGB;
//$$ import net.minecraft.client.renderer.RenderType;
//#else
//$$ import com.mojang.blaze3d.systems.RenderSystem;
//#endif
//#if MC <= 1.21.10
//$$ import net.minecraft.resources.ResourceLocation;
//$$ import net.minecraft.network.chat.Component;
//$$ import net.minecraft.client.Minecraft;
//$$ import net.minecraft.client.gui.Font;
//#endif
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.Button;

import org.jetbrains.annotations.NotNull;

public class NotSuckyButton extends Button {
    int buttonColor = -1;
    public boolean disableHover = false;
    //#if MC <= 1.20.6
    //$$ private static final WidgetSprites TEXTURES = new WidgetSprites(ResourceLocation.tryParse("widget/button"), ResourceLocation.tryParse("widget/button_disabled"), ResourceLocation.tryParse("widget/button_highlighted"));
    //$$ public NotSuckyButton(int x, int y, int width, int height, Component message, OnPress onPress) {
    //#elseif MC >= 1.21.11
    private static final WidgetSprites TEXTURES = new WidgetSprites(Identifier.parse("widget/button"), Identifier.parse("widget/button_disabled"), Identifier.parse("widget/button_highlighted"));
    public NotSuckyButton(int x, int y, int width, int height, net.minecraft.network.chat.Component message, OnPress onPress) {
    //#else
    //$$ private static final WidgetSprites TEXTURES = new WidgetSprites(ResourceLocation.parse("widget/button"), ResourceLocation.parse("widget/button_disabled"), ResourceLocation.parse("widget/button_highlighted"));
    //$$ public NotSuckyButton(int x, int y, int width, int height, Component message, OnPress onPress) {
    //#endif
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
    }

    @Override
    public void playDownSound(net.minecraft.client.sounds.SoundManager manager) {
        // TEMPORARY: one line per click sound, so a double sound can be attributed to a specific button.
        System.out.println("[QS-CFG] playDownSound " + this.getMessage().getString());
        super.playDownSound(manager);
    }
    public void setButtonColor(int color) {
        //#if MC >= 1.21.11
        this.setMessage(ComponentUtils.mergeStyles(this.getMessage(), Style.EMPTY.withColor(color)));
        //#endif
        this.buttonColor = color;
    }

    public boolean detectHover(int mouseX, int mouseY) {
        return mouseX >= this.getX() && mouseY >= this.getY() && mouseX < this.getX() + this.width && mouseY < this.getY() + this.height;
    }

    @Override
    //#if MC >= 1.21.11
    protected void renderContents(@NotNull GuiGraphics context, int mouseX, int mouseY, float deltaTicks) {
    //#else
    //$$ public void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
    //#endif
        //This can fix text rendering over the wrong btn
        //context.getMatrices().translate(0, 0,  1);

        if (disableHover) isHovered = false;

        //#if MC >= 1.21.11
        this.renderDefaultSprite(context);
        this.renderDefaultLabel(context.textRenderer());
        //#elseif MC >= 1.21.6
        //$$ context.blitSprite(
        //$$         RenderPipelines.GUI_TEXTURED,
        //$$         TEXTURES.get(this.active, this.isHoveredOrFocused()),
        //$$         this.getX(),
        //$$         this.getY(),
        //$$         this.getWidth(),
        //$$         this.getHeight(),
        //$$         ARGB.white(this.alpha));
        //$$ //
        //$$ Font textRenderer = Minecraft.getInstance().font;
        //$$ int i = ARGB.color(this.alpha, this.active ? buttonColor : -6250336);
        //$$ renderString(context, textRenderer, i);
        //#elseif MC >= 1.21.2
        //$$ context.blitSprite(
        //$$         RenderType::guiTextured,
        //$$         TEXTURES.get(this.active, this.isHoveredOrFocused()),
        //$$         this.getX(),
        //$$         this.getY(),
        //$$         this.getWidth(),
        //$$         this.getHeight(),
        //$$         ARGB.white(this.alpha));
        //$$ //
        //$$ Font textRenderer = Minecraft.getInstance().font;
        //$$ int i = this.active ? buttonColor : 0xA0A0A0;
        //$$ renderString(context, textRenderer, i);
        //#else
        //$$ context.setColor(1.0F, 1.0F, 1.0F, this.alpha);
        //$$ RenderSystem.enableBlend();
        //$$ RenderSystem.enableDepthTest();
        //$$ context.blitSprite(TEXTURES.get(this.active, this.isHoveredOrFocused()), this.getX(), this.getY(), this.getWidth(), this.getHeight());
        //$$ context.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        //$$ Font textRenderer = Minecraft.getInstance().font;
        //$$ int i = this.active ? buttonColor : 0xA0A0A0;
        //$$ renderString(context, textRenderer, i);
        //#endif
    }
}
