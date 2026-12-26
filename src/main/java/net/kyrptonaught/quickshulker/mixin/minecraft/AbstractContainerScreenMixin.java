// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.mixin.minecraft;

import net.kyrptonaught.quickshulker.client.CursorFollower;
import net.kyrptonaught.quickshulker.util.MouseDraggedHandler;
import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
//#if MC >= 1.21.10
import net.minecraft.client.input.MouseButtonEvent;
//#endif

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {

    @Shadow
    protected Slot hoveredSlot;

    @Inject(
            //#if MC >= 1.21.10
            method = "mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z",
            //#else
            //$$ method = "mouseClicked(DDI)Z",
            //#endif
            at = @At("HEAD"),
            cancellable = true
    )
    //#if MC >= 1.21.10
    private void QS$mouseClicked(MouseButtonEvent click, boolean doubled, CallbackInfoReturnable<Boolean> cir){
        AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) (Object) this;
        boolean result = MouseDraggedHandler.beforeMouseClick(screen, click);
    //#else
    //$$ private void QS$mouseClicked(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
    //$$     AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) (Object) this;
    //$$     boolean result = MouseDraggedHandler.beforeMouseClick(screen, mouseX, mouseY, button);
        //#endif
        if (result) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
            //#if MC >= 1.21.10
            method = "mouseDragged(Lnet/minecraft/client/input/MouseButtonEvent;DD)Z",
            //#else
            //$$ method = "mouseDragged(DDIDD)Z",
            //#endif
            at = @At("HEAD"),
            cancellable = true
    )
    //#if MC >= 1.21.10
    private void QS$mouseDragged(MouseButtonEvent click, double offsetX, double offsetY, CallbackInfoReturnable<Boolean> cir){
        AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) (Object) this;
        boolean result = MouseDraggedHandler.beforeMouseDragged(screen, click);
    //#else
    //$$ private void QS$mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY, CallbackInfoReturnable<Boolean> cir) {
    //$$     AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) (Object) this;
    //$$     boolean result = MouseDraggedHandler.beforeMouseDragged(screen, mouseX, mouseY, button);
        //#endif
        if (result) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
            //#if MC >= 1.21.10
            method = "mouseReleased(Lnet/minecraft/client/input/MouseButtonEvent;)Z",
            //#else
            //$$ method = "mouseReleased(DDI)Z",
            //#endif
            at = @At("HEAD"),
            cancellable = true
    )
    //#if MC >= 1.21.10
    private void QS$mouseReleased(MouseButtonEvent click, CallbackInfoReturnable<Boolean> cir){
        AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) (Object) this;
        boolean result = MouseDraggedHandler.beforeMouseReleased(screen, click);
    //#else
    //$$ private void QS$mouseReleased(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
    //$$     AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) (Object) this;
    //$$     boolean result = MouseDraggedHandler.beforeMouseReleased(screen, mouseX, mouseY, button);
        //#endif
        if (result) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
            //#if MC >= 26.4
            //$$ method = "extractContents(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
            //#elseif MC >= 26.1
            //$$ method = "extractContents(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V",
            //#elseif MC >= 1.21.6
            method = "renderContents(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            //#else
            //$$ method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            //#endif
            at = @At(
                    value = "INVOKE",
                    //#if MC >= 26.4
                    //$$ target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;extractLabels(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
                    //#elseif MC >= 26.1
                    //$$ target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;extractLabels(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V",
                    //#else
                    target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderLabels(Lnet/minecraft/client/gui/GuiGraphics;II)V",
                    //#endif
                    shift = At.Shift.AFTER
            )
    )
    //#if MC >= 26.4
    //$$ private void QS$drawForeground(GuiGraphicsExtractor context, CallbackInfo ci) {
    //$$     AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) (Object) this;
    //$$     MouseDraggedHandler.beforeDrawForeground(screen, context, context.mouseX(), context.mouseY());
    //$$     CursorFollower.pump(screen, this.hoveredSlot);
    //$$ }
    //#else
    private void QS$drawForeground(GuiGraphics context, int mouseX, int mouseY, float deltaTicks, CallbackInfo ci) {
        AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) (Object) this;
        MouseDraggedHandler.beforeDrawForeground(screen, context, mouseX, mouseY);
        // The cursor follow is driven from here: on a rendered frame the panel is laid out, and passing the
        // hovered slot lets it check whether the move it made actually landed on the item.
        CursorFollower.pump(screen, this.hoveredSlot);
    }
    //#endif

    /**
     * Memory state readout, drawn after the whole container screen content is done so nothing it lays out later can
     * cover it. It used to be drawn right after the labels, which sat underneath what the screen draws afterwards.
     */
    @Inject(
            //#if MC >= 26.4
            //$$ method = "extractContents(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
            //#elseif MC >= 26.1
            //$$ method = "extractContents(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V",
            //#elseif MC >= 1.21.6
            method = "renderContents(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            //#else
            //$$ method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            //#endif
            at = @At("TAIL")
    )
    //#if MC >= 26.4
    //$$ private void QS$drawMemoryAfterContents(GuiGraphicsExtractor context, CallbackInfo ci) {
    //$$     QS$drawMemoryState((AbstractContainerScreen<?>) (Object) this, context);
    //$$ }
    //#else
    private void QS$drawMemoryAfterContents(GuiGraphics context, int mouseX, int mouseY, float deltaTicks, CallbackInfo ci) {
        QS$drawMemoryState((AbstractContainerScreen<?>) (Object) this, context);
    }
    //#endif

    /**
     * While the player is looking at their own inventory, show whether remembered containers are on, on top of the
     * screen: green "yes", red "no". Shown in every mode - it is a state readout, not a hint for the toggle key.
     */
    private static void QS$drawMemoryState(AbstractContainerScreen<?> screen, GuiGraphics context) {
        // Every container screen gets the readout - player inventory (survival and creative), chests, shulker boxes,
        // the crafting table, the anvil and so on. Restricting it to the player inventory made it look absent in
        // every other container the player had open.
        // Hidden while "allow container memory" is switched off: a disabled feature needs no state readout.
        if (!QuickShulkerMod.getConfig().nestedScreens) return;
        // closeAllToggled == true means "closing leaves the whole chain", i.e. containers are NOT remembered, so the
        // readout has to show the opposite of the raw flag.
        boolean remembered = !QuickShulkerMod.getConfig().closeAllToggled;
        Component state = Component.translatable(remembered
                        ? "key.quickshulker.memory.yes"
                        : "key.quickshulker.memory.no")
                .withStyle(remembered ? ChatFormatting.GREEN : ChatFormatting.RED);
        Component line = Component.translatable("key.quickshulker.memory.status", state);

        Minecraft client = Minecraft.getInstance();
        int screenWidth = client.getWindow().getGuiScaledWidth();
        int textWidth = client.font.width(line);
        // Top centre of the screen first; if something the screen is showing already sits there (a button, an overlay
        // widget), step down one line at a time until the text has a clear spot of its own.
        int x = (screenWidth - textWidth) / 2;
        int y = 6;
        for (int tries = 0; tries < 10 && QS$overlapsWidgets(screen, x, y, textWidth); tries++) {
            y += 12;
        }
        context.drawString(client.font, line, x, y, -1, true);
    }

    /** True when the box (x, y, width, 10) intersects any visible widget of the screen. */
    private static boolean QS$overlapsWidgets(AbstractContainerScreen<?> screen, int x, int y, int width) {
        int height = 10;
        for (net.minecraft.client.gui.components.events.GuiEventListener listener : screen.children()) {
            if (!(listener instanceof net.minecraft.client.gui.components.AbstractWidget widget)) continue;
            if (!widget.visible) continue;
            boolean overlaps = x < widget.getX() + widget.getWidth() && x + width > widget.getX()
                    && y < widget.getY() + widget.getHeight() && y + height > widget.getY();
            if (overlaps) return true;
        }
        return false;
    }
}
