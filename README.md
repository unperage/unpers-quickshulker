# Unper's QuickShulker

[[English]](README_EN.md) | 简体中文

直接在背包中打开容器

### 环境要求

- Minecraft **1.20.6 – 26.3**
- Fabric Loader 0.19.3+

### 下载

[**Releases**](https://github.com/unperage/unpers-quickshulker/releases) — 选和你 Minecraft 版本对应的 jar。

### 支持的容器（来自 quickshulker-multi）

潜影盒 · 末影箱 · 工作台 · 切石机 · 铁砧 · 织布机 · 锻造台 · 砂轮

可单独开关

### 按键

| 功能 | 默认键 | 修改位置 |
|---|---|---|
| 打开手持的容器 | `K` | 选项 → 控制 → 按键绑定 |
| 打开设置界面 | `小键盘 +` | 同上 |
| 允许嵌套容器（按住） | `左 Shift` | 设置 |
| 允许记忆容器（按住） | `左 Ctrl` | 设置 |

### 鼠标操作

- 右键背包里的容器打开
- 手持物品右键容器，放入物品
- 手持容器右键空格，取出物品
- 按住拖拽，批量移动物品

### 可选功能（默认关闭）

- **允许嵌套容器** — 非背包内容器可被打开
- **允许记忆容器** — 记忆打开过的多层嵌套容器 按住快捷键不执行
- **静态指针** — 指针位置摆正；下方「静止时长」滑块可调指针静止多久后记住位置（1–20 刻，默认 2 刻）

ps:静态指针无法在手机启动器上生效，因为指针是被画出来的

### 服务端管理

OP 可以按控制物品是否允许快捷打开：

```
/uqs list                          列出所有容器及当前状态
/uqs set all <true|false>          全部一次开关
/uqs set all_anvil <true|false>    三种铁砧（普通 / 开裂 / 损坏）统一开关
/uqs set all_shulker_box <true|false>  所有潜影盒统一开关
/uqs set item <物品> <true|false>  单个物品开关
```

Tab 补全会给出子命令、物品 id 与 `true`/`false`。设置保存在 `config/quickshulker-server.properties`。

需双端开启

### 许可

MIT。基于 [kyrptonaught/quickshulker](https://github.com/kyrptonaught/quickshulker)，由 [MoRanpcy/quickshulker](https://github.com/MoRanpcy/quickshulker) 与 [unperage/unpers-quickshulker](https://github.com/unperage/unpers-quickshulker) 继续维护。
