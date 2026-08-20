# SMeeting 在Windows上的开发环境配置指南

## 概述

您的项目在WSL中：`\\wsl.localhost\Ubuntu\home\po3\po3\smeeting`

**好消息**：可以完全在Windows上开发Android应用，有两种方案：

1. **方案A（推荐）**：直接在WSL路径上开发（无需复制）
2. **方案B**：复制到Windows本地开发

---

## 方案A：直接在WSL路径开发（推荐）⭐

### 优势
- ✅ 无需复制文件，节省空间
- ✅ 保持Git历史完整
- ✅ 可以同时使用Windows和Linux工具
- ✅ 构建缓存共享

### 需要的软件

#### 1. **Android Studio** (必需)

**下载地址**：https://developer.android.com/studio

**安装步骤**：
1. 下载Windows版本
2. 运行安装程序（推荐安装到默认位置：`C:\Program Files\Android\Android Studio`）
3. 首次启动时选择"Standard"标准安装
4. 等待下载Android SDK、模拟器等组件

**配置**：
- SDK路径：`C:\Users\po3\AppData\Local\Android\Sdk`
- 自动安装最新的Android SDK Platform
- 自动安装Android Emulator（可选，真机测试更好）

#### 2. **JDK 17** (Android Studio自带，无需额外安装)

检查是否安装：
```powershell
# 打开PowerShell
java -version
```

如果需要单独安装：
- 下载：https://adoptium.net/temurin/releases/?version=17
- 选择Windows x64的MSI安装包

#### 3. **Android NDK** (用于编译C++代码)

在Android Studio中安装：
1. 打开Android Studio
2. File → Settings (或 Ctrl+Alt+S)
3. Appearance & Behavior → System Settings → Android SDK
4. 选择"SDK Tools"标签
5. 勾选以下项目：
   - ✅ **NDK (Side by side)** - 最新版本
   - ✅ **CMake** - 最新版本
   - ✅ **Android SDK Build-Tools** - 最新版本
6. 点击"Apply"开始下载安装

#### 4. **Git for Windows** (推荐但非必需)

**下载地址**：https://git-scm.com/download/win

**作用**：
- 更好的Git支持
- 提供Git Bash终端
- 与Android Studio集成

---

## 在Android Studio中打开WSL项目

### 步骤1：启动Android Studio

双击桌面图标或从开始菜单启动

### 步骤2：打开项目

**方法1：从欢迎界面**
1. 点击"Open"
2. 在地址栏输入：`\\wsl.localhost\Ubuntu\home\po3\po3\smeeting`
3. 点击"OK"

**方法2：从菜单**
1. File → Open
2. 在地址栏输入：`\\wsl.localhost\Ubuntu\home\po3\po3\smeeting`
3. 点击"OK"

**方法3：使用资源管理器**
1. 打开Windows文件资源管理器
2. 在地址栏输入：`\\wsl.localhost\Ubuntu\home\po3\po3\smeeting`
3. 右键点击项目文件夹
4. 选择"用Android Studio打开"（如果可用）

### 步骤3：等待Gradle同步

第一次打开项目时：
1. Android Studio会自动检测到这是一个Gradle项目
2. 点击"Trust Project"（信任项目）
3. 等待Gradle同步（首次可能需要5-15分钟）
   - 下载Gradle包装器
   - 下载项目依赖
   - 构建项目索引

**进度查看**：
- 底部状态栏会显示同步进度
- 如果出现错误，查看"Build"窗口

### 步骤4：配置NDK路径（如果需要）

如果Gradle同步失败提示找不到NDK：

1. File → Project Structure (Ctrl+Alt+Shift+S)
2. SDK Location
3. 检查"Android NDK location"是否正确
4. 应该类似：`C:\Users\po3\AppData\Local\Android\Sdk\ndk\26.1.10909125`

### 步骤5：首次构建

```
Build → Make Project (Ctrl+F9)
```

**可能遇到的问题**：

#### 问题1：找不到sherpa-ncnn

**解决方案**：sherpa-ncnn需要在WSL中构建

```bash
# 在WSL Ubuntu终端中执行
cd /home/po3/po3/smeeting

# 检查sherpa-ncnn
ls -la sherpa-ncnn/

# 如果不存在，克隆它
git clone https://github.com/k2-fsa/sherpa-ncnn.git

# 构建Android版本
cd sherpa-ncnn
./build-android-arm64-v8a.sh
./build-android-armeabi-v7a.sh
```

#### 问题2：权限问题

Windows可能无法写入某些WSL文件。

**解决方案**：
- 在WSL中执行：`chmod -R 777 /home/po3/po3/smeeting`
- 或者改用方案B（复制到Windows）

---

## 方案B：复制项目到Windows本地

如果方案A遇到权限或性能问题，可以将项目复制到Windows。

### 步骤1：选择目标位置

推荐位置：
- `D:\AndroidProjects\smeeting`（如果有D盘）
- `C:\Users\po3\AndroidStudioProjects\smeeting`

### 步骤2：复制项目

**方法1：使用Windows文件资源管理器**

1. 打开文件资源管理器
2. 在地址栏输入：`\\wsl.localhost\Ubuntu\home\po3\po3\smeeting`
3. 全选所有文件（Ctrl+A）
4. 复制（Ctrl+C）
5. 导航到目标文件夹（如`D:\AndroidProjects\`）
6. 粘贴（Ctrl+V）

**注意**：复制大约需要5-10分钟（项目约2GB）

**方法2：使用PowerShell**

```powershell
# 打开PowerShell（以管理员身份运行）

# 创建目标目录
New-Item -ItemType Directory -Path "D:\AndroidProjects\smeeting" -Force

# 复制项目（排除不必要的文件）
robocopy "\\wsl.localhost\Ubuntu\home\po3\po3\smeeting" "D:\AndroidProjects\smeeting" /E /Z /MT:8 /XD ".git" ".gradle" "build" ".idea" "*/build"
```

**方法3：使用WSL命令**

```bash
# 在WSL Ubuntu终端中
cd /home/po3/po3
cp -r smeeting /mnt/d/AndroidProjects/smeeting
```

### 步骤3：在Android Studio中打开

1. Android Studio → File → Open
2. 选择 `D:\AndroidProjects\smeeting`
3. 点击"OK"
4. 等待Gradle同步

### 步骤4：清理和重建

```
Build → Clean Project
Build → Rebuild Project
```

---

## 开发环境配置完成后的操作

### 1. 连接Android设备

**物理设备（推荐）**：
1. 手机启用开发者选项和USB调试
2. USB连接手机到电脑
3. 手机上允许USB调试授权
4. Android Studio会自动检测设备

**检查设备连接**：
```powershell
# 在PowerShell或CMD中
cd C:\Users\po3\AppData\Local\Android\Sdk\platform-tools
.\adb.exe devices
```

应该看到：
```
List of devices attached
XXXXXXXX    device
```

**模拟器（备选）**：
1. Tools → Device Manager
2. Create Device
3. 选择设备型号和系统版本
4. 点击启动

### 2. 运行应用

**方式1：使用工具栏**
1. 顶部工具栏选择设备
2. 点击绿色的"Run"按钮（或按Shift+F10）

**方式2：使用菜单**
1. Run → Run 'app'

**方式3：使用终端**
```powershell
# 在Android Studio内置终端或外部PowerShell
.\gradlew.bat installDebug
```

### 3. 调试应用

1. 设置断点：在代码行号左侧点击
2. Debug模式运行：点击"Debug"按钮（或Shift+F9）
3. 查看变量、调用栈、日志

**Logcat（日志查看）**：
- 底部工具栏 → Logcat
- 过滤标签：输入"SMeeting"或"ncnn"
- 选择日志级别：Verbose/Debug/Info/Warn/Error

---

## 项目结构说明

```
smeeting/
├── app/                          # 主应用模块
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/            # Kotlin代码
│   │   │   ├── cpp/             # C++ JNI代码
│   │   │   ├── assets/          # ASR模型文件
│   │   │   └── AndroidManifest.xml
│   │   └── test/                # 单元测试
│   └── build.gradle.kts         # 应用构建配置
├── core/                         # 核心模块
│   ├── media/                   # ASR引擎
│   ├── llm/                     # LLM引擎
│   ├── startup/                 # 启动管理
│   ├── common/                  # 公共工具
│   └── ui/                      # UI主题
├── domain/                       # 领域层（业务逻辑）
├── data/                         # 数据层（Repository实现）
├── feature/                      # 功能模块
│   ├── home/                    # 主界面
│   ├── history/                 # 历史记录
│   └── settings/                # 设置
├── sherpa-ncnn/                 # ASR引擎（子模块）
├── build.gradle.kts             # 项目级构建配置
├── settings.gradle.kts          # Gradle设置
├── gradle.properties            # Gradle属性
└── local.properties             # 本地配置（SDK路径）
```

---

## 常见开发任务

### 修改代码

1. **Kotlin代码**：`app/src/main/java/` 和各个模块的 `src/main/java/`
2. **UI界面**：`feature/*/src/main/java/` 中的Compose文件
3. **C++代码**：`core/media/src/main/cpp/` 和 `core/llm/src/main/cpp/`

**示例：修改主界面**
```
feature/home/src/main/java/com/stardazz/smeeting/feature/home/ASRScreen.kt
```

### 添加依赖库

编辑相应模块的 `build.gradle.kts`：

```kotlin
dependencies {
    implementation("androidx.compose.material3:material3:1.2.0")
    // 添加新依赖
}
```

点击右上角的"Sync Now"同步Gradle。

### 编译APK

**Debug版本**（开发测试）：
```
Build → Build Bundle(s) / APK(s) → Build APK(s)
```
生成位置：`app/build/outputs/apk/debug/app-debug.apk`

**Release版本**（发布）：
```
Build → Generate Signed Bundle / APK → APK
```
需要配置签名密钥。

### 查看编译错误

**构建输出**：
- 底部工具栏 → Build
- 双击错误信息跳转到代码

**Gradle控制台**：
- 底部工具栏 → Build → Gradle Console
- 查看详细编译日志

### Git操作（如果安装了Git）

Android Studio内置Git支持：
1. VCS → Git → Pull/Push/Commit
2. 底部工具栏 → Git
3. 右键文件 → Git → ...

---

## 性能优化建议

### 1. Gradle配置优化

编辑 `gradle.properties`：

```properties
# 启用并行编译
org.gradle.parallel=true

# 增加堆内存
org.gradle.jvmargs=-Xmx4096m -XX:MaxMetaspaceSize=512m

# 启用Gradle守护进程
org.gradle.daemon=true

# 启用配置缓存
org.gradle.configuration-cache=true
```

### 2. Android Studio配置

File → Settings：

1. **增加内存**：
   - Help → Edit Custom VM Options
   - 修改：`-Xmx4096m`

2. **禁用不需要的插件**：
   - Plugins → 禁用不用的插件

3. **排除文件索引**：
   - Editor → File Types → Ignore files and folders
   - 添加：`*.so;*.a;build;.gradle`

### 3. 使用SSD存储项目

如果可能，将项目放在SSD硬盘上以提高编译速度。

---

## 常见问题解答

### Q1: Gradle同步失败

**可能原因**：
- 网络问题（下载依赖）
- NDK未安装
- JDK版本不匹配

**解决方案**：
1. 检查网络连接
2. 安装NDK（见上文）
3. File → Project Structure → JDK Location → 使用JDK 17
4. 清理缓存：File → Invalidate Caches → Restart

### Q2: C++编译失败

**常见错误**：找不到`sherpa-ncnn`或`ncnn`

**解决方案**：
1. 确保`sherpa-ncnn`目录存在
2. 在WSL中构建sherpa-ncnn（见上文）
3. 检查CMakeLists.txt中的路径

### Q3: 无法连接设备

**解决方案**：
1. 确认手机已启用USB调试
2. 尝试重新插拔USB线
3. 更换USB端口
4. 安装手机驱动（部分手机需要）
5. 检查adb连接：
   ```powershell
   adb kill-server
   adb start-server
   adb devices
   ```

### Q4: 应用闪退

**调试方法**：
1. 查看Logcat日志
2. 使用Debug模式运行
3. 检查权限是否授予
4. 查看崩溃堆栈

### Q5: 编译太慢

**优化方法**：
1. 关闭不必要的程序释放内存
2. 使用增量编译（默认启用）
3. 升级硬件（SSD、增加内存）
4. 使用Gradle构建缓存

### Q6: WSL路径性能慢

如果从WSL路径开发遇到性能问题：
- **方案1**：将项目复制到Windows本地（方案B）
- **方案2**：升级到WSL 2并调整配置
- **方案3**：使用Linux开发环境

---

## 推荐的插件（可选）

在Android Studio中安装插件：File → Settings → Plugins

1. **Key Promoter X**：学习快捷键
2. **Rainbow Brackets**：彩虹括号，便于代码阅读
3. **GitToolBox**：增强Git功能
4. **Kotlin Fill Class**：快速填充参数
5. **ADB Idea**：快速ADB操作

---

## 学习资源

### Android开发
- 官方文档：https://developer.android.com
- Kotlin官方：https://kotlinlang.org
- Jetpack Compose：https://developer.android.com/jetpack/compose

### Android Studio
- 官方教程：https://developer.android.com/studio/intro
- 快捷键：Help → Keyboard Shortcuts PDF

### 项目相关
- Sherpa-NCNN：https://k2-fsa.github.io/sherpa/ncnn/
- NCNN：https://github.com/Tencent/ncnn
- 项目GitHub：https://github.com/YihanLi-erisaer/smeeting

---

## 快速开始清单

### ✅ 必需步骤

- [ ] 安装Android Studio
- [ ] 配置Android SDK
- [ ] 安装NDK和CMake
- [ ] 在Android Studio中打开项目（WSL路径或复制到Windows）
- [ ] 等待Gradle同步完成
- [ ] 构建sherpa-ncnn（在WSL中）
- [ ] 连接Android设备或启动模拟器
- [ ] 运行应用

### ✅ 可选但推荐

- [ ] 安装Git for Windows
- [ ] 配置Gradle性能优化
- [ ] 安装实用插件
- [ ] 阅读项目架构文档

---

## 总结

### 推荐方案对比

| 特性 | 方案A（WSL直接开发） | 方案B（复制到Windows） |
|------|---------------------|---------------------|
| 文件同步 | ✅ 自动 | ❌ 手动 |
| Git历史 | ✅ 完整 | ⚠️ 需重新初始化 |
| 性能 | ⚠️ 可能稍慢 | ✅ 最快 |
| 磁盘空间 | ✅ 省空间 | ❌ 双倍空间 |
| Linux工具 | ✅ 可用 | ❌ 需WSL |

### 我的建议

1. **新手或简单修改**：使用方案A（直接在WSL路径开发）
2. **频繁开发或性能敏感**：使用方案B（复制到Windows）
3. **团队协作**：使用Git管理，方案A或B都可以

---

## 下一步

安装好Android Studio后，您可以：

1. **熟悉界面**：打开项目，浏览代码结构
2. **运行应用**：在真机或模拟器上测试
3. **修改代码**：尝试修改UI文本或颜色
4. **查看日志**：使用Logcat了解应用运行情况
5. **阅读文档**：理解项目架构和技术栈

**祝您开发顺利！** 🚀
