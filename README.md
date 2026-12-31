<p align="center">
  <img src="app/src/main/res/drawable-nodpi/desk.webp" width="800" alt="阳光下的书桌上，一只橘猫趴在老式电脑旁边，屏幕里亮着一颗像素爱心">
</p>

<h1 align="center">省一杯奶茶</h1>

<p align="center"><strong>少喝一杯，给电脑多一点空间。</strong></p>

<p align="center">
  <a href="https://github.com/Learn-to-innovate-and-Surpass/18-save-a-cup-of-milk-tea/releases/download/v1.0/save-a-cup-of-milk-tea-1.0.apk"><strong>下载 Android 安装包</strong></a>
  · <a href="https://github.com/Learn-to-innovate-and-Surpass/18-save-a-cup-of-milk-tea/releases/tag/v1.0">查看 v1.0 发行版</a>
  · <a href="#从源码构建">从源码构建</a>
</p>

<p align="center">Android 6.0 及以上 · 约 1.2 MiB · 离线使用 · 无需注册</p>

我的电脑快装满了。想给它换块更大的硬盘，好让 AI 助手有地方陪我继续折腾新项目。我算了一下，如果每天少买一杯 10 元的奶茶，50 杯就能攒下 500 元。

于是，我让 AI 助手先帮我做了这个 App，和我一起攒它未来要用的那块硬盘。每少买一杯，就点一下「省一杯奶茶」。**我少喝一杯，它多一点空间。**

<p align="center">
  <a href="docs/screenshots/01-setup.png"><img src="docs/screenshots/01-setup.png" width="31%" alt="初次打开，填写电脑扩容预算，可以只保存目标，也可以直接记一杯"></a>
  <a href="docs/screenshots/02-first-cup.png"><img src="docs/screenshots/02-first-cup.png" width="31%" alt="目标 500 元，省下第一杯后还差 490 元，还需 49 杯"></a>
  <a href="docs/screenshots/05-complete.png"><img src="docs/screenshots/05-complete.png" width="31%" alt="目标 25.50 元，记满第三杯后已省 30 元，进度条填满，可以开始新目标"></a>
</p>
<p align="center"><sub>设定预算　·　省下第一杯　·　目标达成<br>截图来自不同的模拟器测试场景，点击可查看原图。</sub></p>

## 从第一杯开始

1. **安装。** 在安卓手机上[下载 APK](https://github.com/Learn-to-innovate-and-Surpass/18-save-a-cup-of-milk-tea/releases/download/v1.0/save-a-cup-of-milk-tea-1.0.apk)，用文件管理器打开，按手机提示安装。只需要这一个文件。
2. **填一个目标。** 比如在「电脑扩容计划」里输入 `500`。如果今天只想定个计划，点「保存目标」，还差的金额仍是 500 元。
3. **记下第一杯。** 如果今天已经省下了一杯，填完金额直接点绿色的「省一杯奶茶」就行。App 会同时建立目标、记下 10 元。首页显示还差 **490 元**，再省 **49 杯**就够了。

以后每省一杯，点一次绿色按钮。进度条会往前走一点，今天的格子也会亮起来。想喝的那天照常喝，之前攒下的钱不会因为中断一天就清零。

## 杯数和天数分开记

同一天少买了两杯，账本会记 **2 杯、20 元**，周历只盖 **1 枚章**。换一天再省一杯，累计就变成 **3 杯、30 元、2 天**。

<p align="center">
  <a href="docs/screenshots/03-week.png"><img src="docs/screenshots/03-week.png" width="40%" alt="连续两天各省一杯，本周打卡两天，300 元的目标还差 280 元"></a>
  <a href="docs/screenshots/04-history.png"><img src="docs/screenshots/04-history.png" width="40%" alt="省钱记录按最近一次在前排列，模拟跨年测试中两笔记录分别属于 12 月 31 日和 1 月 1 日"></a>
</p>
<p align="center"><sub>同一组跨年测试。左边是这周盖过的章，右边是每一杯的时间和金额。</sub></p>

| 想做什么 | 在 App 里怎么做 |
| --- | --- |
| 多点了一次 | 点「撤销上一杯」，仅撤销当前目标最近的一笔。若这是当天唯一的一杯，当天的章也会消失。 |
| 硬盘降价了 | 点「修改目标」，输入新金额。之前的杯数和打卡日期都会保留。 |
| 想看钱攒到哪儿了 | 首页显示当前目标的进度。右上角「记录」汇总所有目标的金额、杯数和打卡天数，最近的一笔排在最上面。 |
| 已经攒够了 | 点「开始新目标」，填入下一笔预算。新目标从零开始，往期记录仍可查，周历也会保留本周之前的章。 |

### 还差 5.50 元，最后一杯怎么算？

每杯固定按 **10 元**记。假设目标是 25.50 元，前两杯攒了 20 元，第三杯仍然完整记下 10 元。

| 打卡进度 | 累计省下 | 距离目标 | 还需 |
| :--- | ---: | ---: | ---: |
| 第 1 杯 | ¥10 | ¥15.50 | 2 杯 |
| 第 2 杯 | ¥20 | ¥5.50 | 1 杯 |
| 第 3 杯 | ¥30 | ¥0 | 达成 |

如果第三杯点错了，在开始新目标之前撤销，就会回到「还差 5.50 元」。

## 钱和记录都在哪里

App 只帮你记账。它不扣款、不转账，也不会替你把钱存起来。想真的攒出一块硬盘，可以每周看看「记录」，把对应的钱单独留出来。

目标和打卡明细保存在手机本机的 SQLite 数据库中。应用不申请网络、存储、相机等权限，没有账号、广告或云同步。首次安装时账本为空。**清除应用数据或卸载会丢失记录。** v1.0 暂不提供导出和跨设备恢复功能。

## v1.0 验证记录

[发行版](https://github.com/Learn-to-innovate-and-Surpass/18-save-a-cup-of-milk-tea/releases/tag/v1.0)提供已签名的 APK。下表整理了这个版本已有的设备测试记录，后面列出发布前重新执行的检查。

| 测试环境 | 验证内容与结果 |
| --- | --- |
| Android 16 模拟器 | 全新打开时没有预设目标和打卡记录。空金额和三位小数会被拦截。打卡、撤销、修改目标、重新启动和跨年记录均按预期显示。 |
| Android 6.0 模拟器 | 在 720 × 1280 屏幕上完成安装和启动。弹出数字键盘后仍能使用输入框和主按钮。检查了滚动、打卡周历和历史记录，重启后数据保留。 |
| 小米手机 · 澎湃 OS 3 | 已有真机安装记录，未记录具体机型和逐项测试结果。 |

<details>
<summary><strong>查看模拟器上的具体操作和金额变化</strong></summary>

### Android 16

- **保存与重启**　目标 500 元，直接打卡后还差 490 元。再记一杯，强制结束进程并重开，仍显示 480 元。撤销后恢复到 490 元。
- **修改与达成**　保留第一杯，把目标改成 25.50 元。剩余金额依次为 15.50 元、5.50 元和 0 元。完成时共省 30 元，撤销最后一杯后还差 5.50 元。
- **新旧目标**　完成原目标后开启 200 元的新目标，再记一杯。往期三杯仍可查询，所有目标合计四杯、40 元。
- **只设计划**　单独保存 300 元目标不会产生打卡。记一杯再撤销，首页与周历都恢复到当日尚未打卡的状态。
- **跨年**　在专用模拟器中切换时区，模拟从 12 月 31 日进入 1 月 1 日。重开后前一天记录仍在，新的一天尚未打卡。再记一杯，剩余金额从 290 元变为 280 元。周历显示两天，历史记录分别保留两个日期。

### Android 6.0

输入 229.50 元，连续记两杯后还差 209.50 元。记录页合计 20 元，重启后结果不变。

</details>

### 发布前复核

- **单元测试**　重新运行 [GoalTest.java](test/GoalTest.java)，通过 40,036 次断言，覆盖金额输入与格式化、进位边界、闰日、跨年周历和 10,000 组随机金额。
- **安装包**　原 APK 通过 v1、v2、v3 签名验证、ZIP 对齐和包内完整性检查。应用清单没有申请权限。包内没有预填数据库、签名私钥或原生动态库。
- **从源码重建**　使用独立测试签名编译，再对照发行版。解包后的 `classes.dex`、`AndroidManifest.xml`、资源表和 5 个资源文件均逐字节一致。签名不同，两个 APK 的整包校验值也不同。

<details>
<summary><strong>核对安装包大小、SHA-256 与签名证书</strong></summary>

| 项目 | 值 |
| --- | --- |
| 安装包 | `save-a-cup-of-milk-tea-1.0.apk` |
| 文件大小 | 1,250,081 字节 |
| 包名 | `app.yibei.upgrade` |
| 应用版本 | `1.0`（versionCode 1） |
| Android SDK | 最低 23，目标 36，编译 36 |

发行版 APK 的 SHA-256

```text
FEBAF503DB283427F175DD9AE5ACC704118C377149A46D708376758C12DB388C
```

发行版签名证书的 SHA-256

```text
841DB55AC347194FCA5C71231B4FA93CC09ADF6587CE793D88B20EC24C224952
```

在 Windows 上打开下载目录，用 PowerShell 计算文件校验值，和上面第一串字符比较。

```powershell
Get-FileHash .\save-a-cup-of-milk-tea-1.0.apk -Algorithm SHA256
```

</details>

## 从源码构建

应用用 Java 和 Android 原生视图编写，使用系统自带的 SQLite。没有第三方运行时依赖，构建时也不需要 Gradle。

### 在 Windows 上生成 APK

准备 PowerShell 7、含 `javac` 和 `keytool` 的 JDK 17 或更高版本、Android SDK Platform 36 和 Build-Tools 36.0.0。设置 `JAVA_HOME` 和 `ANDROID_HOME`，分别指向 JDK 和 Android SDK 根目录。构建脚本使用本机已安装的工具，不会自行下载 SDK。

```powershell
git clone https://github.com/Learn-to-innovate-and-Surpass/18-save-a-cup-of-milk-tea.git
Set-Location 18-save-a-cup-of-milk-tea
.\Build.ps1
```

[Build.ps1](Build.ps1) 会先跑测试，再依次调用 AAPT2、javac、D8、zipalign 和 apksigner。完成后可在 `out\省一杯奶茶.apk` 找到自己签名的安装包。需要换目录时可以传入 `-JavaHome`、`-Sdk`、`-Output` 和 `-SigningDir`。

**关于更新**　首次构建会在当前 Windows 用户的本地应用数据目录生成签名材料，密码由 Windows DPAPI 保护。请把密钥和配套密码文件保存在仓库之外。自行生成的签名通常无法覆盖安装本仓库的发行版。要保留已有账本进行升级，需沿用相同包名和签名，并提高 `versionCode`。开发测试建议使用独立的模拟器。

### 只跑金额和日期测试

在仓库根目录执行下面两条命令即可。只需要 JDK，无需手机或 Android SDK。

```powershell
javac --release 11 -encoding UTF-8 -d out/tests app/src/main/java/app/yibei/upgrade/Goal.java test/GoalTest.java
java -cp out/tests app.yibei.upgrade.GoalTest
```

预期输出为 `OK 40036 checks`。

### 从哪儿读起

| 文件 | 负责什么 |
| --- | --- |
| [Goal.java](app/src/main/java/app/yibei/upgrade/Goal.java) | 金额以分为单位，计算余额和所需杯数，生成周一至周日的日期。 |
| [Ledger.java](app/src/main/java/app/yibei/upgrade/Ledger.java) | 保存目标与打卡记录。首次直接打卡时，创建目标和记下第一杯在同一个事务内完成。 |
| [MainActivity.java](app/src/main/java/app/yibei/upgrade/MainActivity.java) · [HistoryActivity.java](app/src/main/java/app/yibei/upgrade/HistoryActivity.java) | 首页、修改目标、撤销与历史明细。 |
| [MoneyField.java](app/src/main/java/app/yibei/upgrade/MoneyField.java) · [CalendarStrip.java](app/src/main/java/app/yibei/upgrade/CalendarStrip.java) | 金额输入、周历和每日打卡状态。 |
| [Meter.java](app/src/main/java/app/yibei/upgrade/Meter.java) · [PixelBurst.java](app/src/main/java/app/yibei/upgrade/PixelBurst.java) | 进度条与打卡时的像素动画。 |
| [MakeIcons.java](art/MakeIcons.java) · [界面资源](app/src/main/res/) | 像素奶茶图标、周历印章和橘猫插画。图标已包含在源码中，按需运行 `java art/MakeIcons.java` 即可重绘图标。 |
| [AndroidManifest.xml](app/src/main/AndroidManifest.xml) | 包名、版本、系统要求和启动入口。 |

## 一起改进

如果你在其他手机上遇到显示或打卡问题，欢迎[提交反馈](https://github.com/Learn-to-innovate-and-Surpass/18-save-a-cup-of-milk-tea/issues)。写上手机型号、系统版本、操作步骤，以及你期望看到和实际看到的金额，就很容易复现了。

本项目采用 [MIT 许可证](LICENSE)。欢迎把它改成自己的小目标。

<p align="center"><strong>下一杯，想给自己攒点什么？</strong></p>
