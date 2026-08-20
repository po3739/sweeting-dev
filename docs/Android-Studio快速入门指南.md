# Android Studio 快速入门指南（零基础版）

## 🎯 目标读者

本指南面向**从未使用过Android Studio**的开发者，帮助你在30分钟内掌握基本操作。

---

## 📚 目录

1. [界面布局认识](#1-界面布局认识)
2. [打开项目](#2-打开项目)
3. [项目结构导航](#3-项目结构导航)
4. [编辑代码](#4-编辑代码)
5. [运行和调试](#5-运行和调试)
6. [常用快捷键](#6-常用快捷键)
7. [实用技巧](#7-实用技巧)
8. [常见问题](#8-常见问题)

---

## 1. 界面布局认识

### 主界面组成

```
┌─────────────────────────────────────────────────────────┐
│  菜单栏: File Edit View Navigate Code...               │
├─────────────────────────────────────────────────────────┤
│  工具栏: ▶️ Run | 🐛 Debug | 🔨 Build | ...            │
├──────────┬──────────────────────────────────────────────┤
│          │                                              │
│  项目树  │           代码编辑区                         │
│  (左侧)  │      (中间，可多标签切换)                     │
│          │                                              │
│          │                                              │
├──────────┴──────────────────────────────────────────────┤
│  底部工具栏: Logcat | Build | Terminal | TODO | ...    │
└─────────────────────────────────────────────────────────┘
```

### 关键区域说明

#### 1.1 项目树（左侧面板）

**切换视图模式**：顶部下拉菜单
- **Project**：显示实际文件结构（推荐用于理解项目）
- **Android**：逻辑分组视图（默认，适合日常开发）
- **Packages**：按包名分组
- **Scratches and Consoles**：临时文件

**常用快捷键**：
- `Alt + 1`：显示/隐藏项目树
- `Alt + Home`：导航栏激活

#### 1.2 代码编辑区（中间）

**功能**：
- 多标签切换（像浏览器）
- 代码高亮、自动补全
- 行号、折叠、面包屑导航
- Split模式（分屏编辑）

**快捷键**：
- `Ctrl + Tab`：切换标签
- `Ctrl + W`：关闭当前标签
- `Ctrl + Shift + A`：查找所有操作
- `Ctrl + /`：注释/取消注释

#### 1.3 底部工具栏

**常用窗口**：
- **Logcat**：查看应用运行日志（调试必备！）
- **Build**：编译输出和错误信息
- **Terminal**：内置终端，可以执行命令
- **TODO**：查看代码中的TODO标记
- **Gradle**：Gradle任务列表

**快捷键**：
- `Alt + 4`：打开/关闭Run窗口
- `Alt + 6`：打开/关闭Logcat
- `Alt + F12`：打开Terminal

#### 1.4 右侧工具栏（默认隐藏）

- **Gradle**：Gradle任务
- **Database**：数据库工具
- **Maven**：Maven项目管理

---

## 2. 打开项目

### 方法1：欢迎界面打开（首次启动）

1. 启动Android Studio
2. 看到欢迎界面
3. 点击 **"Open"** 按钮
4. 导航到项目路径：`\\wsl.localhost\Ubuntu\home\po3\po3\smeeting`
5. 点击 **"OK"**

### 方法2：菜单打开

1. 如果已在某个项目中
2. 点击菜单：**File → Open**
3. 选择项目路径
4. 点击 **"OK"**

### 首次打开项目会发生什么？

#### 步骤1：信任项目

弹出对话框：
```
Trust and Open Project 'smeeting'?
```
- 点击 **"Trust Project"**（信任项目）

#### 步骤2：Gradle同步

Android Studio会自动开始同步：
1. 下载Gradle包装器（首次）
2. 下载项目依赖库
3. 索引代码文件
4. 生成编译配置

**进度查看**：
- 右下角状态栏显示进度
- 如果失败，底部会弹出错误提示

**预计时间**：
- 首次打开：5-15分钟（需要下载依赖）
- 后续打开：1-2分钟

#### 步骤3：等待索引完成

状态栏显示：
```
Indexing... 38%
```

**重要**：等待索引完成后再编辑代码，否则代码补全和导航功能不可用。

---

## 3. 项目结构导航

### 3.1 切换到Project视图

1. 点击左上角的下拉菜单（默认显示"Android"）
2. 选择 **"Project"**
3. 现在可以看到真实的文件结构

### 3.2 SMeeting项目结构

```
smeeting/
├── 📁 app/                    # 主应用模块
│   ├── 📁 src/
│   │   └── 📁 main/
│   │       ├── 📁 java/       # Kotlin代码（虽然叫java）
│   │       ├── 📁 cpp/        # C++代码
│   │       ├── 📁 res/        # 资源文件（图片、布局、字符串）
│   │       └── 📄 AndroidManifest.xml  # 应用配置
│   └── 📄 build.gradle.kts    # 应用构建脚本
├── 📁 core/                   # 核心库模块
│   ├── 📁 media/              # ASR引擎
│   ├── 📁 llm/                # LLM引擎
│   ├── 📁 common/             # 公共工具
│   └── 📁 ui/                 # UI主题
├── 📁 domain/                 # 业务逻辑层
├── 📁 data/                   # 数据层
├── 📁 feature/                # 功能模块
│   ├── 📁 home/               # 主界面
│   ├── 📁 history/            # 历史记录
│   └── 📁 settings/           # 设置
├── 📄 build.gradle.kts        # 项目级构建脚本
├── 📄 settings.gradle.kts     # Gradle设置
└── 📄 gradle.properties       # Gradle属性
```

### 3.3 快速导航技巧

#### 按文件名搜索
- 快捷键：`Ctrl + Shift + N`
- 输入文件名，回车打开

**示例**：
```
输入: ASRScreen
结果: 找到 ASRScreen.kt 文件
```

#### 按类名搜索
- 快捷键：`Ctrl + N`
- 输入类名，回车跳转

#### 全局搜索文本
- 快捷键：`Ctrl + Shift + F`
- 搜索整个项目中的文本

#### 跳转到定义
- 快捷键：`Ctrl + B` 或 `Ctrl + 鼠标左键`
- 跳转到变量、函数、类的定义处

#### 返回上次位置
- 快捷键：`Ctrl + Alt + ←`

#### 查看最近文件
- 快捷键：`Ctrl + E`
- 显示最近打开的文件列表

---

## 4. 编辑代码

### 4.1 代码补全（IntelliSense）

**触发方式**：
- 自动触发：输入`.`或字母时
- 手动触发：`Ctrl + Space`

**示例**：
```kotlin
val text = "Hello"
text.   // 按 Ctrl+Space，会显示所有可用方法
```

### 4.2 代码模板（Live Templates）

输入缩写，按 `Tab` 展开：

| 缩写 | 展开结果 |
|------|---------|
| `psvm` | `fun main(args: Array<String>)` |
| `sout` | `println()` |
| `fun0` | 无参数函数模板 |
| `fun1` | 单参数函数模板 |

### 4.3 重构（Refactor）

**重命名**（最常用）：
- 快捷键：`Shift + F6`
- 会自动重命名所有引用处

**提取变量**：
- 选中表达式
- 快捷键：`Ctrl + Alt + V`
- 自动提取为变量

**提取方法**：
- 选中代码块
- 快捷键：`Ctrl + Alt + M`
- 提取为独立方法

### 4.4 格式化代码

- 快捷键：`Ctrl + Alt + L`
- 自动调整缩进、空格、换行

### 4.5 查看文档

- 快捷键：`Ctrl + Q`
- 显示光标处符号的文档

---

## 5. 运行和调试

### 5.1 连接设备

#### 物理设备（推荐）

**准备工作**：
1. 手机进入"开发者选项"
   - 设置 → 关于手机 → 连续点击"版本号"7次
2. 开启"USB调试"
   - 设置 → 开发者选项 → USB调试
3. USB连接手机到电脑
4. 手机上点击"允许USB调试"

**验证连接**：
```powershell
# 在Terminal中执行
adb devices
```

应该看到：
```
List of devices attached
XXXXXXXX    device
```

#### 模拟器

1. 点击工具栏的 **Device Manager**图标（手机图标）
2. 点击 **"Create Device"**
3. 选择设备型号（推荐：Pixel 5）
4. 选择系统镜像（推荐：Android 13）
5. 点击 **"Finish"**
6. 启动模拟器

### 5.2 运行应用

#### 方式1：工具栏按钮

1. 顶部工具栏选择设备（下拉菜单）
2. 点击绿色 **▶️ Run** 按钮
3. 或按快捷键：`Shift + F10`

#### 方式2：菜单

1. **Run → Run 'app'**

#### 方式3：命令行

在Android Studio内置Terminal中：
```bash
# Windows
.\gradlew.bat installDebug

# WSL/Linux
./gradlew installDebug
```

### 5.3 查看日志（Logcat）

**打开Logcat**：
- 快捷键：`Alt + 6`
- 或点击底部 **Logcat** 标签

**过滤日志**：
1. 顶部过滤栏输入：`SMeeting` 或 `ncnn`
2. 日志级别下拉菜单选择：
   - **Verbose**：所有日志
   - **Debug**：调试信息
   - **Info**：普通信息
   - **Warn**：警告
   - **Error**：错误（最重要）

**查找关键错误**：
```
E/AndroidRuntime: FATAL EXCEPTION
E/Crash: ...
```

### 5.4 调试应用

#### 设置断点

1. 在代码行号左侧点击，出现红点🔴
2. 程序运行到此处会暂停

#### 启动调试

1. 点击工具栏 **🐛 Debug** 按钮
2. 或按快捷键：`Shift + F9`

#### 调试操作

程序暂停在断点时：

| 操作 | 快捷键 | 说明 |
|------|-------|------|
| Step Over | `F8` | 单步执行（不进入函数） |
| Step Into | `F7` | 进入函数内部 |
| Step Out | `Shift + F8` | 跳出当前函数 |
| Resume | `F9` | 继续运行到下个断点 |
| Stop | `Ctrl + F2` | 停止调试 |

#### 查看变量

**Variables窗口**：
- 显示当前作用域的所有变量值
- 可以展开对象查看属性

**Evaluate Expression**：
- 快捷键：`Alt + F8`
- 可以执行表达式查看结果

---

## 6. 常用快捷键

### 6.1 必会快捷键（⭐⭐⭐）

| 功能 | 快捷键 |
|------|-------|
| **搜索文件** | `Ctrl + Shift + N` |
| **搜索类** | `Ctrl + N` |
| **全局搜索** | `Ctrl + Shift + F` |
| **查找操作** | `Ctrl + Shift + A` |
| **代码补全** | `Ctrl + Space` |
| **跳转到定义** | `Ctrl + B` |
| **格式化代码** | `Ctrl + Alt + L` |
| **运行** | `Shift + F10` |
| **调试** | `Shift + F9` |

### 6.2 编辑快捷键

| 功能 | 快捷键 |
|------|-------|
| 复制行 | `Ctrl + D` |
| 删除行 | `Ctrl + Y` |
| 移动行 | `Alt + Shift + ↑/↓` |
| 注释/取消注释 | `Ctrl + /` |
| 块注释 | `Ctrl + Shift + /` |
| 选择扩展 | `Ctrl + W` |
| 选择收缩 | `Ctrl + Shift + W` |

### 6.3 导航快捷键

| 功能 | 快捷键 |
|------|-------|
| 显示项目树 | `Alt + 1` |
| 显示Logcat | `Alt + 6` |
| 显示Terminal | `Alt + F12` |
| 最近文件 | `Ctrl + E` |
| 返回上次位置 | `Ctrl + Alt + ←` |
| 前往下次位置 | `Ctrl + Alt + →` |

### 6.4 重构快捷键

| 功能 | 快捷键 |
|------|-------|
| 重命名 | `Shift + F6` |
| 提取变量 | `Ctrl + Alt + V` |
| 提取方法 | `Ctrl + Alt + M` |
| 内联 | `Ctrl + Alt + N` |

### 6.5 构建快捷键

| 功能 | 快捷键 |
|------|-------|
| 编译项目 | `Ctrl + F9` |
| 重建项目 | `Ctrl + Shift + F9` |

---

## 7. 实用技巧

### 7.1 多光标编辑

**添加光标**：
- `Alt + J`：选中下一个相同单词
- `Alt + Shift + 鼠标点击`：添加光标

**示例**：同时修改多个相同变量名

### 7.2 Split编辑器（分屏）

**水平分屏**：
- 右键标签 → Split Right

**垂直分屏**：
- 右键标签 → Split Down

**用途**：同时查看多个文件

### 7.3 书签（Bookmarks）

**添加书签**：
- `F11`：匿名书签
- `Ctrl + F11`：带标签的书签

**查看所有书签**：
- `Shift + F11`

### 7.4 TODO标记

在代码中添加：
```kotlin
// TODO: 实现这个功能
// FIXME: 修复这个bug
```

查看所有TODO：
- 底部工具栏 → TODO

### 7.5 清理缓存

如果遇到奇怪的错误：
1. **File → Invalidate Caches → Restart**
2. 清理后重启Android Studio

---

## 8. 常见问题

### Q1: Gradle同步失败

**症状**：
```
Gradle sync failed: ...
```

**解决方案**：
1. 检查网络连接
2. 点击 **File → Sync Project with Gradle Files**
3. 如果还失败，清理缓存：
   ```
   Build → Clean Project
   File → Invalidate Caches → Restart
   ```

### Q2: 代码补全不工作

**原因**：索引未完成

**解决方案**：
- 等待右下角索引进度条完成
- 或执行：**File → Invalidate Caches → Restart**

### Q3: 找不到类或方法

**症状**：代码标红，提示"Unresolved reference"

**原因**：
1. 依赖未导入
2. Gradle同步失败
3. 缓存问题

**解决方案**：
1. 光标放在标红处，按 `Alt + Enter`，选择"Import"
2. 重新同步：**File → Sync Project with Gradle Files**
3. 清理重建：**Build → Clean Project → Rebuild Project**

### Q4: 编译失败

**查看错误**：
1. 底部 **Build** 窗口
2. 查看红色错误信息
3. 双击错误跳转到出错位置

**常见错误**：
- **Syntax error**：语法错误，检查代码
- **Missing dependency**：缺少依赖，检查`build.gradle.kts`
- **NDK not found**：NDK未安装（见前面的安装指南）

### Q5: 应用安装失败

**症状**：
```
Installation failed with message INSTALL_FAILED_...
```

**解决方案**：
1. 卸载手机上的旧版本
2. 清理构建缓存：**Build → Clean Project**
3. 重新构建安装

### Q6: 应用闪退

**调试步骤**：
1. 打开Logcat（`Alt + 6`）
2. 过滤级别选择"Error"
3. 查找 `E/AndroidRuntime: FATAL EXCEPTION`
4. 查看堆栈跟踪（Stack Trace）
5. 定位出错的代码行

---

## 9. 第一次修改代码示例

### 示例：修改应用标题

#### 步骤1：找到字符串资源文件

1. 按 `Ctrl + Shift + N` 搜索文件
2. 输入：`strings.xml`
3. 选择：`app/src/main/res/values/strings.xml`

#### 步骤2：修改字符串

找到：
```xml
<string name="app_name">SMeeting</string>
```

改为：
```xml
<string name="app_name">我的会议记录</string>
```

#### 步骤3：运行应用

1. 按 `Shift + F10` 运行
2. 查看应用标题是否改变

**恭喜！你完成了第一次代码修改！** 🎉

---

## 10. 下一步学习路径

### 初级（1-2周）
- ✅ 熟悉Android Studio界面
- ✅ 学会基本导航和编辑
- ✅ 能够运行和调试应用
- ✅ 修改简单的UI和字符串

### 中级（2-4周）
- 📚 学习Kotlin基础语法
- 📚 理解Android四大组件（Activity、Service等）
- 📚 学习Jetpack Compose UI框架
- 📚 理解项目架构（MVVM、Clean Architecture）

### 高级（1-3个月）
- 🚀 学习Coroutines（协程）和Flow
- 🚀 掌握Room数据库
- 🚀 理解依赖注入（Hilt/Dagger）
- 🚀 学习JNI和C++集成

---

## 11. 推荐学习资源

### 官方文档
- **Android开发者官网**：https://developer.android.com
- **Kotlin官网**：https://kotlinlang.org
- **Jetpack Compose**：https://developer.android.com/jetpack/compose/tutorial

### 视频教程
- **Android开发入门**（YouTube/Bilibili搜索）
- **Kotlin快速入门**

### 书籍
- 《第一行代码 Android》（郭霖）
- 《Kotlin实战》

---

## 12. 快速参考卡片

### 基本操作流程

```
1. 打开项目
   ↓
2. 等待Gradle同步完成
   ↓
3. 等待索引完成
   ↓
4. 连接设备（手机或模拟器）
   ↓
5. 点击Run运行
   ↓
6. 查看Logcat日志
   ↓
7. 修改代码
   ↓
8. 重新运行测试
```

### 遇到问题时的检查清单

- [ ] Gradle同步成功了吗？
- [ ] 索引完成了吗？
- [ ] NDK安装了吗？
- [ ] 设备连接了吗？（`adb devices`）
- [ ] 查看Build窗口的错误信息
- [ ] 查看Logcat的错误日志
- [ ] 尝试Clean Project和Rebuild
- [ ] 尝试Invalidate Caches

---

## 13. 小贴士

### 提高效率的习惯

1. **多用快捷键**，少用鼠标
2. **善用搜索**（Ctrl+Shift+A搜索所有操作）
3. **保持项目整洁**，定期Clean
4. **及时查看错误**，不要忽略警告
5. **代码写完立即格式化**（Ctrl+Alt+L）
6. **多看Logcat**，了解应用运行状态
7. **遇到问题先Clean Project**

### 性能优化

1. **关闭不用的标签页**
2. **不要同时打开太多项目**
3. **定期清理.gradle缓存**
4. **使用SSD硬盘**
5. **分配足够内存**（4GB+）

---

## 14. 总结

### 你已经学会了：

✅ Android Studio界面布局  
✅ 打开和导航项目  
✅ 编辑和格式化代码  
✅ 运行和调试应用  
✅ 查看日志和错误  
✅ 常用快捷键  
✅ 解决常见问题  

### 现在你可以：

🎯 打开SMeeting项目  
🎯 浏览和理解代码结构  
🎯 修改简单的功能  
🎯 运行应用测试  
🎯 开始实施说话人分离功能  

---

## 15. 实战练习

### 练习1：熟悉界面

1. 打开SMeeting项目
2. 切换Project和Android视图
3. 浏览各个模块
4. 打开几个关键文件：
   - `ASRScreen.kt`
   - `ASRViewModel.kt`
   - `MainActivity.kt`

### 练习2：运行应用

1. 连接手机或启动模拟器
2. 运行应用
3. 打开Logcat查看日志
4. 测试录音功能

### 练习3：简单修改

1. 修改应用名称（strings.xml）
2. 修改主界面颜色（Theme.kt）
3. 添加一个TODO注释
4. 重新运行查看效果

---

**准备好了吗？让我们开始实施说话人分离功能！** 🚀

---

**文档版本**：1.0  
**更新时间**：2026-07-19  
**作者**：Kiro AI Assistant
