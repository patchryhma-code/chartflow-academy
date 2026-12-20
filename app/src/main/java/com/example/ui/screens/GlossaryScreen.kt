package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.SearchOff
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DefaultAcademyData
import com.example.data.GlossaryTerm
import com.example.ui.components.AccentPill
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.FinancialCard
import com.example.ui.components.GlossaryTermEditorDialog
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Rose500
import com.example.ui.theme.Sky400
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.viewmodel.AcademyUiState

@Composable
fun GlossaryScreen(
    uiState: AcademyUiState,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onSaveTerm: (GlossaryTerm, Boolean) -> Boolean,
    onDeleteTerm: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditor by remember { mutableStateOf(false) }
    var editingTerm by remember { mutableStateOf<GlossaryTerm?>(null) }
    var pendingDelete by remember { mutableStateOf<GlossaryTerm?>(null) }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                            contentDescription = null,
                            tint = Sky400,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "NSE Glossary",
                            style = MaterialTheme.typography.headlineSmall.copy(color = Slate50)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${uiState.glossaryTerms.size} editable beginner terms",
                        style = MaterialTheme.typography.bodySmall.copy(color = Slate400)
                    )
                }
                OutlinedButton(
                    onClick = {
                        editingTerm = null
                        showEditor = true
                    },
                    border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("glossary_add_term_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = Emerald400, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Term", color = Emerald400, style = MaterialTheme.typography.labelLarge)
                }
            }

            OutlinedTextField(
                value = uiState.glossaryQuery,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        text = "Search CDS, T+3, Limit Order, Dividend...",
                        color = Slate400
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search glossary",
                        tint = Emerald400
                    )
                },
                trailingIcon = {
                    if (uiState.glossaryQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier.testTag("glossary_clear_search")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear search",
                                tint = Slate400
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Slate800,
                    unfocusedContainerColor = Slate800,
                    focusedBorderColor = Emerald500,
                    unfocusedBorderColor = Slate700,
                    focusedTextColor = Slate50,
                    unfocusedTextColor = Slate50,
                    cursorColor = Emerald500
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("glossary_search_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DefaultAcademyData.glossaryCategories.forEach { category ->
                    val selected = uiState.glossaryCategory == category
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) Emerald500.copy(alpha = 0.18f) else Slate800,
                        border = BorderStroke(1.dp, if (selected) Emerald500 else Slate700),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { onCategoryChange(category) }
                            .testTag("glossary_filter_${category.lowercase().replace(" ", "_")}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = category,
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

            Text(
                text = "Showing ${uiState.filteredGlossary.size} of ${uiState.glossaryTerms.size} terms",
                style = MaterialTheme.typography.labelMedium.copy(color = Slate400)
            )

            if (uiState.filteredGlossary.isEmpty()) {
                FinancialCard(borderColor = Slate700) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SearchOff,
                            contentDescription = null,
                            tint = Slate400,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No matching terms found",
                            style = MaterialTheme.typography.titleMedium.copy(color = Slate50)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Try another keyword or tap \"Add Term\" to create one.",
                            style = MaterialTheme.typography.bodySmall.copy(color = Slate400)
                        )
                    }
                }
            } else {
                uiState.filteredGlossary.forEach { term ->
                    GlossaryCard(
                        term = term,
                        onEdit = {
                            editingTerm = term
                            showEditor = true
                        },
                        onDelete = { pendingDelete = term }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            DisclaimerFooter()
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showEditor) {
        GlossaryTermEditorDialog(
            initialTerm = editingTerm,
            onSave = onSaveTerm,
            onDismiss = {
                showEditor = false
                editingTerm = null
            }
        )
    }

    pendingDelete?.let { target ->
        ConfirmActionDialog(
            title = "Remove Glossary Term?",
            message = "Remove \"${target.term}\"? You can restore defaults anytime in Manage Studio.",
            confirmText = "Remove",
            onConfirm = {
                onDeleteTerm(target.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
private fun GlossaryCard(
    term: GlossaryTerm,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val categoryColor = when (term.category) {
        "Returns" -> Emerald400
        "Fees & Tax" -> Sky400
        "Trading" -> Emerald400
        else -> Sky400
    }
    FinancialCard(
        borderColor = Slate700,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("glossary_term_${term.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = term.term,
                        style = MaterialTheme.typography.titleLarge.copy(color = Slate50)
                    )
                    AccentPill(
                        text = term.category,
                        accentColor = categoryColor,
                        containerColor = categoryColor.copy(alpha = 0.14f)
                    )
                }
            }
            IconButton(
                onClick = onEdit,
                modifier = Modifier.testTag("glossary_edit_${term.id}")
            ) {
                Icon(Icons.Filled.Edit, contentDescription = "Edit ${term.term}", tint = Sky400, modifier = Modifier.size(20.dp))
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("glossary_delete_${term.id}")
            ) {
                Icon(Icons.Filled.Delete, contentDescription = "Remove ${term.term}", tint = Rose500, modifier = Modifier.size(20.dp))
            }
        }
        if (term.shortDefinition.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = term.shortDefinition,
                style = MaterialTheme.typography.bodyMedium.copy(color = Slate300)
            )
        }
        if (term.nseExample.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = Slate900,
                border = BorderStroke(1.dp, Slate700.copy(alpha = 0.8f))
            ) {
                Text(
                    text = "Example: ${term.nseExample}",
                    style = MaterialTheme.typography.bodySmall.copy(color = Slate400),
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}
