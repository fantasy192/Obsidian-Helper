# 简化版使用指南

## 🎯 简化后的输入方式

应用已简化为更便捷的输入方式：

### 输入格式

**仓库地址**: 只需输入 `用户名/仓库名` 格式
- ✅ 正确: `octocat/Hello-World`
- ✅ 正确: `torvalds/linux`
- ❌ 错误: `https://github.com/user/repo.git` (不需要完整URL)

**GitHub Token**: 可选，用于克隆私有仓库
- 留空: 克隆公共仓库
- 填写: 使用GitHub Personal Access Token克隆私有仓库

### 界面布局

```
┌─────────────────────────────────────────┐
│  GitHub 仓库 (用户/仓库)                │
│  ┌───────────────────────────────────┐  │
│  │ 例如: octocat/Hello-World         │  │
│  └───────────────────────────────────┘  │
│                                         │
│  GitHub Token (可选)                    │
│  ┌───────────────────────────────────┐  │
│  │ 输入 GitHub Personal Access Token │  │
│  └───────────────────────────────────┘  │
│                                         │
│         [ 克隆 ]                        │
└─────────────────────────────────────────┘
```

## 📝 使用示例

### 示例1: 克隆公共仓库

```
仓库地址: octocat/Hello-World
Token: (留空)
```

点击"克隆"后，应用会自动：
- 构建完整URL: `https://github.com/octocat/Hello-World.git`
- 克隆到: `/sdcard/Hello-World/`

### 示例2: 克隆私有仓库

1. **获取GitHub Token**
   - 访问: https://github.com/settings/tokens
   - 点击: `Generate new token (classic)`
   - 勾选权限: `repo` (完整仓库访问权限)
   - 生成并复制token (格式: `ghp_xxxxxxxxxxxx`)

2. **在应用中输入**
   ```
   仓库地址: yourusername/private-repo
   Token: ghp_xxxxxxxxxxxx
   ```

3. **点击克隆**
   - 自动构建URL并使用token认证
   - 克隆到: `/sdcard/private-repo/`

### 示例3: 其他用户的仓库

```
仓库地址: facebook/react
Token: (公共仓库留空)
```

克隆到: `/sdcard/react/`

## ✅ 格式验证

应用会自动验证输入格式：

**有效格式**:
- `user/repo` ✓
- `user-name/repo-name` ✓
- `user_name/repo_name` ✓
- `user.name/repo.name` ✓

**无效格式**:
- `https://github.com/user/repo.git` ✗ (不需要URL)
- `user/repo/branch` ✗ (不支持分支路径)
- `user` ✗ (缺少仓库名)
- `/repo` ✗ (缺少用户名)

如果格式不正确，会显示错误提示：
```
仓库地址格式无效，请使用 "用户/仓库" 格式
```

## 🔧 技术细节

### URL自动构建

输入 `octocat/Hello-World` 会自动转换为:
```
https://github.com/octocat/Hello-World.git
```

### Token认证机制

当提供Token时，JGit使用以下认证方式：
```kotlin
UsernamePasswordCredentialsProvider(token, "")
```
- 用户名: Token本身
- 密码: 空字符串

这是GitHub推荐的Token认证方式。

### 正则表达式验证

```kotlin
^[a-zA-Z0-9_.-]+/[a-zA-Z0-9_.-]+$
```

允许的字符:
- 字母: a-z, A-Z
- 数字: 0-9
- 特殊字符: `_` (下划线), `.` (点), `-` (连字符)

## 🚀 快速测试

### 测试1: 小型公共仓库 (推荐)
```
仓库: octocat/Hello-World
Token: (留空)
大小: ~1KB
耗时: 5-10秒
```

### 测试2: 中型公共仓库
```
仓库: octocat/Spoon-Knife
Token: (留空)
大小: ~100KB
耗时: 10-20秒
```

### 测试3: 大型公共仓库 (需要时间)
```
仓库: twbs/bootstrap
Token: (留空)
大小: ~50MB
耗时: 2-5分钟 (取决于网络)
```

## ⚠️ 注意事项

### Token安全
- ✅ Token会以密码形式显示 (●●●●)
- ✅ 不会在日志中输出Token
- ⚠️ Token在内存中明文存储 (应用关闭后清除)
- 💡 建议使用有限权限的Token (仅勾选需要的repo权限)

### Token权限
克隆私有仓库需要的最小权限：
- `repo` - 完整仓库访问权限

对于公共仓库，不需要任何Token。

### Token过期
如果遇到认证失败：
1. 检查Token是否已过期
2. 检查Token是否有正确的权限
3. 尝试生成新的Token

## 📋 常见问题

### Q: 为什么不能输入完整URL?
A: 为了简化输入，应用专门针对GitHub仓库优化。只需要"用户/仓库"格式，应用会自动构建完整URL。

### Q: 支持其他Git托管服务吗 (GitLab/Bitbucket)?
A: 当前版本仅支持GitHub。如需支持其他服务，需要修改代码。

### Q: Token会被保存吗?
A: 不会。Token仅在克隆时使用，应用关闭后会自动清除。

### Q: 可以克隆指定分支吗?
A: 当前版本克隆默认分支 (通常是main或master)。暂不支持指定分支。

### Q: 格式验证太严格?
A: 如果您的用户名或仓库名包含特殊字符被拒绝，请报告issue。

## 🎉 优势

相比原版本的改进：

### 之前 (3个输入框)
```
仓库地址: https://github.com/user/repo.git
用户名: username
密码: token或密码
```

### 现在 (2个输入框)
```
仓库地址: user/repo  ← 简化
Token: token        ← 更清晰
```

**优势**:
- ✅ 输入更简单 (少输入22个字符)
- ✅ 不会输错URL格式
- ✅ 更直观 (明确是GitHub Token)
- ✅ 减少混淆 (无需考虑用户名)

---

**提示**: 这个简化版本专门为GitHub优化，让克隆操作更快捷!
