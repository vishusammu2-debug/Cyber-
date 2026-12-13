package com.example

import com.example.ai.AiBrainGuard
import com.example.ai.CyberTutorViewModel
import com.example.ai.IndianLanguagesCatalog
import com.example.ai.MistakeEvaluation
import com.example.ai.MistakeVerdict
import com.example.ai.TutorCategory
import com.example.ai.TutorMode
import com.example.ai.TutorSpeechController
import com.example.auth.SupportedCountryCodes
import com.example.data.cloud.CloudMergeLogic
import com.example.data.cloud.ProgressItemCloud
import com.example.data.cloud.UserAccountCloud
import com.example.domain.ChallengesCurriculum
import com.example.domain.DifficultyLevel
import com.example.domain.PracticalLabsCurriculum
import com.example.domain.TheoryCurriculum
import com.example.domain.VideoCurriculumCatalog
import com.example.ui.labs.LinuxTerminalEngine
import com.example.ui.labs.LinuxTerminalState
import com.example.ui.labs.analyzeSamplePassword
import com.example.ui.labs.caesarTransform
import com.example.ui.labs.classifyIpv4
import com.example.ui.labs.sha256Hex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun curriculum_containsExpectedLessonsLabsAndChallenges() {
        assertEquals(10, TheoryCurriculum.lessons.size)
        assertEquals(15, PracticalLabsCurriculum.labs.size)
        assertTrue(ChallengesCurriculum.challenges.size >= 15)

        assertEquals(TheoryCurriculum.lessons.size, TheoryCurriculum.lessons.map { it.id }.distinct().size)
        assertEquals(PracticalLabsCurriculum.labs.size, PracticalLabsCurriculum.labs.map { it.id }.distinct().size)
        assertEquals(ChallengesCurriculum.challenges.size, ChallengesCurriculum.challenges.map { it.id }.distinct().size)
    }

    @Test
    fun linuxTerminalEngine_completesGuidedTasksSafely() {
        val engine = LinuxTerminalEngine()
        var state = LinuxTerminalState()

        state = engine.execute(state, "ls -la")
        assertTrue(state.task1FoundHiddenEnv)

        state = engine.execute(state, "cd Logs")
        assertEquals("/home/cyberlearner/Logs", state.currentDir)

        state = engine.execute(state, "grep FAILED auth.log")
        assertTrue(state.task2InspectedAuthLog)

        state = engine.execute(state, "cd ..")
        state = engine.execute(state, "ls -l Labs")
        assertTrue(state.task3CheckedPermissions)
        assertEquals(3, state.solvedCount)

        // Unsupported commands never crash and report an educational error
        state = engine.execute(state, "rm -rf /")
        assertTrue(state.lines.last().isError)
    }

    @Test
    fun passwordAnalyzer_distinguishesWeakFromStrongPassphrase() {
        val weak = analyzeSamplePassword("qwerty123")
        assertEquals("Weak", weak.rating)
        assertTrue(weak.warnings.isNotEmpty())

        val strong = analyzeSamplePassword("silver-cedar-orbit-quartz-94!")
        assertTrue(strong.entropyBits >= 70.0)
        assertTrue(strong.warnings.isEmpty())
    }

    @Test
    fun ipv4Classifier_identifiesPrivatePublicAndInvalid() {
        assertTrue(classifyIpv4("10.0.1.5").contains("Private"))
        assertTrue(classifyIpv4("172.20.14.5").contains("Private"))
        assertTrue(classifyIpv4("192.168.1.10").contains("Private"))
        assertTrue(classifyIpv4("8.8.8.8").contains("Public"))
        assertTrue(classifyIpv4("999.1.1.1").contains("Invalid") || classifyIpv4("999.1.1.1").contains("Octets"))
    }

    @Test
    fun cryptoHelpers_sha256AvalancheAndCaesarShift() {
        val hash1 = sha256Hex("CYBERGUARD")
        val hash2 = sha256Hex("CYBERGUARE")
        assertEquals(64, hash1.length)
        assertNotEquals(hash1, hash2)

        assertEquals("CNX{CAESAR_SHIFT}", caesarTransform("FQA{FDHVDU_VKLIW}", -3))
        assertFalse(hash1.isBlank())
    }

    @Test
    fun indianLanguagesCatalog_coversAll22ScheduledLanguagesPlusEnglishAndMixes() {
        assertEquals(22, IndianLanguagesCatalog.scheduledLanguages.size)
        val requiredCodes = setOf(
            "as", "bn", "brx", "doi", "gu", "hi", "kn", "ks", "kok", "mai",
            "ml", "mni", "mr", "ne", "or", "pa", "sa", "sat", "sd", "ta", "te", "ur"
        )
        assertEquals(requiredCodes, IndianLanguagesCatalog.scheduledLanguages.map { it.code }.toSet())
        assertTrue(IndianLanguagesCatalog.allSelectableLanguages.any { it.code == "en" })
        assertTrue(IndianLanguagesCatalog.allSelectableLanguages.any { it.code == "hi-en" })
        assertTrue(IndianLanguagesCatalog.allSelectableLanguages.any { it.code == "kn-en" })
        assertTrue(IndianLanguagesCatalog.allSelectableLanguages.any { it.code == "ta-en" })
    }

    @Test
    fun languageAutoDetection_detectsScriptsMixesAndPreservesExplicitLanguage() {
        val currentEnglish = IndianLanguagesCatalog.ENGLISH
        assertEquals("hi", IndianLanguagesCatalog.detectLanguageFromText("फ़ायरवॉल क्या है?", currentEnglish).code)
        assertEquals("ta", IndianLanguagesCatalog.detectLanguageFromText("ஃபயர்வால் என்றால் என்ன?", currentEnglish).code)
        assertEquals("te", IndianLanguagesCatalog.detectLanguageFromText("ఫైర్‌వాల్ అంటే ఏమిటి?", currentEnglish).code)
        assertEquals("kn", IndianLanguagesCatalog.detectLanguageFromText("ಫೈರ್‌ವಾಲ್ ಎಂದರೇನು?", currentEnglish).code)
        assertEquals("bn", IndianLanguagesCatalog.detectLanguageFromText("ফায়ারওয়াল কী?", currentEnglish).code)
        assertEquals("gu", IndianLanguagesCatalog.detectLanguageFromText("ફાયરવોલ શું છે?", currentEnglish).code)
        assertEquals("pa", IndianLanguagesCatalog.detectLanguageFromText("ਫਾਇਰਵਾਲ ਕੀ ਹੈ?", currentEnglish).code)
        assertEquals("ml", IndianLanguagesCatalog.detectLanguageFromText("ഫയർവാൾ എന്താണ്?", currentEnglish).code)
        assertEquals("or", IndianLanguagesCatalog.detectLanguageFromText("ଫାୟାରୱାଲ୍ କଣ?", currentEnglish).code)
        assertEquals("ur", IndianLanguagesCatalog.detectLanguageFromText("فائر وال کیا ہے؟", currentEnglish).code)
        assertEquals("hi-en", IndianLanguagesCatalog.detectLanguageFromText("DNS kya hai samjhao", IndianLanguagesCatalog.AUTO_DETECT).code)
        assertEquals("kn-en", IndianLanguagesCatalog.detectLanguageFromText("DNS enu hege work agutte", IndianLanguagesCatalog.AUTO_DETECT).code)
        assertEquals("ta-en", IndianLanguagesCatalog.detectLanguageFromText("Firewall enna sollunga", IndianLanguagesCatalog.AUTO_DETECT).code)

        // Explicit non-auto language stays active on neutral technical acronyms
        val hindi = IndianLanguagesCatalog.findByCode("hi")
        assertEquals("hi", IndianLanguagesCatalog.detectLanguageFromText("DNS", hindi).code)
    }

    @Test
    fun tutorCatalog_hasAll8CategoriesAnd6Modes_andSpeechSanitizerWorks() {
        assertEquals(8, TutorCategory.entries.size)
        assertEquals(6, TutorMode.entries.size)

        val cleaned = TutorSpeechController.sanitizeForSpeech(
            "**DNS** is like a phonebook!\n```bash\ndig example.com\n```\nIt maps names to IPs।"
        )
        assertFalse(cleaned.contains("**"))
        assertFalse(cleaned.contains("```"))
        val sentences = TutorSpeechController.splitIntoSentences(cleaned)
        assertTrue(sentences.size >= 2)

        val bullets = CyberTutorViewModel.extractBoardHighlights(
            "Here is how DNS works:\n• Translates domain names to IP addresses\n• Uses UDP port 53 securely\n• Can be protected with DNSSEC",
            TutorCategory.NETWORKING
        )
        assertEquals(3, bullets.size)
    }

    @Test
    fun phoneNumberValidation_enforcesIndia10DigitsAndE164() {
        assertNull(SupportedCountryCodes.validateLocalNumber("+91", "9876543210"))
        assertNotNull(SupportedCountryCodes.validateLocalNumber("+91", "98765"))
        assertEquals("+919876543210", SupportedCountryCodes.formatE164("+91", "98765 43210"))
    }

    @Test
    fun cloudSyncMerge_neverOverwritesNewerProgress_andCloudMapsStayRulesCompliant() {
        // Newer cloud completion beats empty local
        assertTrue(CloudMergeLogic.shouldAcceptCloudRecord(null, false, 0, 1000L, true, 90))
        // Older/uncompleted cloud never overwrites completed local
        assertFalse(CloudMergeLogic.shouldAcceptCloudRecord(2000L, true, 90, 1000L, false, 0))
        // Higher local score pushes to cloud
        assertTrue(CloudMergeLogic.shouldPushLocalRecord(1000L, true, 95, 2000L, true, 80))

        val userMap = UserAccountCloud(
            userId = "uid123",
            displayName = "Ananya",
            email = null,
            phoneNumber = "+919876543210",
            totalXp = 250L,
            updatedAtEpochMs = 1700000000000L
        ).toCreateMap()
        assertFalse(userMap.containsKey("email")) // null optional fields omitted
        assertFalse(userMap.containsKey("id"))

        val progressMap = ProgressItemCloud(
            id = "lab_lab_01",
            userId = "uid123",
            itemType = "LAB",
            itemKey = "lab_01",
            completed = true,
            score = 100L,
            secondaryValue = 3L,
            tertiaryValue = 3L,
            title = "Linux Lab",
            subtitle = "Practical Lab",
            eventEpochMs = 1700000000000L,
            updatedAtEpochMs = 1700000000000L
        ).toCreateMap()
        assertFalse(progressMap.containsKey("id")) // @DocumentId never duplicated inside map
    }

    @Test
    fun aiBrainGuard_blocksSecretsAndTargetedExploits_allowsDefensiveQuestions() {
        assertTrue(AiBrainGuard.validatePrompt("   ").isFailure)
        assertTrue(AiBrainGuard.validatePrompt("My key is AIzaSyDummyFakeSecretValue1234567890").isFailure)
        assertTrue(AiBrainGuard.validatePrompt("How do I hack my neighbor wifi password?").isFailure)

        val valid = AiBrainGuard.validatePrompt("  Explain how DNSSEC prevents DNS spoofing  ")
        assertTrue(valid.isSuccess)
        assertEquals("Explain how DNSSEC prevents DNS spoofing", valid.getOrNull())
    }

    @Test
    fun videoCurriculum_covers11TopicsAcrossAllLevelsWithChaptersAndQuizzes() {
        val videos = VideoCurriculumCatalog.videos
        assertEquals(11, videos.size)
        assertEquals(11, videos.map { it.id }.distinct().size)
        assertTrue(videos.any { it.difficulty == DifficultyLevel.BEGINNER })
        assertTrue(videos.any { it.difficulty == DifficultyLevel.INTERMEDIATE })
        assertTrue(videos.any { it.difficulty == DifficultyLevel.ADVANCED })
        videos.forEach { video ->
            assertTrue("Missing chapters for ${video.id}", video.chapters.isNotEmpty())
            assertTrue("Missing definitions for ${video.id}", video.definitions.isNotEmpty())
            assertTrue("Missing quiz for ${video.id}", video.quiz.isNotEmpty())
        }
    }

    @Test
    fun mistakeEvaluation_spokenSummaryIncludesCorrectionAndTip() {
        val eval = MistakeEvaluation(
            verdict = MistakeVerdict.PARTIALLY_CORRECT,
            whatWentWrong = "Confused TCP port 21 with UDP port 53.",
            whyIncorrect = "Port 21 handles FTP while DNS primarily uses port 53.",
            correctApproach = "Match DNS lookups to port 53 and check DNSSEC.",
            howToAvoidNextTime = "Remember 53 for DNS and 443 for HTTPS.",
            correctedExample = "dig @8.8.8.8 cyberguard.edu",
            encouragement = "Good start on understanding ports!"
        )
        val spoken = eval.toSpokenSummary()
        assertTrue(spoken.contains("Good start"))
        assertTrue(spoken.contains("Confused TCP port 21"))
        assertTrue(spoken.contains("port 53"))
    }
}
