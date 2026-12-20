package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Local-only persistence layer (SharedPreferences + JSON) mirroring browser localStorage.
 * Stores lessons, basics cards, glossary terms, calculator presets/default fee, completion checkmarks,
 * and quiz scores with zero backend or login required.
 */
class LocalAcademyStorage(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // --- Lessons ---
    fun loadLessons(): List<VideoLesson> {
        val raw = prefs.getString(KEY_LESSONS_JSON, null) ?: return DefaultAcademyData.defaultLessons
        return try {
            parseLessonsArray(JSONArray(raw)).ifEmpty { DefaultAcademyData.defaultLessons }
        } catch (_: Exception) {
            DefaultAcademyData.defaultLessons
        }
    }

    fun saveLessons(lessons: List<VideoLesson>) {
        prefs.edit().putString(KEY_LESSONS_JSON, serializeLessonsArray(lessons).toString()).apply()
    }

    fun resetToDefaultLessons(): List<VideoLesson> {
        val defaults = DefaultAcademyData.defaultLessons
        saveLessons(defaults)
        return defaults
    }

    // --- Basics ---
    fun loadBasics(): List<BasicConcept> {
        val raw = prefs.getString(KEY_BASICS_JSON, null)
            ?: return DefaultAcademyData.basicConcepts.map { it.copy(isDefault = true) }
        return try {
            val parsed = parseBasicsArray(JSONArray(raw))
            if (parsed.isEmpty()) DefaultAcademyData.basicConcepts.map { it.copy(isDefault = true) } else parsed
        } catch (_: Exception) {
            DefaultAcademyData.basicConcepts.map { it.copy(isDefault = true) }
        }
    }

    fun saveBasics(basics: List<BasicConcept>) {
        prefs.edit().putString(KEY_BASICS_JSON, serializeBasicsArray(basics).toString()).apply()
    }

    fun resetToDefaultBasics(): List<BasicConcept> {
        val defaults = DefaultAcademyData.basicConcepts.map { it.copy(isDefault = true) }
        saveBasics(defaults)
        return defaults
    }

    // --- Glossary ---
    fun loadGlossary(): List<GlossaryTerm> {
        val raw = prefs.getString(KEY_GLOSSARY_JSON, null)
            ?: return DefaultAcademyData.glossaryTerms.map { it.copy(isDefault = true) }
        return try {
            val parsed = parseGlossaryArray(JSONArray(raw))
            if (parsed.isEmpty()) DefaultAcademyData.glossaryTerms.map { it.copy(isDefault = true) } else parsed
        } catch (_: Exception) {
            DefaultAcademyData.glossaryTerms.map { it.copy(isDefault = true) }
        }
    }

    fun saveGlossary(terms: List<GlossaryTerm>) {
        prefs.edit().putString(KEY_GLOSSARY_JSON, serializeGlossaryArray(terms).toString()).apply()
    }

    fun resetToDefaultGlossary(): List<GlossaryTerm> {
        val defaults = DefaultAcademyData.glossaryTerms.map { it.copy(isDefault = true) }
        saveGlossary(defaults)
        return defaults
    }

    // --- Calculator Fee & Presets ---
    fun loadDefaultFeePercent(): String {
        return prefs.getString(KEY_DEFAULT_FEE, "2.10") ?: "2.10"
    }

    fun saveDefaultFeePercent(feePercent: String) {
        prefs.edit().putString(KEY_DEFAULT_FEE, feePercent).apply()
    }

    fun loadCalculatorPresets(): List<CalculatorPreset> {
        val raw = prefs.getString(KEY_CALC_PRESETS_JSON, null)
            ?: return DefaultAcademyData.defaultCalculatorPresets
        return try {
            val parsed = parsePresetsArray(JSONArray(raw))
            parsed.ifEmpty { DefaultAcademyData.defaultCalculatorPresets }
        } catch (_: Exception) {
            DefaultAcademyData.defaultCalculatorPresets
        }
    }

    fun saveCalculatorPresets(presets: List<CalculatorPreset>) {
        prefs.edit().putString(KEY_CALC_PRESETS_JSON, serializePresetsArray(presets).toString()).apply()
    }

    // --- Progress ---
    fun loadCompletedLessonIds(): Set<String> {
        return prefs.getStringSet(KEY_COMPLETED_IDS, emptySet())?.toSet() ?: emptySet()
    }

    fun saveCompletedLessonIds(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_COMPLETED_IDS, ids).apply()
    }

    fun loadQuizScores(): Map<String, Pair<Int, Int>> {
        val raw = prefs.getString(KEY_QUIZ_SCORES_JSON, null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val map = mutableMapOf<String, Pair<Int, Int>>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val pairObj = obj.getJSONObject(key)
                map[key] = pairObj.getInt("score") to pairObj.getInt("total")
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun saveQuizScores(scores: Map<String, Pair<Int, Int>>) {
        val obj = JSONObject()
        scores.forEach { (lessonId, pair) ->
            obj.put(
                lessonId,
                JSONObject().apply {
                    put("score", pair.first)
                    put("total", pair.second)
                }
            )
        }
        prefs.edit().putString(KEY_QUIZ_SCORES_JSON, obj.toString()).apply()
    }

    // --- Unified Export / Import (supports full backup object OR legacy lessons JSON array) ---
    data class ImportedBundle(
        val lessons: List<VideoLesson>?,
        val basics: List<BasicConcept>?,
        val glossary: List<GlossaryTerm>?,
        val defaultFeePercent: String?,
        val presets: List<CalculatorPreset>?
    )

    fun exportFullBackupJson(
        lessons: List<VideoLesson>,
        basics: List<BasicConcept>,
        glossary: List<GlossaryTerm>,
        defaultFeePercent: String,
        presets: List<CalculatorPreset>
    ): String {
        val root = JSONObject().apply {
            put("version", 2)
            put("defaultFeePercent", defaultFeePercent)
            put("lessons", serializeLessonsArray(lessons))
            put("basics", serializeBasicsArray(basics))
            put("glossary", serializeGlossaryArray(glossary))
            put("presets", serializePresetsArray(presets))
        }
        return root.toString(2)
    }

    fun importBackupJson(jsonText: String): Result<ImportedBundle> {
        return try {
            val trimmed = jsonText.trim()
            if (trimmed.isEmpty()) {
                return Result.failure(IllegalArgumentException("JSON input is empty."))
            }
            if (trimmed.startsWith("[")) {
                // Backward-compatible legacy lessons-only array
                val parsedLessons = parseLessonsArray(JSONArray(trimmed))
                if (parsedLessons.isEmpty()) {
                    return Result.failure(IllegalArgumentException("No valid lessons found in JSON array."))
                }
                saveLessons(parsedLessons)
                return Result.success(
                    ImportedBundle(
                        lessons = parsedLessons,
                        basics = null,
                        glossary = null,
                        defaultFeePercent = null,
                        presets = null
                    )
                )
            }

            val root = JSONObject(trimmed)
            val parsedLessons = root.optJSONArray("lessons")?.let { parseLessonsArray(it) }?.takeIf { it.isNotEmpty() }
            val parsedBasics = root.optJSONArray("basics")?.let { parseBasicsArray(it) }?.takeIf { it.isNotEmpty() }
            val parsedGlossary = root.optJSONArray("glossary")?.let { parseGlossaryArray(it) }?.takeIf { it.isNotEmpty() }
            val parsedPresets = root.optJSONArray("presets")?.let { parsePresetsArray(it) }?.takeIf { it.isNotEmpty() }
            val parsedFee = root.optString("defaultFeePercent", "").trim().takeIf { it.toDoubleOrNull() != null }

            if (parsedLessons == null && parsedBasics == null && parsedGlossary == null && parsedPresets == null && parsedFee == null) {
                return Result.failure(IllegalArgumentException("No recognized academy sections found in JSON."))
            }

            parsedLessons?.let { saveLessons(it) }
            parsedBasics?.let { saveBasics(it) }
            parsedGlossary?.let { saveGlossary(it) }
            parsedPresets?.let { saveCalculatorPresets(it) }
            parsedFee?.let { saveDefaultFeePercent(it) }

            Result.success(
                ImportedBundle(
                    lessons = parsedLessons,
                    basics = parsedBasics,
                    glossary = parsedGlossary,
                    defaultFeePercent = parsedFee,
                    presets = parsedPresets
                )
            )
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Invalid JSON format: ${e.message ?: "check syntax"}"))
        }
    }

    // --- Serialization helpers ---
    private fun serializeLessonsArray(lessons: List<VideoLesson>): JSONArray {
        val array = JSONArray()
        lessons.forEach { lesson ->
            array.put(
                JSONObject().apply {
                    put("id", lesson.id)
                    put("title", lesson.title)
                    put("description", lesson.description)
                    put("youtubeVideoId", lesson.youtubeVideoId)
                    put("durationLabel", lesson.durationLabel)
                    put("category", lesson.category)
                    put("isDefault", lesson.isDefault)
                    put("keyTakeaways", JSONArray(lesson.keyTakeaways))
                    put("checkpoints", JSONArray().apply {
                        lesson.checkpoints.forEach { cp ->
                            put(
                                JSONObject().apply {
                                    put("id", cp.id)
                                    put("timestampSeconds", cp.timestampSeconds)
                                    put("question", cp.question)
                                    put("options", JSONArray(cp.options))
                                    put("correctIndex", cp.correctIndex)
                                    put("explanation", cp.explanation)
                                }
                            )
                        }
                    })
                }
            )
        }
        return array
    }

    private fun parseLessonsArray(array: JSONArray): List<VideoLesson> {
        val result = mutableListOf<VideoLesson>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val title = obj.optString("title", "").trim()
            val videoId = obj.optString("youtubeVideoId", "").trim()
            if (title.isEmpty()) continue

            val takeaways = mutableListOf<String>()
            val takeawaysArr = obj.optJSONArray("keyTakeaways")
            if (takeawaysArr != null) {
                for (t in 0 until takeawaysArr.length()) {
                    val item = takeawaysArr.optString(t, "").trim()
                    if (item.isNotEmpty()) takeaways.add(item)
                }
            }

            val checkpoints = mutableListOf<QuizCheckpoint>()
            val cpArr = obj.optJSONArray("checkpoints")
            if (cpArr != null) {
                for (c in 0 until cpArr.length()) {
                    val cpObj = cpArr.getJSONObject(c)
                    val q = cpObj.optString("question", "").trim()
                    if (q.isEmpty()) continue
                    val options = mutableListOf<String>()
                    val optArr = cpObj.optJSONArray("options")
                    if (optArr != null) {
                        for (o in 0 until optArr.length()) {
                            options.add(optArr.optString(o, ""))
                        }
                    }
                    if (options.size < 2) continue
                    val safeCorrect = cpObj.optInt("correctIndex", 0).coerceIn(0, options.lastIndex)
                    checkpoints.add(
                        QuizCheckpoint(
                            id = cpObj.optString("id", "cp-${System.currentTimeMillis()}-$c"),
                            timestampSeconds = cpObj.optInt("timestampSeconds", 20).coerceAtLeast(1),
                            question = q,
                            options = options,
                            correctIndex = safeCorrect,
                            explanation = cpObj.optString("explanation", "Review the lesson key points for more detail.")
                        )
                    )
                }
            }

            result.add(
                VideoLesson(
                    id = obj.optString("id", "lesson-${System.currentTimeMillis()}-$i"),
                    title = title,
                    description = obj.optString("description", ""),
                    youtubeVideoId = videoId.ifEmpty { "p7HKvqRI_Bo" },
                    durationLabel = obj.optString("durationLabel", "05:00"),
                    category = obj.optString("category", "Custom"),
                    keyTakeaways = takeaways,
                    checkpoints = checkpoints.sortedBy { it.timestampSeconds },
                    isDefault = obj.optBoolean("isDefault", false)
                )
            )
        }
        return result
    }

    private fun serializeBasicsArray(basics: List<BasicConcept>): JSONArray {
        val array = JSONArray()
        basics.forEach { item ->
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("tag", item.tag)
                    put("plainEnglish", item.plainEnglish)
                    put("nseExample", item.nseExample)
                    put("keyTakeaway", item.keyTakeaway)
                    put("iconType", item.iconType.name)
                    put("isDefault", item.isDefault)
                }
            )
        }
        return array
    }

    private fun parseBasicsArray(array: JSONArray): List<BasicConcept> {
        val result = mutableListOf<BasicConcept>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val title = obj.optString("title", "").trim()
            if (title.isEmpty()) continue
            val iconType = try {
                BasicIconType.valueOf(obj.optString("iconType", BasicIconType.TRADING.name))
            } catch (_: Exception) {
                BasicIconType.TRADING
            }
            result.add(
                BasicConcept(
                    id = obj.optString("id", "basic-${System.currentTimeMillis()}-$i"),
                    title = title,
                    tag = obj.optString("tag", "Concept"),
                    plainEnglish = obj.optString("plainEnglish", ""),
                    nseExample = obj.optString("nseExample", ""),
                    keyTakeaway = obj.optString("keyTakeaway", ""),
                    iconType = iconType,
                    isDefault = obj.optBoolean("isDefault", false)
                )
            )
        }
        return result
    }

    private fun serializeGlossaryArray(terms: List<GlossaryTerm>): JSONArray {
        val array = JSONArray()
        terms.forEach { item ->
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("term", item.term)
                    put("category", item.category)
                    put("shortDefinition", item.shortDefinition)
                    put("nseExample", item.nseExample)
                    put("isDefault", item.isDefault)
                }
            )
        }
        return array
    }

    private fun parseGlossaryArray(array: JSONArray): List<GlossaryTerm> {
        val result = mutableListOf<GlossaryTerm>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val term = obj.optString("term", "").trim()
            if (term.isEmpty()) continue
            result.add(
                GlossaryTerm(
                    id = obj.optString("id", "gloss-${System.currentTimeMillis()}-$i"),
                    term = term,
                    category = obj.optString("category", "Market"),
                    shortDefinition = obj.optString("shortDefinition", ""),
                    nseExample = obj.optString("nseExample", ""),
                    isDefault = obj.optBoolean("isDefault", false)
                )
            )
        }
        return result
    }

    private fun serializePresetsArray(presets: List<CalculatorPreset>): JSONArray {
        val array = JSONArray()
        presets.forEach { p ->
            array.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("label", p.label)
                    put("buyPrice", p.buyPrice)
                    put("sellPrice", p.sellPrice)
                    put("shares", p.shares)
                    put("dividends", p.dividends)
                }
            )
        }
        return array
    }

    private fun parsePresetsArray(array: JSONArray): List<CalculatorPreset> {
        val result = mutableListOf<CalculatorPreset>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val label = obj.optString("label", "").trim()
            if (label.isEmpty()) continue
            result.add(
                CalculatorPreset(
                    id = obj.optString("id", "preset-${System.currentTimeMillis()}-$i"),
                    label = label,
                    buyPrice = obj.optString("buyPrice", "10.00"),
                    sellPrice = obj.optString("sellPrice", "12.00"),
                    shares = obj.optString("shares", "100"),
                    dividends = obj.optString("dividends", "0")
                )
            )
        }
        return result
    }

    companion object {
        private const val PREFS_NAME = "chartflow_academy_local_storage"
        private const val KEY_LESSONS_JSON = "lessons_json"
        private const val KEY_BASICS_JSON = "basics_json"
        private const val KEY_GLOSSARY_JSON = "glossary_json"
        private const val KEY_DEFAULT_FEE = "default_fee_percent"
        private const val KEY_CALC_PRESETS_JSON = "calc_presets_json"
        private const val KEY_COMPLETED_IDS = "completed_lesson_ids"
        private const val KEY_QUIZ_SCORES_JSON = "quiz_scores_json"
    }
}
