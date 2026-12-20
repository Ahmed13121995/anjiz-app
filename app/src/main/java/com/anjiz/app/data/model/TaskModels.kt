package com.anjiz.app.data.model

enum class EnergyLevel(val label: String, val multiplier: Float) {
    HIGH("طاقة عالية", 1.0f),
    MEDIUM("متوسطة", 0.75f),
    LOW("متعب", 0.50f)
}

enum class TaskDifficulty(val label: String, val weightMultiplier: Float) {
    EASY("خفيفة", 1.0f),
    MEDIUM("متوسطة", 1.2f),
    DEEP("تركيز عميق", 1.45f)
}

enum class DayStatus(val label: String) {
    BALANCED("متوازن (آمن)"),
    TIGHT("مضغوط (حذر)"),
    BURNOUT_RISK("خطر احتراق")
}

data class DailyTask(
    val id: String,
    val title: String,
    val estimatedMinutes: Int,
    val difficulty: TaskDifficulty,
    val isCompleted: Boolean = false
)

data class CapacityCheckResult(
    val feasibilityPercent: Int,
    val loadRatioPercent: Int,
    val status: DayStatus,
    val effectiveCapacityMinutes: Int,
    val totalTaskLoadMinutes: Int,
    val completedLoadMinutes: Int
)
