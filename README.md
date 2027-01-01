# 云跃 · Cloud Hopper

Android 横屏飞行小游戏。按住俯冲，沿下坡滑向谷底，在上坡松手起飞。赶在太阳落下前，看看自己能飞过几座岛。

[下载 v0.6.33 APK](https://github.com/230i/CloudHopper/releases/download/v0.6.33/CloudHopper-0.6.33.apk) · [GitHub Release](https://github.com/230i/CloudHopper/releases/tag/v0.6.33) · [版本说明](RELEASE.md) · [素材说明](NOTICE.md)

Android 10+　·　原生 Java / Canvas　·　离线运行　·　简体中文 / 繁體中文 / English

[![云跃主界面，小雀站在晨光里的绿色山坡上](docs/screenshots/home.jpg)](docs/screenshots/README.md)

## 游戏截图

| 连续滑行 · 双倍计分 | 穿过云层 |
| :---: | :---: |
| [![花猫从山谷起飞，进入双倍计分](docs/screenshots/combo.jpg)](docs/screenshots/combo.jpg) | [![花猫飞上云端](docs/screenshots/clouds.jpg)](docs/screenshots/clouds.jpg) |
| **跨海飞往薄荷岛** | **夜航竞速** |
| [![飞向第三座岛，帆船从下方经过](docs/screenshots/islands.jpg)](docs/screenshots/islands.jpg) | [![三位旅伴在月下冲向终点](docs/screenshots/race.jpg)](docs/screenshots/race.jpg) |
| **选择旅伴** | **日落归巢** |
| [![小雀、企鹅、花猫和飞鼠](docs/screenshots/friends.jpg)](docs/screenshots/friends.jpg) | [![花猫在山坡入睡，显示本局成绩](docs/screenshots/sleep.jpg)](docs/screenshots/sleep.jpg) |

[查看全部 12 张高清截图](docs/screenshots/README.md) · v0.6.32 中文版（v0.6.33 游戏画面相同） · Android 14 测试环境 · 2160 × 1080

## 怎么玩

- **经典**　保持水平速度来延长白天。过海会补回一部分日照，空中点按可以改变落点。连续三次顺坡起飞后进入双倍计分。
- **自由飞行和夜航**　不受日落限制的练习与 4.8 公里竞速。可在设置中选择镜头与画质。
- **云巢**　完成任务提升基础倍率。收集谷底风轮和空中的信，挑战特殊星章。
- **旅伴**　四种动物各有五种动作叫声，可分别试听和开关。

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

产物位于 `build/CloudHopper-0.6.33.apk`。自签名构建适合在独立的测试设备或模拟器上运行。请勿将密码、密钥库或个人配置文件提交到 Git。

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
