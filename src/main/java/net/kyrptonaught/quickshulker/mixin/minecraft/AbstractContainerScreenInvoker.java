// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.mixin.minecraft;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
//#if MC >= 26.1
//$$ import net.minecraft.world.inventory.ContainerInput;
//#else
import net.minecraft.world.inventory.ClickType;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Set;

@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenInvoker {
    //#if MC >= 1.21.2
    @Invoker("getHoveredSlot")
    //#else
    //$$ @Invoker("findSlot")
    //#endif
    Slot QS$getSlotAt(double mouseX, double mouseY);

    /**
     * The slot the screen currently considers hovered. Mouse events carry window coordinates, so resolving the
     * slot from them lands on the wrong cell; this field is the one vanilla already resolved for that event.
     */
    @Accessor("hoveredSlot")
    Slot QS$getHoveredSlot();

    @Invoker("slotClicked")
    //#if MC >= 26.1
    //$$ void QS$onMouseClick(Slot slot, int slotId, int button, ContainerInput actionType);

    /**
     * 26.x overload that takes the whole mouse event; it is the one vanilla's own click handlers call, and it
     * carries the button and modifiers through instead of a bare button id.
     */
    //$$ @Invoker("slotClicked")
    //$$ void QS$onMouseClickWithEvent(Slot slot, int slotId, net.minecraft.client.input.MouseButtonEvent event, ContainerInput actionType);
    //#else
    void QS$onMouseClick(Slot slot, int slotId, int button, ClickType actionType);
    //#endif

    // Vanilla's drag shortcut state, used to put the slot the drag started on back into the drag set.
    @Accessor("quickCraftSlots")
    Set<Slot> QS$getQuickCraftSlots();

    @Accessor("isQuickCrafting")
    boolean QS$isQuickCrafting();

    @Invoker("recalculateQuickCraftRemaining")
    void QS$recalculateQuickCraftRemaining();

    @Accessor("menu")
    AbstractContainerMenu QS$getMenu();

    @Accessor("leftPos")
    int QS$getLeftPos();

    @Accessor("topPos")
    int QS$getTopPos();
}
