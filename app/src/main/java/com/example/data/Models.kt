package com.example.data

enum class AppSection(
    val route: String,
    val label: String,
    val drawerTitle: String,
    val subtitle: String,
    val showInBottomBar: Boolean
) {
    HOME("home", "Home", "Home / Overview", "Start here & track progress", true),
    BASICS("basics", "Basics", "Beginner Basics", "Plain-English NSE essentials", true),
    LESSONS("lessons", "Lessons", "Interactive Video Lessons", "Watch & pass pop-up quizzes", true),
    CALCULATOR("calculator", "Calculator", "Profit & Fee Calculator", "KES returns & break-even math", true),
    GLOSSARY("glossary", "Glossary", "NSE Glossary / Cheat Sheet", "Searchable beginner terms", false),
    MANAGE("manage", "Manage", "Manage / Lesson Studio", "Add, edit, export & import JSON", true)
}

data class QuizCheckpoint(
    val id: String,
    val timestampSeconds: Int,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class VideoLesson(
    val id: String,
    val title: String,
    val description: String,
    val youtubeVideoId: String,
    val durationLabel: String,
    val category: String,
    val keyTakeaways: List<String>,
    val checkpoints: List<QuizCheckpoint>,
    val isDefault: Boolean = false
)

enum class BasicIconType {
    TRADING,
    NSE_MARKET,
    SHARES,
    DIVIDENDS
}

data class BasicConcept(
    val id: String,
    val title: String,
    val tag: String,
    val plainEnglish: String,
    val nseExample: String,
    val keyTakeaway: String,
    val iconType: BasicIconType,
    val isDefault: Boolean = false
)

data class GlossaryTerm(
    val id: String,
    val term: String,
    val category: String,
    val shortDefinition: String,
    val nseExample: String,
    val isDefault: Boolean = false
)

data class CalculatorPreset(
    val id: String,
    val label: String,
    val buyPrice: String,
    val sellPrice: String,
    val shares: String,
    val dividends: String
)

data class CalculatorInputs(
    val buyPrice: String = "16.50",
    val sellPrice: String = "19.80",
    val shares: String = "1000",
    val dividends: String = "600",
    val feePercentPerSide: String = "2.10"
)

data class CalculatorResult(
    val buyPrice: Double,
    val sellPrice: Double,
    val shares: Double,
    val dividends: Double,
    val feeRatePerSide: Double,
    val grossBuyAmount: Double,
    val buyFees: Double,
    val totalCost: Double,
    val grossProceeds: Double,
    val sellFees: Double,
    val totalFees: Double,
    val netProceedsAfterSellFees: Double,
    val netProfitLoss: Double,
    val roiPercent: Double,
    val breakEvenSellPrice: Double,
    val isValid: Boolean
)
