package com.example.gitcloner

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.eclipse.jgit.api.Git
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider
import java.io.File

/**
 * Git仓库操作类
 *
 * 封装JGit库实现Git克隆功能
 */
class GitCloneRepository {

    /**
     * 克隆Git仓库
     *
     * @param repoUrl 仓库URL (完整的GitHub URL)
     * @param token GitHub Personal Access Token (可选，用于私有仓库)
     * @param targetDir 目标目录
     * @param progressCallback 进度回调 (progress: Int, taskName: String) -> Unit
     * @return Result<String> 成功返回目标路径,失败返回异常信息
     */
    suspend fun cloneRepository(
        repoUrl: String,
        token: String?,
        targetDir: File,
        progressCallback: (progress: Int, taskName: String) -> Unit
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            // 验证URL格式
            if (!isValidGitUrl(repoUrl)) {
                return@withContext Result.failure(IllegalArgumentException("无效的Git仓库地址"))
            }

            // 检查目标目录
            if (targetDir.exists()) {
                if (!targetDir.isDirectory) {
                    return@withContext Result.failure(
                        IllegalStateException("目标路径已存在且不是目录: ${targetDir.absolutePath}")
                    )
                }
                if (targetDir.listFiles()?.isNotEmpty() == true) {
                    return@withContext Result.failure(
                        IllegalStateException("目标目录不为空: ${targetDir.absolutePath}")
                    )
                }
            } else {
                // 创建目标目录
                if (!targetDir.mkdirs()) {
                    return@withContext Result.failure(
                        IllegalStateException("无法创建目标目录: ${targetDir.absolutePath}")
                    )
                }
            }

            // 创建进度监控器
            val progressMonitor = CloneProgressMonitor { progress, taskName ->
                progressCallback(progress, taskName)
            }

            // 配置克隆命令
            val cloneCommand = Git.cloneRepository()
                .setURI(repoUrl)
                .setDirectory(targetDir)
                .setProgressMonitor(progressMonitor)

            // 如果提供了GitHub Token
            if (!token.isNullOrBlank()) {
                // GitHub Personal Access Token 认证
                // 使用token作为用户名，密码可以是空字符串或"x-oauth-basic"
                cloneCommand.setCredentialsProvider(
                    UsernamePasswordCredentialsProvider(token, "")
                )
            }

            // 执行克隆
            val git = cloneCommand.call()

            // 关闭Git对象
            git.close()

            // 返回成功结果
            Result.success(targetDir.absolutePath)

        } catch (e: Exception) {
            // 捕获所有异常并返回失败结果
            Result.failure(e)
        }
    }

    /**
     * 验证Git URL格式
     *
     * @param url Git仓库URL
     * @return 是否为有效的Git URL
     */
    private fun isValidGitUrl(url: String): Boolean {
        if (url.isBlank()) return false

        // 支持的协议格式
        val validPatterns = listOf(
            Regex("^https?://.+"),           // HTTP/HTTPS
            Regex("^git@.+:.+"),              // SSH (git@...)
            Regex("^ssh://.+"),               // SSH URL
            Regex("^git://.+"),               // Git protocol
            Regex("^file://.+"),              // File protocol
            Regex("^/.+")                     // 本地路径
        )

        return validPatterns.any { it.matches(url) }
    }

    /**
     * 从URL提取仓库名称
     *
     * @param repoUrl Git仓库URL
     * @return 仓库名称
     */
    fun extractRepoName(repoUrl: String): String {
        // 移除末尾的 .git
        val url = repoUrl.removeSuffix(".git")

        // 提取最后一个 / 或 : 之后的内容
        val name = url.substringAfterLast('/')
            .substringAfterLast(':')
            .trim()

        // 如果提取失败,使用时间戳
        return if (name.isNotBlank()) {
            // 移除非法字符
            name.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        } else {
            "repo_${System.currentTimeMillis()}"
        }
    }

    /**
     * 生成目标目录
     *
     * 目录名就是仓库名，不添加时间戳或其他后缀
     *
     * @param baseDir 基础目录
     * @param repoUrl 仓库URL
     * @return 目标目录File对象
     */
    fun generateTargetDirectory(baseDir: File, repoUrl: String): File {
        val repoName = extractRepoName(repoUrl)
        return File(baseDir, repoName)
    }

    /**
     * 获取已克隆仓库的目录
     *
     * @param baseDir 基础目录
     * @param repoUrl 仓库URL
     * @return 已存在的仓库目录，如果不存在返回null
     */
    fun getExistingRepositoryDirectory(baseDir: File, repoUrl: String): File? {
        val repoName = extractRepoName(repoUrl)
        val targetDir = File(baseDir, repoName)

        // 检查目录是否存在且包含.git目录
        return if (targetDir.exists() && File(targetDir, ".git").exists()) {
            targetDir
        } else {
            null
        }
    }

    /**
     * 拉取Git仓库更新
     *
     * 会先重置所有本地修改(git reset --hard)，然后拉取最新代码(git pull)
     *
     * @param repoUrl 仓库URL (完整的GitHub URL)
     * @param token GitHub Personal Access Token (可选，用于私有仓库)
     * @param targetDir 目标目录 (必须已经是git仓库)
     * @param progressCallback 进度回调 (progress: Int, taskName: String) -> Unit
     * @return Result<String> 成功返回目标路径,失败返回异常信息
     */
    suspend fun pullRepository(
        repoUrl: String,
        token: String?,
        targetDir: File,
        progressCallback: (progress: Int, taskName: String) -> Unit
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            // 检查目录是否存在
            if (!targetDir.exists()) {
                return@withContext Result.failure(
                    IllegalStateException("仓库目录不存在: ${targetDir.absolutePath}")
                )
            }

            // 检查是否为git仓库
            val gitDir = File(targetDir, ".git")
            if (!gitDir.exists()) {
                return@withContext Result.failure(
                    IllegalStateException("目录不是Git仓库: ${targetDir.absolutePath}")
                )
            }

            // 打开现有的Git仓库
            val git = Git.open(targetDir)

            // 创建进度监控器
            val progressMonitor = CloneProgressMonitor { progress, taskName ->
                progressCallback(progress, taskName)
            }

            try {
                // 步骤1: 重置所有本地修改 (git reset --hard)
                progressCallback(10, "重置本地修改")
                git.reset()
                    .setMode(org.eclipse.jgit.api.ResetCommand.ResetType.HARD)
                    .call()

                // 步骤2: 清理未跟踪的文件 (git clean -fd)
                progressCallback(20, "清理未跟踪文件")
                git.clean()
                    .setCleanDirectories(true)
                    .call()

                // 配置认证
                val credentialsProvider = if (!token.isNullOrBlank()) {
                    UsernamePasswordCredentialsProvider(token, "")
                } else {
                    null
                }

                // 步骤3: 拉取更新 (git pull)
                progressCallback(30, "正在拉取更新")
                val pullCommand = git.pull()
                    .setProgressMonitor(progressMonitor)

                if (credentialsProvider != null) {
                    pullCommand.setCredentialsProvider(credentialsProvider)
                }

                val pullResult = pullCommand.call()

                // 检查pull结果
                if (pullResult.isSuccessful) {
                    progressCallback(100, "更新完成")
                    Result.success(targetDir.absolutePath)
                } else {
                    Result.failure(
                        IllegalStateException("拉取失败: ${pullResult.mergeResult?.mergeStatus}")
                    )
                }

            } finally {
                // 关闭Git对象
                git.close()
            }

        } catch (e: Exception) {
            // 捕获所有异常并返回失败结果
            Result.failure(e)
        }
    }
}
