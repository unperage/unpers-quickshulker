# Unper's QuickShulker v3.3.2

直接在背包中打开容器

### 支持的容器

潜影盒 · 末影箱 · 工作台 · 切石机 · 铁砧 · 织布机 · 锻造台 · 砂轮

每项都能单独开关。

### 本次更新

- 每个容器可单独关闭，该开关现在对**手持打开**同样生效，不再只作用于背包里打开
- OP 新增 `/uqs` 命令，按物品控制全服是否允许快捷打开
- 允许嵌套容器与允许记忆容器各有独立按键（默认左 Shift、左 Ctrl）
- 静态指针：容器关闭后指针留在原位
- 从世界打开容器，关闭后回到世界而不是背包
- 快捷键不再因重启游戏恢复默认

### 服务端管理

```
/uqs list                             列出所有容器及当前状态
/uqs set all <true|false>             全部一次开关
/uqs set all_anvil <true|false>       三种铁砧（普通 / 开裂 / 损坏）统一开关
/uqs set all_shulker_box <true|false> 所有潜影盒统一开关
/uqs set item <物品> <true|false>     单个物品开关
```

Tab 补全会给出子命令、物品 id 与 `true`/`false`。设置保存在 `config/quickshulker-server.properties`。

两端同时允许才能打开：服务端放行 **且** 玩家本地也开启。玩家间互不影响。

### 安装

1. 确认已安装 Fabric Loader 0.19.3 或更高版本
2. 从下方附件中选与你的 Minecraft 版本对应的 jar
3. 放入 `mods` 文件夹

多人游戏时，客户端与服务端都需要安装。服务端安装后即可使用 `/uqs` 管理。

### 许可

MIT。基于 [kyrptonaught/quickshulker](https://github.com/kyrptonaught/quickshulker)，由 [MoRanpcy/quickshulker](https://github.com/MoRanpcy/quickshulker) 与 [unperage/unpers-quickshulker](https://github.com/unperage/unpers-quickshulker) 继续维护。
