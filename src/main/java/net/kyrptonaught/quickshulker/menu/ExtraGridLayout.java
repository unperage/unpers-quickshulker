// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 1.21.11
//$$ package net.kyrptonaught.quickshulker.menu;
//$$
//$$ /**
//$$  * 第三批“游戏内没有容器 UI”的对象在统一的三行虚拟网格（9 列 × 3 行，格子坐标见 {@link ExtraGridMenu}）里的摆放方式。
//$$  * <p>
//$$  * 每个枚举值对应一种固定布局（26.3 起通过自定义界面包把此枚举序号发给客户端，不再注册自定义 MenuType）：
//$$  * 所以同一种布局的槽位数必须固定。展示架实测固定 3 格（{@code ShelfBlockEntity.MAX_ITEMS = 3}，
//$$  * 其构造器用 {@code NonNullList.withSize(3, EMPTY)} 分配），雕纹书架固定 6 格（{@code MAX_BOOKS_IN_STORAGE = 6}）。
//$$  * 只有布局里列出的格子会生成真实 Slot，其余格子只是箱子背景上的空白，不是锁定槽。
//$$  */
//$$ public enum ExtraGridLayout {
//$$     /** 单格对象：讲台、唱片机、饰纹陶罐。虚拟网格正中 (row 1, col 4)。 */
//$$     SINGLE(1, false),
//$$     /** 展示架（全部变体）：3 格在中间一行居中 (row 1, col 3..5)。 */
//$$     SHELF(3, false),
//$$     /** 雕纹书架：6 格，3 列 × 2 行，占虚拟网格上两行居中 (row 0..1, col 3..5)；槽位 0..2 第一行、3..5 第二行，与方块 6 个书格的顺序一致。 */
//$$     BOOKS(6, false),
//$$     /** 盔甲架：两列三行居中 (col 3 与 col 5, row 0..2)。左列自上而下依次头盔/胸甲/副手 (槽位 0..2)，右列自上而下依次护腿/靴子/主手 (槽位 3..5)，对应 ExtraObjectInventory.STAND_SLOTS。 */
//$$     ARMOR(6, true),
//$$     /** 动力矿车：1 格，与 SINGLE 同一位置 (row 1, col 4)；单独成一种布局是为了让客户端界面知道要显示燃料值（0..32000）。 */
//$$     FURNACE(1, false);
//$$
//$$     private final int slotCount;
//$$     private final boolean armor;
//$$
//$$     ExtraGridLayout(int slotCount, boolean armor) {
//$$         this.slotCount = slotCount;
//$$         this.armor = armor;
//$$     }
//$$
//$$     /** 该布局真实生成的容器槽位数（也是传给 ExtraObjectInventory 的 menuSize）。 */
//$$     public int slotCount() {
//$$         return slotCount;
//$$     }
//$$
//$$     /** 是否盔甲架布局：需要带原版装备槽占位图标的 Slot。 */
//$$     public boolean isArmor() {
//$$         return armor;
//$$     }
//$$
//$$     /**
//$$      * 每格是否最多只收 1 个物品（展示架与动力矿车可以整叠放入；讲台/雕纹书架/唱片机/饰纹陶罐/盔甲架的
//$$      * canPlaceItem 都要求 count==1，快速移动整叠时只送 1 个）。
//$$      */
//$$     public boolean singleItemPerSlot() {
//$$         return this != SHELF && this != FURNACE;
//$$     }
//$$
//$$     /** 第 i 个容器槽位在 9 列虚拟网格中的列（0..8）。 */
//$$     public int column(int i) {
//$$         checkSlot(i);
//$$         return switch (this) {
//$$             case SINGLE, FURNACE -> 4;
//$$             case SHELF -> 3 + i;
//$$             case BOOKS -> 3 + (i % 3);
//$$             case ARMOR -> i < 3 ? 3 : 5;
//$$         };
//$$     }
//$$
//$$     /** 第 i 个容器槽位在 3 行虚拟网格中的行（0..2）。 */
//$$     public int row(int i) {
//$$         checkSlot(i);
//$$         return switch (this) {
//$$             case SINGLE, SHELF, FURNACE -> 1;
//$$             case BOOKS -> i / 3;
//$$             case ARMOR -> i % 3;
//$$         };
//$$     }
//$$
//$$     private void checkSlot(int i) {
//$$         if (i < 0 || i >= slotCount) throw new IndexOutOfBoundsException("slot " + i + " for layout " + this + " (" + slotCount + " slots)");
//$$     }
//$$
//$$     /** 第三批对象的种类 → 布局：讲台/唱片机/饰纹陶罐单格，展示架 3 格，雕纹书架 6 格，盔甲架 6 格带图标，动力矿车单格带燃料显示。 */
//$$     public static ExtraGridLayout forKind(net.kyrptonaught.quickshulker.api.ExtraObjectInventory.Kind kind) {
//$$         return switch (kind) {
//$$             case LECTERN, JUKEBOX, POT -> SINGLE;
//$$             case SHELF -> SHELF;
//$$             case CHISELED -> BOOKS;
//$$             case ARMOR_STAND -> ARMOR;
//$$             case FURNACE_MINECART -> FURNACE;
//$$         };
//$$     }
//$$ }
//#endif
