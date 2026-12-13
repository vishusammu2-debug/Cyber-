package com.example.domain

enum class DifficultyLevel(val displayName: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced");

    companion object {
        fun fromString(value: String): DifficultyLevel =
            entries.firstOrNull { it.displayName.equals(value, ignoreCase = true) } ?: BEGINNER
    }
}

enum class LabEngineType {
    LINUX_TERMINAL,
    NETWORK_SCANNER,
    IP_DNS_SIMULATOR,
    PASSWORD_ANALYZER,
    CRYPTO_PLAYGROUND,
    SQL_INJECTION_DEFENSE,
    XSS_DEFENSE,
    SECURE_CODING_LAB,
    LOG_ANALYSIS_LAB,
    FIREWALL_CONFIG,
    DIGITAL_FORENSICS,
    INCIDENT_RESPONSE,
    API_SECURITY,
    WEB_HEADERS_AUDIT,
    CTF_PUZZLES
}

enum class QuestionFormat {
    MULTIPLE_CHOICE,
    TRUE_FALSE,
    SCENARIO
}

data class GlossaryTerm(
    val term: String,
    val definition: String
)

data class QuizQuestion(
    val id: String = "",
    val prompt: String,
    val format: QuestionFormat = QuestionFormat.MULTIPLE_CHOICE,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class TheoryLesson(
    val id: String,
    val orderNumber: Int,
    val title: String,
    val subtitle: String,
    val difficulty: DifficultyLevel,
    val estimatedMinutes: Int,
    val summary: String,
    val sections: List<LessonSection>,
    val examples: List<String>,
    val terminology: List<GlossaryTerm>,
    val knowledgeCheck: QuizQuestion,
    val quiz: List<QuizQuestion>
)

data class LessonSection(
    val heading: String,
    val body: String
)

data class PracticalLab(
    val id: String,
    val orderNumber: Int,
    val title: String,
    val subtitle: String,
    val difficulty: DifficultyLevel,
    val engineType: LabEngineType,
    val introduction: String,
    val learningObjective: String,
    val instructions: List<String>,
    val hints: List<String>,
    val maxScore: Int = 100
)

data class CyberChallenge(
    val id: String,
    val title: String,
    val category: String,
    val difficulty: DifficultyLevel,
    val format: QuestionFormat,
    val points: Int,
    val scenarioContext: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val badgeCode: String,
    val isUnlocked: Boolean
)

data class LearningStats(
    val overallProgressPercent: Int,
    val practicalProgressPercent: Int,
    val theoryProgressPercent: Int,
    val completedLabsCount: Int,
    val totalLabsCount: Int,
    val completedLessonsCount: Int,
    val totalLessonsCount: Int,
    val completedChallengesCount: Int,
    val totalChallengesCount: Int,
    val totalXp: Int,
    val unlockedBadgesCount: Int,
    val averageQuizScorePercent: Int
)
