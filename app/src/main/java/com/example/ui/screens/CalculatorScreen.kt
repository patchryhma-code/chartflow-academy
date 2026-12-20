package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CalculatorInputs
import com.example.data.CalculatorResult
import com.example.ui.components.AccentPill
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.FinancialCard
import com.example.ui.components.formatKes
import com.example.ui.components.formatNumber
import com.example.ui.theme.Amber500
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald900
import com.example.ui.theme.MonoMetricStyle
import com.example.ui.theme.MonoValueStyle
import com.example.ui.theme.Rose500
import com.example.ui.theme.Rose900
import com.example.ui.theme.Sky400
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.viewmodel.AcademyUiState

import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.data.CalculatorPreset

@Composable
fun CalculatorScreen(
    uiState: AcademyUiState,
    onUpdateInputs: ((CalculatorInputs) -> CalculatorInputs) -> Unit,
    onApplyPreset: (CalculatorPreset) -> Unit,
    onSavePreset: (String) -> Boolean,
    onDeletePreset: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val inputs = uiState.calculatorInputs
    val res = uiState.calculatorResult
    val isProfit = res.netProfitLoss >= 0.0
    val accent = if (isProfit) Emerald400 else Rose500
    val feePercentVal = inputs.feePercentPerSide.toDoubleOrNull() ?: 2.10
    var showSavePresetDialog by remember { mutableStateOf(false) }
    var presetNameInput by remember { mutableStateOf("") }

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
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Calculate,
                        contentDescription = null,
                        tint = Emerald400,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "NSE Profit, Loss & Fee Calculator",
                        style = MaterialTheme.typography.headlineSmall.copy(color = Slate50)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Calculate exact KES returns including ~${formatNumber(feePercentVal * 2)}% round-trip levies. Your fee % and custom presets auto-save locally.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Slate400)
                )
            }

            // Editable Quick Example Presets
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                uiState.calculatorPresets.forEach { preset ->
                    PresetChip(
                        label = preset.label,
                        onClick = { onApplyPreset(preset) },
                        onDelete = { onDeletePreset(preset.id) }
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Emerald500.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            presetNameInput = ""
                            showSavePresetDialog = true
                        }
                        .testTag("calc_save_preset_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = "Save preset",
                            tint = Emerald400,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Save Preset",
                            style = MaterialTheme.typography.labelLarge.copy(color = Emerald400),
                            maxLines = 1
                        )
                    }
                }
            }

            if (showSavePresetDialog) {
                AlertDialog(
                    onDismissRequest = { showSavePresetDialog = false },
                    containerColor = Slate800,
                    title = { Text("Save Current Trade as Preset", color = Slate50) },
                    text = {
                        OutlinedTextField(
                            value = presetNameInput,
                            onValueChange = { presetNameInput = it },
                            label = { Text("Preset Name") },
                            placeholder = { Text("e.g. Safaricom 2000", color = Slate400) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Slate900,
                                unfocusedContainerColor = Slate900,
                                focusedBorderColor = Emerald500,
                                unfocusedBorderColor = Slate700,
                                focusedTextColor = Slate50,
                                unfocusedTextColor = Slate50
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                if (onSavePreset(presetNameInput)) {
                                    showSavePresetDialog = false
                                }
                            }
                        ) {
                            Text("Save", color = Emerald400, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showSavePresetDialog = false }) {
                            Text("Cancel", color = Slate300)
                        }
                    }
                )
            }

            // Net Profit/Loss Hero Result Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("calc_net_pnl_card"),
                shape = RoundedCornerShape(20.dp),
                color = if (isProfit) Emerald900.copy(alpha = 0.55f) else Rose900.copy(alpha = 0.55f),
                border = BorderStroke(1.5.dp, if (isProfit) Emerald500 else Rose500)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isProfit) "NET PROFIT (AFTER FEES)" else "NET LOSS (AFTER FEES)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = accent,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Icon(
                            imageVector = if (isProfit) Icons.Filled.TrendingUp else Icons.Filled.TrendingDown,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${if (isProfit) "+" else ""}${formatKes(res.netProfitLoss)}",
                        style = MonoMetricStyle.copy(
                            color = Slate50,
                            fontSize = MaterialTheme.typography.displaySmall.fontSize
                        ),
                        modifier = Modifier.testTag("calc_net_pnl_value")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AccentPill(
                            text = "ROI: ${if (res.roiPercent >= 0) "+" else ""}${formatNumber(res.roiPercent)}%",
                            accentColor = accent,
                            containerColor = Slate900.copy(alpha = 0.7f)
                        )
                        AccentPill(
                            text = "Break-Even: ${formatKes(res.breakEvenSellPrice)}",
                            accentColor = Sky400,
                            containerColor = Slate900.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            // Inputs Card
            FinancialCard(borderColor = Slate700) {
                Text(
                    text = "Trade Inputs (KES)",
                    style = MaterialTheme.typography.titleMedium.copy(color = Slate50)
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CalcTextField(
                        label = "Buy Price (KES)",
                        value = inputs.buyPrice,
                        onValueChange = { v -> onUpdateInputs { it.copy(buyPrice = sanitizeDecimal(v)) } },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_input_buy_price")
                    )
                    CalcTextField(
                        label = "Sell Price (KES)",
                        value = inputs.sellPrice,
                        onValueChange = { v -> onUpdateInputs { it.copy(sellPrice = sanitizeDecimal(v)) } },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_input_sell_price")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CalcTextField(
                        label = "Number of Shares",
                        value = inputs.shares,
                        onValueChange = { v -> onUpdateInputs { it.copy(shares = sanitizeDecimal(v)) } },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_input_shares")
                    )
                    CalcTextField(
                        label = "Dividends (KES)",
                        value = inputs.dividends,
                        onValueChange = { v -> onUpdateInputs { it.copy(dividends = sanitizeDecimal(v)) } },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_input_dividends")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                CalcTextField(
                    label = "Fee % Per Side (default 2.10% / ~4.20% round-trip)",
                    value = inputs.feePercentPerSide,
                    onValueChange = { v -> onUpdateInputs { it.copy(feePercentPerSide = sanitizeDecimal(v)) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calc_input_fee_percent")
                )
            }

            // Detailed Output Breakdown Grid
            FinancialCard(borderColor = Slate700) {
                Text(
                    text = "Live Output Breakdown",
                    style = MaterialTheme.typography.titleMedium.copy(color = Slate50)
                )
                Spacer(modifier = Modifier.height(12.dp))

                MetricRow("Total Cost (Shares + Buy Fee)", formatKes(res.totalCost), Slate50)
                Spacer(modifier = Modifier.height(8.dp))
                MetricRow("Gross Proceeds (Shares × Sell)", formatKes(res.grossProceeds), Sky400)
                Spacer(modifier = Modifier.height(8.dp))
                MetricRow("Total Fees (Buy + Sell Levies)", "- ${formatKes(res.totalFees)}", Amber500)
                Spacer(modifier = Modifier.height(8.dp))
                MetricRow("Dividends Received", "+ ${formatKes(res.dividends)}", Emerald400)
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = Slate700)
                Spacer(modifier = Modifier.height(10.dp))
                MetricRow("Break-Even Sell Price / Share", formatKes(res.breakEvenSellPrice), Sky400, bold = true)
                Spacer(modifier = Modifier.height(8.dp))
                MetricRow(
                    "ROI %",
                    "${if (res.roiPercent >= 0) "+" else ""}${formatNumber(res.roiPercent)}%",
                    accent,
                    bold = true
                )

                // Visual comparison bar chart
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Cost vs. Total Return Comparison",
                    style = MaterialTheme.typography.labelSmall.copy(color = Slate400)
                )
                Spacer(modifier = Modifier.height(8.dp))
                ProfitComparisonChart(result = res)
            }

            // Step-by-step math formula card
            FinancialCard(
                borderColor = Sky400.copy(alpha = 0.35f),
                containerColor = Slate900
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Functions,
                        contentDescription = null,
                        tint = Sky400,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Step-by-Step Formula (Do It by Hand)",
                        style = MaterialTheme.typography.titleSmall.copy(color = Sky400)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                FormulaStep(
                    step = "1. Buy Total Cost",
                    formula = "(${formatNumber(res.buyPrice)} × ${formatNumber(res.shares, 0)}) + ${formatNumber(res.feeRatePerSide * 100)}% fee",
                    result = formatKes(res.totalCost)
                )
                FormulaStep(
                    step = "2. Net Sell Proceeds",
                    formula = "(${formatNumber(res.sellPrice)} × ${formatNumber(res.shares, 0)}) − ${formatNumber(res.feeRatePerSide * 100)}% fee",
                    result = formatKes(res.netProceedsAfterSellFees)
                )
                FormulaStep(
                    step = "3. Total Fees Paid",
                    formula = "Buy Fee (${formatKes(res.buyFees)}) + Sell Fee (${formatKes(res.sellFees)})",
                    result = formatKes(res.totalFees)
                )
                FormulaStep(
                    step = "4. Net Profit / Loss",
                    formula = "Net Sell + Dividends (${formatKes(res.dividends)}) − Total Cost",
                    result = formatKes(res.netProfitLoss)
                )
                FormulaStep(
                    step = "5. ROI %",
                    formula = "(Net Profit ÷ Total Cost) × 100",
                    result = "${formatNumber(res.roiPercent)}%"
                )
                FormulaStep(
                    step = "6. Break-Even Price",
                    formula = "(Total Cost − Dividends) ÷ [Shares × (1 − ${formatNumber(res.feeRatePerSide, 4)})]",
                    result = formatKes(res.breakEvenSellPrice)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            DisclaimerFooter()
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

private fun sanitizeDecimal(input: String): String {
    val cleaned = input.filter { it.isDigit() || it == '.' }
    val firstDot = cleaned.indexOf('.')
    return if (firstDot == -1) cleaned else cleaned.substring(0, firstDot + 1) + cleaned.substring(firstDot + 1).replace(".", "")
}

@Composable
private fun PresetChip(
    label: String,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Slate800,
        border = BorderStroke(1.dp, Slate700),
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(color = Sky400),
                maxLines = 1
            )
            IconButton(
                onClick = onDelete
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Remove preset $label",
                    tint = Slate400,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun CalcTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        },
        textStyle = MonoValueStyle.copy(color = Slate50, fontWeight = FontWeight.SemiBold),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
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
        modifier = modifier
    )
}

@Composable
private fun MetricRow(
    label: String,
    value: String,
    valueColor: Color,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                color = if (bold) Slate50 else Slate300,
                fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal
            ),
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MonoValueStyle.copy(
                color = valueColor,
                fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium
            )
        )
    }
}

@Composable
private fun ProfitComparisonChart(result: CalculatorResult) {
    val totalReturn = result.netProceedsAfterSellFees + result.dividends
    val maxVal = maxOf(result.totalCost, totalReturn, result.totalFees, 1.0)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            val barHeight = 20.dp.toPx()
            val radius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            val costRatio = (result.totalCost / maxVal).toFloat().coerceIn(0.02f, 1f)
            val returnRatio = (totalReturn / maxVal).toFloat().coerceIn(0.02f, 1f)

            // Track 1: Total Cost
            drawRoundRect(
                color = Slate700.copy(alpha = 0.45f),
                topLeft = Offset(0f, 4.dp.toPx()),
                size = Size(size.width, barHeight),
                cornerRadius = radius
            )
            drawRoundRect(
                color = Sky400,
                topLeft = Offset(0f, 4.dp.toPx()),
                size = Size(size.width * costRatio, barHeight),
                cornerRadius = radius
            )

            // Track 2: Net Proceeds + Dividends
            val row2Y = 36.dp.toPx()
            drawRoundRect(
                color = Slate700.copy(alpha = 0.45f),
                topLeft = Offset(0f, row2Y),
                size = Size(size.width, barHeight),
                cornerRadius = radius
            )
            drawRoundRect(
                color = if (result.netProfitLoss >= 0) Emerald500 else Rose500,
                topLeft = Offset(0f, row2Y),
                size = Size(size.width * returnRatio, barHeight),
                cornerRadius = radius
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LegendDot("Total Cost", Sky400)
            LegendDot("Net Return + Divs", if (result.netProfitLoss >= 0) Emerald500 else Rose500)
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = Slate400)
        )
    }
}

@Composable
private fun FormulaStep(
    step: String,
    formula: String,
    result: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = step,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = Slate50,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Text(
                text = result,
                style = MonoValueStyle.copy(color = Emerald400, fontWeight = FontWeight.Bold)
            )
        }
        Text(
            text = formula,
            style = MonoValueStyle.copy(color = Slate400)
        )
    }
}
