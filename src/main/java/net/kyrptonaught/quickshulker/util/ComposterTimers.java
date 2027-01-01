// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 26.3
//$$ package net.kyrptonaught.quickshulker.util;
//$$
//$$ import net.kyrptonaught.quickshulker.api.ComposterInventory;
//$$ import net.minecraft.server.MinecraftServer;
//$$ import net.minecraft.server.level.ServerLevel;
//$$
//$$ import java.util.ArrayList;
//$$ import java.util.Iterator;
//$$ import java.util.List;
//$$
//$$ /**
//$$  * 堆肥桶物品的 20gt 到期表：阶段到达 7 时登记，时间到后调用 {@link ComposterInventory#finishComposting()} 进入 8 阶段。
//$$  * 即使界面已经关闭也照样到期（物品组件里的阶段会被推进到 8）。
//$$  */
//$$ public final class ComposterTimers {
//$$     private static final long READY_DELAY_TICKS = 20L;
//$$
//$$     private static final class Pending {
//$$         final ComposterInventory inventory;
//$$         final ServerLevel level;
//$$         final long fireTick;
//$$
//$$         Pending(ComposterInventory inventory, ServerLevel level, long fireTick) {
//$$             this.inventory = inventory;
//$$             this.level = level;
//$$             this.fireTick = fireTick;
//$$         }
//$$     }
//$$
//$$     private static final List<Pending> PENDING = new ArrayList<>();
//$$
//$$     private ComposterTimers() {
//$$     }
//$$
//$$     /** 同一堆肥桶物品只保留一个待到期项。 */
//$$     public static void schedule(ComposterInventory inventory, ServerLevel level) {
//$$         for (Pending pending : PENDING) {
//$$             if (pending.inventory.ownerStack() == inventory.ownerStack()) return;
//$$         }
//$$         PENDING.add(new Pending(inventory, level, level.getGameTime() + READY_DELAY_TICKS));
//$$     }
//$$
//$$     public static void tick(MinecraftServer server) {
//$$         if (PENDING.isEmpty()) return;
//$$         Iterator<Pending> iterator = PENDING.iterator();
//$$         while (iterator.hasNext()) {
//$$             Pending pending = iterator.next();
//$$             if (pending.level.getServer() != server) {
//$$                 iterator.remove();
//$$                 continue;
//$$             }
//$$             if (pending.level.getGameTime() >= pending.fireTick) {
//$$                 iterator.remove();
//$$                 pending.inventory.finishComposting();
//$$             }
//$$         }
//$$     }
//$$ }
//#endif


//#if MC < 26.3
// LEGACY-PORT: 1.21.11 ~ 26.2 堆肥桶 20gt 到期表（与 26.3 逻辑相同）
package net.kyrptonaught.quickshulker.util;

import net.kyrptonaught.quickshulker.api.ComposterInventory;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class ComposterTimers {
    private static final long READY_DELAY_TICKS = 20L;

    private static final class Pending {
        final ComposterInventory inventory;
        final ServerLevel level;
        final long fireTick;

        Pending(ComposterInventory inventory, ServerLevel level, long fireTick) {
            this.inventory = inventory;
            this.level = level;
            this.fireTick = fireTick;
        }
    }

    private static final List<Pending> PENDING = new ArrayList<>();

    private ComposterTimers() {
    }

    public static void schedule(ComposterInventory inventory, ServerLevel level) {
        for (Pending pending : PENDING) {
            if (pending.inventory.ownerStack() == inventory.ownerStack()) return;
        }
        PENDING.add(new Pending(inventory, level, level.getGameTime() + READY_DELAY_TICKS));
    }

    public static void tick(MinecraftServer server) {
        if (PENDING.isEmpty()) return;
        Iterator<Pending> iterator = PENDING.iterator();
        while (iterator.hasNext()) {
            Pending pending = iterator.next();
            if (pending.level.getServer() != server) {
                iterator.remove();
                continue;
            }
            if (pending.level.getGameTime() >= pending.fireTick) {
                iterator.remove();
                pending.inventory.finishComposting();
            }
        }
    }
}
//#endif
