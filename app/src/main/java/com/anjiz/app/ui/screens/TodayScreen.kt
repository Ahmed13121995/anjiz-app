package com.anjiz.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anjiz.app.data.model.DailyTask
import com.anjiz.app.data.model.DayStatus
import com.anjiz.app.data.model.EnergyLevel
import com.anjiz.app.data.model.TaskDifficulty
import com.anjiz.app.ui.theme.BurnoutOrange
import com.anjiz.app.ui.theme.SafeGreen
import com.anjiz.app.ui.theme.TealPrimary
import com.anjiz.app.ui.theme.TightAmber
import com.anjiz.app.ui.viewmodel.TodayViewModel
import kotlin.math.roundToInt

@Composable
fun TodayScreen(viewModel: TodayViewModel) {
    val state by viewModel.uiState.collectAsState()
    var newTitle by remember { mutableStateOf("") }
    var newMinutes by remember { mutableStateOf("45") }
    var newDifficulty by remember { mutableStateOf(TaskDifficulty.MEDIUM) }

    val statusColor = when (state.checkResult.status) {
        DayStatus.BALANCED -> SafeGreen
        DayStatus.TIGHT -> TightAmber
        DayStatus.BURNOUT_RISK -> BurnoutOrange
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Column {
                Text("أنجِزْ", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TealPrimary)
                Text("خطتك الواقعية بدون احتراق وظيفي", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }

        // Feasibility Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ميزان يومك", fontWeight = FontWeight.Bold)
                        Box(
                            modifier = Modifier
                                .background(statusColor.copy(alpha = 0.14f), RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(state.checkResult.status.label, color = statusColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Text(
                        "${state.checkResult.feasibilityPercent}%",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusColor
                    )
                    LinearProgressIndicator(
                        progress = { state.checkResult.feasibilityPercent / 100f },
                        modifier = Modifier.fillMaxWidth().height(10.dp),
                        color = statusColor,
                        trackColor = Color(0xFFE2E8F0)
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("سعتك: ${state.checkResult.effectiveCapacityMinutes} د", fontSize = 12.sp)
                        Text("جهد المهام: ${state.checkResult.totalTaskLoadMinutes} د", fontSize = 12.sp)
                    }

                    Text("مستوى طاقتك الآن؟", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        EnergyLevel.entries.forEach { level ->
                            val selected = state.energy == level
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.setEnergy(level) },
                                label = { Text(level.label, fontSize = 11.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Text("ساعات التركيز المتاحة: ${state.availableHours.roundToInt()} س", fontSize = 12.sp)
                    Slider(
                        value = state.availableHours,
                        onValueChange = { viewModel.setAvailableHours(it) },
                        valueRange = 1f..12f,
                        steps = 10
                    )

                    Button(
                        onClick = { viewModel.askAnjiz() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                    ) {
                        Text("اسأل أنجِزْ: هل خطتي واقعية؟", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Burnout Shield Alert
        if (state.checkResult.loadRatioPercent > 85 && state.tasks.any { !it.isCompleted }) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = BurnoutOrange.copy(alpha = 0.1f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("درع منع الاحتراق", fontWeight = FontWeight.Bold, color = BurnoutOrange, fontSize = 13.sp)
                        Text(
                            "حمل المهام وصل إلى ${state.checkResult.loadRatioPercent}% من سعتك اليوم. يُفضّل ترحيل أثقل مهمة للغد.",
                            fontSize = 12.sp
                        )
                        Button(
                            onClick = { viewModel.deferHeaviestTask() },
                            colors = ButtonDefaults.buttonColors(containerColor = BurnoutOrange),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("ترحيل أثقل مهمة للغد", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Add Task Form
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("إضافة مهمة جديدة", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("اسم المهمة") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newMinutes,
                        onValueChange = { newMinutes = it.filter(Char::isDigit) },
                        label = { Text("الوقت المتوقع (دقيقة)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        TaskDifficulty.entries.forEach { diff ->
                            FilterChip(
                                selected = newDifficulty == diff,
                                onClick = { newDifficulty = diff },
                                label = { Text(diff.label, fontSize = 11.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Button(
                        onClick = {
                            viewModel.addTask(newTitle, newMinutes.toIntOrNull() ?: 30, newDifficulty)
                            newTitle = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("+ إضافة للخطة")
                    }
                }
            }
        }

        // Tasks List
        items(state.tasks, key = { it.id }) { task ->
            TaskCard(
                task = task,
                onToggle = { viewModel.toggleTask(task.id) },
                onMicroSteps = { viewModel.showMicroSteps(task) },
                onDefer = { viewModel.deferTask(task.id) },
                onDelete = { viewModel.deleteTask(task.id) }
            )
        }
    }

    if (state.coachTitle != null && state.coachMessage != null) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissDialog() },
            title = { Text(state.coachTitle!!, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(state.coachMessage!!)
                    state.coachSteps.forEach { step ->
                        Text("• $step", fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.dismissDialog() }) {
                    Text("حسناً")
                }
            }
        )
    }
}

@Composable
private fun TaskCard(
    task: DailyTask,
    onToggle: () -> Unit,
    onMicroSteps: () -> Unit,
    onDefer: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = task.isCompleted, onCheckedChange = { onToggle() })
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        task.title,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    )
                    Text("${task.estimatedMinutes} د · ${task.difficulty.label}", fontSize = 12.sp, color = Color.Gray)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = onMicroSteps) { Text("هل أستطيع؟", fontSize = 12.sp) }
                TextButton(onClick = onDefer) { Text("للغد", fontSize = 12.sp) }
                TextButton(onClick = onDelete) { Text("حذف", fontSize = 12.sp, color = Color(0xFFE11D48)) }
            }
        }
    }
}
