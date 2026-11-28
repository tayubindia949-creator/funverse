package com.example.ui.theme

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import java.util.Locale

@Composable
fun LocalizedFunverseWrapper(
    languageCode: String,
    content: @Composable () -> Unit
) {
    val baseContext = LocalContext.current
    val baseConfig = LocalConfiguration.current

    val localizedContextAndConfig = remember(languageCode, baseConfig) {
        val locale = Locale.forLanguageTag(languageCode)
        val newConfig = Configuration(baseConfig).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
        val localizedContext: Context = baseContext.createConfigurationContext(newConfig)
        localizedContext to newConfig
    }

    val layoutDirection = if (languageCode == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalContext provides localizedContextAndConfig.first,
        LocalConfiguration provides localizedContextAndConfig.second,
        LocalLayoutDirection provides layoutDirection,
        content = content
    )
}
