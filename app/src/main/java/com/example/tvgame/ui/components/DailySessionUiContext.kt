package com.example.tvgame.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import com.example.tvgame.data.DailyStepRole
import com.example.tvgame.data.StickerId
import com.example.tvgame.i18n.LocalizedText

/**
 * 每日 3 小节连播包的上下文信息（通过 CompositionLocal 透传，零侵入保持所有 MiniGamePlugin 接口兼容）：
 * - [quickReview] 为 true 时，复习小节自动跳过初见情景长前摇，直入跟练与小测；
 * - [stepNumber] 小于 [totalSteps] 时，通关台自动变身为「下一节过场驿站」，一键无缝切入下一小节；
 * - 第 3 小节完成时，揭晓今日主角贴纸大秀并衔接护眼休息仪式。
 */
data class DailySessionUiContext(
    val dayNumber: Int,
    val stepNumber: Int,
    val totalSteps: Int,
    val role: DailyStepRole,
    val quickReview: Boolean,
    val primaryRewardSticker: StickerId,
    val nextStepRole: DailyStepRole? = null,
    val nextStepTitle: LocalizedText? = null,
    val nextStepIcon: (@Composable (Modifier) -> Unit)? = null
)

val LocalDailySessionContext = compositionLocalOf<DailySessionUiContext?> { null }
