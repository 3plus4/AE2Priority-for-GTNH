# AE2 CPU Priority Plus 0.5.0-alpha

适配 GTNH 2.9.0、AE2 rv3-beta-1095、UniMixins 0.3.1 和 lwjgl3ify 3.0.42。只安装一个 AE2Priority JAR。默认面向单人世界。远程客户端不提供编辑和显示，未添加远程改优先级的协议。

## 使用

1. 在 ME 合成状态页选中左侧 CPU，点击表头「优先级」。
2. 可输入 -999 到 999 的整数，也可用加减按钮。加减到边界时停在边界。还原会移除界面覆盖值。保存才写入，取消或 Esc 放弃。
3. 面板底部的「显示」在右侧数字、名称前徽章、仅悬停三种样式间切换。零值只在悬停时显示。正数金色，负数青色。
4. 「排序」在原有排序、高到低、低到高之间切换。更改后点保存。优先级相同时沿用 AE2 的排序。使用原有排序类型按钮会退出优先级排序。方向按钮可以反转优先级排序。
5. 也可在 CPU 行上按 Shift 滚轮立即调整 1，加按 Ctrl 时调整 10（遵循 AE2 交互键）。调整时暂时固定顺序，松开 Shift 后恢复排序。滚轮改动立即生效，不需要另点保存。

## 实现与兼容范围

每刻先处理高优先级 CPU 的取料和执行。进入 AE2 CraftingGridCache.injectItems 的回流物品也按此顺序分配，模拟和执行一致。未修改自动接单，不抢占已开始的机器。绕开 AE2 这条路径的私货任务可能不受影响。
保留 0.4 的存档目录 ae2priority-ui.properties。优先采用位置，其次采用旧名称覆盖、[P=数字] 前缀、config/ae2priority.properties 和默认 0。原有超范围数值读取时限制在 ±999，不批量重写旧数据。没有可独立定位的虚拟 CPU 仅保持到对象被销毁。重新编号不改变实体 CPU 位置键，拆机后原地重建可沿用记录。未写入机器本身的 NBT。
config/ae2priority-view.properties 只保存当前客户端的显示和排序选项。新面板读取当前 AE2 priority.png 的背景和输入区域颜色。资源包更换后随纹理重载更新。徽章颜色采用固定的高对比配色，布局仍为本模组绘制。
保留图形化窗口、默认右侧数字和独立存档文件。官方参考为 Applied-Energistics-2-NH 1.0.26 的 GuiCraftingCPUTable、CraftingGridCache 和 CraftingCPUCluster。

## 验证与复现

build.ps1 编译并执行 5000 轮顺序及世界设置测试。stubs 仅用于编译，不打包。lab/BuildProbe.ps1 构建独立的测试探针，禁止在日常游戏实例放入探针。仅在隔离测试实例里临时配置 LabFixed=99。lab/light05.txt 和 lab/dark05.txt 记录两套 Modernity UI 的测试结果。
测试在启动期调用游戏类和模拟输入，使用模拟 CPU 与物品栈验证回流、执行和取料，特殊 CPU 类参与排序，Neo ECO 的运行环境为模拟。未在玩家世界人工点击，未验证高负载真实生产线、所有附属界面和多人服务器。

## 从源码构建

Windows 下使用 PowerShell 7 和支持 --release 8 的 JDK（本版使用 JDK 25 验证）。请使用本地整合包提供的依赖。Mods 指向含 AE2 rv3-beta-1095-GTNH、UniMixins 0.3.1、lwjgl3ify 3.0.42 的 mods 目录。Forge 指向 Minecraft 1.7.10 的 Forge 10.13.4.1614 JAR。

```powershell
./build.ps1 -Mods 'D:\GTNH\.minecraft\mods' -Forge 'D:\libraries\forge-1.7.10-10.13.4.1614-1.7.10.jar'
```

构建成功后在仓库根目录生成 AE2Priority-0.5.0-alpha.jar。备份后退出游戏，将该 JAR 放入测试实例的 mods 目录并移走旧版补丁。无需替换 AE2。

可选的 lab/BuildProbe.ps1 还需要通过 -Guava 指定 guava-17.0.jar。lab 目录中的探针依赖测试整合包的附属模组，普通使用无需构建或安装探针。

## 参考

[GTNH AE2 的优先级实现](https://github.com/GTNewHorizons/Applied-Energistics-2-NH/pull/78) 和 [1.0.26 源码](https://github.com/GTNewHorizons/Applied-Energistics-2-NH/tree/1.0.26)。
