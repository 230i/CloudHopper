# 云跃 · Cloud Hopper

Android 横屏飞行小游戏。按住俯冲，沿下坡滑向谷底，在上坡松手起飞。赶在太阳落下前，看看自己能飞过几座岛。

[下载 v0.6.38 APK](https://github.com/230i/CloudHopper/releases/download/v0.6.38/CloudHopper-0.6.38.apk) · [GitHub Release](https://github.com/230i/CloudHopper/releases/tag/v0.6.38) · [源码 ZIP](https://github.com/230i/CloudHopper/archive/refs/tags/v0.6.38.zip) · [版本说明](RELEASE.md) · [素材说明](NOTICE.md)

Android 10+　·　原生 Java / Canvas　·　离线运行　·　简体中文 / 繁體中文 / English

[![小雀在云巢里熟睡](docs/screenshots/home.jpg)](docs/screenshots/README.md)

## 游戏截图

| 经典排行榜 | 双倍奖励 |
| :---: | :---: |
| [![本机经典模式前 20 名](docs/screenshots/board.jpg)](docs/screenshots/board.jpg) | [![连续拾取和滑行加分](docs/screenshots/pair.jpg)](docs/screenshots/pair.jpg) |


| 轻点唤醒 | 完成任务 |
| :---: | :---: |
| [![在山顶的云巢等待出发](docs/screenshots/ready.jpg)](docs/screenshots/ready.jpg) | [![飞行中的短提示](docs/screenshots/notice.jpg)](docs/screenshots/notice.jpg) |
| **双倍计分** | **跨海触云** |
| [![连续顺坡起飞，点亮双倍计分](docs/screenshots/combo.jpg)](docs/screenshots/combo.jpg) | [![跨海触云加分](docs/screenshots/clouds.jpg)](docs/screenshots/clouds.jpg) |
| **自由飞行** | **夜航选程** |
| [![自由飞行](docs/screenshots/free.jpg)](docs/screenshots/free.jpg) | [![夜航选程](docs/screenshots/long.jpg)](docs/screenshots/long.jpg) |
| **特殊任务** | **日落入眠** |
| [![查看星章进度](docs/screenshots/special.jpg)](docs/screenshots/special.jpg) | [![花猫在山坡上睡着](docs/screenshots/sleep.jpg)](docs/screenshots/sleep.jpg) |

[查看全部截图](docs/screenshots/README.md) · Android 14 测试环境 · 2160 × 1080

## 怎么玩

- **出发**　直接点主页的旅伴，或选经典模式后点一下画面。按住可接着俯冲，等候和唤醒期间不消耗日照。点左上角爪印更换旅伴。
- **经典**　保持水平速度来延长白天。过海会补回一部分日照，空中点按可以改变落点。连续三次顺坡起飞后进入双倍计分。弯箭头表示顺坡起飞，云朵表示触云，风轮和信封表示相应道具。离开前按住长下坡，在谷底附近松手。
- **经典排行榜**　点首页左上角奖杯，或日落结算后的分数和名次。只收录本机正常日落的经典局，保留最高 20 条，每页 5 条。同分时距离更远者在前，仍相同则先完成者在前。升级前的各项最高纪录在飞行手记中保留，排行榜从新版第一局开始。
- **自由飞行和夜航**　自由飞行不限时，落点标记的青绿、橙、红分别表示适合顺坡、需要调整、容易重落。夜航出发前可选 4.8 或 9.6 公里，分开记录当日最快时间。
- **云巢**　完成任务后立即累计下一组进度，新的基础倍率从下一局生效。收集谷底风轮和空中的信，挑战 18 枚特殊星章。任务完成时，画面上方会短暂显示提示。
- **旅伴**　四种动物各有五种动作叫声，可在爪印 → 当前旅伴叫声里试听和单独开关。每种动作有两种剪辑，另有唤醒和入眠的轻声。进入俯冲时，欢叫会淡出。

## 兼容性测试

[专项回放结果](qa/v0638/README.md) · [测试范围与复现说明](qa/compat/README.md) · Android 10 至 17 · 5 种横屏及方形窗口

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

产物位于 `build/CloudHopper-0.6.38.apk`。自签名构建适合在独立的测试设备或模拟器上运行。请勿将密码、密钥库或个人配置文件提交到 Git。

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
