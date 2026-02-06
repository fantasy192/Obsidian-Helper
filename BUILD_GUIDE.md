# 构建和运行指南

## 快速开始

### 方法1: 使用Android Studio (推荐)

1. **打开项目**
   - 启动Android Studio
   - 选择 `File` → `Open`
   - 导航到 `D:\Workshop\obs-helper` 目录并打开

2. **同步项目**
   - Android Studio会自动提示同步Gradle
   - 点击 `Sync Now` 等待完成
   - 如果下载依赖较慢,可以配置国内镜像源

3. **配置模拟器或连接设备**
   - 使用模拟器: 创建一个Android 11+ (API 30+) 的虚拟设备
   - 使用真机: 启用开发者选项和USB调试

4. **运行应用**
   - 点击工具栏的绿色运行按钮 ▶️
   - 或使用快捷键 `Shift + F10` (Windows/Linux)

### 方法2: 使用命令行

```bash
# 导航到项目目录
cd D:\Workshop\obs-helper

# 构建Debug版本
gradlew assembleDebug

# 安装到连接的设备
gradlew installDebug

# 或一步完成构建和运行
gradlew installDebug
```

构建产物位置:
- APK文件: `app/build/outputs/apk/debug/app-debug.apk`

### 方法3: 构建Release版本

```bash
# 构建Release版本 (启用R8代码优化)
gradlew assembleRelease
```

**注意**: Release版本需要签名。如果没有配置签名,可以使用Debug签名测试:

```bash
# 使用Debug密钥签名Release包 (仅用于测试)
jarsigner -verbose -sigalg SHA256withRSA -digestalg SHA-256 \
  -keystore ~/.android/debug.keystore \
  app/build/outputs/apk/release/app-release-unsigned.apk \
  androiddebugkey
```

## 配置国内镜像 (可选)

如果Gradle依赖下载速度慢,可以配置阿里云镜像:

编辑 `settings.gradle.kts`:

```kotlin
pluginManagement {
    repositories {
        maven { url = uri("https://maven.aliyun.com/repository/google") }
        maven { url = uri("https://maven.aliyun.com/repository/public") }
        maven { url = uri("https://maven.aliyun.com/repository/gradle-plugin") }
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven { url = uri("https://maven.aliyun.com/repository/google") }
        maven { url = uri("https://maven.aliyun.com/repository/public") }
        google()
        mavenCentral()
    }
}
```

## 测试应用

### 1. 授予权限

首次启动时,应用会提示需要存储权限:

1. 点击应用内的"授予存储权限"按钮
2. 会跳转到系统设置页面
3. 找到"Git克隆工具"应用
4. 开启"允许管理所有文件"开关
5. 返回应用

### 2. 测试公共仓库

推荐使用小型仓库进行测试:

```
仓库地址: https://github.com/octocat/Hello-World.git
用户名: (留空)
密码: (留空)
```

点击"克隆"按钮,几秒钟后应该克隆成功。

### 3. 测试私有仓库

如果需要测试私有仓库认证:

1. 在GitHub创建Personal Access Token:
   - 访问 https://github.com/settings/tokens
   - 点击 "Generate new token (classic)"
   - 勾选 `repo` 权限
   - 生成并复制token

2. 在应用中输入:
   ```
   仓库地址: https://github.com/yourusername/private-repo.git
   用户名: your-github-username
   密码: ghp_your_token_here
   ```

### 4. 验证克隆结果

克隆完成后,可以使用文件管理器检查:

```
路径: /sdcard/仓库名/
```

或使用adb命令查看:

```bash
adb shell ls -la /sdcard/Hello-World/
```

## 常见问题排查

### Gradle同步失败

**问题**: Gradle sync failed
**解决**:
```bash
# 清理Gradle缓存
gradlew clean

# 或删除缓存目录
rm -rf .gradle/
rm -rf app/build/
```

### SDK版本问题

**问题**: SDK not found
**解决**:
- 打开 `Tools` → `SDK Manager`
- 确保安装了 Android SDK 34
- 安装 Android SDK Build-Tools 34.0.0

### 模拟器无法启动

**问题**: Emulator failed to start
**解决**:
- 确保启用了硬件加速 (Intel HAXM / AMD Hypervisor)
- 尝试创建新的虚拟设备
- 增加模拟器的内存分配

### 应用安装失败

**问题**: Installation failed with error
**解决**:
```bash
# 卸载旧版本
adb uninstall com.example.gitcloner

# 重新安装
gradlew installDebug
```

### 克隆失败

**问题**: Clone operation failed
**检查**:
1. 网络连接是否正常
2. 仓库URL是否正确
3. 私有仓库认证信息是否正确
4. 存储空间是否充足
5. 是否已授予存储权限

## 项目结构说明

```
obs-helper/
├── app/                                    # 应用模块
│   ├── src/main/
│   │   ├── java/com/example/gitcloner/
│   │   │   ├── MainActivity.kt             # 主界面逻辑
│   │   │   ├── GitCloneRepository.kt       # Git操作封装
│   │   │   └── CloneProgressMonitor.kt     # JGit进度监控
│   │   ├── res/                            # 资源文件
│   │   │   ├── layout/
│   │   │   │   └── activity_main.xml       # 主界面布局
│   │   │   ├── values/
│   │   │   │   ├── strings.xml             # 中文字符串
│   │   │   │   ├── colors.xml              # Material颜色
│   │   │   │   └── themes.xml              # 亮色主题
│   │   │   ├── values-night/
│   │   │   │   └── themes.xml              # 深色主题
│   │   │   └── xml/
│   │   │       ├── backup_rules.xml        # 备份规则
│   │   │       └── data_extraction_rules.xml
│   │   └── AndroidManifest.xml             # 应用清单
│   ├── build.gradle.kts                    # 应用级构建配置
│   └── proguard-rules.pro                  # ProGuard混淆规则
├── gradle/                                 # Gradle Wrapper
├── build.gradle.kts                        # 项目级构建配置
├── settings.gradle.kts                     # 项目设置
├── gradle.properties                       # Gradle属性
├── .gitignore                              # Git忽略规则
├── README.md                               # 项目说明
└── BUILD_GUIDE.md                          # 本文档
```

## 依赖说明

主要依赖库及其作用:

| 依赖库 | 版本 | 用途 |
|--------|------|------|
| JGit | 6.8.0 | Git操作核心库 |
| Material Design 3 | 1.11.0 | UI组件 |
| Kotlin Coroutines | 1.7.3 | 异步处理 |
| AndroidX Core | 1.12.0 | Android核心库 |
| AppCompat | 1.6.1 | 兼容性支持 |
| SLF4J | 2.0.9 | 日志框架 (JGit需要) |

## 性能优化

### 减小APK体积

Release版本已启用R8代码优化和混淆:

```kotlin
buildTypes {
    release {
        isMinifyEnabled = true
        proguardFiles(...)
    }
}
```

预期APK大小:
- Debug版本: ~8-10 MB
- Release版本: ~5-6 MB (R8优化后)

### JGit优化

如果只需要基本的clone功能,可以排除一些可选的JGit依赖:

```kotlin
implementation("org.eclipse.jgit:org.eclipse.jgit:6.8.0.202311291450-r") {
    exclude group: 'com.googlecode.javaewah', module: 'JavaEWAH'
}
```

## 进一步开发

### 添加新功能

1. **支持分支选择**
   ```kotlin
   cloneCommand.setBranch("main")
   ```

2. **支持浅克隆**
   ```kotlin
   cloneCommand.setDepth(1)
   ```

3. **支持取消操作**
   ```kotlin
   // 在ProgressMonitor中返回true
   override fun isCancelled(): Boolean {
       return cancelled
   }
   ```

### 调试技巧

启用详细日志:

```kotlin
// 在MainActivity.onCreate中添加
if (BuildConfig.DEBUG) {
    System.setProperty("org.slf4j.simpleLogger.defaultLogLevel", "debug")
}
```

查看logcat输出:

```bash
adb logcat | grep -E "GitCloner|JGit"
```

## 联系和支持

如有问题或建议,欢迎提Issue或Pull Request!
