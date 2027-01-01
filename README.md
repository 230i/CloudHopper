# 云跃 · Cloud Hopper

Android 横屏飞行小游戏。按住俯冲，沿下坡滑向谷底，在上坡松手起飞。赶在太阳落下前，看看自己能飞过几座岛。

[下载 v0.6.40 APK](https://github.com/230i/CloudHopper/releases/download/v0.6.40/CloudHopper-0.6.40.apk) · [GitHub Release](https://github.com/230i/CloudHopper/releases/tag/v0.6.40) · [源码 ZIP](https://github.com/230i/CloudHopper/archive/refs/tags/v0.6.40.zip) · [版本说明](RELEASE.md) · [素材说明](NOTICE.md)

Android 10+　·　原生 Java / Canvas　·　离线运行　·　简体中文 / 繁體中文 / English

> [!WARNING]
> **首次启动 v0.6.40 会清空 v0.6.39 及更早版本的本地数据**，包括成绩、云巢、任务、星章、暂停存档和设置。需要留存旧得分榜的玩家，请先在旧版导出前 20 名。导出文件不含其他进度。自本版起，后续更新请直接覆盖安装，卸载会删除本地进度。

[![花猫在云巢里熟睡](docs/screenshots/home.jpg)](docs/screenshots/README.md)

## 游戏截图

| **连续顺坡，开启双倍计分** | **高空触云** |
| :---: | :---: |
| [![连续顺坡，开启双倍计分](docs/screenshots/combo.jpg)](docs/screenshots/combo.jpg) | [![高空触云](docs/screenshots/clouds.jpg)](docs/screenshots/clouds.jpg) |
| **岛尾长下坡与起飞坡** | **沿海岸进入下一座岛** |
| [![岛尾长下坡与起飞坡](docs/screenshots/ramp.jpg)](docs/screenshots/ramp.jpg) | [![沿海岸进入下一座岛](docs/screenshots/inlet.jpg)](docs/screenshots/inlet.jpg) |
| **自由飞行** | **夜航竞速起步** |
| [![自由飞行](docs/screenshots/free.jpg)](docs/screenshots/free.jpg) | [![夜航竞速起步](docs/screenshots/race.jpg)](docs/screenshots/race.jpg) |
| **日落前的最后一段飞行** | **入睡后显示本局名次** |
| [![日落前的最后一段飞行](docs/screenshots/sunset.jpg)](docs/screenshots/sunset.jpg) | [![入睡后显示本局名次](docs/screenshots/sleep.jpg)](docs/screenshots/sleep.jpg) |
| **云巢任务进度** | **特殊星章** |
| [![云巢任务进度](docs/screenshots/goals.jpg)](docs/screenshots/goals.jpg) | [![特殊星章](docs/screenshots/special.jpg)](docs/screenshots/special.jpg) |
| **折叠屏尺寸下的结算** | **第 20 级云巢「日冕天宫」** |
| [![折叠屏尺寸下的结算](docs/screenshots/fold.jpg)](docs/screenshots/fold.jpg) | [![第 20 级云巢「日冕天宫」](docs/screenshots/palace.jpg)](docs/screenshots/palace.jpg) |

[查看全部 28 张截图](docs/screenshots/README.md) · v0.6.40 · Android 14 自动回放与界面测试，含折叠屏和窄窗口布局。

## 怎么玩

- **出发**　直接点主页的旅伴，或选经典模式后点一下画面。按住可接着俯冲，等候和唤醒期间不消耗日照。点左上角爪印更换旅伴。
- **经典**　保持水平速度来延长白天。过海会补回一部分日照，空中点按可以改变落点。连续三次顺坡起飞后进入双倍计分。弯箭头表示顺坡起飞，云朵表示触云，风轮和信封表示相应道具。离开前按住长下坡，在谷底附近松手。
- **经典排行榜**　日落时直接显示本局得分和相邻名次。点分数或主页奖杯查看本机榜。得分、距离、最长双倍、触云和连击分别保留前 20 名。只有得分榜支持文件导入与导出。
- **练习**　自由模式起跳后，暂停可重练刚才的一跳。练习点只保留在本次运行中。
- **自由飞行和夜航**　自由飞行不限时，落点标记的青绿、橙、红分别表示适合顺坡、需要调整、容易重落。夜航出发前可选 4.8 或 9.6 公里，分开记录当日最快时间。
- **云巢**　20 组共 60 项成长目标。完成一组后，下一组立即开始计数，新的基础倍率从下一局生效。满级为 ×3.0。收集谷底风轮和空中的信，挑战 18 枚特殊星章。任务完成时，画面上方会短暂显示提示。
- **旅伴**　四种动物各有五种动作叫声，可在爪印 → 当前旅伴叫声里试听和单独开关。每种动作有两种剪辑，另有唤醒和入眠的轻声。进入俯冲时，欢叫会淡出。

## 兼容性测试

[专项回放结果](qa/v0640/README.md) · [测试范围与复现说明](qa/compat/README.md)

## 桌面图标

后续版本沿用 v0.6.33 恢复的 v0.6.28 经典图标。构建前会检查图标文件和应用清单中的图标引用。可运行 `python3 qa/check_icon.py` 单独验证。

## 从源码运行

使用 Linux 或 WSL、JDK 17、Python 3、Bash、zip、Android SDK Platform 35 和 Build Tools 35.0.0。将 ANDROID_HOME 指向 SDK 目录。

```bash
bash test.sh
bash qa/v0628/test-mixer.sh
```

首次构建可在仓库外创建自己的签名库。按提示设置并妥善保管密码。下次构建沿用同一文件。

```bash
mkdir -p "$HOME/.android"
export KEYSTORE="$HOME/.android/cloudhopper-local.p12"
if [ ! -e "$KEYSTORE" ]; then
  keytool -genkeypair -storetype PKCS12 -keystore "$KEYSTORE" \
    -alias cloudhopper -keyalg RSA -keysize 3072 -validity 12000 \
    -dname "CN=Cloud Hopper Local Build"
fi
read -rs -p 'Keystore password: ' KEYPASS
echo
export KEYPASS
bash build.sh
unset KEYPASS
```

产物位于 `build/CloudHopper-0.6.40.apk`。自签名构建适合在独立的测试设备或模拟器上运行。请勿将密码、密钥库或个人配置文件提交到 Git。

## 项目结构

| 目录 | 内容 |
| --- | --- |
| src/studio/cloudhopper/game | 飞行物理、镜头、图形、声音与进度 |
| assets、res | 游戏素材、字体、语言和图标 |
| tests、qa | 固定步长回放、滑行和日落回归测试、偏好与音频模拟测试 |

## 许可

项目代码采用 [GNU GPL v3.0 许可证（GPL-3.0-only）](LICENSE)。字体、录音与其他媒体文件的使用范围见 [NOTICE.md](NOTICE.md)。

Copyright (C) 2027 230i and Cloud Hopper contributors

This program is free software. You can redistribute it and/or modify it under
the terms of the GNU General Public License as published by the Free Software
Foundation, version 3 only.

This program is distributed in the hope that it will be useful, but WITHOUT
ANY WARRANTY, without even the implied warranty of MERCHANTABILITY or FITNESS
FOR A PARTICULAR PURPOSE. See the GNU General Public License for more details.

You should have received a copy of the GNU General Public License along with
this program. If not, see <https://www.gnu.org/licenses/>.
