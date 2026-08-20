# SMeeting Android应用 - 编译与安装指南

## 项目概述

**SMeeting** 是一个基于设备端的实时语音识别和会议记录Android应用：
- **实时语音转文字**（使用Sherpa-NCNN引擎）
- **本地AI总结**（可选，使用Qwen3 0.6B模型）
- **完全离线运行**（隐私保护）
- **GPU加速支持**（Vulkan，CPU自动降级）

**当前版本**: 4.1.4

---

## 方案选择

### 方案A：直接安装APK（最简单，推荐）

如果项目中已有编译好的APK文件：

1. 在项目中查找APK文件：
   ```bash
   \\wsl.localhost\Ubuntu\home\po3\po3\smeeting\app\build\outputs\apk\debug\app-debug.apk
   ```

2. 将APK复制到手机：
   - 通过USB数据线连接手机和电脑
   - 复制APK文件到手机的`Download`文件夹
   
3. 在手机上安装：
   - 打开文件管理器，找到APK文件
   - 点击安装（需要允许"未知来源"应用安装）

---

### 方案B：从源码编译（完整流程）

## 一、环境准备

### 1.1 必需软件

#### Windows环境
- **Android Studio**（最新版本）
  - 下载：https://developer.android.com/studio
  - 包含Android SDK和基本工具

- **JDK 17**
  - Android Studio自带，或单独下载OpenJDK 17

- **Android NDK**（C++编译）
  - 在Android Studio中：Tools → SDK Manager → SDK Tools
  - 勾选"NDK (Side by side)"和"CMake"

- **WSL2** (Windows Subsystem for Linux)
  - 您已经安装Ubuntu，满足要求

#### 手机要求
- Android 8.0+ 系统
- 至少2GB RAM（运行LLM需要更多）
- ARM处理器（arm64-v8a 或 armeabi-v7a）
- 麦克风权限

---

## 二、编译步骤

### 2.1 检查项目完整性

在WSL终端中执行：

```bash
cd /home/po3/po3/smeeting

# 检查关键文件
ls -la build.gradle.kts
ls -la settings.gradle.kts
ls -la app/build.gradle.kts

# 检查子模块
ls -la sherpa-ncnn/
```

### 2.2 初始化子模块（如果需要）

```bash
# 如果sherpa-ncnn目录不存在或为空
git submodule update --init --recursive

# 克隆sherpa-ncnn（如果还没有）
git clone https://github.com/k2-fsa/sherpa-ncnn.git
```

### 2.3 构建sherpa-ncnn for Android

参考官方文档：https://k2-fsa.github.io/sherpa/ncnn/android/build-sherpa-ncnn.html

```bash
cd sherpa-ncnn

# 为Android构建（需要NDK）
# 这一步会生成必需的libncnn.a和头文件
./build-android-arm64-v8a.sh
./build-android-armeabi-v7a.sh
```

### 2.4 编译Android应用

#### 方法1：使用Android Studio（推荐）

1. 打开Android Studio
2. File → Open → 选择 `\\wsl.localhost\Ubuntu\home\po3\po3\smeeting`
3. 等待Gradle同步完成（首次可能需要下载依赖，较慢）
4. Build → Make Project
5. Build → Build Bundle(s) / APK(s) → Build APK(s)

APK生成位置：
```
app/build/outputs/apk/debug/app-debug.apk
```

#### 方法2：使用命令行（在WSL中）

```bash
cd /home/po3/po3/smeeting

# 确保gradlew有执行权限
chmod +x gradlew

# 编译Debug版本
./gradlew :app:assembleDebug

# 或编译Release版本（需要签名配置）
./gradlew :app:assembleRelease
```

编译成功后，APK位于：
```
app/build/outputs/apk/debug/app-debug.apk
```

#### 方法3：在Windows中编译

```cmd
cd \\wsl.localhost\Ubuntu\home\po3\po3\smeeting
gradlew.bat :app:assembleDebug
```

---

## 三、安装到手机

### 3.1 通过USB安装（推荐）

1. **启用开发者选项**（手机端）：
   - 设置 → 关于手机 → 连续点击"版本号" 7次
   - 返回设置 → 系统 → 开发者选项
   - 启用"USB调试"

2. **连接手机**：
   - 用USB数据线连接手机和电脑
   - 手机上允许USB调试授权

3. **安装APK**（在WSL中）：
   ```bash
   cd /home/po3/po3/smeeting
   
   # 检查设备连接
   adb devices
   
   # 安装APK
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

4. **安装APK**（在Windows中）：
   ```cmd
   cd \\wsl.localhost\Ubuntu\home\po3\po3\smeeting
   adb install -r app\build\outputs\apk\debug\app-debug.apk
   ```

### 3.2 手动安装

1. 将APK文件复制到手机（通过USB、蓝牙、或云盘）
2. 在手机上：
   - 设置 → 安全 → 允许安装未知应用
   - 打开文件管理器，点击APK文件
   - 点击"安装"

---

## 四、首次使用

### 4.1 授予权限

首次启动应用时，需要授予：
- **麦克风权限**（用于语音识别）
- **存储权限**（保存录音和转录历史）

### 4.2 ASR模型（自动加载）

应用内置ASR模型文件（位于`app/src/main/assets/`）：
- `encoder.param` / `encoder.bin`
- `decoder.param` / `decoder.bin`
- `joiner.param` / `joiner.bin`
- `tokens.txt`

首次启动会自动加载，无需额外操作。

### 4.3 LLM模型（可选下载）

如果需要使用**AI总结功能**：

1. 在应用中打开"历史记录"页面
2. 点击任意转录条目
3. 点击"✨总结"按钮
4. 首次使用会提示下载Qwen3 0.6B模型（约1.5GB）
5. 下载完成后即可使用AI总结功能

**下载来源**：https://mirrors.sdu.edu.cn/ncnn_modelzoo/qwen3_0.6b/

**存储位置**：应用内部存储 `/data/data/包名/files/qwen3_0.6b_ncnn/`

---

## 五、功能说明

### 5.1 实时语音识别

1. 主界面点击"开始"按钮
2. 对着麦克风说话
3. 实时显示识别结果
4. 点击"停止"保存到历史记录

**特性**：
- 流式识别（边说边转）
- 自动添加标点符号
- 中英文混合支持
- 支持Beam Search（设置中开启，更准确但稍慢）

### 5.2 历史记录管理

- 查看所有转录记录
- 复制文本
- 删除条目
- 查看详情
- AI总结（需下载模型）

### 5.3 AI总结功能

对转录文本生成：
- 简要总结
- 关键要点
- 行动项
- 决策事项
- 后续步骤

**性能**（参考Helio G99处理器）：
- 内存占用：~1.4GB
- 生成速度：~1 token/秒
- 平均总结时间：~60秒

### 5.4 设置选项

- **主题切换**：深色/浅色/跟随系统
- **Beam Search**：开启提高准确率（稍慢）
- **关于**：版本信息

---

## 六、性能参数

### ASR性能（Helio G99 CPU）

| 指标 | 数值 |
|-----|-----|
| 内存占用 | ~250 MB |
| 延迟 | ~120 ms |
| 中文准确率（嘈杂） | ~89% |
| 中文准确率（安静） | ~95% |
| 英文准确率（嘈杂） | ~92% |
| 英文准确率（安静） | ~97% |

### LLM性能（Qwen3 0.6B）

| 指标 | 数值 |
|-----|-----|
| 内存占用 | ~1.4 GB |
| 量化方式 | FP16 |
| 生成速度 | ~1.0 token/秒 |
| 总结时间 | ~60秒 |

---

## 七、常见问题

### Q1: 编译失败：找不到sherpa-ncnn

**解决方案**：
```bash
cd /home/po3/po3/smeeting
git clone https://github.com/k2-fsa/sherpa-ncnn.git
cd sherpa-ncnn
./build-android-arm64-v8a.sh
```

### Q2: 编译失败：NDK not found

**解决方案**：
1. 打开Android Studio
2. Tools → SDK Manager → SDK Tools
3. 勾选"NDK (Side by side)"
4. 点击Apply安装

### Q3: APK安装失败

**可能原因**：
- 手机未启用"未知来源"安装
- 手机架构不匹配（需要ARM处理器）
- 签名问题（Release版本需要配置签名）

**解决方案**：
- 安装Debug版本（无需签名）
- 检查手机CPU架构（设置→关于手机）

### Q4: 应用闪退

**可能原因**：
- 未授予麦克风权限
- 内存不足（运行LLM需要至少2GB RAM）
- 模型文件损坏

**解决方案**：
```bash
# 查看崩溃日志
adb logcat | grep -i "crash\|error\|exception"
```

### Q5: 语音识别不准确

**改进方法**：
1. 设置 → 启用"Beam Search"
2. 在安静环境下使用
3. 说话清晰、语速适中
4. 更新到最新模型文件

### Q6: LLM下载慢或失败

**解决方案**：
1. 使用稳定的网络环境
2. 确保有足够存储空间（至少2GB）
3. 如果下载中断，重新点击"下载"会续传
4. 手动下载并复制到：`/data/data/包名/files/qwen3_0.6b_ncnn/`

---

## 八、进阶操作

### 8.1 替换ASR模型

1. 准备新的模型文件（与Sherpa-NCNN兼容）
2. 替换`app/src/main/assets/`中的文件
3. 保持文件名不变
4. 重新编译应用

### 8.2 使用不同的LLM模型

修改`LlmModelManager.kt`中的下载URL和文件列表，替换为其他ncnn格式的模型。

### 8.3 自定义提示词

编辑`GenerateMeetingMinutesUseCase.kt`中的`buildMinutesPrompt()`方法，调整AI总结的格式和内容。

### 8.4 调试模式

```bash
# 启用详细日志
adb shell setprop log.tag.SMeeting DEBUG

# 实时查看日志
adb logcat -s SMeeting:D
```

---

## 九、卸载和清理

### 卸载应用

**手机端**：
- 长按应用图标 → 卸载

**命令行**：
```bash
adb uninstall <包名>
```

### 清理编译产物

```bash
cd /home/po3/po3/smeeting
./gradlew clean
rm -rf app/build
rm -rf .gradle
```

---

## 十、获取帮助

### 项目信息

- **GitHub**: https://github.com/YihanLi-erisaer/smeeting
- **问题反馈**: 在GitHub上提交Issue
- **文档**: 查看项目README.md

### 相关资源

- **Sherpa-NCNN**: https://github.com/k2-fsa/sherpa-ncnn
- **NCNN**: https://github.com/Tencent/ncnn
- **Android开发文档**: https://developer.android.com

---

## 十一、快速命令参考

### 编译命令

```bash
# WSL/Linux
cd /home/po3/po3/smeeting
./gradlew :app:assembleDebug           # Debug版本
./gradlew :app:assembleRelease         # Release版本
./gradlew clean                        # 清理

# Windows
cd \\wsl.localhost\Ubuntu\home\po3\po3\smeeting
gradlew.bat :app:assembleDebug
```

### ADB命令

```bash
adb devices                            # 查看连接的设备
adb install -r app.apk                 # 安装APK
adb uninstall <包名>                   # 卸载
adb logcat                             # 查看日志
adb shell pm list packages             # 列出所有应用
```

### 项目结构检查

```bash
ls -la build.gradle.kts                # 主构建文件
ls -la app/build.gradle.kts            # 应用构建文件
ls -la app/src/main/assets/            # ASR模型文件
ls -la core/media/src/main/cpp/        # ASR C++代码
ls -la core/llm/src/main/cpp/          # LLM C++代码
```

---

## 总结

### 最简单的方式（推荐新手）

1. 检查是否已有APK：`\\wsl.localhost\Ubuntu\home\po3\po3\smeeting\app\build\outputs\apk\debug\app-debug.apk`
2. 如果有，直接复制到手机安装
3. 如果没有，在Android Studio中打开项目，点击Build → Build APK

### 完整流程（开发者）

1. 安装Android Studio + NDK
2. 克隆sherpa-ncnn并构建
3. 使用gradlew编译项目
4. 通过adb安装到手机
5. 授予权限并开始使用

**祝您使用愉快！** 🎉
