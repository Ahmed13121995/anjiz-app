package com.anjiz.app.domain

import com.anjiz.app.data.model.CapacityCheckResult
import com.anjiz.app.data.model.DailyTask
import com.anjiz.app.data.model.DayStatus
import com.anjiz.app.data.model.EnergyLevel
import kotlin.math.roundToInt

object BurnoutCalculator {
    private const val SAFETY_BUFFER = 0.80f

    fun evaluateDay(
        tasks: List<DailyTask>,
        availableHours: Float,
        energy: EnergyLevel,
        historicalAccuracy: Float = 0.85f
    ): CapacityCheckResult {
        val effectiveCapacity = (availableHours * 60f * SAFETY_BUFFER * energy.multiplier * historicalAccuracy)
            .roundToInt()
            .coerceAtLeast(30)

        val totalLoad = tasks.sumOf { (it.estimatedMinutes * it.difficulty.weightMultiplier).roundToInt() }
        val completedLoad = tasks
            .filter { it.isCompleted }
            .sumOf { (it.estimatedMinutes * it.difficulty.weightMultiplier).roundToInt() }

        val loadRatio = if (effectiveCapacity > 0) {
            ((totalLoad.toFloat() / effectiveCapacity) * 100f).roundToInt()
        } else 0

        val feasibility = if (totalLoad == 0) {
            100
        } else {
            ((effectiveCapacity.toFloat() / totalLoad) * 100f).roundToInt().coerceIn(15, 100)
        }

        val status = when {
            loadRatio > 100 -> DayStatus.BURNOUT_RISK
            loadRatio > 85 -> DayStatus.TIGHT
            else -> DayStatus.BALANCED
        }

        return CapacityCheckResult(
            feasibilityPercent = feasibility,
            loadRatioPercent = loadRatio,
            status = status,
            effectiveCapacityMinutes = effectiveCapacity,
            totalTaskLoadMinutes = totalLoad,
            completedLoadMinutes = completedLoad
        )
    }

    fun buildCoachFeedback(
        result: CapacityCheckResult,
        energy: EnergyLevel,
        heaviestTaskTitle: String?
    ): Pair<String, List<String>> = when (result.status) {
        DayStatus.BALANCED -> {
            "نعم، خطتك اليوم واقعية ومتوازنة! إمكانية الإنجاز ${result.feasibilityPercent}% مع هامش أمان للراحة." to listOf(
                "ابدأ بأصعب مهمة في وقت ذروة تركيزك.",
                "استخدم جلسات تركيز قصيرة مع استراحات 5 دقائق.",
                "حافظ على وتيرتك الهادئة حتى نهاية اليوم."
            )
        }
        DayStatus.TIGHT -> {
            "خطتك مضغوطة (${result.loadRatioPercent}% من سعتك). يمكنك إنجازها بشرط تجنب المقاطعات." to listOf(
                heaviestTaskTitle?.let { "ابدأ الآن بتقسيم «$it» لخطوات صغيرة." } ?: "قلّل المقاطعات خلال الساعات القادمة.",
                "لا تضف أي مهام جديدة اليوم.",
                "رحّل أقل مهمة أولوية إذا ظهر أي طارئ."
            )
        }
        DayStatus.BURNOUT_RISK -> {
            "بصراحة، خطتك اليوم أعلى من طاقتك (${energy.label}) بنسبة حمل ${result.loadRatioPercent}%." to listOf(
                heaviestTaskTitle?.let { "رحّل «$it» لغدٍ صباحاً لحماية جودتك وطاقتك." } ?: "رحّل مهمة واحدة ثقيلة على الأقل للغد.",
                "اكتفِ بمهمة أساسية واحدة اليوم ومهام خفيفة.",
                "تذكّر: الاستدامة أهم من إنهاك نفسك ليوم واحد."
            )
        }
    }

    fun microStepsFor(task: DailyTask): List<String> {
        val first = (task.estimatedMinutes * 0.2f).roundToInt().coerceIn(5, 10)
        val mid = (task.estimatedMinutes * 0.55f).roundToInt().coerceAtLeast(10)
        val last = (task.estimatedMinutes - first - mid).coerceAtLeast(5)
        return listOf(
            "1. البداية السريعة ($first د): جهّز الملف أو الأدوات وأنجز أول سطر فقط.",
            "2. قلب المهمة ($mid د): اعمل بتركيز عميق بدون إشعارات على الجزء الأساسي.",
            "3. الإغلاق والمراجعة ($last د): راجع النتيجة بسرعة وسجّلها مكتملة."
        )
    }
}
