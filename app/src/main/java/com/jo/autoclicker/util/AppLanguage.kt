package com.jo.autoclicker.util

data class AppLanguage(
    val code: String,
    val englishName: String,
    val nativeName: String
) {
    val displayName: String
        get() = "$nativeName - $englishName"

    companion object {
        const val DEFAULT_CODE = "en"

        val supportedLanguages = listOf(
            AppLanguage("en", "English", "English"),
            AppLanguage("hi", "Hindi", "हिन्दी"),
            AppLanguage("bn", "Bengali", "বাংলা"),
            AppLanguage("te", "Telugu", "తెలుగు"),
            AppLanguage("mr", "Marathi", "मराठी"),
            AppLanguage("ta", "Tamil", "தமிழ்"),
            AppLanguage("ur", "Urdu", "اردو"),
            AppLanguage("gu", "Gujarati", "ગુજરાતી"),
            AppLanguage("kn", "Kannada", "ಕನ್ನಡ"),
            AppLanguage("or", "Odia", "ଓଡ଼ିଆ"),
            AppLanguage("ml", "Malayalam", "മലയാളം"),
            AppLanguage("pa", "Punjabi", "ਪੰਜਾਬੀ"),
            AppLanguage("as", "Assamese", "অসমীয়া")
        )

        fun normalize(languageCode: String): String {
            return supportedLanguages.firstOrNull { it.code == languageCode }?.code ?: DEFAULT_CODE
        }

        fun get(languageCode: String): AppLanguage {
            return supportedLanguages.firstOrNull { it.code == normalize(languageCode) }
                ?: supportedLanguages.first()
        }
    }
}
