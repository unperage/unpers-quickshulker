// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.mixin.minecraft;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.kyrptonaught.quickshulker.api.ItemInventoryContainer;
import net.kyrptonaught.quickshulker.client.ClientUtil;
import net.kyrptonaught.quickshulker.client.CursorFollower;
import net.kyrptonaught.quickshulker.client.QuickShulkerModClient;

import net.kyrptonaught.quickshulker.network.CloseAllPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
//#if MC >= 1.21.10
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.KeyEvent;
//#endif
//#if MC < 26.3
import org.lwjgl.glfw.GLFW;
//#else
//$$ import org.lwjgl.sdl.SDLMouse;
//#endif
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
@Environment(EnvType.CLIENT)
public abstract class ScreenMixin {
    @Shadow
    protected Slot hoveredSlot;

    @Shadow
    @Final
    protected AbstractContainerMenu menu;

    @Shadow
    private boolean skipNextRelease;

    @Inject(method = "init", at = @At("TAIL"))
    private void fixMouse(CallbackInfo ci) {        // Deferred on purpose. Subclasses like InventoryScreen and CraftingScreen reach this method through
        // AbstractRecipeBookScreen.init(), which only assigns leftPos *after* calling super.init(), and the
        // recipe book can move the panel again after that. CursorFollower therefore waits for the target to
        // settle on a rendered frame instead of snapping to the coordinates it would read right here.
        CursorFollower.beginSnap((AbstractContainerScreen<?>) (Object) this);
        // Restoring a nested level reopens it through a plain server-side openMenu, so the screen that comes back
        // is a vanilla one and no QuickShulker packet carries the pointer position. This hook runs for every
        // container screen being initialised, which covers both "back to the previous container" and "back to the
        // inventory"; restoreCursor() is a no-op unless a position was captured when the old screen closed.
        Minecraft client = Minecraft.getInstance();
        if (DEBUG_CURSOR) {
            System.out.println("[QS-CURSOR] init " + this.getClass().getSimpleName());
        }
        if (client != null) QuickShulkerModClient.restoreCursor(client);
    }

    /** TEMPORARY: cursor tracing is on by default while the restore position is being chased. */
    private static final boolean DEBUG_CURSOR = false;

    /** Holding the configurable extra key while closing drops the whole nested chain instead of one level. */
    @Inject(method = "onClose", at = @At("HEAD"))
    private void QS$closeAllNested(CallbackInfo ci) {
        if (DEBUG_CURSOR) {
            System.out.println("[QS-CURSOR] close nestedScreens=" + QuickShulkerMod.getConfig().nestedScreens
                    + " menu=" + this.menu.getClass().getSimpleName()
                    + " quickOpened=" + (this.menu instanceof ItemInventoryContainer q && q.QS$isQuickOpened()));
        }
        // Capture the pointer whenever a quick-opened container is closed, regardless of the nesting setting.
        // Going back to the inventory or to the container underneath is plain "return where I came from" and keeps
        // the cursor where the player left it; only the nesting option decides whether the chain is remembered.
        if (this.menu instanceof ItemInventoryContainer) {
            Minecraft client = Minecraft.getInstance();
            if (client != null) {
                //#if MC >= 26.4
                //$$ QuickShulkerModClient.rememberCursor(client.mouseHandler.getScaledXPos(client.getWindow()), client.mouseHandler.getScaledYPos(client.getWindow()));
                //#else
                QuickShulkerModClient.rememberCursor(client.mouseHandler.xpos(), client.mouseHandler.ypos());
                //#endif
                // Ask the server to broadcast the close sound: it no longer plays it on its own.
                if (client.player != null && this.menu instanceof ItemInventoryContainer q && q.QS$isQuickOpened()) {
                    ClientUtil.requestCloseSound(client.player, q.QS$getUsedSlotInPlayerInv());
                }
            }
        }
        if (QuickShulkerMod.getConfig().nestedScreens) {
            // Two ways to ask for "leave the whole chain": hold the key while closing (default), or press it once
            // beforehand to arm the toggle. The toggle lives in the config file so it survives a restart.
            boolean leaveAll = QuickShulkerMod.getConfig().nestedMode
                    ? QuickShulkerMod.getConfig().closeAllToggled
                    : QuickShulkerModClient.memoryKeyHeld();
            if (leaveAll) {
                CloseAllPacket.send();
            }
        }
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    //#if MC >= 1.21.10
    private void QS$keyPressed(KeyEvent input, CallbackInfoReturnable<Boolean> cir) {
        // 键盘快捷键（快捷键1 / 快捷键2 绑定为键盘键时）也触发存取：发与右键相同的 secondary 点击
        //#if MC >= 26.3
        //$$ boolean shortcutKeyDown = net.kyrptonaught.quickshulker.client.KeybindManager.openItem().matches(input.input(), InputConstants.Type.KEYBOARD) || net.kyrptonaught.quickshulker.client.KeybindManager.shortcut2().matches(input.input(), InputConstants.Type.KEYBOARD);
        //#elseif MC >= 1.21.10
        boolean shortcutKeyDown = net.kyrptonaught.quickshulker.client.KeybindManager.openItem().matches(input.input(), InputConstants.Type.KEYSYM) || net.kyrptonaught.quickshulker.client.KeybindManager.shortcut2().matches(input.input(), InputConstants.Type.KEYSYM);
        //#else
        //$$ boolean shortcutKeyDown = false;
        //#endif
        //#if MC >= 1.21.10
        if (shortcutKeyDown) {
            int shortcutKeyCode = input.input();
            boolean repeat = net.kyrptonaught.quickshulker.util.KeyBundleActions.isHeldRepeat(shortcutKeyCode);
            if (net.kyrptonaught.quickshulker.util.KeyBundleActions.KEY_DEBUG) {
                net.minecraft.world.inventory.Slot dbgSlot = this.hoveredSlot;
                net.kyrptonaught.quickshulker.QuickShulkerMod.LOGGER.info("[QS-KEY] keyPressed key=" + shortcutKeyCode + " repeat=" + repeat
                        + " slot=" + (dbgSlot == null ? -1 : dbgSlot.index)
                        + " carried=" + this.menu.getCarried().getItem() + "x" + this.menu.getCarried().getCount()
                        + " hovered=" + (dbgSlot == null ? "-" : dbgSlot.getItem().getItem() + "x" + dbgSlot.getItem().getCount()));
            }
            if (repeat) {
                // 键盘长按期间系统会反复发 keyPressed：这次按住已经处理过，直接吞掉，不再触发存取，也不落入下面的打开逻辑
                cir.setReturnValue(true);
                return;
            }
            net.kyrptonaught.quickshulker.util.KeyBundleActions.markShortcutHeld(shortcutKeyCode);
            net.minecraft.world.inventory.Slot sortSlot = this.hoveredSlot;
            boolean sortSlotHadItem = sortSlot != null && sortSlot.hasItem();
            if (net.kyrptonaught.quickshulker.util.KeyBundleActions.tryBundleClick((AbstractContainerScreen<?>) (Object) this, sortSlot)) {
                // 本次按键已处理这个槽位：按住轮询（beforeKeyDragged）不要对同一槽再点一次，并按起点槽位锁定拖拽方向
                net.kyrptonaught.quickshulker.util.MouseDraggedHandler.markKeyHandled(sortSlot, sortSlotHadItem);
                cir.setReturnValue(true);
                return;
            }
        }
        //#endif
        // 存取未命中：继续原来的「悬停快捷键打开容器」逻辑
        if (QuickShulkerMod.getConfig().keybingInInv) {
            //#if MC >= 26.3
            //$$ if (QuickShulkerModClient.getKeybinding().matches(input.input(), InputConstants.Type.KEYBOARD)) {
            //#else
            if (QuickShulkerModClient.getKeybinding().matches(input.input(), InputConstants.Type.KEYSYM)) {
            //#endif
    //#else
    //$$ private void QS$keyPressed(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
    //$$     if (QuickShulkerMod.getConfig().keybingInInv) {
    //$$         if (QuickShulkerModClient.getKeybinding().matches(keyCode, InputConstants.Type.KEYSYM)) {
    //#endif
                if (handleTrigger())
                    cir.setReturnValue(true);
            }
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    //#if MC >= 1.21.10
    private void QS$mousePressed(MouseButtonEvent click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
            //#if MC >= 26.3
            //$$ if (this.menu.getCarried().isEmpty() && click.button() == 3 && this.hoveredSlot != null && this.hoveredSlot.getItem().getCount() == 1) {
            //#else
            if (this.menu.getCarried().isEmpty() && click.button() == 1 && this.hoveredSlot != null && this.hoveredSlot.getItem().getCount() == 1) {
            //#endif
    //#else
    //$$ private void QS$mousePressed(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
    //$$         if (this.menu.getCarried().isEmpty() && button == 1 && this.hoveredSlot != null && this.hoveredSlot.getItem().getCount() == 1) {
    //#endif
                if (handleTrigger()) {
                    this.skipNextRelease = true;
                    cir.setReturnValue(true);
                    return;
                }
            }
        if (QuickShulkerMod.getConfig().keybingInInv) {
            //#if MC >= 1.21.10
            if (QuickShulkerModClient.getKeybinding().matches(click.button(), InputConstants.Type.MOUSE)) {
            //#else
            //$$ if (QuickShulkerModClient.getKeybinding().matches(button, InputConstants.Type.MOUSE)) {
            //#endif
                if (handleTrigger()) {
                    this.skipNextRelease = true;
                    cir.setReturnValue(true);
                }
            }
        }
    }

    @Unique
    private boolean handleTrigger() {
        if (this.hoveredSlot != null) {
            return isValid(this.hoveredSlot.getItem(), ClientUtil.getSlotId(menu, this.hoveredSlot));
        }
        return false;
    }

    @Unique
    private boolean isValid(ItemStack stack, int id) {
        if (this.hoveredSlot.container instanceof Inventory) {
            if (ClientUtil.CheckAndSend(stack, id)) {
                // Item-form anvils break like the block does; the client needs to know which slot this anvil was
                // opened from to report the break and to reopen the screen after the server swaps the item.
                net.kyrptonaught.quickshulker.client.AnvilDamageClient.track(
                        stack, id, this.hoveredSlot.getContainerSlot());
                CursorFollower.remember((AbstractContainerScreen<?>) (Object) this, this.hoveredSlot);
                return true;
            }
            return false;
        }
        // Cross-container open: the stack sits in a chest, an ender chest or another open container.
        // Only allowed with the option on and the nested-container key held down.
        if (!QuickShulkerMod.getConfig().crossContainerOpen) return false;
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return false;
        if (!QuickShulkerModClient.nestedKeyHeld()) return false;
        if (ClientUtil.CheckAndSendMenuSlot(stack, id)) {
            // No slot to follow here: the source slot lives in another container, so the item the player came
            // from is not on the screen that is about to open. Keep the pointer at its current position instead
            // of letting the new screen reset it to the centre of the window.
            CursorFollower.rememberPosition();
            return true;
        }
        return false;
    }
}
