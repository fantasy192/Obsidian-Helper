# Git Cloner - Android Git克隆工具

一个简单的Android应用,用于克隆Git仓库到设备的外部存储目录。

## 功能特性

- ✅ 支持克隆公共和私有Git仓库
- ✅ 支持用户名/密码认证
- ✅ 实时显示克隆进度
- ✅ 克隆到 `/sdcard/` 目录
- ✅ Material Design 3 界面
- ✅ 支持深色模式
- ✅ 详细的操作日志

## 技术栈

- **开发语言**: Kotlin
- **最低SDK**: Android 11 (API 30)
- **目标SDK**: Android 14 (API 34)
- **架构组件**:
  - ViewBinding - 视图绑定
  - Kotlin Coroutines - 异步操作
  - Lifecycle - 生命周期管理
- **核心库**:
  - JGit 6.8.0 - Git操作实现
  - Material Design 3 - UI组件

## 项目结构

```
obs-helper/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/gitcloner/
│   │   │   ├── MainActivity.kt              # 主Activity
│   │   │   ├── GitCloneRepository.kt        # Git操作封装
│   │   │   └── CloneProgressMonitor.kt      # 进度监控
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   └── activity_main.xml        # 主界面布局
│   │   │   ├── values/
│   │   │   │   ├── strings.xml              # 字符串资源
│   │   │   │   ├── colors.xml               # 颜色定义
│   │   │   │   └── themes.xml               # 主题配置
│   │   │   └── values-night/
│   │   │       └── themes.xml               # 深色主题
│   │   └── AndroidManifest.xml
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

## 构建项目

### 前置要求

- Android Studio Hedgehog (2023.1.1) 或更高版本
- JDK 8 或更高版本
- Android SDK API 34

### 构建步骤

1. 克隆项目:
```bash
git clone <repository-url>
cd obs-helper
```

2. 用Android Studio打开项目

3. 等待Gradle同步完成

4. 连接Android设备或启动模拟器 (需要Android 11+)

5. 点击Run按钮或使用命令:
```bash
./gradlew installDebug
```

## 使用说明

### 1. 授予存储权限

首次启动应用时,需要授予"所有文件访问权限":

1. 点击应用内的"授予存储权限"按钮
2. 在系统设置中找到本应用
3. 开启"允许管理所有文件"开关

### 2. 克隆公共仓库

1. 在"仓库地址"输入框中输入Git URL
   - 例如: `https://github.com/torvalds/linux.git`
2. 点击"克隆"按钮
3. 等待克隆完成

### 3. 克隆私有仓库

1. 输入仓库地址
2. 输入用户名
3. 输入密码或Personal Access Token
4. 点击"克隆"按钮

### 4. 查看结果

- 实时进度显示在进度条和状态文本中
- 详细日志显示在底部的日志卡片中
- 克隆成功后,仓库将保存在 `/sdcard/<repo-name>/`

## 支持的Git URL格式

- HTTPS: `https://github.com/user/repo.git`
- HTTP: `http://example.com/repo.git`
- SSH: `git@github.com:user/repo.git`
- Git Protocol: `git://example.com/repo.git`
- 本地路径: `/path/to/repo`

## 认证说明

### GitHub

推荐使用Personal Access Token代替密码:

1. 访问 GitHub Settings → Developer settings → Personal access tokens
2. 生成新token,勾选 `repo` 权限
3. 在应用中使用token作为密码

### GitLab / Bitbucket

同样支持Personal Access Token或App Password。

## 注意事项

1. **存储空间**: 确保设备有足够的存储空间
2. **网络连接**: 克隆大型仓库需要稳定的网络连接
3. **权限要求**: 必须授予"所有文件访问权限"
4. **目录命名**: 如果目标目录已存在,会自动添加时间戳后缀

## 常见问题

### Q: 克隆失败怎么办?

A: 检查以下项目:
- 仓库URL是否正确
- 私有仓库是否提供了正确的认证信息
- 网络连接是否正常
- 存储空间是否充足
- 是否授予了存储权限

### Q: 支持克隆大型仓库吗?

A: 支持,但可能需要较长时间。建议在WiFi环境下进行。

### Q: 克隆的仓库保存在哪里?

A: 默认保存在 `/sdcard/<仓库名>/` 目录下。

### Q: 可以取消正在进行的克隆吗?

A: 当前版本不支持取消操作。

## 开发路线图

- [ ] 支持取消克隆操作
- [ ] 支持选择目标目录
- [ ] 支持克隆特定分支
- [ ] 支持浅克隆 (--depth)
- [ ] 克隆历史记录
- [ ] SSH密钥认证

## 许可证

MIT License

## 贡献

欢迎提交Issue和Pull Request!

## 作者

Created with Claude Code
