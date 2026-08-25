package com.jo.autoclicker.util

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import java.util.Locale

object LocaleHelper {
    fun localizedContext(context: Context, languageCode: String): Context {
        val normalizedCode = AppLanguage.normalize(languageCode)
        val locale = Locale.forLanguageTag(normalizedCode)
        Locale.setDefault(locale)

        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)

        val localizedConfigContext = context.createConfigurationContext(configuration)

        return object : ContextWrapper(context) {
            override fun getResources() = localizedConfigContext.resources
            override fun getAssets() = localizedConfigContext.assets
        }
    }
}
