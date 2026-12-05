// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.mixin.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Writes the game's own cursor position.
 * <p>
 * The GUI's slot hover is computed from {@code MouseHandler.xpos/ypos}, and those are only refreshed from
 * the window system. Desktop warps the real pointer ({@code SDL_WarpMouseInWindow} / {@code glfwSetCursorPos})
 * and lets it resync, but Android launchers such as FCL / PojavLauncher emulate the pointer themselves and
 * leave those calls as no-ops — so the cursor never follows the item there. Writing the fields directly
 * makes the follow work wherever the game runs, with the platform warp kept as a best-effort extra.
 */
@Environment(EnvType.CLIENT)
@Mixin(MouseHandler.class)
public interface MouseHandlerAccessor {

    @Accessor("xpos")
    void QS$setXpos(double x);

    @Accessor("ypos")
    void QS$setYpos(double y);
}
