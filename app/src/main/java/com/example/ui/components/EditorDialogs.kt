package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.BasicConcept
import com.example.data.BasicIconType
import com.example.data.DefaultAcademyData
import com.example.data.GlossaryTerm
import com.example.data.QuizCheckpoint
import com.example.data.VideoLesson
import com.example.ui.theme.Amber500
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.MonoValueStyle
import com.example.ui.theme.Rose500
import com.example.ui.theme.Sky400
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate850
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950
import java.util.UUID

@Composable
fun LessonEditorDialog(
    initialLesson: VideoLesson?,
    onSave: (VideoLesson, Boolean) -> Boolean,
    onDismiss: () -> Unit
) {
    val isNew = initialLesson == null
    var title by remember(initialLesson?.id) { mutableStateOf(initialLesson?.title.orEmpty()) }
    var description by remember(initialLesson?.id) { mutableStateOf(initialLesson?.description.orEmpty()) }
    var youtubeId by remember(initialLesson?.id) { mutableStateOf(initialLesson?.youtubeVideoId.orEmpty()) }
    var category by remember(initialLesson?.id) { mutableStateOf(initialLesson?.category ?: "NSE Strategy") }
    var duration by remember(initialLesson?.id) { mutableStateOf(initialLesson?.durationLabel ?: "05:00") }

    val takeaways = remember(initialLesson?.id) {
        mutableStateListOf<String>().apply {
            addAll(initialLesson?.keyTakeaways ?: emptyList())
        }
    }
    var newTakeaway by remember { mutableStateOf("") }

    val checkpoints = remember(initialLesson?.id) {
        mutableStateListOf<QuizCheckpoint>().apply {
            addAll(initialLesson?.checkpoints ?: emptyList())
        }
    }
    var editingCheckpoint by remember { mutableStateOf<QuizCheckpoint?>(null) }
    var showAddCheckpoint by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 580.dp)
                .heightIn(max = 760.dp),
            shape = RoundedCornerShape(22.dp),
            color = Slate850,
            border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isNew) "Add Video Lesson" else "Edit Video Lesson",
                        style = MaterialTheme.typography.titleLarge.copy(color = Slate50)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close editor", tint = Slate400)
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EditorTextField(
                        label = "Lesson Title *",
                        value = title,
                        onValueChange = { title = it },
                        modifier = Modifier.testTag("editor_lesson_title")
                    )
                    EditorTextField(
                        label = "Description",
                        value = description,
                        onValueChange = { description = it },
                        singleLine = false,
                        modifier = Modifier.testTag("editor_lesson_description")
                    )
                    EditorTextField(
                        label = "YouTube Video ID or URL *",
                        value = youtubeId,
                        onValueChange = { youtubeId = it },
                        placeholder = "e.g. p7HKvqRI_Bo or full YouTube link",
                        modifier = Modifier.testTag("editor_lesson_youtube")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        EditorTextField(
                            label = "Category",
                            value = category,
                            onValueChange = { category = it },
                            modifier = Modifier.weight(1f)
                        )
                        EditorTextField(
                            label = "Duration",
                            value = duration,
                            onValueChange = { duration = it },
                            placeholder = "05:00",
                            modifier = Modifier.weight(0.65f)
                        )
                    }

                    HorizontalDivider(color = Slate700, modifier = Modifier.padding(vertical = 4.dp))

                    // Dynamic Key Takeaways
                    Text(
                        text = "KEY TAKEAWAYS (${takeaways.size})",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Sky400,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    takeaways.forEachIndexed { idx, item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EditorTextField(
                                label = "Point ${idx + 1}",
                                value = item,
                                onValueChange = { takeaways[idx] = it },
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { takeaways.removeAt(idx) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Remove point", tint = Rose500)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EditorTextField(
                            label = "Add takeaway...",
                            value = newTakeaway,
                            onValueChange = { newTakeaway = it },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = {
                                if (newTakeaway.isNotBlank()) {
                                    takeaways.add(newTakeaway.trim())
                                    newTakeaway = ""
                                }
                            },
                            border = BorderStroke(1.dp, Sky400.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(52.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Add takeaway", tint = Sky400)
                        }
                    }

                    HorizontalDivider(color = Slate700, modifier = Modifier.padding(vertical = 4.dp))

                    // Dynamic Quiz Checkpoints
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "QUIZ CHECKPOINTS (${checkpoints.size})",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Amber500,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        TextButton(
                            onClick = { showAddCheckpoint = true },
                            modifier = Modifier.testTag("editor_add_checkpoint_button")
                        ) {
                            Icon(
                                Icons.Filled.Add,
                                contentDescription = null,
                                tint = Emerald400,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Add Question", color = Emerald400, style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    if (checkpoints.isEmpty()) {
                        Text(
                            text = "No quiz checkpoints yet. Tap \"Add Question\" to attach pop-up quizzes.",
                            style = MaterialTheme.typography.bodySmall.copy(color = Slate400)
                        )
                    } else {
                        checkpoints.forEachIndexed { idx, cp ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Slate800,
                                border = BorderStroke(1.dp, Slate700),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Q${idx + 1} @ ${formatSeconds(cp.timestampSeconds)}",
                                            style = MonoValueStyle.copy(color = Amber500)
                                        )
                                        Text(
                                            text = cp.question,
                                            style = MaterialTheme.typography.bodySmall.copy(color = Slate50),
                                            maxLines = 2
                                        )
                                    }
                                    IconButton(onClick = { editingCheckpoint = cp }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit checkpoint", tint = Sky400)
                                    }
                                    IconButton(onClick = { checkpoints.removeAt(idx) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete checkpoint", tint = Rose500)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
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
                    ) {
                        Text("Cancel", color = Slate300)
                    }
                    Button(
                        onClick = {
                            val updated = VideoLesson(
                                id = initialLesson?.id ?: "",
                                title = title,
                                description = description,
                                youtubeVideoId = youtubeId,
                                durationLabel = duration,
                                category = category,
                                keyTakeaways = takeaways.toList() + if (newTakeaway.isNotBlank()) listOf(newTakeaway.trim()) else emptyList(),
                                checkpoints = checkpoints.toList(),
                                isDefault = initialLesson?.isDefault ?: false
                            )
                            if (onSave(updated, isNew)) onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Emerald500,
                            contentColor = Slate950
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("editor_lesson_save")
                    ) {
                        Text(
                            text = if (isNew) "Add Lesson" else "Update Lesson",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showAddCheckpoint || editingCheckpoint != null) {
        CheckpointEditorDialog(
            initial = editingCheckpoint,
            onSave = { saved ->
                if (editingCheckpoint != null) {
                    val idx = checkpoints.indexOfFirst { it.id == editingCheckpoint!!.id }
                    if (idx >= 0) checkpoints[idx] = saved
                } else {
                    checkpoints.add(saved)
                }
                showAddCheckpoint = false
                editingCheckpoint = null
            },
            onDismiss = {
                showAddCheckpoint = false
                editingCheckpoint = null
            }
        )
    }
}

@Composable
private fun CheckpointEditorDialog(
    initial: QuizCheckpoint?,
    onSave: (QuizCheckpoint) -> Unit,
    onDismiss: () -> Unit
) {
    var question by remember(initial?.id) { mutableStateOf(initial?.question.orEmpty()) }
    var timestampText by remember(initial?.id) { mutableStateOf((initial?.timestampSeconds ?: 20).toString()) }
    var optA by remember(initial?.id) { mutableStateOf(initial?.options?.getOrNull(0).orEmpty()) }
    var optB by remember(initial?.id) { mutableStateOf(initial?.options?.getOrNull(1).orEmpty()) }
    var optC by remember(initial?.id) { mutableStateOf(initial?.options?.getOrNull(2).orEmpty()) }
    var optD by remember(initial?.id) { mutableStateOf(initial?.options?.getOrNull(3).orEmpty()) }
    var correctIndex by remember(initial?.id) { mutableIntStateOf(initial?.correctIndex ?: 0) }
    var explanation by remember(initial?.id) { mutableStateOf(initial?.explanation.orEmpty()) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 500.dp)
                .heightIn(max = 680.dp),
            shape = RoundedCornerShape(20.dp),
            color = Slate900,
            border = BorderStroke(1.dp, Amber500.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (initial == null) "Add Quiz Checkpoint" else "Edit Quiz Checkpoint",
                    style = MaterialTheme.typography.titleMedium.copy(color = Amber500)
                )
                EditorTextField(
                    label = "Question *",
                    value = question,
                    onValueChange = { question = it },
                    singleLine = false
                )
                EditorTextField(
                    label = "Pop-up Timestamp (seconds)",
                    value = timestampText,
                    onValueChange = { v -> timestampText = v.filter { it.isDigit() } },
                    keyboardType = KeyboardType.Number
                )
                val opts = listOf(optA, optB, optC, optD)
                val setters = listOf<(String) -> Unit>(
                    { optA = it }, { optB = it }, { optC = it }, { optD = it }
                )
                opts.forEachIndexed { idx, value ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = correctIndex == idx,
                            onClick = { correctIndex = idx },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = Emerald500,
                                unselectedColor = Slate400
                            )
                        )
                        EditorTextField(
                            label = "Option ${'A' + idx}",
                            value = value,
                            onValueChange = setters[idx],
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                EditorTextField(
                    label = "Feedback Explanation",
                    value = explanation,
                    onValueChange = { explanation = it },
                    singleLine = false
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, Slate700),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Cancel", color = Slate300)
                    }
                    Button(
                        onClick = {
                            val cleanOptions = listOf(optA, optB, optC, optD)
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }
                            if (question.isNotBlank() && cleanOptions.size >= 2) {
                                onSave(
                                    QuizCheckpoint(
                                        id = initial?.id ?: "cp-${UUID.randomUUID().toString().take(8)}",
                                        timestampSeconds = (timestampText.toIntOrNull() ?: 20).coerceIn(1, 7200),
                                        question = question.trim(),
                                        options = cleanOptions,
                                        correctIndex = correctIndex.coerceIn(0, cleanOptions.lastIndex),
                                        explanation = explanation.trim().ifEmpty { "Review the lesson key points for more detail." }
                                    )
                                )
                            }
                        },
                        enabled = question.isNotBlank() && listOf(optA, optB, optC, optD).count { it.isNotBlank() } >= 2,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Amber500,
                            contentColor = Slate950
                        ),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                    ) {
                        Text("Save Question", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun BasicConceptEditorDialog(
    initialConcept: BasicConcept?,
    onSave: (BasicConcept, Boolean) -> Boolean,
    onDismiss: () -> Unit
) {
    val isNew = initialConcept == null
    var title by remember(initialConcept?.id) { mutableStateOf(initialConcept?.title.orEmpty()) }
    var tag by remember(initialConcept?.id) { mutableStateOf(initialConcept?.tag ?: "Core Concept") }
    var plainEnglish by remember(initialConcept?.id) { mutableStateOf(initialConcept?.plainEnglish.orEmpty()) }
    var nseExample by remember(initialConcept?.id) { mutableStateOf(initialConcept?.nseExample.orEmpty()) }
    var keyTakeaway by remember(initialConcept?.id) { mutableStateOf(initialConcept?.keyTakeaway.orEmpty()) }
    var iconType by remember(initialConcept?.id) { mutableStateOf(initialConcept?.iconType ?: BasicIconType.TRADING) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 540.dp)
                .heightIn(max = 720.dp),
            shape = RoundedCornerShape(22.dp),
            color = Slate850,
            border = BorderStroke(1.dp, Sky400.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isNew) "Add Basics Card" else "Edit Basics Card",
                        style = MaterialTheme.typography.titleLarge.copy(color = Slate50)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = Slate400)
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EditorTextField(
                        label = "Card Title *",
                        value = title,
                        onValueChange = { title = it },
                        modifier = Modifier.testTag("editor_basic_title")
                    )
                    EditorTextField(
                        label = "Short Tag",
                        value = tag,
                        onValueChange = { tag = it }
                    )
                    Text(
                        text = "Icon Style",
                        style = MaterialTheme.typography.labelSmall.copy(color = Slate400)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val iconOptions = listOf(
                            BasicIconType.TRADING to Icons.Filled.TrendingUp,
                            BasicIconType.NSE_MARKET to Icons.Filled.AccountBalance,
                            BasicIconType.SHARES to Icons.Filled.PieChart,
                            BasicIconType.DIVIDENDS to Icons.Filled.Payments
                        )
                        iconOptions.forEach { (type, icon) ->
                            val selected = iconType == type
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) Emerald500.copy(alpha = 0.2f) else Slate800,
                                border = BorderStroke(1.dp, if (selected) Emerald500 else Slate700),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { iconType = type }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = type.name,
                                        tint = if (selected) Emerald400 else Slate400
                                    )
                                }
                            }
                        }
                    }
                    EditorTextField(
                        label = "Plain-English Explanation",
                        value = plainEnglish,
                        onValueChange = { plainEnglish = it },
                        singleLine = false
                    )
                    EditorTextField(
                        label = "Kenya / NSE Example",
                        value = nseExample,
                        onValueChange = { nseExample = it },
                        singleLine = false
                    )
                    EditorTextField(
                        label = "Key Takeaway Tip",
                        value = keyTakeaway,
                        onValueChange = { keyTakeaway = it },
                        singleLine = false
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, Slate700),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Cancel", color = Slate300)
                    }
                    Button(
                        onClick = {
                            val updated = BasicConcept(
                                id = initialConcept?.id ?: "",
                                title = title,
                                tag = tag,
                                plainEnglish = plainEnglish,
                                nseExample = nseExample,
                                keyTakeaway = keyTakeaway,
                                iconType = iconType,
                                isDefault = initialConcept?.isDefault ?: false
                            )
                            if (onSave(updated, isNew)) onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Sky400,
                            contentColor = Slate950
                        ),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("editor_basic_save")
                    ) {
                        Text(if (isNew) "Add Card" else "Update Card", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun GlossaryTermEditorDialog(
    initialTerm: GlossaryTerm?,
    onSave: (GlossaryTerm, Boolean) -> Boolean,
    onDismiss: () -> Unit
) {
    val isNew = initialTerm == null
    var term by remember(initialTerm?.id) { mutableStateOf(initialTerm?.term.orEmpty()) }
    var category by remember(initialTerm?.id) { mutableStateOf(initialTerm?.category ?: "Market") }
    var definition by remember(initialTerm?.id) { mutableStateOf(initialTerm?.shortDefinition.orEmpty()) }
    var example by remember(initialTerm?.id) { mutableStateOf(initialTerm?.nseExample.orEmpty()) }
    val selectableCategories = remember { DefaultAcademyData.glossaryCategories.filterNot { it == "All" } }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 540.dp),
            shape = RoundedCornerShape(22.dp),
            color = Slate850,
            border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isNew) "Add Glossary Term" else "Edit Glossary Term",
                        style = MaterialTheme.typography.titleLarge.copy(color = Slate50)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = Slate400)
                    }
                }
                EditorTextField(
                    label = "Term *",
                    value = term,
                    onValueChange = { term = it },
                    modifier = Modifier.testTag("editor_glossary_term")
                )
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelSmall.copy(color = Slate400)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    selectableCategories.forEach { cat ->
                        val selected = category == cat
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) Emerald500.copy(alpha = 0.2f) else Slate800,
                            border = BorderStroke(1.dp, if (selected) Emerald500 else Slate700),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable { category = cat }
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (selected) Emerald400 else Slate300,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            }
                        }
                    }
                }
                EditorTextField(
                    label = "Plain-English Definition",
                    value = definition,
                    onValueChange = { definition = it },
                    singleLine = false
                )
                EditorTextField(
                    label = "NSE Example",
                    value = example,
                    onValueChange = { example = it },
                    singleLine = false
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, Slate700),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Cancel", color = Slate300)
                    }
                    Button(
                        onClick = {
                            val updated = GlossaryTerm(
                                id = initialTerm?.id ?: "",
                                term = term,
                                category = category,
                                shortDefinition = definition,
                                nseExample = example,
                                isDefault = initialTerm?.isDefault ?: false
                            )
                            if (onSave(updated, isNew)) onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Emerald500,
                            contentColor = Slate950
                        ),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("editor_glossary_save")
                    ) {
                        Text(if (isNew) "Add Term" else "Update Term", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ConfirmActionDialog(
    title: String,
    message: String,
    confirmText: String,
    isDestructive: Boolean = true,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Slate850,
        title = { Text(title, color = Slate50) },
        text = { Text(message, color = Slate300) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    confirmText,
                    color = if (isDestructive) Rose500 else Amber500,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Slate300)
            }
        }
    )
}

@Composable
fun EditorTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        placeholder = placeholder?.let { p -> { Text(p, color = Slate400, style = MaterialTheme.typography.bodySmall) } },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 2,
        maxLines = if (singleLine) 1 else 4,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = Slate50),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Slate900,
            unfocusedContainerColor = Slate900,
            focusedBorderColor = Emerald500,
            unfocusedBorderColor = Slate700,
            focusedLabelColor = Emerald400,
            unfocusedLabelColor = Slate400,
            cursorColor = Emerald500
        ),
        modifier = modifier.fillMaxWidth()
    )
}
