package com.example.gitcloner

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.gitcloner.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.io.File

/**
 * 主Activity
 *
 * 提供Git克隆功能的用户界面
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val gitRepository = GitCloneRepository()
    private var isCloning = false

    companion object {
        private const val PREFS_NAME = "GitClonerPrefs"
        private const val KEY_REPO_INPUT = "repo_input"
        private const val KEY_TOKEN = "github_token"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 初始化ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 恢复保存的输入
        restoreSavedInputs()

        // 初始化UI
        setupUI()

        // 检查权限
        checkStoragePermission()
    }

    override fun onResume() {
        super.onResume()
        // 每次返回时检查权限
        checkStoragePermission()
    }

    /**
     * 初始化UI组件
     */
    private fun setupUI() {
        // 克隆按钮点击事件
        binding.cloneButton.setOnClickListener {
            if (!isCloning) {
                startClone()
            }
        }

        // Pull按钮点击事件
        binding.pullButton.setOnClickListener {
            if (!isCloning) {
                startPull()
            }
        }

        // 授权按钮点击事件
        binding.grantPermissionButton.setOnClickListener {
            requestStoragePermission()
        }

        // 保存按钮点击事件
        binding.saveButton.setOnClickListener {
            saveCurrentInputs()
        }

        // 监听仓库地址输入变化
        binding.repoUrlEditText.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: android.text.Editable?) {
                checkRepositoryExists()
            }
        })

        // 初始检查一次
        checkRepositoryExists()
    }

    /**
     * 恢复保存的输入
     */
    private fun restoreSavedInputs() {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val savedRepo = prefs.getString(KEY_REPO_INPUT, "")
        val savedToken = prefs.getString(KEY_TOKEN, "")

        if (!savedRepo.isNullOrEmpty()) {
            binding.repoUrlEditText.setText(savedRepo)
        }
        if (!savedToken.isNullOrEmpty()) {
            binding.tokenEditText.setText(savedToken)
        }
    }

    /**
     * 检查仓库是否存在
     * 根据检查结果动态显示/隐藏Pull按钮
     */
    private fun checkRepositoryExists() {
        val repoInput = binding.repoUrlEditText.text?.toString()?.trim() ?: ""

        // 验证格式
        if (repoInput.isEmpty() || !repoInput.matches(Regex("^[a-zA-Z0-9_.-]+/[a-zA-Z0-9_.-]+$"))) {
            // 格式不正确，隐藏Pull按钮
            binding.pullButton.visibility = View.GONE
            return
        }

        // 构建URL
        val repoUrl = "https://github.com/$repoInput.git"

        // 检查仓库是否已克隆
        val baseDir = Environment.getExternalStorageDirectory()
        val existingDir = gitRepository.getExistingRepositoryDirectory(baseDir, repoUrl)

        // 根据结果显示/隐藏Pull按钮
        binding.pullButton.visibility = if (existingDir != null) {
            View.VISIBLE
        } else {
            View.GONE
        }
    }

    /**
     * 保存输入
     */
    private fun saveInputs(repoInput: String, token: String?) {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        prefs.edit().apply {
            putString(KEY_REPO_INPUT, repoInput)
            putString(KEY_TOKEN, token ?: "")
            apply()
        }
    }

    /**
     * 保存当前输入（点击保存按钮时调用）
     */
    private fun saveCurrentInputs() {
        val repoInput = binding.repoUrlEditText.text?.toString()?.trim() ?: ""
        val token = binding.tokenEditText.text?.toString()?.trim()

        // 验证输入
        if (repoInput.isEmpty()) {
            showSnackbar("请输入仓库地址")
            return
        }

        // 保存
        saveInputs(repoInput, token)

        // 显示成功提示
        showSnackbar(getString(R.string.success_save))

        // 立即检测Pull按钮显示状态
        checkRepositoryExists()
    }

    /**
     * 检查存储权限
     */
    private fun checkStoragePermission() {
        val hasPermission = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            // Android 10及以下版本
            true
        }

        // 显示或隐藏权限提示卡片
        binding.permissionCard.visibility = if (hasPermission) View.GONE else View.VISIBLE

        // 更新按钮状态
        binding.cloneButton.isEnabled = hasPermission && !isCloning
        // Pull按钮的enabled状态也受权限控制，但可见性由checkRepositoryExists控制
        if (binding.pullButton.visibility == View.VISIBLE) {
            binding.pullButton.isEnabled = hasPermission && !isCloning
        }
    }

    /**
     * 请求存储权限
     */
    private fun requestStoragePermission() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            try {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                intent.data = Uri.parse("package:$packageName")
                startActivity(intent)
            } catch (e: Exception) {
                // 如果上面的方式失败,使用通用设置页面
                val intent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                startActivity(intent)
            }
        }
    }

    /**
     * 开始克隆操作
     */
    private fun startClone() {
        // 获取输入
        val repoInput = binding.repoUrlEditText.text?.toString()?.trim() ?: ""
        val token = binding.tokenEditText.text?.toString()?.trim()

        // 验证输入
        if (repoInput.isEmpty()) {
            binding.repoUrlLayout.error = getString(R.string.error_empty_url)
            return
        }

        // 验证格式: 应该是 "用户/仓库" 格式
        if (!repoInput.matches(Regex("^[a-zA-Z0-9_.-]+/[a-zA-Z0-9_.-]+$"))) {
            binding.repoUrlLayout.error = getString(R.string.error_invalid_url)
            return
        }

        // 清除错误提示
        binding.repoUrlLayout.error = null

        // 检查权限
        if (!Environment.isExternalStorageManager()) {
            showSnackbar(getString(R.string.error_no_permission))
            return
        }

        // 保存输入
        saveInputs(repoInput, token)

        // 从"用户/仓库"格式构建完整的GitHub URL
        val repoUrl = "https://github.com/$repoInput.git"

        // 生成目标目录
        val baseDir = Environment.getExternalStorageDirectory()
        val targetDir = gitRepository.generateTargetDirectory(baseDir, repoUrl)

        // 检查仓库是否已存在
        if (gitRepository.getExistingRepositoryDirectory(baseDir, repoUrl) != null) {
            showSnackbar("仓库已存在，请使用「拉取更新」按钮")
            return
        }

        // 设置UI为克隆中状态
        setCloning(true)

        // 记录日志
        appendLog("开始克隆仓库...")
        appendLog("GitHub仓库: $repoInput")
        appendLog("完整URL: $repoUrl")
        appendLog("目标路径: ${targetDir.absolutePath}")
        if (!token.isNullOrBlank()) {
            appendLog("使用Token认证")
        }
        appendLog("")

        // 在协程中执行克隆
        lifecycleScope.launch {
            val result = gitRepository.cloneRepository(
                repoUrl = repoUrl,
                token = token,
                targetDir = targetDir,
                progressCallback = { progress, taskName ->
                    // 更新进度 (在主线程)
                    runOnUiThread {
                        updateProgress(progress, taskName)
                    }
                }
            )

            // 处理结果
            result.onSuccess { path ->
                onCloneSuccess(path)
            }.onFailure { error ->
                onCloneFailure(error)
            }

            // 恢复UI状态
            setCloning(false)
        }
    }

    /**
     * 更新克隆进度
     */
    private fun updateProgress(progress: Int, taskName: String) {
        binding.progressIndicator.setProgress(progress, true)
        binding.statusTextView.text = "$taskName - $progress%"
        appendLog("[$progress%] $taskName")
    }

    /**
     * 克隆成功
     */
    private fun onCloneSuccess(path: String) {
        binding.statusTextView.text = getString(R.string.status_success)
        binding.statusTextView.setTextColor(getColor(R.color.md_theme_light_tertiary))
        appendLog("")
        appendLog("✓ 克隆成功!")
        appendLog("路径: $path")
        showSnackbar(getString(R.string.success_clone, path))

        // 重新检查仓库状态，显示Pull按钮
        checkRepositoryExists()
    }

    /**
     * 克隆失败
     */
    private fun onCloneFailure(error: Throwable) {
        binding.statusTextView.text = getString(R.string.status_failed)
        binding.statusTextView.setTextColor(getColor(R.color.md_theme_light_error))

        val errorMessage = error.message ?: "未知错误"
        appendLog("")
        appendLog("✗ 克隆失败!")
        appendLog("错误: $errorMessage")

        showSnackbar(getString(R.string.error_clone_failed, errorMessage))
    }

    /**
     * 开始Pull操作
     */
    private fun startPull() {
        // 获取输入
        val repoInput = binding.repoUrlEditText.text?.toString()?.trim() ?: ""
        val token = binding.tokenEditText.text?.toString()?.trim()

        // 验证输入
        if (repoInput.isEmpty()) {
            binding.repoUrlLayout.error = getString(R.string.error_empty_url)
            return
        }

        // 验证格式
        if (!repoInput.matches(Regex("^[a-zA-Z0-9_.-]+/[a-zA-Z0-9_.-]+$"))) {
            binding.repoUrlLayout.error = getString(R.string.error_invalid_url)
            return
        }

        // 清除错误提示
        binding.repoUrlLayout.error = null

        // 检查权限
        if (!Environment.isExternalStorageManager()) {
            showSnackbar(getString(R.string.error_no_permission))
            return
        }

        // 保存输入
        saveInputs(repoInput, token)

        // 从"用户/仓库"格式构建完整的GitHub URL
        val repoUrl = "https://github.com/$repoInput.git"

        // 检查仓库是否已克隆
        val baseDir = Environment.getExternalStorageDirectory()
        val targetDir = gitRepository.getExistingRepositoryDirectory(baseDir, repoUrl)

        if (targetDir == null) {
            showSnackbar(getString(R.string.error_repo_not_exist))
            return
        }

        // 设置UI为拉取中状态
        setPulling(true)

        // 记录日志
        appendLog("开始拉取更新...")
        appendLog("GitHub仓库: $repoInput")
        appendLog("完整URL: $repoUrl")
        appendLog("仓库路径: ${targetDir.absolutePath}")
        if (!token.isNullOrBlank()) {
            appendLog("使用Token认证")
        }
        appendLog("")

        // 在协程中执行pull
        lifecycleScope.launch {
            val result = gitRepository.pullRepository(
                repoUrl = repoUrl,
                token = token,
                targetDir = targetDir,
                progressCallback = { progress, taskName ->
                    // 更新进度 (在主线程)
                    runOnUiThread {
                        updateProgress(progress, taskName)
                    }
                }
            )

            // 处理结果
            result.onSuccess { path ->
                onPullSuccess(path)
            }.onFailure { error ->
                onPullFailure(error)
            }

            // 恢复UI状态
            setPulling(false)
        }
    }

    /**
     * Pull成功
     */
    private fun onPullSuccess(path: String) {
        binding.statusTextView.text = getString(R.string.status_pull_success)
        binding.statusTextView.setTextColor(getColor(R.color.md_theme_light_tertiary))
        appendLog("")
        appendLog("✓ 拉取成功!")
        appendLog("路径: $path")
        showSnackbar(getString(R.string.success_pull, path))
    }

    /**
     * Pull失败
     */
    private fun onPullFailure(error: Throwable) {
        binding.statusTextView.text = getString(R.string.status_pull_failed)
        binding.statusTextView.setTextColor(getColor(R.color.md_theme_light_error))

        val errorMessage = error.message ?: "未知错误"
        appendLog("")
        appendLog("✗ 拉取失败!")
        appendLog("错误: $errorMessage")

        showSnackbar(getString(R.string.error_pull_failed, errorMessage))
    }

    /**
     * 设置克隆状态
     */
    private fun setCloning(cloning: Boolean) {
        isCloning = cloning

        // 更新UI
        binding.cloneButton.isEnabled = !cloning
        binding.pullButton.isEnabled = !cloning
        binding.repoUrlEditText.isEnabled = !cloning
        binding.tokenEditText.isEnabled = !cloning

        if (cloning) {
            // 显示进度条和日志
            binding.progressIndicator.visibility = View.VISIBLE
            binding.progressIndicator.progress = 0
            binding.logCard.visibility = View.VISIBLE
            binding.logTextView.text = ""
            binding.statusTextView.text = getString(R.string.status_cloning)
            binding.statusTextView.setTextColor(getColor(R.color.md_theme_light_primary))
        } else {
            // 隐藏进度条
            binding.progressIndicator.visibility = View.GONE
        }
    }

    /**
     * 设置拉取状态
     */
    private fun setPulling(pulling: Boolean) {
        isCloning = pulling

        // 更新UI
        binding.cloneButton.isEnabled = !pulling
        binding.pullButton.isEnabled = !pulling
        binding.repoUrlEditText.isEnabled = !pulling
        binding.tokenEditText.isEnabled = !pulling

        if (pulling) {
            // 显示进度条和日志
            binding.progressIndicator.visibility = View.VISIBLE
            binding.progressIndicator.progress = 0
            binding.logCard.visibility = View.VISIBLE
            binding.logTextView.text = ""
            binding.statusTextView.text = getString(R.string.status_pulling)
            binding.statusTextView.setTextColor(getColor(R.color.md_theme_light_primary))
        } else {
            // 隐藏进度条
            binding.progressIndicator.visibility = View.GONE
        }
    }

    /**
     * 添加日志
     */
    private fun appendLog(message: String) {
        val currentLog = binding.logTextView.text.toString()
        val newLog = if (currentLog.isEmpty()) {
            message
        } else {
            "$currentLog\n$message"
        }
        binding.logTextView.text = newLog

        // 自动滚动到底部
        binding.logTextView.post {
            val scrollView = binding.logTextView.parent as? View
            scrollView?.let {
                val scrollViewParent = it.parent as? android.widget.ScrollView
                scrollViewParent?.fullScroll(View.FOCUS_DOWN)
            }
        }
    }

    /**
     * 显示Snackbar提示
     */
    private fun showSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
    }
}
