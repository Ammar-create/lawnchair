/*
 * Copyright 2026, Lawnchair
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)

package app.lawnchair.ui.expressive

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * ISO-639 language codes whose scripts use cursive joining, complex conjunct shaping,
 * stacked diacritics, or fixed-width ideographs that break under negative letter-spacing.
 */
val UntrackedLanguages: Set<String> = setOf(
    "ar",
    "fa",
    "ur",
    "he",
    "hi",
    "mr",
    "ne",
    "bn",
    "pa",
    "gu",
    "ta",
    "te",
    "kn",
    "ml",
    "si",
    "th",
    "lo",
    "km",
    "my",
    "ja",
    "ko",
    "zh",
)

private fun isUntrackedLanguage(language: String): Boolean {
    val primaryTag = language.lowercase().substringBefore('-').substringBefore('_')
    return primaryTag in UntrackedLanguages
}

/**
 * Zeroes [TextStyle.letterSpacing] to `0.em` when [language] belongs to [UntrackedLanguages].
 */
fun TextStyle.withScriptTrackingGuard(
    language: String = Locale.current.language,
): TextStyle = if (isUntrackedLanguage(language)) {
    copy(letterSpacing = 0.em)
} else {
    this
}

/**
 * Returns a copy of this [Typography] with `letterSpacing = 0.em` across all 30 base and
 * emphasized slots whenever [language] belongs to [UntrackedLanguages].
 */
fun Typography.withScriptTrackingGuard(
    language: String = Locale.current.language,
): Typography {
    if (!isUntrackedLanguage(language)) return this
    return copy(
        displayLarge = displayLarge.copy(letterSpacing = 0.em),
        displayMedium = displayMedium.copy(letterSpacing = 0.em),
        displaySmall = displaySmall.copy(letterSpacing = 0.em),
        headlineLarge = headlineLarge.copy(letterSpacing = 0.em),
        headlineMedium = headlineMedium.copy(letterSpacing = 0.em),
        headlineSmall = headlineSmall.copy(letterSpacing = 0.em),
        titleLarge = titleLarge.copy(letterSpacing = 0.em),
        titleMedium = titleMedium.copy(letterSpacing = 0.em),
        titleSmall = titleSmall.copy(letterSpacing = 0.em),
        bodyLarge = bodyLarge.copy(letterSpacing = 0.em),
        bodyMedium = bodyMedium.copy(letterSpacing = 0.em),
        bodySmall = bodySmall.copy(letterSpacing = 0.em),
        labelLarge = labelLarge.copy(letterSpacing = 0.em),
        labelMedium = labelMedium.copy(letterSpacing = 0.em),
        labelSmall = labelSmall.copy(letterSpacing = 0.em),
        displayLargeEmphasized = displayLargeEmphasized.copy(letterSpacing = 0.em),
        displayMediumEmphasized = displayMediumEmphasized.copy(letterSpacing = 0.em),
        displaySmallEmphasized = displaySmallEmphasized.copy(letterSpacing = 0.em),
        headlineLargeEmphasized = headlineLargeEmphasized.copy(letterSpacing = 0.em),
        headlineMediumEmphasized = headlineMediumEmphasized.copy(letterSpacing = 0.em),
        headlineSmallEmphasized = headlineSmallEmphasized.copy(letterSpacing = 0.em),
        titleLargeEmphasized = titleLargeEmphasized.copy(letterSpacing = 0.em),
        titleMediumEmphasized = titleMediumEmphasized.copy(letterSpacing = 0.em),
        titleSmallEmphasized = titleSmallEmphasized.copy(letterSpacing = 0.em),
        bodyLargeEmphasized = bodyLargeEmphasized.copy(letterSpacing = 0.em),
        bodyMediumEmphasized = bodyMediumEmphasized.copy(letterSpacing = 0.em),
        bodySmallEmphasized = bodySmallEmphasized.copy(letterSpacing = 0.em),
        labelLargeEmphasized = labelLargeEmphasized.copy(letterSpacing = 0.em),
        labelMediumEmphasized = labelMediumEmphasized.copy(letterSpacing = 0.em),
        labelSmallEmphasized = labelSmallEmphasized.copy(letterSpacing = 0.em),
    )
}

private val TrimmedLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.Both,
)

/**
 * Custom expressive text styles for oversized tabular numerals, live counters, and wordmarks.
 */
object ExpressiveTextStyles {
    val Percent: TextStyle = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight(380),
        fontSize = 96.sp,
        lineHeight = 96.sp,
        letterSpacing = (-0.045).em,
        fontFeatureSettings = "tnum",
        lineHeightStyle = TrimmedLineHeightStyle,
    )

    val LiveFigure: TextStyle = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight(560),
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.em,
        fontFeatureSettings = "tnum",
        lineHeightStyle = TrimmedLineHeightStyle,
    )

    val Wordmark: TextStyle = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight(760),
        fontSize = 28.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.04).em,
        lineHeightStyle = TrimmedLineHeightStyle,
    )
}
