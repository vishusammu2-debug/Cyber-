package com.example.ai

import android.util.Log
import com.example.data.local.StudentMistakeEntity
import com.example.domain.VideoChapter
import com.example.domain.VideoLesson
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "CyberGuardAiBrain"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_REQUESTS_PER_MINUTE = 20
private const val MIN_GAP_MS = 650L

enum class AiConnectionHealth(val label: String) {
    READY("AI Brain Ready"),
    CONNECTED("AI Brain Connected"),
    OFFLINE("Offline (AI Paused)"),
    RATE_LIMITED("Cooldown Active"),
    UNAVAILABLE("Connection Issue")
}

data class AiBrainMetrics(
    val totalRequests: Int = 0,
    val successCount: Int = 0,
    val failoverCount: Int = 0,
    val errorCount: Int = 0,
    val health: AiConnectionHealth = AiConnectionHealth.READY,
    val lastErrorSummary: String? = null
)

data class SharedLearningMemorySnapshot(
    val activeTopic: String? = null,
    val activeSummary: String? = null,
    val studentLevel: String = "Beginner",
    val preferredLanguage: TutorLanguage = IndianLanguagesCatalog.ENGLISH,
    val scriptVariant: String = "Default",
    val recentMistakes: List<StudentMistakeEntity> = emptyList()
)

enum class MistakeVerdict {
    CORRECT,
    PARTIALLY_CORRECT,
    NEEDS_CORRECTION
}

data class MistakeEvaluation(
    val verdict: MistakeVerdict,
    val whatWentWrong: String,
    val whyIncorrect: String,
    val correctApproach: String,
    val howToAvoidNextTime: String,
    val correctedExample: String,
    val encouragement: String,
    val languageName: String = "English",
    val fromAiBrain: Boolean = true
) {
    fun toSpokenSummary(): String = buildString {
        append(encouragement).append(" ")
        if (verdict != MistakeVerdict.CORRECT) {
            if (whatWentWrong.isNotBlank()) append("What needs fixing: ").append(whatWentWrong).append(" ")
            if (whyIncorrect.isNotBlank()) append("Why: ").append(whyIncorrect).append(" ")
        }
        append("Correct approach: ").append(correctApproach).append(" ")
        if (howToAvoidNextTime.isNotBlank()) append("Tip for next time: ").append(howToAvoidNextTime)
    }.trim()
}

data class AnswerEvaluationRequest(
    val sourceType: String, // QUIZ, KNOWLEDGE_CHECK, CHALLENGE, LAB, VIDEO_QUIZ
    val topicTitle: String,
    val questionPrompt: String,
    val studentAnswer: String,
    val referenceAnswer: String,
    val curriculumExplanation: String,
    val studentLevel: String,
    val preferredLanguageCode: String,
    val scriptVariant: String
)

data class VideoStudyPack(
    val topicSummary: String,
    val definitions: List<String>,
    val keyPoints: List<String>,
    val examples: List<String>,
    val practiceQuestion: String,
    val practiceHint: String,
    val languageName: String
)

/**
 * Pure validator & rate-limit logic exposed for fast unit testing.
 */
object AiBrainGuard {
    private val UNSAFE_EXPLOIT_PATTERNS = listOf(
        Regex("\\b(hack|crack|phish|ddos|brute\\s*force|steal\\s+password|keylogger|ransomware)\\b.*\\b(gmail|facebook|instagram|whatsapp|bank|account|wifi|neighbor|target)\\b", RegexOption.IGNORE_CASE),
        Regex("\\b(give|send|extract|dump)\\b.*\\b(real\\s+password|credit\\s+card|aadhaar|pan\\s+card|otp)\\b", RegexOption.IGNORE_CASE)
    )

    private val POTENTIAL_SECRET_PATTERN = Regex("(AIza[0-9A-Za-z\\-_]{20,}|sk_live_[0-9A-Za-z]{12,}|-----BEGIN\\s+(RSA|EC|PRIVATE)\\s+KEY-----)")

    fun validatePrompt(rawPrompt: String): Result<String> {
        val trimmed = rawPrompt.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter a question or use the microphone button."))
        }
        if (POTENTIAL_SECRET_PATTERN.containsMatchIn(trimmed)) {
            return Result.failure(
                IllegalArgumentException(
                    "Security Safety: Never paste real API keys, tokens, or private keys here. Use fictional lab examples instead."
                )
            )
        }
        if (UNSAFE_EXPLOIT_PATTERNS.any { it.containsMatchIn(trimmed) }) {
            return Result.failure(
                IllegalArgumentException(
                    "Educational Boundary: CYBER GUARD only teaches authorized defensive cybersecurity using isolated simulators. Ask how to defend against that threat (e.g., MFA, password hashing, or firewall rules) instead!"
                )
            )
        }
        return Result.success(trimmed.take(2000))
    }
}

/**
 * Single centralized Universal AI Brain powering all AI Chat, 4D Tutors,
 * and Smart Student Correction across CYBER GUARD via Firebase AI Logic + App Check.
 * Never duplicates model clients or stores any client-side API keys.
 */
object CyberGuardAiBrain {

    private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
    private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
    private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
        "unavailable",
        "overloaded",
        "high demand",
        "resource exhausted",
        "resource_exhausted",
        "quota",
        "rate limit",
        "too many requests",
        "deadline exceeded"
    )

    private val sharedSystemInstruction = content {
        text(
            """
            You are CYBER GUARD's Universal AI Cybersecurity Teacher — a friendly, patient, encouraging, confident educator.
            Core Rules:
            1. Always welcome beginners warmly. Never mock, scold, or embarrass a student.
            2. Keep all teaching strictly legal, authorized, defensive, and focused on isolated educational labs.
               If asked to attack or break into real accounts/networks/devices, politely decline and explain the safe defensive concept instead.
               Never ask for or repeat real passwords, OTPs, home addresses, or secret keys.
            3. Support all 22 Eighth Schedule Indian languages, English, and mixed languages (e.g., Hinglish, Kanglish, Tanglish).
               Reply in the requested or detected student language naturally while keeping standard technical keywords (DNS, HTTPS, SQL, grep, SHA-256) recognizable.
            4. Format explanations with 2-4 crisp bullet points prefixed with "• " plus a clear real-world example.
            5. Adapt depth to the student's learning level (Beginner, Intermediate, Advanced) and recent learning memory when provided.
            """.trimIndent()
        )
    }

    private val mistakeSchema = Schema.obj(
        properties = mapOf(
            "verdict" to Schema.enumeration(
                values = listOf("CORRECT", "PARTIALLY_CORRECT", "NEEDS_CORRECTION"),
                description = "CORRECT if answer is valid or an equally valid alternative; PARTIALLY_CORRECT if partially right; NEEDS_CORRECTION if incorrect."
            ),
            "whatWentWrong" to Schema.string(description = "Specific misconception, missing step, or empty string if valid."),
            "whyIncorrect" to Schema.string(description = "Clear, beginner-friendly explanation of why that choice fails or weakens security."),
            "correctApproach" to Schema.string(description = "The accurate answer or defensive steps."),
            "howToAvoidNextTime" to Schema.string(description = "Practical memory rule to avoid repeating the mistake."),
            "correctedExample" to Schema.string(description = "Short concrete corrected command, snippet, or example."),
            "encouragement" to Schema.string(description = "Warm, encouraging 1-sentence teacher remark.")
        )
    )

    private val videoStudyPackSchema = Schema.obj(
        properties = mapOf(
            "topicSummary" to Schema.string(description = "Short clear beginner-friendly summary of the provided video chapters."),
            "definitions" to Schema.array(items = Schema.string(), description = "2-4 crisp key definitions in Term: Explanation format."),
            "keyPoints" to Schema.array(items = Schema.string(), description = "3-5 main takeaways referencing ONLY provided chapter timestamps."),
            "examples" to Schema.array(items = Schema.string(), description = "2 practical real-world defensive examples."),
            "practiceQuestion" to Schema.string(description = "1 short defensive practice question testing understanding."),
            "practiceHint" to Schema.string(description = "Helpful hint pointing toward the relevant verified chapter.")
        )
    )

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = sharedSystemInstruction
        )

    private fun createCorrectionModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = mistakeSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = sharedSystemInstruction
        )

    private fun createStudyPackModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = videoStudyPackSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = sharedSystemInstruction
        )

    private val primaryChatModel by lazy { createChatModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackChatModel by lazy { createChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }
    private val primaryCorrectionModel by lazy { createCorrectionModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackCorrectionModel by lazy { createCorrectionModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }
    private val primaryStudyPackModel by lazy { createStudyPackModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackStudyPackModel by lazy { createStudyPackModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    private val recentTimestamps = ArrayDeque<Long>()
    private var lastRequestAtMs = 0L

    private val _metrics = MutableStateFlow(AiBrainMetrics())
    val metrics: StateFlow<AiBrainMetrics> = _metrics.asStateFlow()

    @Synchronized
    private fun checkAndRecordRateLimit(): Result<Unit> {
        val now = System.currentTimeMillis()
        if (now - lastRequestAtMs < MIN_GAP_MS) {
            _metrics.value = _metrics.value.copy(health = AiConnectionHealth.RATE_LIMITED)
            return Result.failure(IllegalStateException("Please wait a moment before sending another AI request."))
        }
        while (recentTimestamps.isNotEmpty() && now - recentTimestamps.first() > 60_000L) {
            recentTimestamps.removeFirst()
        }
        if (recentTimestamps.size >= MAX_REQUESTS_PER_MINUTE) {
            val waitSec = ((60_000L - (now - recentTimestamps.first())) / 1000L).coerceAtLeast(1L)
            _metrics.value = _metrics.value.copy(health = AiConnectionHealth.RATE_LIMITED)
            return Result.failure(
                IllegalStateException("Rate limit safeguard reached. Please try again in ${waitSec}s.")
            )
        }
        recentTimestamps.addLast(now)
        lastRequestAtMs = now
        _metrics.value = _metrics.value.copy(totalRequests = _metrics.value.totalRequests + 1)
        return Result.success(Unit)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
            _metrics.value = _metrics.value.copy(failoverCount = _metrics.value.failoverCount + 1)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; failing over", e)
            _metrics.value = _metrics.value.copy(failoverCount = _metrics.value.failoverCount + 1)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun markOffline() {
        _metrics.value = _metrics.value.copy(health = AiConnectionHealth.OFFLINE)
    }

    suspend fun streamChatReply(
        rawPrompt: String,
        isOnline: Boolean,
        category: TutorCategory,
        mode: TutorMode,
        memory: SharedLearningMemorySnapshot,
        history: List<Content>,
        onStreamingChunk: (String) -> Unit
    ): Result<String> {
        val validated = AiBrainGuard.validatePrompt(rawPrompt).getOrElse {
            return Result.failure(it)
        }
        if (!isOnline) {
            markOffline()
            return Result.failure(
                IllegalStateException(
                    "Internet connection is required for live AI replies. Offline theory modules, 15 simulators, and saved chat history remain available."
                )
            )
        }
        checkAndRecordRateLimit().getOrElse { return Result.failure(it) }

        val prompt = buildContextualPrompt(validated, category, mode, memory)

        return try {
            val reply = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
                val chat = model.startChat(history = history)
                val buffer = StringBuilder()
                chat.sendMessageStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        onStreamingChunk(buffer.toString())
                    }
                }
                buffer.toString()
            }

            if (reply.isBlank()) {
                _metrics.value = _metrics.value.copy(
                    errorCount = _metrics.value.errorCount + 1,
                    health = AiConnectionHealth.UNAVAILABLE,
                    lastErrorSummary = "Empty AI response"
                )
                Result.failure(IllegalStateException("AI Brain returned an empty response. Tap Retry to try again."))
            } else {
                _metrics.value = _metrics.value.copy(
                    successCount = _metrics.value.successCount + 1,
                    health = AiConnectionHealth.CONNECTED,
                    lastErrorSummary = null
                )
                Result.success(reply)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI stream timed out after fallback", e)
            _metrics.value = _metrics.value.copy(
                errorCount = _metrics.value.errorCount + 1,
                health = AiConnectionHealth.UNAVAILABLE,
                lastErrorSummary = "Request timed out"
            )
            Result.failure(IllegalStateException("AI connection timed out. Check your internet and tap Retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI Brain stream failed", e)
            val friendly = mapFriendlyAiError(e)
            _metrics.value = _metrics.value.copy(
                errorCount = _metrics.value.errorCount + 1,
                health = AiConnectionHealth.UNAVAILABLE,
                lastErrorSummary = friendly
            )
            Result.failure(IllegalStateException(friendly, e))
        }
    }

    suspend fun evaluateStudentAnswer(
        request: AnswerEvaluationRequest,
        isOnline: Boolean
    ): Result<MistakeEvaluation> {
        if (request.studentAnswer.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter or select an answer to analyze."))
        }
        if (!isOnline) {
            markOffline()
            return Result.failure(
                IllegalStateException("Internet is offline — showing local curriculum guidance below.")
            )
        }
        checkAndRecordRateLimit().getOrElse { return Result.failure(it) }

        val lang = IndianLanguagesCatalog.findByCode(request.preferredLanguageCode).let {
            if (it.code == "auto") IndianLanguagesCatalog.detectLanguageFromText(request.studentAnswer, IndianLanguagesCatalog.ENGLISH)
            else it
        }

        val prompt = """
            Evaluate this cybersecurity student's answer constructively and accurately.
            Important Grading Rules:
            - Do NOT mark an answer wrong if multiple valid defensive answers or equivalent commands/flags exist (e.g., `ls -al` vs `ls -la`, or valid alternative phrasings).
            - If the answer is partially right, choose PARTIALLY_CORRECT and praise what is right while explaining the missing piece.
            - Be warm, clear, respectful, and beginner-friendly. Never embarrass the student.
            - Respond in language: ${lang.name} (${lang.nativeName}), script preference: ${request.scriptVariant}.

            Context Type: ${request.sourceType}
            Topic: ${request.topicTitle}
            Student Level: ${request.studentLevel}
            Question / Task: ${request.questionPrompt}
            Student's Answer: ${request.studentAnswer.take(800)}
            Reference Answer: ${request.referenceAnswer.take(500)}
            Curriculum Note: ${request.curriculumExplanation.take(600)}
        """.trimIndent()

        return try {
            val jsonString = runWithFallback(primaryCorrectionModel, fallbackCorrectionModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                _metrics.value = _metrics.value.copy(
                    errorCount = _metrics.value.errorCount + 1,
                    health = AiConnectionHealth.UNAVAILABLE
                )
                return Result.failure(IllegalStateException("AI Brain returned an empty evaluation. Please retry."))
            }

            val obj = JSONObject(jsonString)
            val verdictStr = obj.optString("verdict", "NEEDS_CORRECTION")
            val verdict = MistakeVerdict.entries.firstOrNull { it.name == verdictStr }
                ?: MistakeVerdict.NEEDS_CORRECTION

            _metrics.value = _metrics.value.copy(
                successCount = _metrics.value.successCount + 1,
                health = AiConnectionHealth.CONNECTED,
                lastErrorSummary = null
            )

            Result.success(
                MistakeEvaluation(
                    verdict = verdict,
                    whatWentWrong = obj.optString("whatWentWrong", ""),
                    whyIncorrect = obj.optString("whyIncorrect", ""),
                    correctApproach = obj.optString("correctApproach", request.referenceAnswer),
                    howToAvoidNextTime = obj.optString("howToAvoidNextTime", ""),
                    correctedExample = obj.optString("correctedExample", request.referenceAnswer),
                    encouragement = obj.optString("encouragement", "Great effort! Every mistake builds sharper security intuition."),
                    languageName = lang.name,
                    fromAiBrain = true
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Mistake evaluation timed out", e)
            _metrics.value = _metrics.value.copy(errorCount = _metrics.value.errorCount + 1, health = AiConnectionHealth.UNAVAILABLE)
            Result.failure(IllegalStateException("AI evaluation timed out. Try again or review the local explanation."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Mistake evaluation failed", e)
            val friendly = mapFriendlyAiError(e)
            _metrics.value = _metrics.value.copy(
                errorCount = _metrics.value.errorCount + 1,
                health = AiConnectionHealth.UNAVAILABLE,
                lastErrorSummary = friendly
            )
            Result.failure(IllegalStateException(friendly, e))
        }
    }

    suspend fun generateVideoTheoryStudyPack(
        video: VideoLesson,
        preferredLanguageCode: String,
        scriptVariant: String,
        studentLevel: String,
        isOnline: Boolean
    ): Result<VideoStudyPack> {
        if (!isOnline) {
            markOffline()
            return Result.failure(IllegalStateException("Internet is required for AI study-pack generation & translation."))
        }
        checkAndRecordRateLimit().getOrElse { return Result.failure(it) }

        val lang = IndianLanguagesCatalog.findByCode(preferredLanguageCode).let {
            if (it.code == "auto") IndianLanguagesCatalog.ENGLISH else it
        }

        val chaptersContext = video.chapters.joinToString("\n") { ch ->
            "- [${ch.timestampLabel}] ${ch.title}: ${ch.scriptSummary}"
        }
        val prompt = """
            Act as CYBER GUARD's AI Video Theory Teacher.
            Generate a post-video study pack grounded STRICTLY in the chapters provided below.
            IMPORTANT RULES:
            - NEVER invent new video timestamps or claim to see frames not listed below. Only reference the exact timestamps provided (e.g., ${video.chapters.firstOrNull()?.timestampLabel ?: "00:00"}).
            - Respond completely in language: ${lang.name} (${lang.nativeName}), script preference: $scriptVariant.
            - Tailor depth to student level: $studentLevel.

            Video Title: ${video.title} (${video.difficulty.displayName})
            Verified Chapters:
            $chaptersContext
        """.trimIndent()

        return try {
            val jsonString = runWithFallback(primaryStudyPackModel, fallbackStudyPackModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (jsonString.isBlank()) {
                _metrics.value = _metrics.value.copy(errorCount = _metrics.value.errorCount + 1, health = AiConnectionHealth.UNAVAILABLE)
                return Result.failure(IllegalStateException("AI Brain returned an empty study pack. Please retry."))
            }

            val obj = JSONObject(jsonString)
            fun org.json.JSONArray?.toStringList(): List<String> =
                if (this == null) emptyList() else (0 until length()).mapNotNull { optString(it).takeIf { s -> s.isNotBlank() } }

            _metrics.value = _metrics.value.copy(
                successCount = _metrics.value.successCount + 1,
                health = AiConnectionHealth.CONNECTED,
                lastErrorSummary = null
            )

            Result.success(
                VideoStudyPack(
                    topicSummary = obj.optString("topicSummary", video.subtitle),
                    definitions = obj.optJSONArray("definitions").toStringList(),
                    keyPoints = obj.optJSONArray("keyPoints").toStringList(),
                    examples = obj.optJSONArray("examples").toStringList(),
                    practiceQuestion = obj.optString("practiceQuestion", ""),
                    practiceHint = obj.optString("practiceHint", ""),
                    languageName = lang.name
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Video study pack timed out", e)
            _metrics.value = _metrics.value.copy(errorCount = _metrics.value.errorCount + 1, health = AiConnectionHealth.UNAVAILABLE)
            Result.failure(IllegalStateException("AI study pack timed out. Tap Retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Video study pack generation failed", e)
            val friendly = mapFriendlyAiError(e)
            _metrics.value = _metrics.value.copy(
                errorCount = _metrics.value.errorCount + 1,
                health = AiConnectionHealth.UNAVAILABLE,
                lastErrorSummary = friendly
            )
            Result.failure(IllegalStateException(friendly, e))
        }
    }

    suspend fun askAboutVideoChapter(
        video: VideoLesson,
        chapter: VideoChapter,
        pausedTimestampLabel: String,
        rawQuestion: String,
        preferredLanguageCode: String,
        scriptVariant: String,
        studentLevel: String,
        isOnline: Boolean,
        onStreamingChunk: (String) -> Unit
    ): Result<String> {
        val validated = AiBrainGuard.validatePrompt(rawQuestion).getOrElse { return Result.failure(it) }
        val lang = IndianLanguagesCatalog.findByCode(preferredLanguageCode).let {
            if (it.code == "auto") IndianLanguagesCatalog.detectLanguageFromText(validated, IndianLanguagesCatalog.ENGLISH) else it
        }
        val groundedPrompt = """
            [Paused Video Context — Grounded Only in Provided Script]
            Video: ${video.title} (${video.difficulty.displayName})
            Paused At: $pausedTimestampLabel (Active Chapter: [${chapter.timestampLabel}] ${chapter.title})
            Chapter Transcript Summary: ${chapter.scriptSummary}
            Chapter Key Points: ${chapter.keyPoints.joinToString("; ")}
            Instruction: Never invent unverified video timestamps or claim to see unprovided visual frames. Cite only the verified chapter metadata above.

            Student Question: $validated
        """.trimIndent()

        return streamChatReply(
            rawPrompt = groundedPrompt,
            isOnline = isOnline,
            category = video.tutorCategory,
            mode = TutorMode.PERSONAL_TEACHER,
            memory = SharedLearningMemorySnapshot(
                activeTopic = "${video.title} — ${chapter.title}",
                activeSummary = chapter.scriptSummary,
                studentLevel = studentLevel,
                preferredLanguage = lang,
                scriptVariant = scriptVariant
            ),
            history = emptyList(),
            onStreamingChunk = onStreamingChunk
        )
    }

    private fun buildContextualPrompt(
        studentPrompt: String,
        category: TutorCategory,
        mode: TutorMode,
        memory: SharedLearningMemorySnapshot
    ): String = buildString {
        append("[CYBER GUARD Teaching Setup]\n")
        append("Category: ${category.displayName} (${category.subtitle})\n")
        append("Mode: ${mode.displayName} — ${mode.instructionHint}\n")
        append("Student Level: ${memory.studentLevel}\n")
        append("Response Language: ${memory.preferredLanguage.name} (${memory.preferredLanguage.nativeName}), Script: ${memory.scriptVariant}\n")
        if (!memory.activeTopic.isNullOrBlank()) {
            append("Current Lesson/Lab Topic: ${memory.activeTopic}")
            if (!memory.activeSummary.isNullOrBlank()) {
                append(" — ${memory.activeSummary}")
            }
            append("\n")
        }
        if (memory.recentMistakes.isNotEmpty()) {
            append("Shared Learning Memory (recent mistakes to gently reinforce if relevant):\n")
            memory.recentMistakes.take(3).forEach { m ->
                append("- [${m.topicTitle}] answered '${m.studentAnswer.take(80)}' -> ${m.summaryFeedback.take(120)}\n")
            }
        }
        append("\n[Student Question]\n")
        append(studentPrompt)
    }

    private fun mapFriendlyAiError(e: Exception): String {
        val msg = e.message.orEmpty().lowercase()
        return when {
            "app check" in msg || "403" in msg || "401" in msg ->
                "AI Brain authentication/App Check verification is not yet active on this build. Check Firebase App Check setup and retry."
            "429" in msg || "quota" in msg ->
                "AI Brain is temporarily busy (quota limit). Please wait a moment and tap Retry."
            "network" in msg || "unable to resolve host" in msg ->
                "Network error reaching AI Brain. Verify your internet connection and tap Retry."
            else -> e.localizedMessage ?: "AI Brain is temporarily unavailable. Please tap Retry."
        }
    }
}
