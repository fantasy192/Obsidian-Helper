# 🚀 快速启动指南

## 一键开始

### Windows

1. **打开Android Studio**
   - 双击桌面图标或从开始菜单启动

2. **打开项目**
   ```
   File → Open → 导航到 D:\Workshop\obs-helper
   ```

3. **等待Gradle同步** (首次约需3-5分钟)
   - 看到底部状态栏显示 "Gradle sync completed"

4. **连接设备或启动模拟器**
   - 真机: 启用USB调试,连接电脑
   - 模拟器: Tools → Device Manager → Create Device (选择Android 11+)

5. **点击运行** ▶️
   - 或按 Shift + F10

## 命令行快速启动 (高级用户)

```bash
# 1. 进入项目目录
cd D:\Workshop\obs-helper

# 2. 检查连接的设备
adb devices

# 3. 构建并安装
gradlew installDebug

# 4. 启动应用
adb shell am start -n com.example.gitcloner/.MainActivity
```

## 首次使用步骤

### 步骤1: 授予存储权限 (必须!)

应用启动后会显示红色权限卡片:

```
1. 点击 "授予存储权限" 按钮
2. 在系统设置页面找到 "Git克隆工具"
3. 开启 "允许管理所有文件" 开关
4. 返回应用 (权限卡片会自动消失)
```

### 步骤2: 测试克隆公共仓库

推荐使用这个小型测试仓库:

```
┌─────────────────────────────────────────────────┐
│ 仓库地址: https://github.com/octocat/Hello-World.git
│ 用户名: (留空)                                   │
│ 密码: (留空)                                     │
└─────────────────────────────────────────────────┘

点击 [克隆] 按钮
```

**预期结果**:
- 进度条从0%到100%
- 状态显示各个克隆阶段
- 日志输出详细信息
- 完成后显示 "克隆成功!" 和保存路径

### 步骤3: 验证结果

使用文件管理器打开:
```
/sdcard/Hello-World/
```

或使用adb命令:
```bash
adb shell ls -la /sdcard/Hello-World/
```

应该看到:
```
README
```

## 测试私有仓库 (可选)

### GitHub私有仓库

1. **生成Personal Access Token**
   ```
   访问: https://github.com/settings/tokens
   点击: Generate new token (classic)
   权限: 勾选 repo
   ```

2. **在应用中输入**
   ```
   仓库地址: https://github.com/你的用户名/私有仓库.git
   用户名: 你的GitHub用户名
   密码: ghp_生成的token
   ```

### GitLab私有仓库

```
仓库地址: https://gitlab.com/你的用户名/私有仓库.git
用户名: 你的GitLab用户名
密码: Personal Access Token
```

## 🐛 遇到问题?

### 问题1: 权限卡片不消失
**解决**:
- 返回系统设置确认已开启权限
- 关闭应用重新打开
- 或点击屏幕任意位置刷新

### 问题2: 克隆卡在某个进度
**检查**:
- 网络连接是否稳定
- 仓库大小 (大型仓库需要更长时间)
- 查看日志输出的具体错误

### 问题3: 认证失败
**检查**:
- 用户名和密码是否正确
- 是否使用了Personal Access Token (不要用账户密码)
- Token是否有正确的权限 (需要repo权限)

### 问题4: 找不到克隆的文件
**位置**:
- 使用文件管理器导航到: `/sdcard/`
- 或通过 `内部存储` → `仓库名`

## 📊 推荐测试仓库

| 仓库 | URL | 大小 | 耗时 |
|------|-----|------|------|
| Hello World | https://github.com/octocat/Hello-World.git | ~1KB | 5秒 |
| Spoon-Knife | https://github.com/octocat/Spoon-Knife.git | ~100KB | 10秒 |
| Bootstrap | https://github.com/twbs/bootstrap.git | ~50MB | 2-5分钟 |

**建议**: 先用小仓库测试,成功后再克隆大型仓库。

## ⚡ 性能建议

- ✅ 在WiFi环境下克隆大型仓库
- ✅ 确保设备有足够存储空间 (至少仓库大小的2倍)
- ✅ 克隆过程中保持应用在前台
- ❌ 避免克隆超大仓库 (>500MB) 可能导致ANR

## 📱 支持的设备

- **最低要求**: Android 11 (API 30)
- **推荐配置**:
  - Android 12+
  - 2GB+ RAM
  - 5GB+ 可用存储空间

## 🎯 功能演示视频 (建议录制)

1. 启动应用
2. 授予权限
3. 输入仓库URL
4. 点击克隆
5. 观察进度
6. 查看成功提示
7. 验证克隆的文件

---

**🎉 准备好了吗? 开始克隆你的第一个仓库吧!**
