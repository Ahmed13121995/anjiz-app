package com.anjiz.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.anjiz.app.data.model.CapacityCheckResult
import com.anjiz.app.data.model.DailyTask
import com.anjiz.app.data.model.EnergyLevel
import com.anjiz.app.data.model.TaskDifficulty
import com.anjiz.app.domain.BurnoutCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

data class AnjizUiState(
    val energy: EnergyLevel = EnergyLevel.MEDIUM,
    val availableHours: Float = 6f,
    val historicalAccuracy: Float = 0.85f,
    val tasks: List<DailyTask> = listOf(
        DailyTask("1", "إنجاز المهمة الرئيسية لهذا اليوم", 60, TaskDifficulty.DEEP),
        DailyTask("2", "الرد على الرسائل والمتابعات المهمة", 30, TaskDifficulty.EASY),
        DailyTask("3", "تخطيط الخطوة القادمة لمشروعك", 45, TaskDifficulty.MEDIUM)
    ),
    val tomorrowTasks: List<DailyTask> = emptyList(),
    val checkResult: CapacityCheckResult = CapacityCheckResult(100, 50, com.anjiz.app.data.model.DayStatus.BALANCED, 180, 90, 0),
    val coachTitle: String? = null,
    val coachMessage: String? = null,
    val coachSteps: List<String> = emptyList()
)

class TodayViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AnjizUiState())
    val uiState: StateFlow<AnjizUiState> = _uiState.asStateFlow()

    init {
        recalculate()
    }

    fun setEnergy(level: EnergyLevel) {
        _uiState.update { it.copy(energy = level) }
        recalculate()
    }

    fun setAvailableHours(hours: Float) {
        _uiState.update { it.copy(availableHours = hours) }
        recalculate()
    }

    fun addTask(title: String, minutes: Int, difficulty: TaskDifficulty) {
        if (title.isBlank()) return
        val newTask = DailyTask(
            id = UUID.randomUUID().toString(),
            title = title.trim(),
            estimatedMinutes = minutes.coerceIn(5, 480),
            difficulty = difficulty
        )
        _uiState.update { it.copy(tasks = listOf(newTask) + it.tasks) }
        recalculate()
    }

    fun toggleTask(id: String) {
        _uiState.update { state ->
            state.copy(tasks = state.tasks.map { if (it.id == id) it.copy(isCompleted = !it.isCompleted) else it })
        }
        recalculate()
    }

    fun deferTask(id: String) {
        _uiState.update { state ->
            val target = state.tasks.find { it.id == id } ?: return@update state
            state.copy(
                tasks = state.tasks.filterNot { it.id == id },
                tomorrowTasks = state.tomorrowTasks + target
            )
        }
        recalculate()
    }

    fun deleteTask(id: String) {
        _uiState.update { state ->
            state.copy(tasks = state.tasks.filterNot { it.id == id })
        }
        recalculate()
    }

    fun deferHeaviestTask() {
        val heaviest = _uiState.value.tasks
            .filterNot { it.isCompleted }
            .maxByOrNull { it.estimatedMinutes * it.difficulty.weightMultiplier } ?: return
        deferTask(heaviest.id)
    }

    fun askAnjiz() {
        val state = _uiState.value
        val heaviest = state.tasks
            .filterNot { it.isCompleted }
            .maxByOrNull { it.estimatedMinutes * it.difficulty.weightMultiplier }
            ?.title
        val (msg, steps) = BurnoutCalculator.buildCoachFeedback(state.checkResult, state.energy, heaviest)
        _uiState.update {
            it.copy(
                coachTitle = "تحليل أنجِزْ لخطتك",
                coachMessage = msg,
                coachSteps = steps
            )
        }
    }

    fun showMicroSteps(task: DailyTask) {
        _uiState.update {
            it.copy(
                coachTitle = "هل أستطيع؟ — ${task.title}",
                coachMessage = "قسّم المهمة إلى 3 خطوات صغيرة لكسر حاجز البدء:",
                coachSteps = BurnoutCalculator.microStepsFor(task)
            )
        }
    }

    fun dismissDialog() {
        _uiState.update { it.copy(coachTitle = null, coachMessage = null, coachSteps = emptyList()) }
    }

    private fun recalculate() {
        _uiState.update { state ->
            state.copy(
                checkResult = BurnoutCalculator.evaluateDay(
                    tasks = state.tasks,
                    availableHours = state.availableHours,
                    energy = state.energy,
                    historicalAccuracy = state.historicalAccuracy
                )
            )
        }
    }
}
