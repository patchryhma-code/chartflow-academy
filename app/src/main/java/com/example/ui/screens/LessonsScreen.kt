package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.QuizCheckpoint
import com.example.data.VideoLesson
import com.example.ui.components.AccentPill
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.FinancialCard
import com.example.ui.components.YouTubeQuizPlayer
import com.example.ui.components.formatSeconds
import com.example.ui.theme.Amber500
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald900
import com.example.ui.theme.MonoValueStyle
import com.example.ui.theme.Rose500
import com.example.ui.theme.Rose900
import com.example.ui.theme.Sky400
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate850
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950
import com.example.viewmodel.AcademyUiState

import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.IconButton
import com.example.ui.components.LessonEditorDialog

@Composable
fun LessonsScreen(
    uiState: AcademyUiState,
    onSelectLesson: (String) -> Unit,
    onToggleComplete: (String) -> Unit,
    onRecordQuizScore: (lessonId: String, correctCount: Int, totalCount: Int) -> Unit,
    onSaveLesson: (VideoLesson, Boolean) -> Boolean,
    onOpenStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeLesson = uiState.selectedLesson
    var usePreviewFallback by remember { mutableStateOf(false) }
    var editingActiveLesson by remember { mutableStateOf<VideoLesson?>(null) }

    // Quiz popup state scoped to active lesson
    var activeQuizCheckpoint by remember(activeLesson?.id) { mutableStateOf<QuizCheckpoint?>(null) }
    var isFullQuizMode by remember(activeLesson?.id) { mutableStateOf(false) }
    var fullQuizIndex by remember(activeLesson?.id) { mutableIntStateOf(0) }
    var selectedOptionIndex by remember(activeLesson?.id, activeQuizCheckpoint?.id, fullQuizIndex) {
        mutableStateOf<Int?>(null)
    }
    var answeredCorrectCount by remember(activeLesson?.id) { mutableIntStateOf(0) }
    var answeredTotalCount by remember(activeLesson?.id) { mutableIntStateOf(0) }
    var triggeredCheckpointIds by remember(activeLesson?.id) { mutableStateOf(setOf<String>()) }
    var resumeSignal by remember(activeLesson?.id) { mutableIntStateOf(0) }

    val currentQuiz = if (isFullQuizMode && activeLesson != null && activeLesson.checkpoints.isNotEmpty()) {
        activeLesson.checkpoints.getOrNull(fullQuizIndex)
    } else {
        activeQuizCheckpoint
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Interactive Video Lessons",
                        style = MaterialTheme.typography.headlineSmall.copy(color = Slate50)
                    )
                    Text(
                        text = "${uiState.completedCount} of ${uiState.totalLessonsCount} completed locally",
                        style = MaterialTheme.typography.bodySmall.copy(color = Emerald400)
                    )
                }
                OutlinedButton(
                    onClick = onOpenStudio,
                    border = BorderStroke(1.dp, Slate700),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("lessons_open_studio_button")
                ) {
                    Text(
                        text = "Manage",
                        style = MaterialTheme.typography.labelLarge.copy(color = Sky400)
                    )
                }
            }

            if (activeLesson == null) {
                FinancialCard(borderColor = Slate700) {
                    Text(
                        text = "No lessons available yet",
                        style = MaterialTheme.typography.titleMedium.copy(color = Slate50)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Open Manage Studio to add a lesson or restore the 4 default NSE lessons.",
                        style = MaterialTheme.typography.bodySmall.copy(color = Slate400)
                    )
                }
            } else {
                // Active Player Card
                val isCompleted = activeLesson.id in uiState.completedLessonIds
                val savedScore = uiState.quizScores[activeLesson.id]

                FinancialCard(borderColor = if (isCompleted) Emerald500.copy(alpha = 0.55f) else Slate700) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            AccentPill(
                                text = activeLesson.category,
                                accentColor = Sky400,
                                containerColor = Sky400.copy(alpha = 0.14f)
                            )
                            if (isCompleted) {
                                AccentPill(
                                    text = "✓ Done",
                                    accentColor = Emerald400,
                                    containerColor = Emerald500.copy(alpha = 0.16f)
                                )
                            } else if (savedScore != null) {
                                AccentPill(
                                    text = "Best: ${savedScore.first}/${savedScore.second}",
                                    accentColor = Amber500,
                                    containerColor = Amber500.copy(alpha = 0.14f)
                                )
                            }
                        }
                        IconButton(
                            onClick = { editingActiveLesson = activeLesson },
                            modifier = Modifier.testTag("lesson_quick_edit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit lesson",
                                tint = Sky400,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = activeLesson.title,
                        style = MaterialTheme.typography.titleLarge.copy(color = Slate50)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = activeLesson.description,
                        style = MaterialTheme.typography.bodySmall.copy(color = Slate400)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Real YouTube IFrame Player API with offline preview fallback
                    YouTubeQuizPlayer(
                        videoId = activeLesson.youtubeVideoId,
                        lessonTitle = activeLesson.title,
                        checkpoints = activeLesson.checkpoints,
                        triggeredCheckpointIds = triggeredCheckpointIds,
                        isQuizOverlayOpen = currentQuiz != null,
                        resumeSignal = resumeSignal,
                        usePreviewFallback = usePreviewFallback,
                        onToggleFallback = { usePreviewFallback = it },
                        onCheckpointTriggered = { cp ->
                            triggeredCheckpointIds = triggeredCheckpointIds + cp.id
                            isFullQuizMode = false
                            selectedOptionIndex = null
                            activeQuizCheckpoint = cp
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Test Interactive Quiz Now button right under player!
                    Button(
                        onClick = {
                            if (activeLesson.checkpoints.isNotEmpty()) {
                                isFullQuizMode = true
                                fullQuizIndex = 0
                                answeredCorrectCount = 0
                                answeredTotalCount = 0
                                selectedOptionIndex = null
                                activeQuizCheckpoint = activeLesson.checkpoints.first()
                            }
                        },
                        enabled = activeLesson.checkpoints.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Emerald500,
                            contentColor = Slate950,
                            disabledContainerColor = Slate700,
                            disabledContentColor = Slate400
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("test_quiz_now_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Quiz,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (activeLesson.checkpoints.isNotEmpty()) {
                                "Test Interactive Quiz Now (${activeLesson.checkpoints.size} Q)"
                            } else {
                                "No Quiz Checkpoints Attached"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Mark Complete toggle
                    OutlinedButton(
                        onClick = { onToggleComplete(activeLesson.id) },
                        border = BorderStroke(
                            1.dp,
                            if (isCompleted) Emerald500 else Slate700
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("mark_lesson_complete_button")
                    ) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = if (isCompleted) Emerald400 else Slate300,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isCompleted) "Completed — Tap to Undo" else "Mark Lesson Completed",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (isCompleted) Emerald400 else Slate50
                            )
                        )
                    }

                    if (activeLesson.keyTakeaways.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "KEY TAKEAWAYS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Sky400,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        activeLesson.keyTakeaways.forEach { point ->
                            Row(
                                modifier = Modifier.padding(vertical = 3.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 7.dp)
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Emerald400)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = point,
                                    style = MaterialTheme.typography.bodySmall.copy(color = Slate300)
                                )
                            }
                        }
                    }

                    if (activeLesson.checkpoints.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "QUIZ CHECKPOINT TIMESTAMPS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Amber500,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            activeLesson.checkpoints.forEachIndexed { idx, cp ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Slate900,
                                    border = BorderStroke(1.dp, Amber500.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            isFullQuizMode = false
                                            selectedOptionIndex = null
                                            activeQuizCheckpoint = cp
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Quiz,
                                            contentDescription = null,
                                            tint = Amber500,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Q${idx + 1} @ ${formatSeconds(cp.timestampSeconds)}",
                                            style = MonoValueStyle.copy(color = Slate50)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // All Lessons Playlist
            Text(
                text = "All NSE Lessons (${uiState.lessons.size})",
                style = MaterialTheme.typography.titleLarge.copy(color = Slate50),
                modifier = Modifier.padding(top = 4.dp)
            )

            uiState.lessons.forEachIndexed { index, lesson ->
                LessonPlaylistCard(
                    index = index + 1,
                    lesson = lesson,
                    isSelected = lesson.id == activeLesson?.id,
                    isCompleted = lesson.id in uiState.completedLessonIds,
                    score = uiState.quizScores[lesson.id],
                    onClick = { onSelectLesson(lesson.id) }
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            DisclaimerFooter()
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    // Pop-up Quiz Overlay Dialog
    if (currentQuiz != null && activeLesson != null) {
        val totalQuestions = if (isFullQuizMode) activeLesson.checkpoints.size else 1
        val questionNumber = if (isFullQuizMode) fullQuizIndex + 1 else 1
        val isLastQuestion = !isFullQuizMode || fullQuizIndex >= activeLesson.checkpoints.lastIndex

        PopUpQuizDialog(
            checkpoint = currentQuiz,
            questionNumber = questionNumber,
            totalQuestions = totalQuestions,
            selectedOption = selectedOptionIndex,
            runningScore = answeredCorrectCount,
            isLastQuestion = isLastQuestion,
            onSelectOption = { choice ->
                if (selectedOptionIndex == null) {
                    selectedOptionIndex = choice
                    answeredTotalCount += 1
                    if (choice == currentQuiz.correctIndex) {
                        answeredCorrectCount += 1
                    }
                }
            },
            onContinue = {
                if (!isLastQuestion) {
                    fullQuizIndex += 1
                    selectedOptionIndex = null
                } else {
                    if (isFullQuizMode) {
                        onRecordQuizScore(
                            activeLesson.id,
                            answeredCorrectCount,
                            activeLesson.checkpoints.size
                        )
                    } else if (selectedOptionIndex == currentQuiz.correctIndex) {
                        val existing = uiState.quizScores[activeLesson.id]
                        val best = maxOf(existing?.first ?: 0, answeredCorrectCount)
                        onRecordQuizScore(activeLesson.id, best, activeLesson.checkpoints.size)
                    }
                    activeQuizCheckpoint = null
                    isFullQuizMode = false
                    selectedOptionIndex = null
                    resumeSignal += 1
                }
            },
            onDismiss = {
                activeQuizCheckpoint = null
                isFullQuizMode = false
                selectedOptionIndex = null
                resumeSignal += 1
            }
        )
    }

    editingActiveLesson?.let { target ->
        LessonEditorDialog(
            initialLesson = target,
            onSave = onSaveLesson,
            onDismiss = { editingActiveLesson = null }
        )
    }
}

@Composable
private fun LessonPlaylistCard(
    index: Int,
    lesson: VideoLesson,
    isSelected: Boolean,
    isCompleted: Boolean,
    score: Pair<Int, Int>?,
    onClick: () -> Unit
) {
    FinancialCard(
        onClick = onClick,
        borderColor = when {
            isSelected -> Emerald500
            isCompleted -> Emerald500.copy(alpha = 0.4f)
            else -> Slate700
        },
        containerColor = if (isSelected) Slate850 else Slate800,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lesson_item_${lesson.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        when {
                            isCompleted -> Emerald500.copy(alpha = 0.18f)
                            isSelected -> Sky400.copy(alpha = 0.18f)
                            else -> Slate900
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when {
                        isCompleted -> Icons.Filled.CheckCircle
                        isSelected -> Icons.Filled.PlayArrow
                        else -> Icons.Outlined.PlayCircle
                    },
                    contentDescription = if (isCompleted) "Completed" else "Play lesson",
                    tint = when {
                        isCompleted -> Emerald400
                        isSelected -> Sky400
                        else -> Slate400
                    },
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Lesson $index • ${lesson.durationLabel} • ${lesson.checkpoints.size} quiz Q",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (isCompleted) Emerald400 else Sky400
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.titleSmall.copy(color = Slate50),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (score != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Saved quiz score: ${score.first}/${score.second}",
                        style = MaterialTheme.typography.labelSmall.copy(color = Slate400)
                    )
                }
            }
            if (isCompleted) {
                Spacer(modifier = Modifier.width(8.dp))
                AccentPill(
                    text = "Done",
                    accentColor = Emerald400,
                    containerColor = Emerald900
                )
            }
        }
    }
}

@Composable
private fun PopUpQuizDialog(
    checkpoint: QuizCheckpoint,
    questionNumber: Int,
    totalQuestions: Int,
    selectedOption: Int?,
    runningScore: Int,
    isLastQuestion: Boolean,
    onSelectOption: (Int) -> Unit,
    onContinue: () -> Unit,
    onDismiss: () -> Unit
) {
    val hasAnswered = selectedOption != null
    val isCorrect = selectedOption == checkpoint.correctIndex

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .widthIn(max = 520.dp),
            shape = RoundedCornerShape(22.dp),
            color = Slate850,
            border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AccentPill(
                        text = "Quiz Checkpoint $questionNumber/$totalQuestions",
                        accentColor = Amber500,
                        containerColor = Amber500.copy(alpha = 0.14f)
                    )
                    Text(
                        text = "Score: $runningScore",
                        style = MonoValueStyle.copy(color = Emerald400, fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = checkpoint.question,
                    style = MaterialTheme.typography.titleLarge.copy(color = Slate50)
                )

                Spacer(modifier = Modifier.height(14.dp))

                checkpoint.options.forEachIndexed { idx, option ->
                    val isSelected = selectedOption == idx
                    val isAnswerCorrect = idx == checkpoint.correctIndex
                    val borderColor: Color
                    val containerColor: Color
                    val textColor: Color

                    when {
                        !hasAnswered -> {
                            borderColor = Slate700
                            containerColor = Slate800
                            textColor = Slate50
                        }
                        isAnswerCorrect -> {
                            borderColor = Emerald500
                            containerColor = Emerald900.copy(alpha = 0.7f)
                            textColor = Emerald400
                        }
                        isSelected -> {
                            borderColor = Rose500
                            containerColor = Rose900.copy(alpha = 0.7f)
                            textColor = Rose500
                        }
                        else -> {
                            borderColor = Slate700.copy(alpha = 0.5f)
                            containerColor = Slate800.copy(alpha = 0.5f)
                            textColor = Slate400
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = containerColor,
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !hasAnswered) { onSelectOption(idx) }
                            .testTag("quiz_option_$idx")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${('A' + idx)}.",
                                style = MonoValueStyle.copy(
                                    color = textColor,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = textColor,
                                    fontWeight = if (hasAnswered && (isAnswerCorrect || isSelected)) {
                                        FontWeight.SemiBold
                                    } else {
                                        FontWeight.Normal
                                    }
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            if (hasAnswered && isAnswerCorrect) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Correct answer",
                                    tint = Emerald400,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else if (hasAnswered && isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Cancel,
                                    contentDescription = "Incorrect answer",
                                    tint = Rose500,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                if (hasAnswered) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isCorrect) Emerald900.copy(alpha = 0.6f) else Rose900.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, if (isCorrect) Emerald500 else Rose500),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (isCorrect) "Spot on!" else "Not quite — here is why:",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = if (isCorrect) Emerald400 else Rose500,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = checkpoint.explanation,
                                style = MaterialTheme.typography.bodySmall.copy(color = Slate50)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, Slate700),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("quiz_close_button")
                    ) {
                        Text(
                            text = "Close",
                            style = MaterialTheme.typography.labelLarge.copy(color = Slate300)
                        )
                    }
                    Button(
                        onClick = onContinue,
                        enabled = hasAnswered,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Emerald500,
                            contentColor = Slate950,
                            disabledContainerColor = Slate700,
                            disabledContentColor = Slate400
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("quiz_continue_button")
                    ) {
                        Text(
                            text = if (isLastQuestion) "Save & Resume Video" else "Next Question",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
