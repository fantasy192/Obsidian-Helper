package com.example.gitcloner

import org.eclipse.jgit.lib.ProgressMonitor

/**
 * Git克隆进度监控器
 *
 * 实现JGit的ProgressMonitor接口,用于监控克隆操作的进度
 *
 * @param callback 进度回调函数 (progress: Int, taskName: String) -> Unit
 *                 progress: 当前进度百分比 (0-100)
 *                 taskName: 当前任务名称
 */
class CloneProgressMonitor(
    private val callback: (progress: Int, taskName: String) -> Unit
) : ProgressMonitor {

    private var currentTask: String = ""
    private var totalWork: Int = 0
    private var completedWork: Int = 0
    private var lastReportedProgress: Int = -1

    /**
     * 开始一个新任务
     * @param title 任务标题
     * @param totalWork 总工作量
     */
    override fun start(totalWork: Int) {
        this.totalWork = totalWork
        this.completedWork = 0
        this.lastReportedProgress = -1
    }

    /**
     * 开始一个子任务
     * @param title 子任务名称
     */
    override fun beginTask(title: String?, totalWork: Int) {
        currentTask = title ?: "处理中"
        this.totalWork = totalWork
        this.completedWork = 0
        reportProgress()
    }

    /**
     * 更新任务进度
     * @param completed 已完成的工作量
     */
    override fun update(completed: Int) {
        completedWork += completed
        reportProgress()
    }

    /**
     * 结束当前任务
     */
    override fun endTask() {
        completedWork = totalWork
        reportProgress()
    }

    /**
     * 检查是否取消操作
     * @return 始终返回false (不支持取消)
     */
    override fun isCancelled(): Boolean {
        return false
    }

    /**
     * 显示持续时间
     * @param enabled 是否启用
     */
    override fun showDuration(enabled: Boolean) {
        // 不需要实现
    }

    /**
     * 报告进度
     * 计算百分比并通过回调通知
     */
    private fun reportProgress() {
        val progress = if (totalWork > 0) {
            ((completedWork.toDouble() / totalWork.toDouble()) * 100).toInt().coerceIn(0, 100)
        } else {
            0
        }

        // 避免频繁回调,只有进度变化时才报告
        if (progress != lastReportedProgress) {
            lastReportedProgress = progress
            callback(progress, currentTask)
        }
    }
}
