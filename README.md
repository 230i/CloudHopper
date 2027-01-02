# 云跃 · Cloud Hopper

Android 横屏飞行小游戏。按住俯冲，沿下坡滑向谷底，在上坡松手起飞。赶在太阳落下前，看看自己能飞过几座岛。

[下载 v0.6.52 APK](https://github.com/230i/CloudHopper/releases/download/v0.6.52/CloudHopper-0.6.52.apk) · [GitHub Release](https://github.com/230i/CloudHopper/releases/tag/v0.6.52) · [源码 ZIP](https://github.com/230i/CloudHopper/archive/refs/tags/v0.6.52.zip) · [版本说明](RELEASE.md) · [素材说明](NOTICE.md)

Android 10+　·　原生 Java / Canvas　·　离线运行　·　简体中文 / 繁體中文 / English

> **更新提示**　v0.6.40 及以后的玩家直接覆盖安装即可。请勿卸载，进度只保存在本机。若还在使用 v0.6.39 或更早的版本，首次跨过 v0.6.40 时会清空旧数据，请先导出前 20 名成绩。

[![云巢里的花猫](docs/screenshots/home.jpg)](docs/screenshots/README.md)

## 选一只旅伴

点击主页的爪印，在已解锁旅伴下方选择「装扮」。12 只动物可以分别搭配。先试穿，再确认购买或佩戴。头饰随耳朵和头部转动，围巾保留原画的明暗，背饰随起落摆动，尾迹沿飞行路线展开。

| 试穿头饰 | 选择旅伴 |
| --- | --- |
| ![花猫试穿草帽](docs/screenshots/closet.jpg) | ![选择旅伴](docs/screenshots/friends.jpg) |

48 款装扮包括 12 件头饰、12 件颈饰、8 件背饰、10 种尾迹、6 套主题。部分可直接佩戴，其余用星币、云巢等级或极光成就解锁。装扮不改变飞行参数或分数。新档有两只旅伴，星币从零开始。

## 一次飞得更远

按住下坡，在上坡松开，连续三次顺滑起飞进入 ×2。过海时短按和长按可以改变落点和动作。接近岸边时注意看坡面，过早扎向上坡仍可能断倍。

| 顺坡起飞 | 跨岛 |
| --- | --- |
| ![顺坡加倍](docs/screenshots/combo.jpg) | ![飞越海湾](docs/screenshots/inlet.jpg) |

## 极光远征

连续加倍 30 秒后得分升至 ×3，之后每 30 秒改变一次天空。暂停冻结计时，断连后重新累计。四档计分相同，最高一档持续至断连或本局结束。

| 30 秒 · 极光初现 | 60 秒 · 星河穿行 |
| --- | --- |
| ![青绿光幕](docs/screenshots/tier1.jpg) | ![蓝紫星河](docs/screenshots/tier2.jpg) |
| **90 秒 · 极夜绽放** | **120 秒 · 极光之巅** |
| ![玫红光带与流星](docs/screenshots/tier3.jpg) | ![金色星冠](docs/screenshots/tier4.jpg) |

任务页可查七项极光成就。成就奖励与光幕分档分别计算。本机排行榜保留得分最高的 20 局。

[更多游戏截图](docs/screenshots/README.md) · [专项回放结果](qa/v0652/README.md) · [兼容性测试](qa/compat/README.md)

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

默认公开包位于 `build/CloudHopper-<版本>.apk`，新档从 0 星币开始。个人实测使用 [单独构建流程](qa/playtest/README.md)，只供测试。自签名构建适合在独立的测试设备或模拟器上运行。请勿将密码、密钥库或个人配置文件提交到 Git。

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
