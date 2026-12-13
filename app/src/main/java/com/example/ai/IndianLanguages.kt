package com.example.ai

data class TutorLanguage(
    val code: String,
    val name: String,
    val nativeName: String,
    val bcp47Tag: String,
    val scriptOptions: List<String> = listOf("Native Script"),
    val isMixedRegional: Boolean = false
)

object IndianLanguagesCatalog {

    val AUTO_DETECT = TutorLanguage(
        code = "auto",
        name = "Auto-Detect",
        nativeName = "Auto (Smart Language Match)",
        bcp47Tag = "en-IN",
        scriptOptions = listOf("Match User Input")
    )

    val ENGLISH = TutorLanguage(
        code = "en",
        name = "English",
        nativeName = "English (India / Global)",
        bcp47Tag = "en-IN",
        scriptOptions = listOf("Latin")
    )

    // All 22 languages in the Eighth Schedule of the Constitution of India + regional mixes
    val scheduledLanguages: List<TutorLanguage> = listOf(
        TutorLanguage("as", "Assamese", "অসমীয়া", "as-IN", listOf("Assamese Script")),
        TutorLanguage("bn", "Bengali", "বাংলা", "bn-IN", listOf("Bengali Script", "Romanized Banglish")),
        TutorLanguage("brx", "Bodo", "बड़ो", "brx-IN", listOf("Devanagari")),
        TutorLanguage("doi", "Dogri", "डोगरी", "doi-IN", listOf("Devanagari", "Takri / Romanized")),
        TutorLanguage("gu", "Gujarati", "ગુજરાતી", "gu-IN", listOf("Gujarati Script", "Romanized")),
        TutorLanguage("hi", "Hindi", "हिन्दी", "hi-IN", listOf("Devanagari", "Hinglish (Latin + Hindi)")),
        TutorLanguage("kn", "Kannada", "ಕನ್ನಡ", "kn-IN", listOf("Kannada Script", "Kanglish (Kannada + English)")),
        TutorLanguage("ks", "Kashmiri", "कॉशुर / کٲشُر", "ks-IN", listOf("Perso-Arabic", "Devanagari")),
        TutorLanguage("kok", "Konkani", "कोंकणी", "kok-IN", listOf("Devanagari", "Roman (Romi)")),
        TutorLanguage("mai", "Maithili", "मैथिली", "mai-IN", listOf("Devanagari")),
        TutorLanguage("ml", "Malayalam", "മലയാളം", "ml-IN", listOf("Malayalam Script", "Manglish")),
        TutorLanguage("mni", "Manipuri (Meitei)", "মৈতৈলোন্ / ꯃꯩꯇꯩꯂꯣꯟ", "mni-IN", listOf("Meitei Mayek", "Bengali Script")),
        TutorLanguage("mr", "Marathi", "मराठी", "mr-IN", listOf("Devanagari", "Marathi + English")),
        TutorLanguage("ne", "Nepali", "नेपाली", "ne-NP", listOf("Devanagari")),
        TutorLanguage("or", "Odia", "ଓଡ଼ିଆ", "or-IN", listOf("Odia Script")),
        TutorLanguage("pa", "Punjabi", "ਪੰਜਾਬੀ", "pa-IN", listOf("Gurmukhi", "Shahmukhi / Romanized")),
        TutorLanguage("sa", "Sanskrit", "संस्कृतम्", "sa-IN", listOf("Devanagari")),
        TutorLanguage("sat", "Santali", "ᱥᱟᱱᱛᱟᱲᱤ", "sat-IN", listOf("Ol Chiki", "Devanagari")),
        TutorLanguage("sd", "Sindhi", "सिन्धी / سنڌي", "sd-IN", listOf("Devanagari", "Perso-Arabic")),
        TutorLanguage("ta", "Tamil", "தமிழ்", "ta-IN", listOf("Tamil Script", "Tanglish (Tamil + English)")),
        TutorLanguage("te", "Telugu", "తెలుగు", "te-IN", listOf("Telugu Script", "Tenglish (Telugu + English)")),
        TutorLanguage("ur", "Urdu", "اردو", "ur-IN", listOf("Perso-Arabic (Nastaliq)", "Roman Urdu"))
    )

    val regionalMixOptions: List<TutorLanguage> = listOf(
        TutorLanguage(
            code = "hi-en",
            name = "Hinglish (Hindi + English)",
            nativeName = "Hinglish Mix",
            bcp47Tag = "hi-IN",
            scriptOptions = listOf("Latin + Devanagari"),
            isMixedRegional = true
        ),
        TutorLanguage(
            code = "kn-en",
            name = "Kanglish (Kannada + English)",
            nativeName = "Kanglish Mix",
            bcp47Tag = "kn-IN",
            scriptOptions = listOf("Latin + Kannada"),
            isMixedRegional = true
        ),
        TutorLanguage(
            code = "ta-en",
            name = "Tanglish (Tamil + English)",
            nativeName = "Tanglish Mix",
            bcp47Tag = "ta-IN",
            scriptOptions = listOf("Latin + Tamil"),
            isMixedRegional = true
        )
    )

    val allSelectableLanguages: List<TutorLanguage> =
        listOf(AUTO_DETECT, ENGLISH) + scheduledLanguages + regionalMixOptions

    fun findByCode(code: String): TutorLanguage =
        allSelectableLanguages.firstOrNull { it.code == code } ?: AUTO_DETECT

    /**
     * Detects script or common mixed-language markers from a student's question.
     * Preserves the current active language if the text is neutral ASCII without strong markers,
     * avoiding unnecessary language switching during a lesson.
     */
    fun detectLanguageFromText(text: String, currentLanguage: TutorLanguage): TutorLanguage {
        val sample = text.trim()
        if (sample.isEmpty()) return currentLanguage

        // Check Unicode script blocks first for accurate detection
        for (ch in sample) {
            when (ch.code) {
                in 0x0900..0x097F -> return findByCode("hi") // Devanagari (Hindi/Marathi/Nepali/Sanskrit/Bodo/Dogri/Konkani/Maithili)
                in 0x0980..0x09FF -> return findByCode("bn") // Bengali / Assamese
                in 0x0A00..0x0A7F -> return findByCode("pa") // Gurmukhi (Punjabi)
                in 0x0A80..0x0AFF -> return findByCode("gu") // Gujarati
                in 0x0B00..0x0B7F -> return findByCode("or") // Odia
                in 0x0B80..0x0BFF -> return findByCode("ta") // Tamil
                in 0x0C00..0x0C7F -> return findByCode("te") // Telugu
                in 0x0C80..0x0CFF -> return findByCode("kn") // Kannada
                in 0x0D00..0x0D7F -> return findByCode("ml") // Malayalam
                in 0x0600..0x06FF, in 0x0750..0x077F -> return findByCode("ur") // Perso-Arabic (Urdu/Kashmiri/Sindhi)
                in 0xABC0..0xABFF -> return findByCode("mni") // Meitei Mayek (Manipuri)
                in 0x1C50..0x1C7F -> return findByCode("sat") // Ol Chiki (Santali)
            }
        }

        // Check common Romanized mixed-language markers (Hinglish, Kanglish, Tanglish)
        val lower = sample.lowercase()
        val words = lower.split(Regex("[^a-z]+")).filter { it.isNotBlank() }.toSet()

        val hinglishMarkers = setOf("kya", "hai", "kaise", "samjhao", "batao", "nahi", "mera", "kyu", "kyun", "matlab", "achha", "karna")
        if (words.any { it in hinglishMarkers }) return findByCode("hi-en")

        val kanglishMarkers = setOf("enu", "hege", "gottilla", "madodu", "heli", "namaskara", "yakandre")
        if (words.any { it in kanglishMarkers }) return findByCode("kn-en")

        val tanglishMarkers = setOf("enna", "eppadi", "puriyala", "sollunga", "vanakkam", "yen")
        if (words.any { it in tanglishMarkers }) return findByCode("ta-en")

        // If user already chose a non-auto language and sends neutral ASCII (e.g., "DNS", "SQL"), keep current language!
        return if (currentLanguage.code != "auto") currentLanguage else ENGLISH
    }
}
