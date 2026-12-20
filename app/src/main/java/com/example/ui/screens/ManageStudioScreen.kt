package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BasicConcept
import com.example.data.GlossaryTerm
import com.example.data.VideoLesson
import com.example.ui.components.AccentPill
import com.example.ui.components.BasicConceptEditorDialog
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.FinancialCard
import com.example.ui.components.GlossaryTermEditorDialog
import com.example.ui.components.LessonEditorDialog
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
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950
import com.example.viewmodel.AcademyUiState

private enum class StudioTab(val label: String) {
    LESSONS("Lessons"),
    BASICS("Basics"),
    GLOSSARY("Glossary"),
    BACKUP("Backup")
}

@Composable
fun ManageStudioScreen(
    uiState: AcademyUiState,
    onSaveLesson: (VideoLesson, Boolean) -> Boolean,
    onDeleteLesson: (String) -> Unit,
    onResetLessons: () -> Unit,
    onSaveBasic: (BasicConcept, Boolean) -> Boolean,
    onDeleteBasic: (String) -> Unit,
    onResetBasics: () -> Unit,
    onSaveGlossary: (GlossaryTerm, Boolean) -> Boolean,
    onDeleteGlossary: (String) -> Unit,
    onResetGlossary: () -> Unit,
    onResetAll: () -> Unit,
    onGetExportJson: () -> String,
    onImportJson: (String) -> Boolean,
    onCopiedNotice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var activeTab by remember { mutableStateOf(StudioTab.LESSONS) }

    // Editor dialog state
    var showLessonEditor by remember { mutableStateOf(false) }
    var editingLesson by remember { mutableStateOf<VideoLesson?>(null) }

    var showBasicEditor by remember { mutableStateOf(false) }
    var editingBasic by remember { mutableStateOf<BasicConcept?>(null) }

    var showGlossaryEditor by remember { mutableStateOf(false) }
    var editingGlossary by remember { mutableStateOf<GlossaryTerm?>(null) }

    // Confirmation dialog state
    var pendingDeleteLesson by remember { mutableStateOf<VideoLesson?>(null) }
    var pendingDeleteBasic by remember { mutableStateOf<BasicConcept?>(null) }
    var pendingDeleteGlossary by remember { mutableStateOf<GlossaryTerm?>(null) }
    var confirmResetScope by remember { mutableStateOf<String?>(null) }

    // Backup buffer
    var jsonBuffer by remember { mutableStateOf("") }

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
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = null,
                        tint = Emerald400,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Manage / Lesson Studio",
                        style = MaterialTheme.typography.headlineSmall.copy(color = Slate50)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Add, edit, adjust, remove, or reset any lesson, quiz checkpoint, basics card, or glossary term. All changes save locally.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Slate400)
                )
            }

            // Segmented Studio Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StudioTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    val countSuffix = when (tab) {
                        StudioTab.LESSONS -> " (${uiState.lessons.size})"
                        StudioTab.BASICS -> " (${uiState.basics.size})"
                        StudioTab.GLOSSARY -> " (${uiState.glossaryTerms.size})"
                        StudioTab.BACKUP -> ""
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) Emerald500.copy(alpha = 0.2f) else Slate800,
                        border = BorderStroke(1.dp, if (selected) Emerald500 else Slate700),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { activeTab = tab }
                            .testTag("studio_tab_${tab.name.lowercase()}")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${tab.label}$countSuffix",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = if (selected) Emerald400 else Slate300,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            when (activeTab) {
                StudioTab.LESSONS -> {
                    StudioActionHeader(
                        addLabel = "Add New Lesson",
                        onAddClick = {
                            editingLesson = null
                            showLessonEditor = true
                        },
                        onResetClick = { confirmResetScope = "lessons" },
                        addTestTag = "studio_add_lesson_button",
                        resetTestTag = "studio_reset_defaults_button"
                    )
                    if (uiState.lessons.isEmpty()) {
                        EmptyStudioCard("No lessons saved yet. Tap \"Add New Lesson\" or Reset.")
                    } else {
                        uiState.lessons.forEach { lesson ->
                            EditableListItemCard(
                                badge = if (lesson.isDefault) "Default" else "Custom",
                                isDefault = lesson.isDefault,
                                meta = "${lesson.youtubeVideoId} • ${lesson.checkpoints.size} quiz Q",
                                title = lesson.title,
                                subtitle = lesson.description,
                                onEdit = {
                                    editingLesson = lesson
                                    showLessonEditor = true
                                },
                                onDelete = { pendingDeleteLesson = lesson },
                                editTag = "studio_edit_lesson_${lesson.id}",
                                deleteTag = "studio_delete_${lesson.id}"
                            )
                        }
                    }
                }

                StudioTab.BASICS -> {
                    StudioActionHeader(
                        addLabel = "Add Basics Card",
                        onAddClick = {
                            editingBasic = null
                            showBasicEditor = true
                        },
                        onResetClick = { confirmResetScope = "basics" },
                        addTestTag = "studio_add_basic_button",
                        resetTestTag = "studio_reset_basics_button"
                    )
                    if (uiState.basics.isEmpty()) {
                        EmptyStudioCard("No Basics cards yet. Tap \"Add Basics Card\" or Reset.")
                    } else {
                        uiState.basics.forEach { concept ->
                            EditableListItemCard(
                                badge = if (concept.isDefault) "Default" else "Custom",
                                isDefault = concept.isDefault,
                                meta = concept.tag,
                                title = concept.title,
                                subtitle = concept.plainEnglish,
                                onEdit = {
                                    editingBasic = concept
                                    showBasicEditor = true
                                },
                                onDelete = { pendingDeleteBasic = concept },
                                editTag = "studio_edit_basic_${concept.id}",
                                deleteTag = "studio_delete_basic_${concept.id}"
                            )
                        }
                    }
                }

                StudioTab.GLOSSARY -> {
                    StudioActionHeader(
                        addLabel = "Add Glossary Term",
                        onAddClick = {
                            editingGlossary = null
                            showGlossaryEditor = true
                        },
                        onResetClick = { confirmResetScope = "glossary" },
                        addTestTag = "studio_add_glossary_button",
                        resetTestTag = "studio_reset_glossary_button"
                    )
                    if (uiState.glossaryTerms.isEmpty()) {
                        EmptyStudioCard("No Glossary terms yet. Tap \"Add Glossary Term\" or Reset.")
                    } else {
                        uiState.glossaryTerms.forEach { term ->
                            EditableListItemCard(
                                badge = if (term.isDefault) "Default" else "Custom",
                                isDefault = term.isDefault,
                                meta = term.category,
                                title = term.term,
                                subtitle = term.shortDefinition,
                                onEdit = {
                                    editingGlossary = term
                                    showGlossaryEditor = true
                                },
                                onDelete = { pendingDeleteGlossary = term },
                                editTag = "studio_edit_glossary_${term.id}",
                                deleteTag = "studio_delete_glossary_${term.id}"
                            )
                        }
                    }
                }

                StudioTab.BACKUP -> {
                    FinancialCard(borderColor = Sky400.copy(alpha = 0.45f)) {
                        Text(
                            text = "Full Academy JSON Backup",
                            style = MaterialTheme.typography.titleMedium.copy(color = Slate50)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Export or import all lessons, basics cards, glossary terms, calculator presets, and default fee % in one JSON file (also compatible with legacy lesson-only JSON arrays).",
                            style = MaterialTheme.typography.bodySmall.copy(color = Slate400)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { jsonBuffer = onGetExportJson() },
                                border = BorderStroke(1.dp, Sky400.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("studio_export_json_button")
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, tint = Sky400, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Export", style = MaterialTheme.typography.labelLarge.copy(color = Sky400))
                            }
                            OutlinedButton(
                                onClick = {
                                    val content = jsonBuffer.ifBlank { onGetExportJson() }
                                    jsonBuffer = content
                                    clipboard.setText(AnnotatedString(content))
                                    onCopiedNotice()
                                },
                                border = BorderStroke(1.dp, Slate700),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("studio_copy_json_button")
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = Slate300, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Copy", style = MaterialTheme.typography.labelLarge.copy(color = Slate300))
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = jsonBuffer,
                            onValueChange = { jsonBuffer = it },
                            label = { Text("Academy Backup JSON", style = MaterialTheme.typography.labelSmall) },
                            placeholder = { Text("Tap Export or paste JSON backup here...", color = Slate400) },
                            textStyle = MonoValueStyle.copy(color = Slate50),
                            minLines = 6,
                            maxLines = 12,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Slate900,
                                unfocusedContainerColor = Slate900,
                                focusedBorderColor = Sky400,
                                unfocusedBorderColor = Slate700,
                                cursorColor = Sky400
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("studio_json_textarea")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { onImportJson(jsonBuffer) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Sky400,
                                contentColor = Slate950
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("studio_import_json_button")
                        ) {
                            Icon(Icons.Filled.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Import JSON Backup", fontWeight = FontWeight.Bold)
                        }
                    }

                    FinancialCard(borderColor = Amber500.copy(alpha = 0.45f)) {
                        Text(
                            text = "Reset Entire Academy",
                            style = MaterialTheme.typography.titleMedium.copy(color = Slate50)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Restore all default lessons, basics cards, glossary terms, presets, and the 2.10% fee default.",
                            style = MaterialTheme.typography.bodySmall.copy(color = Slate400)
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { confirmResetScope = "all" },
                            border = BorderStroke(1.dp, Amber500.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("studio_reset_all_button")
                        ) {
                            Icon(Icons.Filled.Restore, contentDescription = null, tint = Amber500, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Reset All to Defaults", color = Amber500, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            DisclaimerFooter()
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    // Editor Modals
    if (showLessonEditor) {
        LessonEditorDialog(
            initialLesson = editingLesson,
            onSave = onSaveLesson,
            onDismiss = {
                showLessonEditor = false
                editingLesson = null
            }
        )
    }
    if (showBasicEditor) {
        BasicConceptEditorDialog(
            initialConcept = editingBasic,
            onSave = onSaveBasic,
            onDismiss = {
                showBasicEditor = false
                editingBasic = null
            }
        )
    }
    if (showGlossaryEditor) {
        GlossaryTermEditorDialog(
            initialTerm = editingGlossary,
            onSave = onSaveGlossary,
            onDismiss = {
                showGlossaryEditor = false
                editingGlossary = null
            }
        )
    }

    // Delete Confirmation Dialogs
    pendingDeleteLesson?.let { target ->
        ConfirmActionDialog(
            title = "Remove Lesson?",
            message = "Remove \"${target.title}\" from your library? You can restore defaults anytime.",
            confirmText = "Remove",
            onConfirm = {
                onDeleteLesson(target.id)
                pendingDeleteLesson = null
            },
            onDismiss = { pendingDeleteLesson = null }
        )
    }
    pendingDeleteBasic?.let { target ->
        ConfirmActionDialog(
            title = "Remove Basics Card?",
            message = "Remove \"${target.title}\" from Beginner Basics? You can restore defaults anytime.",
            confirmText = "Remove",
            onConfirm = {
                onDeleteBasic(target.id)
                pendingDeleteBasic = null
            },
            onDismiss = { pendingDeleteBasic = null }
        )
    }
    pendingDeleteGlossary?.let { target ->
        ConfirmActionDialog(
            title = "Remove Glossary Term?",
            message = "Remove \"${target.term}\" from the NSE Glossary? You can restore defaults anytime.",
            confirmText = "Remove",
            onConfirm = {
                onDeleteGlossary(target.id)
                pendingDeleteGlossary = null
            },
            onDismiss = { pendingDeleteGlossary = null }
        )
    }

    confirmResetScope?.let { scope ->
        val (title, message) = when (scope) {
            "lessons" -> "Reset Lessons?" to "Replace current lessons with the 4 default NSE Kenya lessons?"
            "basics" -> "Reset Basics Cards?" to "Replace current Basics cards with the 4 default beginner cards?"
            "glossary" -> "Reset Glossary?" to "Replace current terms with the 12 default NSE glossary terms?"
            else -> "Reset Everything?" to "Restore all default lessons, basics, glossary terms, presets, and 2.10% fee default?"
        }
        ConfirmActionDialog(
            title = title,
            message = message,
            confirmText = "Reset",
            isDestructive = false,
            onConfirm = {
                when (scope) {
                    "lessons" -> onResetLessons()
                    "basics" -> onResetBasics()
                    "glossary" -> onResetGlossary()
                    else -> onResetAll()
                }
                confirmResetScope = null
            },
            onDismiss = { confirmResetScope = null }
        )
    }
}

@Composable
private fun StudioActionHeader(
    addLabel: String,
    onAddClick: () -> Unit,
    onResetClick: () -> Unit,
    addTestTag: String,
    resetTestTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = onAddClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = Emerald500,
                contentColor = Slate950
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag(addTestTag)
        ) {
            Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(addLabel, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), maxLines = 1)
        }
        OutlinedButton(
            onClick = onResetClick,
            border = BorderStroke(1.dp, Amber500.copy(alpha = 0.55f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .height(48.dp)
                .testTag(resetTestTag)
        ) {
            Icon(Icons.Filled.Restore, contentDescription = "Reset defaults", tint = Amber500, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Reset", color = Amber500, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun EditableListItemCard(
    badge: String,
    isDefault: Boolean,
    meta: String,
    title: String,
    subtitle: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    editTag: String,
    deleteTag: String
) {
    FinancialCard(borderColor = Slate700) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AccentPill(
                        text = badge,
                        accentColor = if (isDefault) Sky400 else Emerald400,
                        containerColor = if (isDefault) Sky400.copy(alpha = 0.14f) else Emerald500.copy(alpha = 0.14f)
                    )
                    Text(
                        text = meta,
                        style = MonoValueStyle.copy(color = Slate400),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(color = Slate50),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(color = Slate400),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = onEdit,
                modifier = Modifier.testTag(editTag)
            ) {
                Icon(Icons.Filled.Edit, contentDescription = "Edit $title", tint = Sky400)
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag(deleteTag)
            ) {
                Icon(Icons.Filled.Delete, contentDescription = "Remove $title", tint = Rose500)
            }
        }
    }
}

@Composable
private fun EmptyStudioCard(message: String) {
    FinancialCard(borderColor = Slate700) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(color = Slate400)
        )
    }
}
