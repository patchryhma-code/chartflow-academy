package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.AppSection
import com.example.data.BasicConcept
import com.example.data.CalculatorInputs
import com.example.data.CalculatorPreset
import com.example.data.CalculatorResult
import com.example.data.DefaultAcademyData
import com.example.data.GlossaryTerm
import com.example.data.LocalAcademyStorage
import com.example.data.VideoLesson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID
import kotlin.math.max

data class AcademyUiState(
    val currentSection: AppSection = AppSection.HOME,
    val backStack: List<AppSection> = emptyList(),
    val lessons: List<VideoLesson> = DefaultAcademyData.defaultLessons,
    val basics: List<BasicConcept> = DefaultAcademyData.basicConcepts,
    val glossaryTerms: List<GlossaryTerm> = DefaultAcademyData.glossaryTerms,
    val calculatorPresets: List<CalculatorPreset> = DefaultAcademyData.defaultCalculatorPresets,
    val selectedLessonId: String = DefaultAcademyData.defaultLessons.first().id,
    val completedLessonIds: Set<String> = emptySet(),
    val quizScores: Map<String, Pair<Int, Int>> = emptyMap(),
    val calculatorInputs: CalculatorInputs = CalculatorInputs(),
    val calculatorResult: CalculatorResult = computeCalculator(CalculatorInputs()),
    val glossaryQuery: String = "",
    val glossaryCategory: String = "All",
    val filteredGlossary: List<GlossaryTerm> = DefaultAcademyData.glossaryTerms,
    val statusMessage: String? = null,
    val isStatusError: Boolean = false
) {
    val selectedLesson: VideoLesson?
        get() = lessons.firstOrNull { it.id == selectedLessonId } ?: lessons.firstOrNull()

    val completedCount: Int
        get() = lessons.count { it.id in completedLessonIds }

    val totalLessonsCount: Int
        get() = lessons.size

    val completionFraction: Float
        get() = if (lessons.isEmpty()) 0f else (completedCount.toFloat() / lessons.size.toFloat()).coerceIn(0f, 1f)
}

fun computeCalculator(inputs: CalculatorInputs): CalculatorResult {
    val buyPrice = inputs.buyPrice.replace(",", "").toDoubleOrNull() ?: 0.0
    val sellPrice = inputs.sellPrice.replace(",", "").toDoubleOrNull() ?: 0.0
    val shares = inputs.shares.replace(",", "").toDoubleOrNull() ?: 0.0
    val dividends = inputs.dividends.replace(",", "").toDoubleOrNull() ?: 0.0
    val feePercent = inputs.feePercentPerSide.replace(",", "").toDoubleOrNull() ?: 2.10
    val feeRate = (feePercent / 100.0).coerceIn(0.0, 0.49)

    val grossBuy = max(0.0, buyPrice) * max(0.0, shares)
    val buyFees = grossBuy * feeRate
    val totalCost = grossBuy + buyFees

    val grossProceeds = max(0.0, sellPrice) * max(0.0, shares)
    val sellFees = grossProceeds * feeRate
    val totalFees = buyFees + sellFees
    val netProceedsAfterSell = grossProceeds - sellFees

    val netProfit = netProceedsAfterSell + max(0.0, dividends) - totalCost
    val roi = if (totalCost > 0.0) (netProfit / totalCost) * 100.0 else 0.0

    val denominator = max(0.0, shares) * (1.0 - feeRate)
    val breakEven = if (denominator > 0.0) {
        max(0.0, (totalCost - max(0.0, dividends)) / denominator)
    } else {
        0.0
    }

    return CalculatorResult(
        buyPrice = max(0.0, buyPrice),
        sellPrice = max(0.0, sellPrice),
        shares = max(0.0, shares),
        dividends = max(0.0, dividends),
        feeRatePerSide = feeRate,
        grossBuyAmount = grossBuy,
        buyFees = buyFees,
        totalCost = totalCost,
        grossProceeds = grossProceeds,
        sellFees = sellFees,
        totalFees = totalFees,
        netProceedsAfterSellFees = netProceedsAfterSell,
        netProfitLoss = netProfit,
        roiPercent = roi,
        breakEvenSellPrice = breakEven,
        isValid = shares > 0.0 && buyPrice > 0.0
    )
}

class AcademyViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = LocalAcademyStorage(application)

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<AcademyUiState> = _uiState.asStateFlow()

    private fun loadInitialState(): AcademyUiState {
        val lessons = storage.loadLessons()
        val basics = storage.loadBasics()
        val glossary = storage.loadGlossary()
        val presets = storage.loadCalculatorPresets()
        val defaultFee = storage.loadDefaultFeePercent()
        val completed = storage.loadCompletedLessonIds()
        val scores = storage.loadQuizScores()
        val calcInputs = CalculatorInputs(feePercentPerSide = defaultFee)
        return AcademyUiState(
            lessons = lessons,
            basics = basics,
            glossaryTerms = glossary,
            calculatorPresets = presets,
            selectedLessonId = lessons.firstOrNull()?.id.orEmpty(),
            completedLessonIds = completed,
            quizScores = scores,
            calculatorInputs = calcInputs,
            calculatorResult = computeCalculator(calcInputs),
            filteredGlossary = glossary
        )
    }

    fun navigateTo(section: AppSection) {
        _uiState.update { state ->
            if (state.currentSection == section) {
                state
            } else {
                val updatedStack = if (section == AppSection.HOME) {
                    emptyList()
                } else {
                    (state.backStack + state.currentSection).takeLast(10)
                }
                state.copy(
                    currentSection = section,
                    backStack = updatedStack
                )
            }
        }
    }

    fun navigateBack(): Boolean {
        val state = _uiState.value
        if (state.currentSection == AppSection.HOME) return false
        val previous = state.backStack.lastOrNull() ?: AppSection.HOME
        val newStack = if (state.backStack.isNotEmpty()) state.backStack.dropLast(1) else emptyList()
        _uiState.update { it.copy(currentSection = previous, backStack = newStack) }
        return true
    }

    fun selectLesson(lessonId: String) {
        _uiState.update { it.copy(selectedLessonId = lessonId) }
    }

    fun toggleLessonComplete(lessonId: String) {
        _uiState.update { state ->
            val next = state.completedLessonIds.toMutableSet()
            val added = if (next.contains(lessonId)) {
                next.remove(lessonId)
                false
            } else {
                next.add(lessonId)
                true
            }
            storage.saveCompletedLessonIds(next)
            state.copy(
                completedLessonIds = next,
                statusMessage = if (added) "Lesson marked complete and saved locally." else "Lesson completion cleared.",
                isStatusError = false
            )
        }
    }

    fun recordQuizScore(lessonId: String, correctCount: Int, totalCount: Int) {
        _uiState.update { state ->
            val updatedScores = state.quizScores.toMutableMap()
            val previous = updatedScores[lessonId]
            if (previous == null || correctCount >= previous.first) {
                updatedScores[lessonId] = correctCount to totalCount
            }
            storage.saveQuizScores(updatedScores)

            val updatedCompleted = state.completedLessonIds.toMutableSet()
            val autoCompleted = totalCount > 0 && correctCount >= (totalCount + 1) / 2
            if (autoCompleted) {
                updatedCompleted.add(lessonId)
                storage.saveCompletedLessonIds(updatedCompleted)
            }

            state.copy(
                quizScores = updatedScores,
                completedLessonIds = updatedCompleted,
                statusMessage = if (autoCompleted) {
                    "Quiz passed ($correctCount/$totalCount)! Lesson marked complete."
                } else {
                    "Quiz score saved: $correctCount/$totalCount"
                },
                isStatusError = false
            )
        }
    }

    // --- Lessons CRUD ---
    fun saveLesson(lesson: VideoLesson, isNew: Boolean): Boolean {
        val cleanTitle = lesson.title.trim()
        val cleanVideoId = extractYouTubeId(lesson.youtubeVideoId)
        if (cleanTitle.isEmpty()) {
            showMessage("Please enter a lesson title.", isError = true)
            return false
        }
        if (cleanVideoId.isEmpty()) {
            showMessage("Please enter a valid YouTube Video ID or URL.", isError = true)
            return false
        }
        val normalized = lesson.copy(
            id = if (isNew) "custom-${UUID.randomUUID().toString().take(8)}" else lesson.id,
            title = cleanTitle,
            description = lesson.description.trim().ifEmpty { "Custom NSE Kenya video lesson." },
            youtubeVideoId = cleanVideoId,
            durationLabel = lesson.durationLabel.trim().ifEmpty { "05:00" },
            category = lesson.category.trim().ifEmpty { "Custom" },
            keyTakeaways = lesson.keyTakeaways.map { it.trim() }.filter { it.isNotEmpty() },
            checkpoints = lesson.checkpoints.sortedBy { it.timestampSeconds },
            isDefault = if (isNew) false else lesson.isDefault
        )
        _uiState.update { state ->
            val updated = if (isNew) {
                state.lessons + normalized
            } else {
                state.lessons.map { if (it.id == normalized.id) normalized else it }
            }
            storage.saveLessons(updated)
            state.copy(
                lessons = updated,
                selectedLessonId = normalized.id,
                statusMessage = if (isNew) "Added \"${normalized.title}\"." else "Updated \"${normalized.title}\".",
                isStatusError = false
            )
        }
        return true
    }

    fun deleteLesson(lessonId: String) {
        _uiState.update { state ->
            val target = state.lessons.firstOrNull { it.id == lessonId } ?: return@update state
            val updated = state.lessons.filterNot { it.id == lessonId }
            storage.saveLessons(updated)
            val updatedCompleted = state.completedLessonIds - lessonId
            storage.saveCompletedLessonIds(updatedCompleted)
            val nextSelected = if (state.selectedLessonId == lessonId) {
                updated.firstOrNull()?.id.orEmpty()
            } else {
                state.selectedLessonId
            }
            state.copy(
                lessons = updated,
                completedLessonIds = updatedCompleted,
                selectedLessonId = nextSelected,
                statusMessage = "Removed \"${target.title}\".",
                isStatusError = false
            )
        }
    }

    fun resetLessonsToDefault() {
        val defaults = storage.resetToDefaultLessons()
        _uiState.update { state ->
            state.copy(
                lessons = defaults,
                selectedLessonId = defaults.firstOrNull()?.id.orEmpty(),
                statusMessage = "Restored the 4 default NSE lessons.",
                isStatusError = false
            )
        }
    }

    // --- Basics CRUD ---
    fun saveBasicConcept(concept: BasicConcept, isNew: Boolean): Boolean {
        val cleanTitle = concept.title.trim()
        if (cleanTitle.isEmpty()) {
            showMessage("Please enter a title for the basics card.", isError = true)
            return false
        }
        val normalized = concept.copy(
            id = if (isNew) "basic-${UUID.randomUUID().toString().take(8)}" else concept.id,
            title = cleanTitle,
            tag = concept.tag.trim().ifEmpty { "Core Concept" },
            plainEnglish = concept.plainEnglish.trim(),
            nseExample = concept.nseExample.trim(),
            keyTakeaway = concept.keyTakeaway.trim(),
            isDefault = if (isNew) false else concept.isDefault
        )
        _uiState.update { state ->
            val updated = if (isNew) {
                state.basics + normalized
            } else {
                state.basics.map { if (it.id == normalized.id) normalized else it }
            }
            storage.saveBasics(updated)
            state.copy(
                basics = updated,
                statusMessage = if (isNew) "Added \"${normalized.title}\" to Basics." else "Updated \"${normalized.title}\".",
                isStatusError = false
            )
        }
        return true
    }

    fun deleteBasicConcept(id: String) {
        _uiState.update { state ->
            val target = state.basics.firstOrNull { it.id == id } ?: return@update state
            val updated = state.basics.filterNot { it.id == id }
            storage.saveBasics(updated)
            state.copy(
                basics = updated,
                statusMessage = "Removed \"${target.title}\" from Basics.",
                isStatusError = false
            )
        }
    }

    fun resetBasicsToDefault() {
        val defaults = storage.resetToDefaultBasics()
        _uiState.update { state ->
            state.copy(
                basics = defaults,
                statusMessage = "Restored the 4 default Basics cards.",
                isStatusError = false
            )
        }
    }

    // --- Glossary CRUD ---
    fun saveGlossaryTerm(term: GlossaryTerm, isNew: Boolean): Boolean {
        val cleanTerm = term.term.trim()
        if (cleanTerm.isEmpty()) {
            showMessage("Please enter a glossary term name.", isError = true)
            return false
        }
        val normalized = term.copy(
            id = if (isNew) "gloss-${UUID.randomUUID().toString().take(8)}" else term.id,
            term = cleanTerm,
            category = term.category.trim().ifEmpty { "Market" },
            shortDefinition = term.shortDefinition.trim(),
            nseExample = term.nseExample.trim(),
            isDefault = if (isNew) false else term.isDefault
        )
        _uiState.update { state ->
            val updated = if (isNew) {
                state.glossaryTerms + normalized
            } else {
                state.glossaryTerms.map { if (it.id == normalized.id) normalized else it }
            }
            storage.saveGlossary(updated)
            state.copy(
                glossaryTerms = updated,
                filteredGlossary = filterGlossary(updated, state.glossaryQuery, state.glossaryCategory),
                statusMessage = if (isNew) "Added \"${normalized.term}\" to Glossary." else "Updated \"${normalized.term}\".",
                isStatusError = false
            )
        }
        return true
    }

    fun deleteGlossaryTerm(id: String) {
        _uiState.update { state ->
            val target = state.glossaryTerms.firstOrNull { it.id == id } ?: return@update state
            val updated = state.glossaryTerms.filterNot { it.id == id }
            storage.saveGlossary(updated)
            state.copy(
                glossaryTerms = updated,
                filteredGlossary = filterGlossary(updated, state.glossaryQuery, state.glossaryCategory),
                statusMessage = "Removed \"${target.term}\" from Glossary.",
                isStatusError = false
            )
        }
    }

    fun resetGlossaryToDefault() {
        val defaults = storage.resetToDefaultGlossary()
        _uiState.update { state ->
            state.copy(
                glossaryTerms = defaults,
                filteredGlossary = filterGlossary(defaults, state.glossaryQuery, state.glossaryCategory),
                statusMessage = "Restored the 12 default NSE glossary terms.",
                isStatusError = false
            )
        }
    }

    fun updateGlossaryQuery(query: String) {
        _uiState.update { state ->
            state.copy(
                glossaryQuery = query,
                filteredGlossary = filterGlossary(state.glossaryTerms, query, state.glossaryCategory)
            )
        }
    }

    fun updateGlossaryCategory(category: String) {
        _uiState.update { state ->
            state.copy(
                glossaryCategory = category,
                filteredGlossary = filterGlossary(state.glossaryTerms, state.glossaryQuery, category)
            )
        }
    }

    private fun filterGlossary(
        source: List<GlossaryTerm>,
        query: String,
        category: String
    ): List<GlossaryTerm> {
        val q = query.trim().lowercase()
        return source.filter { item ->
            val matchesCat = category == "All" || item.category.equals(category, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                item.term.lowercase().contains(q) ||
                item.shortDefinition.lowercase().contains(q) ||
                item.category.lowercase().contains(q) ||
                item.nseExample.lowercase().contains(q)
            matchesCat && matchesQuery
        }
    }

    // --- Calculator & Presets ---
    fun updateCalculatorInputs(transform: (CalculatorInputs) -> CalculatorInputs) {
        _uiState.update { state ->
            val updated = transform(state.calculatorInputs)
            if (updated.feePercentPerSide != state.calculatorInputs.feePercentPerSide &&
                updated.feePercentPerSide.toDoubleOrNull() != null
            ) {
                storage.saveDefaultFeePercent(updated.feePercentPerSide)
            }
            state.copy(
                calculatorInputs = updated,
                calculatorResult = computeCalculator(updated)
            )
        }
    }

    fun applyCalculatorPreset(preset: CalculatorPreset) {
        updateCalculatorInputs { current ->
            current.copy(
                buyPrice = preset.buyPrice,
                sellPrice = preset.sellPrice,
                shares = preset.shares,
                dividends = preset.dividends
            )
        }
    }

    fun saveCurrentAsPreset(label: String): Boolean {
        val cleanLabel = label.trim()
        if (cleanLabel.isEmpty()) {
            showMessage("Enter a preset name (e.g. \"Safaricom 500\").", isError = true)
            return false
        }
        _uiState.update { state ->
            val inputs = state.calculatorInputs
            val newPreset = CalculatorPreset(
                id = "preset-${UUID.randomUUID().toString().take(8)}",
                label = cleanLabel,
                buyPrice = inputs.buyPrice,
                sellPrice = inputs.sellPrice,
                shares = inputs.shares,
                dividends = inputs.dividends
            )
            val updated = state.calculatorPresets + newPreset
            storage.saveCalculatorPresets(updated)
            state.copy(
                calculatorPresets = updated,
                statusMessage = "Saved preset \"$cleanLabel\".",
                isStatusError = false
            )
        }
        return true
    }

    fun deleteCalculatorPreset(presetId: String) {
        _uiState.update { state ->
            val target = state.calculatorPresets.firstOrNull { it.id == presetId } ?: return@update state
            val updated = state.calculatorPresets.filterNot { it.id == presetId }
            storage.saveCalculatorPresets(updated)
            state.copy(
                calculatorPresets = updated,
                statusMessage = "Removed preset \"${target.label}\".",
                isStatusError = false
            )
        }
    }

    fun resetAllToDefaults() {
        val lessons = storage.resetToDefaultLessons()
        val basics = storage.resetToDefaultBasics()
        val glossary = storage.resetToDefaultGlossary()
        val presets = DefaultAcademyData.defaultCalculatorPresets
        storage.saveCalculatorPresets(presets)
        storage.saveDefaultFeePercent("2.10")
        val calcInputs = CalculatorInputs(feePercentPerSide = "2.10")
        _uiState.update { state ->
            state.copy(
                lessons = lessons,
                basics = basics,
                glossaryTerms = glossary,
                calculatorPresets = presets,
                calculatorInputs = calcInputs,
                calculatorResult = computeCalculator(calcInputs),
                selectedLessonId = lessons.firstOrNull()?.id.orEmpty(),
                filteredGlossary = filterGlossary(glossary, state.glossaryQuery, state.glossaryCategory),
                statusMessage = "All academy content reset to default values.",
                isStatusError = false
            )
        }
    }

    fun getExportJson(): String {
        val s = _uiState.value
        return storage.exportFullBackupJson(
            lessons = s.lessons,
            basics = s.basics,
            glossary = s.glossaryTerms,
            defaultFeePercent = s.calculatorInputs.feePercentPerSide,
            presets = s.calculatorPresets
        )
    }

    fun importFromJson(rawJson: String): Boolean {
        val result = storage.importBackupJson(rawJson)
        return result.fold(
            onSuccess = { bundle ->
                _uiState.update { state ->
                    val nextLessons = bundle.lessons ?: state.lessons
                    val nextBasics = bundle.basics ?: state.basics
                    val nextGlossary = bundle.glossary ?: state.glossaryTerms
                    val nextPresets = bundle.presets ?: state.calculatorPresets
                    val nextFee = bundle.defaultFeePercent ?: state.calculatorInputs.feePercentPerSide
                    val nextCalc = state.calculatorInputs.copy(feePercentPerSide = nextFee)

                    val parts = buildList {
                        bundle.lessons?.let { add("${it.size} lessons") }
                        bundle.basics?.let { add("${it.size} basics") }
                        bundle.glossary?.let { add("${it.size} glossary terms") }
                        bundle.presets?.let { add("${it.size} presets") }
                    }.joinToString(", ")

                    state.copy(
                        lessons = nextLessons,
                        basics = nextBasics,
                        glossaryTerms = nextGlossary,
                        calculatorPresets = nextPresets,
                        calculatorInputs = nextCalc,
                        calculatorResult = computeCalculator(nextCalc),
                        selectedLessonId = nextLessons.firstOrNull()?.id.orEmpty(),
                        filteredGlossary = filterGlossary(nextGlossary, state.glossaryQuery, state.glossaryCategory),
                        statusMessage = "Imported $parts successfully.",
                        isStatusError = false
                    )
                }
                true
            },
            onFailure = { error ->
                showMessage(error.message ?: "Could not import JSON.", isError = true)
                false
            }
        )
    }

    fun notifyMessage(msg: String) {
        showMessage(msg, isError = false)
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null, isStatusError = false) }
    }

    private fun showMessage(msg: String, isError: Boolean) {
        _uiState.update { it.copy(statusMessage = msg, isStatusError = isError) }
    }

    companion object {
        fun extractYouTubeId(raw: String): String {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return ""
            val pattern = Regex("(?:v=|youtu\\.be/|embed/|shorts/)([A-Za-z0-9_-]{6,15})")
            val match = pattern.find(trimmed)
            if (match != null) return match.groupValues[1]
            return trimmed.replace(Regex("[^A-Za-z0-9_-]"), "")
        }
    }
}
