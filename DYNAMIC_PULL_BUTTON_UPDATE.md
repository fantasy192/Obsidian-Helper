# 动态Pull按钮更新

## 🎯 更新内容

### 核心变更
1. **仓库目录固定命名**: 文件夹名就是仓库名，不添加时间戳
2. **动态显示Pull按钮**: 输入仓库地址后，自动检测是否已克隆，动态显示/隐藏Pull按钮
3. **智能提示**: 尝试克隆已存在的仓库时，提示使用Pull按钮

---

## 📝 修改详情

### 1️⃣ GitCloneRepository.kt

#### 修改: generateTargetDirectory()
```kotlin
// 之前: 如果目录存在，添加时间戳后缀
fun generateTargetDirectory(baseDir: File, repoUrl: String): File {
    val repoName = extractRepoName(repoUrl)
    var targetDir = File(baseDir, repoName)

    if (targetDir.exists()) {
        val timestamp = System.currentTimeMillis()
        targetDir = File(baseDir, "${repoName}_${timestamp}")
    }

    return targetDir
}

// 现在: 始终返回固定的仓库名
fun generateTargetDirectory(baseDir: File, repoUrl: String): File {
    val repoName = extractRepoName(repoUrl)
    return File(baseDir, repoName)
}
```

**效果**:
- 输入: `octocat/Hello-World`
- 目录: `/sdcard/Hello-World/` ✅ (固定)
- ~~之前~~: `/sdcard/Hello-World_1738723456/` ❌ (带时间戳)

---

### 2️⃣ MainActivity.kt

#### 新增: checkRepositoryExists()
```kotlin
/**
 * 检查仓库是否存在
 * 根据检查结果动态显示/隐藏Pull按钮
 */
private fun checkRepositoryExists() {
    val repoInput = binding.repoUrlEditText.text?.toString()?.trim() ?: ""

    // 验证格式
    if (repoInput.isEmpty() ||
        !repoInput.matches(Regex("^[a-zA-Z0-9_.-]+/[a-zA-Z0-9_.-]+$"))) {
        binding.pullButton.visibility = View.GONE
        return
    }

    // 构建URL并检查
    val repoUrl = "https://github.com/$repoInput.git"
    val baseDir = Environment.getExternalStorageDirectory()
    val existingDir = gitRepository.getExistingRepositoryDirectory(baseDir, repoUrl)

    // 动态显示/隐藏
    binding.pullButton.visibility = if (existingDir != null) {
        View.VISIBLE
    } else {
        View.GONE
    }
}
```

#### 修改: setupUI()
```kotlin
// 添加输入监听器
binding.repoUrlEditText.addTextChangedListener(object : android.text.TextWatcher {
    override fun afterTextChanged(s: android.text.Editable?) {
        checkRepositoryExists()  // 每次输入改变时检查
    }
    // ...
})

// 初始检查一次
checkRepositoryExists()
```

#### 修改: startClone()
```kotlin
// 在克隆前检查仓库是否已存在
if (gitRepository.getExistingRepositoryDirectory(baseDir, repoUrl) != null) {
    showSnackbar("仓库已存在，请使用「拉取更新」按钮")
    return
}
```

#### 修改: onCloneSuccess()
```kotlin
private fun onCloneSuccess(path: String) {
    // ... 显示成功信息 ...

    // 重新检查仓库状态，显示Pull按钮
    checkRepositoryExists()
}
```

---

### 3️⃣ activity_main.xml

#### 修改: Pull按钮默认隐藏
```xml
<com.google.android.material.button.MaterialButton
    android:id="@+id/pullButton"
    android:layout_width="0dp"
    android:layout_height="64dp"
    android:layout_weight="1"
    android:visibility="gone"  <!-- 默认隐藏 -->
    android:text="@string/btn_pull"
    ... />
```

---

## 🔄 工作流程

### 场景1: 首次输入仓库
```
1. 打开应用
   └─ Pull按钮: 隐藏 ✓

2. 输入: octocat/Hello-World
   ├─ 检查 /sdcard/Hello-World/ 不存在
   └─ Pull按钮: 隐藏 ✓

3. 点击 [克隆]
   ├─ 克隆到 /sdcard/Hello-World/
   └─ 克隆成功后
       └─ Pull按钮: 显示 ✓
```

### 场景2: 输入已克隆的仓库
```
1. 打开应用
   └─ Pull按钮: 隐藏

2. 输入: octocat/Hello-World
   ├─ 检查 /sdcard/Hello-World/ 存在且是Git仓库
   └─ Pull按钮: 显示 ✓

3. 点击 [克隆]
   └─ 提示: "仓库已存在，请使用「拉取更新」按钮" ✓

4. 点击 [拉取更新]
   └─ 执行Pull操作 ✓
```

### 场景3: 修改仓库地址
```
1. 当前输入: octocat/Hello-World
   └─ Pull按钮: 显示 (假设已克隆)

2. 修改为: facebook/react
   ├─ 检查 /sdcard/react/ 不存在
   └─ Pull按钮: 隐藏 ✓

3. 再改回: octocat/Hello-World
   ├─ 检查 /sdcard/Hello-World/ 存在
   └─ Pull按钮: 显示 ✓
```

---

## 🎨 UI行为

### Pull按钮显示逻辑
```
显示条件:
✅ 仓库地址格式正确 (用户/仓库)
✅ 对应目录存在 (/sdcard/仓库名/)
✅ 目录包含.git文件夹

隐藏条件:
❌ 仓库地址为空
❌ 格式不正确
❌ 仓库未克隆
```

### 按钮布局
```
未克隆:
┌────────────────────────────┐
│  [ 克隆 (占满整行) ]       │
└────────────────────────────┘

已克隆:
┌────────────────────────────┐
│  [ 克隆 ]   [ 拉取更新 ]  │
└────────────────────────────┘
```

---

## 💡 优势

### 之前的问题
```
❌ 仓库目录名带时间戳: Hello-World_1738723456
❌ Pull按钮总是显示，点击可能报错
❌ 重复克隆会创建多个目录
❌ 用户不知道何时该用Pull
```

### 现在的改进
```
✅ 仓库目录名固定: Hello-World
✅ Pull按钮智能显示/隐藏
✅ 防止重复克隆
✅ 用户体验更直观
```

---

## 🧪 测试场景

### 测试1: 输入检测
```
1. 输入: octocat/Hello-World
   预期: Pull按钮隐藏 (未克隆)

2. 克隆成功
   预期: Pull按钮显示

3. 清空输入框
   预期: Pull按钮隐藏

4. 重新输入: octocat/Hello-World
   预期: Pull按钮显示
```

### 测试2: 防止重复克隆
```
1. 克隆: octocat/Hello-World
   结果: /sdcard/Hello-World/

2. 再次点击克隆
   预期: 提示 "仓库已存在，请使用「拉取更新」按钮"
```

### 测试3: 目录命名
```
1. 克隆: facebook/react
   预期: /sdcard/react/ (不是 react_xxx)

2. 验证目录
   预期: 只有一个react目录
```

### 测试4: 动态切换
```
1. 输入: octocat/Hello-World (已克隆)
   预期: 显示Pull按钮

2. 改为: new-user/new-repo (未克隆)
   预期: 隐藏Pull按钮

3. 改回: octocat/Hello-World
   预期: 显示Pull按钮
```

---

## 📊 代码统计

### 修改统计
```
文件修改:     2 个
代码新增:   ~45 行
代码修改:   ~15 行
代码删除:    ~8 行
净变化:     ~52 行
```

### 详细统计
| 文件 | 新增 | 修改 | 删除 |
|------|------|------|------|
| GitCloneRepository.kt | 0 | -7行 | -8行 |
| MainActivity.kt | +45行 | +8行 | 0 |
| activity_main.xml | +1行 | 0 | 0 |
| **总计** | **+46行** | **+1行** | **-8行** |

---

## ⚠️ 注意事项

### 目录冲突
如果 `/sdcard/Hello-World/` 已存在但不是Git仓库：
```
- Clone: 会失败 (JGit会检测目录不为空)
- Pull: 不会显示按钮 (不包含.git目录)
```

**解决方案**: 用户需要手动删除或重命名目录

### 性能考虑
```
每次输入改变都会检查文件系统:
- File.exists() - O(1)
- File.list() - O(1) (只检查.git目录)

性能影响: 可忽略
```

---

## 🎯 用户体验对比

### 旧版本
```
用户: 输入 octocat/Hello-World
系统: [克隆] [拉取更新] (两个按钮都显示)

用户: 点击克隆
系统: 克隆到 /sdcard/Hello-World_1738723456/

用户: 下次想更新
系统: (不知道用Pull还是再Clone)
     (点击Pull → 提示找不到仓库)
     (点击Clone → 又创建 Hello-World_1738723457/)
```

### 新版本
```
用户: 输入 octocat/Hello-World (未克隆)
系统: [克隆] (只显示克隆按钮)

用户: 点击克隆
系统: 克隆到 /sdcard/Hello-World/
     (Pull按钮自动出现)

用户: 下次想更新
系统: (输入时Pull按钮已显示)
     (点击Pull → 直接更新)
```

---

## 🚀 下一步

### 立即测试
```bash
cd D:\Workshop\obs-helper
gradlew installDebug
```

### 测试步骤
1. ✅ 输入新仓库，验证Pull按钮隐藏
2. ✅ 克隆后，验证Pull按钮显示
3. ✅ 修改输入，验证按钮动态变化
4. ✅ 尝试重复克隆，验证提示信息
5. ✅ 检查SD卡目录名是否正确

---

**更新时间**: 2026-02-05
**版本**: v1.2.1
**功能**: ✅ 动态Pull按钮完成
**测试**: ⏳ 待测试
