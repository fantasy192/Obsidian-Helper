# Pull功能和输入记忆更新

## 🎉 新增功能

### 1. Pull拉取更新功能

#### 功能说明
如果仓库已经克隆到本地，可以点击"拉取更新"按钮来更新仓库到最新版本。

#### 工作流程
1. **检查仓库存在**: 验证 `/sdcard/仓库名/` 是否存在且为Git仓库
2. **重置本地修改**: 执行 `git reset --hard` 丢弃所有本地修改
3. **清理未跟踪文件**: 执行 `git clean -fd` 删除未跟踪的文件
4. **拉取更新**: 执行 `git pull` 获取最新代码

#### 使用方法
```
1. 输入仓库地址: octocat/Hello-World
2. 输入Token (如果需要)
3. 点击 [拉取更新] 按钮
4. 等待操作完成
```

#### 注意事项
- ⚠️ **会丢失所有本地修改**: Pull前会执行hard reset，所有本地更改将被丢弃
- ⚠️ **需要先克隆**: 如果仓库尚未克隆，会提示"仓库尚未克隆，请先点击'克隆'按钮"
- ✅ **自动认证**: 使用保存的Token进行认证

### 2. 输入记忆功能

#### 功能说明
应用会自动保存您输入的仓库地址和Token，下次打开应用时会自动填充。

#### 保存时机
- 点击"克隆"按钮时保存
- 点击"拉取更新"按钮时保存

#### 存储位置
使用Android SharedPreferences存储:
- 仓库地址: `repo_input`
- GitHub Token: `github_token`

#### 数据安全
- ✅ 存储在应用私有目录
- ✅ 其他应用无法访问
- ⚠️ Token以明文存储在SharedPreferences中
- ✅ 卸载应用时自动清除

---

## 📝 修改的文件

### 1. strings.xml
**新增字符串**:
```xml
<string name="btn_pull">拉取更新</string>
<string name="status_pulling">正在拉取更新…</string>
<string name="status_pull_success">更新成功!</string>
<string name="status_pull_failed">更新失败</string>
<string name="error_pull_failed">拉取失败: %s</string>
<string name="error_repo_not_exist">仓库尚未克隆，请先点击"克隆"按钮</string>
<string name="success_pull">仓库已更新: %s</string>
```

**修改字符串**:
```xml
<!-- 之前 -->
<string name="log_title">克隆日志</string>

<!-- 现在 -->
<string name="log_title">操作日志</string>
```

### 2. activity_main.xml
**新增Pull按钮**:
```xml
<LinearLayout
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="horizontal">

    <!-- 克隆按钮 -->
    <MaterialButton
        android:id="@+id/cloneButton"
        android:layout_width="0dp"
        android:layout_weight="1"
        android:text="@string/btn_clone" />

    <!-- Pull按钮 -->
    <MaterialButton
        android:id="@+id/pullButton"
        android:layout_width="0dp"
        android:layout_weight="1"
        android:text="@string/btn_pull" />

</LinearLayout>
```

**布局变化**:
- 克隆和Pull按钮并排显示
- 各占50%宽度
- 克隆按钮: TonalButton样式 (填充)
- Pull按钮: OutlinedButton样式 (轮廓)

### 3. GitCloneRepository.kt
**新增函数**:

#### getExistingRepositoryDirectory()
```kotlin
fun getExistingRepositoryDirectory(baseDir: File, repoUrl: String): File?
```
- 检查仓库是否已克隆
- 验证.git目录存在
- 返回仓库目录或null

#### pullRepository()
```kotlin
suspend fun pullRepository(
    repoUrl: String,
    token: String?,
    targetDir: File,
    progressCallback: (progress: Int, taskName: String) -> Unit
): Result<String>
```
- 打开现有Git仓库
- 重置本地修改 (reset --hard)
- 清理未跟踪文件 (clean -fd)
- 拉取更新 (pull)
- 支持Token认证
- 实时进度回调

**代码行数**: +85行

### 4. MainActivity.kt
**新增常量**:
```kotlin
companion object {
    private const val PREFS_NAME = "GitClonerPrefs"
    private const val KEY_REPO_INPUT = "repo_input"
    private const val KEY_TOKEN = "github_token"
}
```

**新增函数**:

#### restoreSavedInputs()
```kotlin
private fun restoreSavedInputs()
```
- 从SharedPreferences恢复输入
- 在onCreate中调用

#### saveInputs()
```kotlin
private fun saveInputs(repoInput: String, token: String?)
```
- 保存输入到SharedPreferences
- 在startClone和startPull中调用

#### startPull()
```kotlin
private fun startPull()
```
- 验证输入
- 检查仓库是否存在
- 调用pullRepository执行更新
- 处理结果

#### onPullSuccess() / onPullFailure()
```kotlin
private fun onPullSuccess(path: String)
private fun onPullFailure(error: Throwable)
```
- Pull操作的成功/失败处理
- 更新UI和日志

#### setPulling()
```kotlin
private fun setPulling(pulling: Boolean)
```
- 设置Pull状态
- 更新UI (进度条、按钮状态等)

**修改函数**:
- `setupUI()`: 添加Pull按钮点击事件
- `onCreate()`: 添加恢复输入调用
- `startClone()`: 添加保存输入调用
- `checkStoragePermission()`: 更新pullButton状态
- `setCloning()`: 更新pullButton状态

**代码行数**: +150行

---

## 🎨 UI变化

### 之前
```
┌────────────────────────────────────┐
│  仓库地址                          │
│  [                              ]  │
│                                    │
│  Token                             │
│  [                              ]  │
│                                    │
│          [ 克隆 ]                  │
└────────────────────────────────────┘
```

### 现在
```
┌────────────────────────────────────┐
│  仓库地址 (自动填充)               │
│  [ octocat/Hello-World        ]  │
│                                    │
│  Token (自动填充)                  │
│  [ ••••••••                   ]  │
│                                    │
│  [ 克隆 ]      [ 拉取更新 ]       │
└────────────────────────────────────┘
```

---

## 🔄 使用场景

### 场景1: 首次克隆
```
1. 输入: octocat/Hello-World
2. 输入Token (可选)
3. 点击 [克隆]
4. 克隆完成
✅ 输入已保存
```

### 场景2: 再次打开应用
```
1. 打开应用
✅ 仓库地址自动填充: octocat/Hello-World
✅ Token自动填充: ••••••••
2. 可以直接点击 [拉取更新]
```

### 场景3: 更新已克隆的仓库
```
已克隆: /sdcard/Hello-World/
有本地修改: 修改了README.md

点击 [拉取更新]:
1. 重置修改 (README.md恢复原状)
2. 清理未跟踪文件
3. 拉取最新代码
4. 完成更新
```

### 场景4: Pull不存在的仓库
```
输入: new-user/new-repo
点击 [拉取更新]
❌ 提示: "仓库尚未克隆，请先点击'克隆'按钮"
```

---

## 🔧 技术实现

### SharedPreferences保存
```kotlin
val prefs = getSharedPreferences("GitClonerPrefs", MODE_PRIVATE)
prefs.edit().apply {
    putString("repo_input", repoInput)
    putString("github_token", token)
    apply()
}
```

### SharedPreferences恢复
```kotlin
val prefs = getSharedPreferences("GitClonerPrefs", MODE_PRIVATE)
val savedRepo = prefs.getString("repo_input", "")
val savedToken = prefs.getString("github_token", "")

binding.repoUrlEditText.setText(savedRepo)
binding.tokenEditText.setText(savedToken)
```

### Git Pull实现
```kotlin
// 1. 打开仓库
val git = Git.open(targetDir)

// 2. 重置修改
git.reset()
    .setMode(ResetCommand.ResetType.HARD)
    .call()

// 3. 清理文件
git.clean()
    .setCleanDirectories(true)
    .call()

// 4. 拉取更新
git.pull()
    .setCredentialsProvider(credentialsProvider)
    .setProgressMonitor(progressMonitor)
    .call()
```

---

## ⚠️ 注意事项

### Pull操作警告
Pull操作会执行以下**破坏性**操作：
1. `git reset --hard` - **丢弃所有本地修改**
2. `git clean -fd` - **删除所有未跟踪文件**

**不可恢复**: 这些操作会永久丢失本地更改，无法撤销！

### Token安全
- Token以明文存储在SharedPreferences
- 存储在应用私有目录 (`/data/data/com.example.gitcloner/`)
- 其他应用无法访问
- Root设备可能存在安全风险
- 建议使用权限最小的Token (仅勾选需要的repo权限)

### 存储空间
- 多次Clone会创建带时间戳的新目录
- Pull不会创建新目录，直接更新现有仓库
- 建议定期清理不需要的仓库目录

---

## 📊 代码统计

### 修改统计
```
文件修改:     4 个
代码新增:  ~235 行
代码修改:   ~30 行
总变更:    ~265 行
```

### 详细统计
| 文件 | 新增 | 修改 | 删除 |
|------|------|------|------|
| strings.xml | +10行 | +1行 | 0 |
| activity_main.xml | +25行 | -12行 | 0 |
| GitCloneRepository.kt | +85行 | 0 | 0 |
| MainActivity.kt | +150行 | +20行 | 0 |
| **总计** | **+270行** | **+21行** | **0行** |

---

## 🧪 测试建议

### 测试1: 输入记忆
```
1. 输入仓库地址和Token
2. 点击克隆
3. 关闭应用
4. 重新打开应用
✅ 验证: 输入框已自动填充
```

### 测试2: Pull已克隆仓库
```
1. 克隆: octocat/Hello-World
2. 修改本地文件
3. 点击拉取更新
✅ 验证: 修改被重置，代码已更新
```

### 测试3: Pull未克隆仓库
```
1. 输入未克隆的仓库
2. 点击拉取更新
✅ 验证: 显示错误提示
```

### 测试4: 清除数据
```
1. 保存了仓库和Token
2. 系统设置 → 应用 → Git克隆工具 → 清除数据
3. 重新打开应用
✅ 验证: 输入框为空
```

---

## 🔮 未来改进

### 短期改进
- [ ] Pull前弹出确认对话框 (警告会丢失修改)
- [ ] 显示本地修改状态 (有修改/无修改)
- [ ] Token加密存储 (使用Android Keystore)

### 中期改进
- [ ] 支持查看本地修改 (git diff)
- [ ] 支持提交本地修改 (commit + push)
- [ ] 仓库列表管理 (管理多个已克隆仓库)

### 长期改进
- [ ] 完整的Git客户端功能
- [ ] 分支管理
- [ ] 提交历史查看
- [ ] 差异对比工具

---

**更新日期**: 2026-02-05
**版本**: 1.2.0
**状态**: ✅ 已完成，待测试
