# 更新日志 - 简化版本

## 版本 1.1 - 简化输入 (2026-02-05)

### 🎯 主要变更

#### 1. 简化仓库地址输入
**之前**: 需要输入完整URL
```
https://github.com/octocat/Hello-World.git
```

**现在**: 只需输入"用户/仓库"
```
octocat/Hello-World
```

**优势**:
- 减少输入字符 (从42个→19个字符)
- 避免URL格式错误
- 更符合GitHub使用习惯

#### 2. 移除用户名输入框
**之前**: 需要分别输入用户名和密码/Token
```
用户名: [输入框]
密码:   [输入框]
```

**现在**: 只需输入Token (公共仓库可留空)
```
Token:  [输入框]
```

**理由**:
- GitHub Personal Access Token可以直接作为凭证
- 简化认证流程
- 避免用户混淆

#### 3. 更明确的Token标签
**之前**: "密码 (可选)"
**现在**: "GitHub Token (可选)"

**提示文本**: "输入 GitHub Personal Access Token"

### 📝 技术实现

#### 文件修改清单

1. **activity_main.xml**
   - 移除: `usernameLayout` 和 `usernameEditText`
   - 重命名: `passwordLayout` → `tokenLayout`
   - 重命名: `passwordEditText` → `tokenEditText`
   - 修改: `inputType` 从 `textUri` → `text` (仓库地址)

2. **strings.xml**
   - 新增: `label_token` = "GitHub Token (可选)"
   - 新增: `hint_token` = "输入 GitHub Personal Access Token"
   - 修改: `label_repo_url` = "GitHub 仓库 (用户/仓库)"
   - 修改: `hint_repo_url` = "例如: octocat/Hello-World"
   - 修改: `error_invalid_url` = "仓库地址格式无效，请使用 "用户/仓库" 格式"
   - 移除: `label_username`, `hint_username`, `label_password`, `hint_password`

3. **MainActivity.kt**
   - 新增: URL构建逻辑 `"https://github.com/$repoInput.git"`
   - 新增: 格式验证正则 `^[a-zA-Z0-9_.-]+/[a-zA-Z0-9_.-]+$`
   - 修改: `binding.usernameEditText` → `binding.tokenEditText`
   - 修改: 传递参数 `username, password` → `token`
   - 移除: `username` 相关代码

4. **GitCloneRepository.kt**
   - 修改: 函数签名 `cloneRepository(repoUrl, username, password, ...)`
           → `cloneRepository(repoUrl, token, ...)`
   - 修改: 认证逻辑 `UsernamePasswordCredentialsProvider(username, password)`
           → `UsernamePasswordCredentialsProvider(token, "")`
   - 更新: KDoc注释

### 🔍 代码对比

#### MainActivity.kt - startClone()

**之前**:
```kotlin
val repoUrl = binding.repoUrlEditText.text?.toString()?.trim() ?: ""
val username = binding.usernameEditText.text?.toString()?.trim()
val password = binding.passwordEditText.text?.toString()?.trim()

if (repoUrl.isEmpty()) {
    binding.repoUrlLayout.error = getString(R.string.error_empty_url)
    return
}

gitRepository.cloneRepository(
    repoUrl = repoUrl,
    username = username,
    password = password,
    targetDir = targetDir,
    progressCallback = { ... }
)
```

**现在**:
```kotlin
val repoInput = binding.repoUrlEditText.text?.toString()?.trim() ?: ""
val token = binding.tokenEditText.text?.toString()?.trim()

if (repoInput.isEmpty()) {
    binding.repoUrlLayout.error = getString(R.string.error_empty_url)
    return
}

// 验证"用户/仓库"格式
if (!repoInput.matches(Regex("^[a-zA-Z0-9_.-]+/[a-zA-Z0-9_.-]+$"))) {
    binding.repoUrlLayout.error = getString(R.string.error_invalid_url)
    return
}

// 构建完整GitHub URL
val repoUrl = "https://github.com/$repoInput.git"

gitRepository.cloneRepository(
    repoUrl = repoUrl,
    token = token,
    targetDir = targetDir,
    progressCallback = { ... }
)
```

#### GitCloneRepository.kt - Token认证

**之前**:
```kotlin
if (!username.isNullOrBlank() && !password.isNullOrBlank()) {
    cloneCommand.setCredentialsProvider(
        UsernamePasswordCredentialsProvider(username, password)
    )
}
```

**现在**:
```kotlin
if (!token.isNullOrBlank()) {
    // GitHub Personal Access Token 认证
    // 使用token作为用户名，密码为空
    cloneCommand.setCredentialsProvider(
        UsernamePasswordCredentialsProvider(token, "")
    )
}
```

### 📊 影响分析

#### 用户体验改进
- ✅ 输入步骤减少: 3个输入框 → 2个输入框
- ✅ 平均输入字符减少: ~50个字符 → ~25个字符
- ✅ 错误率降低: 不会输错URL格式
- ✅ 更符合直觉: 直接使用GitHub仓库标识

#### 功能限制
- ⚠️ 仅支持GitHub (不支持GitLab/Bitbucket/自建Git服务)
- ⚠️ 不支持SSH URL格式
- ⚠️ 不支持非标准用户名/仓库名 (包含特殊字符)

#### 向后兼容性
- ❌ **不兼容**: 旧版本的用户数据/配置无法直接迁移
- 💡 **解决方案**: 这是首个版本,暂无兼容性问题

### 🧪 测试建议

#### 测试用例1: 公共仓库
```
输入: octocat/Hello-World
Token: (留空)
预期: 成功克隆到 /sdcard/Hello-World/
```

#### 测试用例2: 私有仓库
```
输入: username/private-repo
Token: ghp_xxxxxxxxxxxx
预期: 成功克隆 (需要有效token)
```

#### 测试用例3: 格式错误
```
输入: https://github.com/user/repo.git
预期: 显示错误 "仓库地址格式无效，请使用 "用户/仓库" 格式"
```

#### 测试用例4: 缺少仓库名
```
输入: username
预期: 显示错误 "仓库地址格式无效，请使用 "用户/仓库" 格式"
```

#### 测试用例5: 特殊字符
```
输入: user-name/repo.name
预期: 成功 (允许 - 和 .)
```

### 📚 文档更新

新增文档:
- ✅ `USAGE_SIMPLIFIED.md` - 简化版使用指南
- ✅ `CHANGELOG_SIMPLIFIED.md` - 本文档

需要更新的现有文档:
- ⚠️ `README.md` - 需要更新示例
- ⚠️ `QUICKSTART.md` - 需要更新快速开始指南
- ⚠️ `BUILD_GUIDE.md` - 测试部分需要更新

### 🔮 未来改进

可能的扩展方向:

#### 短期 (可选)
- [ ] 添加"最近使用"功能记录常用仓库
- [ ] 支持从剪贴板粘贴并自动识别格式
- [ ] 添加常用仓库快捷列表

#### 中期 (需要重构)
- [ ] 支持GitLab格式 (gitlab.com/user/repo)
- [ ] 支持Bitbucket格式 (bitbucket.org/user/repo)
- [ ] 支持自定义Git服务器

#### 长期 (架构变更)
- [ ] 支持多种Git托管服务切换
- [ ] SSH密钥认证支持
- [ ] 高级选项 (分支、深度、子模块)

### ⚡ 性能影响

- 格式验证正则表达式: O(n) 复杂度,对短字符串影响可忽略
- URL构建: 简单字符串拼接,性能提升 (无需解析完整URL)
- 内存占用: 减少 (少一个输入框的状态)

### 🔒 安全考虑

#### 改进
- ✅ Token标签更明确,用户不会误输入账户密码
- ✅ 减少敏感信息泄露点 (不需要输入用户名)

#### 维持
- ✅ Token仍以密码形式显示 (inputType="textPassword")
- ✅ 日志中不输出Token
- ✅ 内存中明文存储 (应用关闭后清除)

### 📋 迁移指南

如果您是从旧版本升级:

1. **URL输入变更**
   ```
   旧格式: https://github.com/user/repo.git
   新格式: user/repo
   ```

2. **认证变更**
   ```
   旧方式:
   - 用户名: username
   - 密码: token

   新方式:
   - Token: token (直接输入token,无需用户名)
   ```

3. **清除旧数据**
   - 应用不保存历史数据,无需迁移

---

**发布日期**: 2026-02-05
**版本号**: 1.1.0
**代码变更**: 4个文件 (~150行代码)
**测试状态**: 待测试 ⏳
