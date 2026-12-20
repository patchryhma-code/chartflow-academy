package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BasicConcept
import com.example.data.BasicIconType
import com.example.ui.components.AccentPill
import com.example.ui.components.BasicConceptEditorDialog
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.FinancialCard
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Rose500
import com.example.ui.theme.Sky400
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950

@Composable
fun BasicsScreen(
    concepts: List<BasicConcept>,
    onSaveConcept: (BasicConcept, Boolean) -> Boolean,
    onDeleteConcept: (String) -> Unit,
    onStartLessons: () -> Unit,
    onOpenGlossary: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditor by remember { mutableStateOf(false) }
    var editingConcept by remember { mutableStateOf<BasicConcept?>(null) }
    var pendingDelete by remember { mutableStateOf<BasicConcept?>(null) }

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
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    AccentPill(
                        text = "Beginner Track • Zero Jargon",
                        accentColor = Sky400,
                        containerColor = Sky400.copy(alpha = 0.14f)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "NSE Basics in Plain English",
                        style = MaterialTheme.typography.headlineMedium.copy(color = Slate50)
                    )
                }
                OutlinedButton(
                    onClick = {
                        editingConcept = null
                        showEditor = true
                    },
                    border = BorderStroke(1.dp, Sky400.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("basics_add_card_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = Sky400, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Card", color = Sky400, style = MaterialTheme.typography.labelLarge)
                }
            }

            Text(
                text = "Tap the edit or delete icon on any card to adjust, customize, or remove items locally.",
                style = MaterialTheme.typography.bodySmall.copy(color = Slate400)
            )

            if (concepts.isEmpty()) {
                FinancialCard(borderColor = Slate700) {
                    Text(
                        text = "No Basics cards yet. Tap \"Add Card\" above or restore defaults in Manage Studio.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Slate400)
                    )
                }
            } else {
                concepts.forEachIndexed { index, concept ->
                    BasicConceptCard(
                        number = index + 1,
                        concept = concept,
                        onEdit = {
                            editingConcept = concept
                            showEditor = true
                        },
                        onDelete = { pendingDelete = concept }
                    )
                }
            }

            FinancialCard(
                onClick = onOpenGlossary,
                borderColor = Sky400.copy(alpha = 0.4f),
                containerColor = Sky400.copy(alpha = 0.08f),
                modifier = Modifier.testTag("basics_glossary_link")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Confused by a term like CDS or T+3?",
                            style = MaterialTheme.typography.titleSmall.copy(color = Sky400)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Open the searchable NSE Glossary & Cheat Sheet.",
                            style = MaterialTheme.typography.bodySmall.copy(color = Slate300)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open Glossary",
                        tint = Sky400
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onStartLessons,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Emerald500,
                    contentColor = Slate950
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("basics_start_lessons_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayCircle,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Start Interactive Video Lessons",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Slate950
                    )
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            DisclaimerFooter()
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showEditor) {
        BasicConceptEditorDialog(
            initialConcept = editingConcept,
            onSave = onSaveConcept,
            onDismiss = {
                showEditor = false
                editingConcept = null
            }
        )
    }

    pendingDelete?.let { target ->
        ConfirmActionDialog(
            title = "Remove Basics Card?",
            message = "Remove \"${target.title}\"? You can restore defaults anytime in Manage Studio.",
            confirmText = "Remove",
            onConfirm = {
                onDeleteConcept(target.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
private fun BasicConceptCard(
    number: Int,
    concept: BasicConcept,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val (icon: ImageVector, accent: Color) = when (concept.iconType) {
        BasicIconType.TRADING -> Icons.Filled.TrendingUp to Emerald400
        BasicIconType.NSE_MARKET -> Icons.Filled.AccountBalance to Sky400
        BasicIconType.SHARES -> Icons.Filled.PieChart to Emerald400
        BasicIconType.DIVIDENDS -> Icons.Filled.Payments to Sky400
    }

    FinancialCard(
        borderColor = Slate700,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("basic_card_${concept.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = concept.title,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${number.toString().padStart(2, '0')} • ${concept.tag.uppercase()}",
                    style = MaterialTheme.typography.labelSmall.copy(color = accent)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = concept.title,
                    style = MaterialTheme.typography.titleLarge.copy(color = Slate50)
                )
            }
            IconButton(
                onClick = onEdit,
                modifier = Modifier.testTag("basic_edit_${concept.id}")
            ) {
                Icon(Icons.Filled.Edit, contentDescription = "Edit ${concept.title}", tint = Sky400, modifier = Modifier.size(20.dp))
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("basic_delete_${concept.id}")
            ) {
                Icon(Icons.Filled.Delete, contentDescription = "Remove ${concept.title}", tint = Rose500, modifier = Modifier.size(20.dp))
            }
        }

        if (concept.plainEnglish.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = concept.plainEnglish,
                style = MaterialTheme.typography.bodyLarge.copy(color = Slate300)
            )
        }

        if (concept.nseExample.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Slate900,
                border = BorderStroke(1.dp, Slate700.copy(alpha = 0.8f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "KENYA EXAMPLE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = accent,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = concept.nseExample,
                        style = MaterialTheme.typography.bodySmall.copy(color = Slate300)
                    )
                }
            }
        }

        if (concept.keyTakeaway.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Filled.Lightbulb,
                    contentDescription = null,
                    tint = Emerald400,
                    modifier = Modifier
                        .padding(top = 1.dp)
                        .size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = concept.keyTakeaway,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Emerald400,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}
